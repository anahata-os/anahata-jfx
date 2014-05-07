package com.anahata.jfx.validator;

import com.anahata.jfx.bind.View;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.GroupBuilder;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.LabelBuilder;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.VBoxBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 * A validation bubble that displays an error message near a JavaFX field.
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
@Slf4j
public class ValidationBubble {
    /**
     * Distance of offset from the right of a control.
     */
    private static final double X_OFFSET = 20;

    private static final double HEIGHT = 20;
    
    private static final double Y_OFFSET = HEIGHT / 2;
    
    private Group group;

    private VBox vbox;

    private Label message;

    private boolean inParent = false;
    
    private View view = null;
    
    public ValidationBubble() {
        message = LabelBuilder.create()
                .styleClass("validationBubbleMessage")
                .prefWidth(Control.USE_COMPUTED_SIZE)
                .minWidth(Control.USE_PREF_SIZE)
                .maxWidth(Double.MAX_VALUE)
                .prefHeight(Control.USE_COMPUTED_SIZE)
                .minHeight(HEIGHT)
                .maxHeight(HEIGHT)
                .build();

        vbox = VBoxBuilder.create()
                .styleClass("validationBubble")
                .minWidth(Control.USE_PREF_SIZE)
                .maxWidth(Double.MAX_VALUE)
                .prefWidth(Control.USE_COMPUTED_SIZE)
                .children(message)
                .build();

        group = GroupBuilder.create()
                .managed(false)
                .children(vbox)
                .build();
    }

    /**
     * Show relative to a control.
     *
     * @param view The view. Required.
     * @param node The control. Required.
     * @param text The text.
     */
    public void show(View view, final Node node, final String text) {
        Validate.notNull(view);
        Validate.notNull(node);
        
        log.debug("show: current={} new={}", message.getText(), text);
        
        if (!StringUtils.equals(text, message.getText())) {
            hide();
        }
        
        if (!inParent) {
            inParent = true;
            this.view = view;
            log.debug("show: Adding group {} node {} to pane {}", System.identityHashCode(group),
                    System.identityHashCode(node), view.getPane());
            message.setText(text);
            group.relocate(0, 0);
            view.getPane().getChildren().add(group);
            group.toFront();
            // We need to take a snapshot here to force the bubble to render, otherwise groupBounds.getWidth() returns
            // 0 the first time it is shown, and is only correct the second time.
            try {
                group.snapshot(null, null);
            } catch (Exception e) {
                log.warn("Exceptio taking component snapshot");
            }
            
            Bounds bounds = getNodeBoundsInPane(node, view.getPane());
            double x = bounds.getMaxX() - X_OFFSET;
            double y = bounds.getMinY() - Y_OFFSET;
            Bounds viewBounds = view.getPane().getBoundsInLocal();
            Bounds groupBounds = group.getBoundsInLocal();

            if (x + groupBounds.getWidth() > viewBounds.getWidth()) {
                x = viewBounds.getWidth() - groupBounds.getWidth();
            }
            
            log.debug("show: x={} y={} view width={} height={} group x={} y={} width={} height={}",
                    x, y, viewBounds.getWidth(), viewBounds.getHeight(),
                    groupBounds.getMinX(), groupBounds.getMinY(), groupBounds.getWidth(), groupBounds.getHeight());
            group.relocate(x, y);
        }
    }

    public void hide() {
        if (inParent) {
            log.debug("hide: Removing group");
            view.getPane().getChildren().remove(group);
            inParent = false;
        }
    }
    
    private Bounds getNodeBoundsInPane(Node node, Pane pane) {
        Pane currPane = (node instanceof Pane ? (Pane)node : null);
        Bounds nodeBounds = node.getBoundsInParent();
        double x = nodeBounds.getMinX();
        double y = nodeBounds.getMinY();
        
        while (node.getParent() != null) {
            node = node.getParent();
            
            if (node instanceof Pane) {
                currPane = (Pane)node;
            }
            
            if (currPane != null && currPane.equals(pane)) {
                break;
            }
            
            Bounds bounds = node.getBoundsInParent();
            x += bounds.getMinX();
            y += bounds.getMinY();
        }
        
        Validate.validState(currPane != null, "Pane not found for node %s", node);
        
        return new BoundingBox(x, y, nodeBounds.getWidth(), nodeBounds.getHeight());
    }
}
