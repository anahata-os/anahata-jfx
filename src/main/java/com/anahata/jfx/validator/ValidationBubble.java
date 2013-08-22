package com.anahata.jfx.validator;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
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

    private Group group;

    private VBox vbox;

    private Label message;

    private Node node;

    boolean inParent = false;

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
     * @param n    The control. Required.
     * @param text The text.
     */
    public void show(final Node n, final String text) {
        Validate.notNull(n);
        message.setText(text);

        if (!inParent) {
            node = n;
            final Pane pane = getTopPane(n);
            Validate.isTrue(pane != null, "control does not have a parent pane: %s", n);
            log.debug("show: Adding group {} to pane {}", group, pane);
            pane.getChildren().add(group);
            group.toFront();
            final Point2D p = n.localToScene(0.0, 0.0);
            // We need to take a snapshot here to force the bubble to render, otherwise groupBounds.getWidth() returns
            // 0 the first time it is shown, and is only correct the second time.
            group.snapshot(null, null);
            final Bounds groupBounds = group.getBoundsInParent();
            final double controlX = p.getX() + (n.getScene() != null ? n.getScene().getX() : 0);
            double x = controlX + n.getLayoutBounds().getWidth() - X_OFFSET;
            final double sceneWidth = n.getScene() != null ? n.getScene().getWidth() : 0;
            
            if ((x + groupBounds.getWidth()) > sceneWidth) {
                x = sceneWidth - groupBounds.getWidth();
            }

            double y = p.getY() - pane.localToScene(0.0, 0.0).getY() - (groupBounds.getHeight() / 2);
            group.relocate(x, y);
            inParent = true;
        }
    }

    public void hide() {
        if (inParent) {
            Pane pane = getTopPane(node);
            pane.getChildren().remove(group);
            inParent = false;
        }
    }

    /**
     * Find the top level pane for a given node. TODO Move to anahata-util
     *
     * @param node The node.
     * @return The top level pane, or null if none found.
     */
    public Pane getTopPane(Node node) {
        Validate.notNull(node);
        Pane pane = (node instanceof Pane ? (Pane)node : null);

        while (node.getParent() != null) {
            node = node.getParent();

            if (node instanceof Pane) {
                pane = (Pane)node;
            }
        }

        return pane;
    }
}
