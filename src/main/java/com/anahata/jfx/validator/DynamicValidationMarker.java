package com.anahata.jfx.validator;

import com.anahata.jfx.ScrollPaneUtils;
import com.anahata.jfx.message.JfxMessage;
import com.anahata.jfx.message.JfxMessage.Severity;
import com.anahata.jfx.message.JfxMessageContext;
import java.util.Map;
import java.util.WeakHashMap;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javax.enterprise.context.Dependent;

/**
 * Markup validated fields with errors dynamically.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Dependent
public class DynamicValidationMarker {
    private static final String STYLE_NONE = "-fx-border-color: null; -fx-border-radius: null;";
    
    private static final String STYLE_WARN = "-fx-border-color: orange; -fx-border-radius: 2;";

    private static final String STYLE_ERROR = "-fx-border-color: red; -fx-border-radius: 2;";
    
    private Map<Node, ValidationBubble> bubbles = new WeakHashMap<>();
    
    /**
     * Markup fields with validation messages.
     * 
     * @param messageEvent The message event.
     */
    public void addMessage(JfxMessageContext messageEvent) {
        final Node node = messageEvent.getNode();
        
        if (node == null) {
            return;
        }
        
        final JfxMessage message = messageEvent.getMessage();
        
        if (!message.isWarnOrHigher()) {
            return;
        }
        
        ValidationBubble bubble = bubbles.get(node);
        
        if (bubble == null) {
            bubble = new ValidationBubble();
            bubbles.put(node, bubble);
        }
        
        bubble.show(messageEvent.getView(), node, message.getMessage());
        setStyleClass(node, message.getSeverity());
        ensureNodeVisible(node);
    }
    
    private void ensureNodeVisible(Node node) {
        Parent currentParent = node.getParent();
        while (currentParent != null) {            
            if (currentParent instanceof ScrollPane) {
                ScrollPane sp = ((ScrollPane)currentParent);
                boolean visible = ScrollPaneUtils.isVisible(sp, node);
                if (!visible) {
                    ScrollPaneUtils.scrollTo(sp, node, -20d);
                }
                System.out.println("Node " + node + " visible in scrollPane " + visible);
            } else {
               // System.out.println("Node " + node + " is not inside a scroll pane");
            }
            currentParent = currentParent.getParent();
            //currentNode = currentParent;
        }
    }
    
    public void clearMessages(Node node) {
        ValidationBubble bubble = bubbles.get(node);
        
        if (bubble != null) {
            bubble.hide();
        }
        
        removeStyleClasses(node);
    }
    
    public void clearAllMessages() {
        
        System.out.println("clear all messages");
        
        for (Node node : bubbles.keySet()) {
            ValidationBubble bubble = bubbles.get(node);
            bubble.hide();
            removeStyleClasses(node);
        }
        
        bubbles.clear();
    }
    
    private void setStyleClass(Node node, Severity severity) {
        if (severity == Severity.INFO) {
            return;
        }

        node.setStyle(severity == Severity.WARN ? STYLE_WARN : STYLE_ERROR);
    }

    private void removeStyleClasses(Node node) {
        node.setStyle(STYLE_NONE);
    }
}
