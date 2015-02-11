/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.concurrent;

import com.anahata.util.reflect.ReflectionUtils;
import java.lang.reflect.Field;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Node;
import lombok.NonNull;

/**
 * Replaces fields annotated as @Backgroun with a JavaFXRemoteService proxy, using the field annotated as @BackgroundDisable
 * as the node to disable.
 * 
 * @author pablo
 */
public class BackgroundProcessor {
    public static void process(@NonNull Object controller, Node node) {

        try {
            Node n = node;
            BooleanProperty runningProperty = null;
            List<Field> fields = ReflectionUtils.getAllDeclaredFields(controller.getClass());
            for (Field f : fields) {
                f.setAccessible(true);
                if (f.isAnnotationPresent(BackgroundRunning.class)) {
                    Object o = f.get(controller);
                    if (o == null) {
                      runningProperty = new SimpleBooleanProperty();
                      f.set(controller, runningProperty);
                    } if ((o instanceof BooleanProperty)) {
                        runningProperty = (BooleanProperty)o;
                    } else {
                        throw new RuntimeException(
                                "Field " + controller.getClass().getSimpleName() + "." + f.getName() + " annotated as @BackgroundRunning but neither null or a BooleanProperty");
                    }
                } else if (f.isAnnotationPresent(BackgroundDisable.class)) {
                    Object o = f.get(controller);
                    if ((o instanceof Node)) {
                        n = (Node)o;
                    } else {
                        throw new RuntimeException(
                                "Field " + controller.getClass().getSimpleName() + "." + f.getName() + " annotated as @BackgroundDisable but not a node");
                    }
                }
            }

            for (Field f : fields) {
                if (f.isAnnotationPresent(Background.class)) {
                    Object o = f.get(controller);
                    o = BackgroundInvocationHandler.newAsynchProxy(o, n, runningProperty);
                    f.set(controller, o);
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

    }
}
