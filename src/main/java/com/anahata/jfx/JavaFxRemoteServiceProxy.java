/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx;

import com.anahata.jfx.concurrent.ApplicationTask;
import com.anahata.util.formatting.Displayable;
import com.anahata.util.progress.ProgressMessage;
import com.anahata.util.transport.RemoteServiceProxy;
import com.sun.javafx.tk.Toolkit;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import javafx.application.Platform;
import javafx.scene.Node;
import lombok.extern.slf4j.Slf4j;
import static org.apache.commons.lang3.ClassUtils.*;

/**
 *
 * @author Vijay *
 */
@Slf4j
public class JavaFxRemoteServiceProxy extends RemoteServiceProxy {

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {

        log.debug("method {} ", method);

        if (method.getDeclaringClass().equals(Object.class)) {
            return method.invoke(this, args);
        }

        if (Platform.isFxApplicationThread()) {

            if (nodeToDisable != null) {
                nodeToDisable.disableProperty().unbind();
            }

            final Object key = new Object();
            ApplicationTask applicationTask = new ApplicationTask() {

                @Override
                protected Object call() throws Exception {
                    log.debug("JavaFXRemoteServiceProxy invoking {} ", method);
                    String message = "Processing";
                    if (method.isAnnotationPresent(ProgressMessage.class)) {
                        message = method.getAnnotation(ProgressMessage.class).value();
                    }
                    updateTitle(message);
                    if (args != null && args.length > 0) {
                        Object arg = args[0];
                        if (arg instanceof Displayable) {
                            updateMessage(((Displayable)arg).getDisplayValue());
                        }
                    }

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

            if (nodeToDisable != null) {
                nodeToDisable.disableProperty().bind(applicationTask.runningProperty());
            }

            applicationTask.launch();
            Object returnObj;
            try {
                returnObj = Toolkit.getToolkit().enterNestedEventLoop(key);
            } catch (IllegalStateException e) {
                String msg = "Exceptiong attempting to enter the nested event loop to process the call in background."
                        + " @Background annotation only works for system generated events like clicking on the moust button or a key on the keyboard. "
                        + "Sounds hillarious but it is true."
                        + "If the remote service annotated as Backgroun is called in one of this scenarios:\n "
                        + "\n1) from a JMS initiated event or the application startup or "
                        + "\n2) at application startup or"
                        + "\n3) by a non javafx thread that called Platform.runLater. "
                        + "\nIf you want to do the server call in the background you can "                        
                        + "\n- inject the same service without the @Background annotation and do it the old way and use an ApplicationTask (cases 1 and 3)"
                        + "\n- move the code that calls the service from init() or postInit() to onArrival(). (case 2)"
                        + "\nThanks for your understanding."
                        ;
                
                log.error(msg, e);
                throw new RuntimeException(msg,e);
            }
            
            if (returnObj instanceof Throwable) {
                throw ((Throwable)returnObj);
            } else {
                return returnObj;
            }

        } else {
            return method.invoke(service, args);
        }

    }

    /**
     * Creates the proxy for the given service disabling the node specified while running.
     *
     * @param <T>
     * @param service
     * @param node
     * @return
     */
    public static <T> T newAsynchProxy(T service, Node node) {
        JavaFxRemoteServiceProxy proxy = new JavaFxRemoteServiceProxy();
        proxy.setService(service);
        proxy.setNodeToDisable(node);
        return (T)Proxy.newProxyInstance(service.getClass().getClassLoader(),
                getAllInterfaces(service.getClass()).toArray(new Class[0]), proxy);
    }

}
