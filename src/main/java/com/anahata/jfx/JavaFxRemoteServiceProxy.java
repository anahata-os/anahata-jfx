/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx;

import com.anahata.jfx.concurrent.ApplicationTask;
import com.anahata.util.transport.RemoteServiceProxy;
import com.sun.javafx.tk.Toolkit;
import java.lang.reflect.Method;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javax.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

/**
 *
 * @author Vijay
 */
@ApplicationScoped
@Slf4j
public class JavaFxRemoteServiceProxy extends RemoteServiceProxy {

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {

        log.debug("method {} ", method);

        if (method.getDeclaringClass().equals(Object.class)) {
            return method.invoke(this, args);
        }

        if (Platform.isFxApplicationThread() && nodeToDisable != null) {
            nodeToDisable.disableProperty().unbind();
            final Object key = new Object();
            ApplicationTask applicationTask = new ApplicationTask() {

                @Override
                protected Object call() throws Exception {
                    return method.invoke(service, args);
                }

                @Override
                protected void succeeded() {
                    Toolkit.getToolkit().exitNestedEventLoop(key, super.getValue());
                }

                @Override
                protected void failed() {
                    super.failed();
                    Toolkit.getToolkit().exitNestedEventLoop(key, super.getException());

                }

            };

            nodeToDisable.disableProperty().bind(applicationTask.runningProperty());
            applicationTask.launch();
            Object returnObj = Toolkit.getToolkit().enterNestedEventLoop(key);
            if (returnObj instanceof Throwable) {
                throw ((Throwable)returnObj);
            } else {
                return returnObj;
            }

        }

        return method.invoke(service, args);
    }

}
