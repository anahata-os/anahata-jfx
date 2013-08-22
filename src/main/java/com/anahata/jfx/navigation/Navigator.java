package com.anahata.jfx.navigation;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import javax.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Validate;

/**
 * Application scoped CDI bean that will register classes that are editing an item and need confirmation to leave the
 * screen.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
//@ApplicationScoped
@Slf4j
public class Navigator implements Serializable {
    private Set<NavigationConfirmation> confirmations = new HashSet<>();
    
    /**
     * Register a confirmation.
     * 
     * @param confirmation The confirmation.
     */
    public void registerConfirmation(NavigationConfirmation confirmation) {
        Validate.notNull(confirmation);
        confirmations.add(confirmation);
    }
    
    /**
     * Unregister a confirmation.
     * 
     * @param confirmation The confirmation.
     */
    public void unregisterConfirmation(NavigationConfirmation confirmation) {
        Validate.notNull(confirmation);
        confirmations.remove(confirmation);
    }
    
    /**
     * Determine if a screen can be navigated away from.
     * 
     * @return true if navigation is possible, false if not.
     */
    public boolean canNavigate() {
        for (NavigationConfirmation confirmation : confirmations) {
            if (!confirmation.canNavigateAway()) {
                return false;
            }
        }
        
        return true;
    }
}
