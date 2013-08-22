package com.anahata.jfx.dialog;

import com.sun.javafx.css.StyleManager;
import java.net.URL;
import java.security.AccessController;
import java.security.PrivilegedAction;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToolBar;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.*;

/**
 * Heavyweight dialog implementation
 */
class FXDialog extends Stage {
    private static final URL DIALOGS_CSS_URL = FXDialog.class.getResource("dialogs.css");

    private BorderPane root;

    private RootPane decoratedRoot;

    private HBox windowBtns;

    private Button minButton;

    private Button maxButton;

    private Rectangle resizeCorner;

    private double mouseDragOffsetX = 0;

    private double mouseDragOffsetY = 0;

    protected Label titleLabel;

    private static final int HEADER_HEIGHT = 28;

    FXDialog(String title) {
        this(title, null, false);
    }

    FXDialog(String title, Window owner, boolean modal) {
        this(title, owner, modal, StageStyle.TRANSPARENT);
    }

    @SuppressWarnings("unchecked")
    FXDialog(String title, final Window owner, boolean modal, StageStyle stageStyle) {
        super(stageStyle);

        setTitle(title);

        if (owner != null) {
            initOwner(owner);
            
            // Center the dialog to the parent, which can be on multiple monitors. The default centering only displays
            // on the primary monitor.
            
            final DoubleProperty x = new SimpleDoubleProperty();
            final DoubleProperty y = new SimpleDoubleProperty();
            
            x.addListener(new ChangeListener<Number>() {
                @Override
                public void changed(ObservableValue<? extends Number> ov, Number oldValue, Number newValue) {
                    setX(newValue.doubleValue());
                }
            });
            
            y.addListener(new ChangeListener<Number>() {
                @Override
                public void changed(ObservableValue<? extends Number> ov, Number oldValue, Number newValue) {
                    setY(newValue.doubleValue());
                }
            });
            
            setOnShowing(new EventHandler<WindowEvent>() {
                @Override
                public void handle(WindowEvent t) {
                    x.unbind();
                    x.bind(owner.xProperty().add(owner.widthProperty().subtract(widthProperty()).divide(2)));
                    y.unbind();
                    y.bind(owner.yProperty().add(owner.heightProperty().subtract(heightProperty()).divide(2)));
                }
            });
            
            setOnHidden(new EventHandler<WindowEvent>() {
                @Override
                public void handle(WindowEvent t) {
                    x.unbind();
                    y.unbind();
                }
            });
        }

        if (modal) {
            initModality(Modality.WINDOW_MODAL);
        }

        resizableProperty().addListener(new InvalidationListener() {
            @Override
            public void invalidated(Observable valueModel) {
                resizeCorner.setVisible(isResizable());
                maxButton.setVisible(isResizable());

                if (isResizable()) {
                    windowBtns.getChildren().add(1, maxButton);
                } else {
                    windowBtns.getChildren().remove(maxButton);
                }
            }
        });

        root = new BorderPane();

        Scene scene;
        if (stageStyle == StageStyle.DECORATED) {
            scene = new Scene(root);
            // !CHANGE START!
            scene.getStylesheets().addAll(DIALOGS_CSS_URL.toExternalForm());
            // !CHANGE END!
            setScene(scene);
            return;
        }

        // *** The rest is for adding window decorations ***

        decoratedRoot = new RootPane() {
            @Override
            protected void layoutChildren() {
                super.layoutChildren();
                if (resizeCorner != null) {
                    resizeCorner.relocate(getWidth() - 20, getHeight() - 20);
                }
            }
        };
        decoratedRoot.getChildren().add(root);
        scene = new Scene(decoratedRoot);
        // !CHANGE START!
        @SuppressWarnings("unchecked")
        String css = (String) AccessController.doPrivileged(new PrivilegedAction() {
            @Override
            public Object run() {
                return DIALOGS_CSS_URL.toExternalForm();
            }
        });
        scene.getStylesheets().addAll(css);
        // !CHANGE END!
        scene.setFill(Color.TRANSPARENT);
        setScene(scene);

        decoratedRoot.getStyleClass().addAll("dialog", "decorated-root");

        focusedProperty().addListener(new InvalidationListener() {
            @Override
            public void invalidated(Observable valueModel) {
                decoratedRoot.pseudoClassStateChanged("active");
            }
        });

        ToolBar toolBar = new ToolBar();
        toolBar.getStyleClass().add("window-header");
        toolBar.setPrefHeight(HEADER_HEIGHT);
        toolBar.setMinHeight(HEADER_HEIGHT);
        toolBar.setMaxHeight(HEADER_HEIGHT);

        // add window dragging
        toolBar.setOnMousePressed(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                mouseDragOffsetX = event.getSceneX();
                mouseDragOffsetY = event.getSceneY();
            }
        });
        toolBar.setOnMouseDragged(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                setX(event.getScreenX() - mouseDragOffsetX);
                setY(event.getScreenY() - mouseDragOffsetY);
            }
        });

        titleLabel = new Label();
        titleLabel.getStyleClass().add("window-title");
        titleLabel.setText(getTitle());

        titleProperty().addListener(new InvalidationListener() {
            @Override
            public void invalidated(Observable valueModel) {
                titleLabel.setText(getTitle());
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // add close min max
        // TODO review adding close button back
//        Button closeButton = createWindowButton("close");
//        closeButton.setOnAction(new EventHandler() {
//            @Override
//            public void handle(Event event) {
//                FXDialog.this.hide();
//            }
//        });
        minButton = createWindowButton("minimize");
        minButton.setOnAction(new EventHandler() {
            @Override
            public void handle(Event event) {
                setIconified(!isIconified());
            }
        });

        maxButton = createWindowButton("maximize");
        maxButton.setOnAction(new EventHandler() {
            private double restoreX;

            private double restoreY;

            private double restoreW;

            private double restoreH;

            @Override
            public void handle(Event event) {
                Screen screen = Screen.getPrimary(); // todo something more sensible
                double minX = screen.getVisualBounds().getMinX();
                double minY = screen.getVisualBounds().getMinY();
                double maxW = screen.getVisualBounds().getWidth();
                double maxH = screen.getVisualBounds().getHeight();

                if (restoreW == 0 || getX() != minX || getY() != minY || getWidth() != maxW || getHeight() != maxH) {
                    restoreX = getX();
                    restoreY = getY();
                    restoreW = getWidth();
                    restoreH = getHeight();
                    setX(minX);
                    setY(minY);
                    setWidth(maxW);
                    setHeight(maxH);
                } else {
                    setX(restoreX);
                    setY(restoreY);
                    setWidth(restoreW);
                    setHeight(restoreH);
                }
            }
        });

        windowBtns = new HBox(3);
        windowBtns.getStyleClass().add("window-buttons");
        // TODO review adding close button back
        windowBtns.getChildren().addAll(minButton, maxButton);

        toolBar.getItems().addAll(titleLabel, spacer, windowBtns);
        root.setTop(toolBar);

        resizeCorner = new Rectangle(10, 10);
        resizeCorner.getStyleClass().add("window-resize-corner");

        // add window resizing
        EventHandler<MouseEvent> resizeHandler = new EventHandler<MouseEvent>() {
            private double width;

            private double height;

            private Point2D dragAnchor;

            @Override
            public void handle(MouseEvent event) {
                EventType type = event.getEventType();

                if (type == MouseEvent.MOUSE_PRESSED) {
                    width = getWidth();
                    height = getHeight();
                    dragAnchor = new Point2D(event.getSceneX(), event.getSceneY());
                } else if (type == MouseEvent.MOUSE_DRAGGED) {
                    setWidth(Math.max(decoratedRoot.minWidth(-1), width + (event.getSceneX() - dragAnchor.getX())));
                    setHeight(
                            Math.max(decoratedRoot.minHeight(-1), height + (event.getSceneY() - dragAnchor.getY())));
                }
            }
        };
        resizeCorner.setOnMousePressed(resizeHandler);
        resizeCorner.setOnMouseDragged(resizeHandler);

        resizeCorner.setManaged(false);
        decoratedRoot.getChildren().add(resizeCorner);
    }

    void setContentPane(Pane pane) {
        if (pane.getId() == null) {
            pane.getStyleClass().add("content-pane");
        }
        root.setCenter(pane);
    }

//        public void setIconifiable(boolean iconifiable) {
//            minButton.setVisible(iconifiable);
//        }
    private Button createWindowButton(String name) {
        StackPane graphic = new StackPane();
        graphic.getStyleClass().setAll("graphic");

        Button button = new Button();
        button.getStyleClass().setAll("window-button");
        button.getStyleClass().add("window-" + name + "-button");
        button.setGraphic(graphic);
        button.setMinSize(17, 17);
        button.setPrefSize(17, 17);
        return button;
    }

    private static class RootPane extends StackPane {
        /**
         * *****************************************************************
         *                                                                 *
         * Stylesheet Handling * * *****************************************************************
         */
        // !CHANGE START!
        private static final long PSEUDO_CLASS_ACTIVE_MASK =
                StyleManager.getInstance().getPseudoclassMask("active");
        // !CHANGE END!

        @Override
        public long impl_getPseudoClassState() {
            long mask = super.impl_getPseudoClassState();
            if (getScene().getWindow().isFocused()) {
                mask |= PSEUDO_CLASS_ACTIVE_MASK;
            }
            return mask;
        }

        private void pseudoClassStateChanged(String pseudoClass) {
            impl_pseudoClassStateChanged(pseudoClass);
        }
    }
}
