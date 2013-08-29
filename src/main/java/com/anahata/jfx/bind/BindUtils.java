package com.anahata.jfx.bind;

import com.anahata.jfx.DelegatingControl;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * General bind utilities.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BindUtils {
    /**
     * Given a set of objects, extract any controllers if present and also add the objects themselves to a set.
     * 
     * @param objects The objects. Can be null.
     * @return A set of objects / controllers. Never null, may be empty.
     */
    public static Set<Object> getAllControllers(Object... objects) {
        if (objects == null) {
            return Collections.emptySet();
        }
        
        Set<Object> controllers = new HashSet<>(objects.length);
        
        for (Object object : objects) {
            controllers.add(object);
            
            if (object instanceof DelegatingControl) {
                DelegatingControl dc = (DelegatingControl)object;
                controllers.add(dc.getController());
            }
        }
        
        return controllers;
    }
}
