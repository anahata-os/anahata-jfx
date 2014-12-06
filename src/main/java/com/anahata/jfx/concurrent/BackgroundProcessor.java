/*
 *  Copyright © - 2013 Anahata Technologies.
 */
package com.anahata.jfx.concurrent;

import com.anahata.jfx.JavaFxRemoteServiceProxy;
import com.anahata.util.reflect.ReflectionUtils;
import java.lang.reflect.Field;
import java.util.List;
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
            List<Field> fields = ReflectionUtils.getAllDeclaredFields(controller.getClass());
            for (Field f : fields) {
                f.setAccessible(true);
                if (f.isAnnotationPresent(BackgroundDisable.class)) {
                    Object o = f.get(controller);
                    if ((o instanceof Node)) {
                        n = (Node)o;
                    } else {
                        throw new RuntimeException(
                                "Field " + controller.getClass().getSimpleName() + "." + f.getName() + " annotated as @BackgroundDisable ");
                    }
                }
            }

            for (Field f : fields) {
                if (f.isAnnotationPresent(Background.class)) {
                    Object o = f.get(controller);
                    o = JavaFxRemoteServiceProxy.newAsynchProxy(o, n);
                    f.set(controller, o);
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

    }
}
