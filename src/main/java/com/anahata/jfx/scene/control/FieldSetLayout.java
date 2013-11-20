package com.anahata.jfx.scene.control;

import com.sun.javafx.css.StyleableDoubleProperty;
import com.sun.javafx.css.StyleableObjectProperty;
import com.sun.javafx.css.StyleableProperty;
import com.sun.javafx.css.converters.EnumConverter;
import com.sun.javafx.css.converters.SizeConverter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.WritableValue;
import javafx.collections.FXCollections;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/**
 * A fieldset layout pane.
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
public class FieldSetLayout extends StackPane {
    //== constants ====================================================================================================

    private static final String DEFAULT_STYLE_CLASS = "field-set";

    private static final String CSS_PROPERTY_TITLE_POSITION = "-fx-title-position";

    private static final String CSS_PROPERTY_EDGE_DISTANCE = "-fx-edge-distance";

    //== attributes ===================================================================================================
    private Label titleLabel = new Label();

    private StackPane leftCorner;

    private StackPane rightCorner;

    private StackPane border;

    //== init =========================================================================================================
    public FieldSetLayout() {
        this("");
    }

    public FieldSetLayout(String title) {
        setTitle(title);
        init();
    }

    //== properties ===================================================================================================
    private final StringProperty title = new SimpleStringProperty(this, "title", "") {
        @Override
        protected void invalidated() {
            titleLabel.setText(get());
        }
    };

    /**
     * Title property
     *
     * @return title property
     */
    public StringProperty titleProperty() {
        return title;
    }

    public final void setTitle(String value) {
        title.set(value);
    }

    public final String getTitle() {
        return title.get();
    }

    // ----------------------------
    // TITLE EDGE DISTANCE PROPERTY
    // ----------------------------
    private DoubleProperty edgeDistance;

    /**
     * Edge distance property, settable via css -fx-edge-distance.
     * Title distance from left/right edge, ignored if titlePosition set to CENTER.
     * Default value 10.0d
     *
     * @return edge distance property.
     */
    public DoubleProperty edgeDistanceProperty() {
        if (edgeDistance == null) {
            edgeDistance = new StyleableDoubleProperty(20.0d) {

                @Override
                public Object getBean() {
                    return FieldSetLayout.this;
                }

                @Override
                public String getName() {
                    return "edgeDistance";
                }

                @Override
                public StyleableProperty getStyleableProperty() {
                    return StyleableProperties.EDGE_DISTANCE;
                }
            };
        }
        return edgeDistance;
    }

    public final void setEdgeDistance(double value) {
        edgeDistanceProperty().set(value);
    }

    public final double getEdgeDistance() {
        return edgeDistance == null ? 10.0d : edgeDistance.get();
    }

    private ObjectProperty<HPos> titlePosition;

    /**
     * Title position property settable via css -fx-title-position property.
     * Default value is LEFT, can be CENTER and RIGHT
     *
     * @return title position JFX property.
     */
    public ObjectProperty<HPos> titlePositionProperty() {
        if (titlePosition == null) {
            titlePosition = new StyleableObjectProperty<HPos>(HPos.LEFT) {

                @Override
                protected void invalidated() {
                    requestLayout();
                }

                @Override
                public Object getBean() {
                    return FieldSetLayout.this;
                }

                @Override
                public String getName() {
                    return "titlePosition";
                }

                @Override
                public StyleableProperty getStyleableProperty() {
                    return StyleableProperties.TITLE_POSITION;
                }
            };
        }
        return titlePosition;
    }

    public final void setTitlePosition(HPos value) {
        titlePositionProperty().set(value);
    }

    public final HPos getTitlePosition() {
        return titlePosition == null ? HPos.LEFT : titlePosition.get();
    }

    //== private methods ==============================================================================================
    private void init() {
        getStyleClass().add(DEFAULT_STYLE_CLASS);
//        getStylesheets().add(
//                "/com/anahata/jfx/internal/scene/control/" + getClass().getSimpleName() + ".css");

        leftCorner = new StackPane();
        leftCorner.getStyleClass().add("left-corner");

        rightCorner = new StackPane();
        rightCorner.getStyleClass().add("right-corner");

        border = new StackPane();
        border.getStyleClass().add("content-area");

        titleLabel.getStyleClass().add("title-area");

        getChildren().addAll(leftCorner, rightCorner, border, titleLabel);
    }

    private double computeLeftWidth(double width, double titleWidth) {
        HPos titlePos = getTitlePosition();
        double edgeDist = getEdgeDistance();
        // assume it is center
        double delta = width - titleWidth;
        double leftWidth = delta / 2.0d; // 50% width        
        if (titlePos == HPos.LEFT) {
            leftWidth = edgeDist;
        } else if (titlePos == HPos.RIGHT) {
            leftWidth = delta - edgeDist;
        }
        return leftWidth;
    }

    private double computeRightWidth(double width, double titleWidth) {
        HPos titlePos = getTitlePosition();
        double edgeDist = getEdgeDistance();
        // assume it is center
        double delta = width - titleWidth;
        double rightWidth = delta / 2.0d; // 50% width
        if (titlePos == HPos.LEFT) {
            rightWidth = delta - edgeDist;
        } else if (titlePos == HPos.RIGHT) {
            rightWidth = edgeDist;
        }
        return rightWidth;
    }

//    @Override
//    protected double computeMaxHeight(double d) {
//        return computePrefHeight(d);
//    }
//    
//    
//    @Override
//    protected double computePrefHeight(double d) {
//        double superPH = super.computePrefHeight(d);
//        double titlePH = titleLabel.prefHeight(-1);
//        double borderPH = border.prefHeight(-1);        
//        return getInsets().getTop() + titlePH + borderPH + getInsets().getBottom();
//    }

    @Override
    protected void layoutChildren() {
        List<Node> managed = getManagedChildren();
        // remove children that will be layout manually
        managed.removeAll(FXCollections.observableArrayList(titleLabel, rightCorner, leftCorner, border));
        double top = getInsets().getTop();
        double right = getInsets().getRight();
        double bottom = getInsets().getBottom();
        double left = getInsets().getLeft();
        double width = getWidth() - left - right;
        double height = getHeight() - top - bottom;

        double titlePW = titleLabel.prefWidth(-1);
        double titlePH = titleLabel.prefHeight(-1);

        double titleHalfHeight = titlePH / 2.0d;
        double leftHeight = titleHalfHeight;
        double rightHeight = titleHalfHeight;

        double leftWidth = computeLeftWidth(width, titlePW);
        double rightWidth = computeRightWidth(width, titlePW);

        leftCorner.resize(leftWidth, leftHeight);
        positionInArea(leftCorner,
                0.0,
                top + titleHalfHeight + leftCorner.getInsets().getTop(), // add inset cuz border
                leftWidth,
                leftHeight,
                0.0d,
                HPos.CENTER, VPos.CENTER);

        // layout title
        titleLabel.resize(titlePW, titlePH);
        positionInArea(titleLabel,
                left + leftWidth,
                top,
                titlePW,
                titlePH,
                0.0d,
                HPos.CENTER, VPos.CENTER);
        // layout right corener
        rightCorner.resize(rightWidth, rightHeight);
        positionInArea(rightCorner,
                left + leftWidth + titlePW + right,
                //                top,
                top + titleHalfHeight + rightCorner.getInsets().getTop(), // add insets also cuz border
                rightWidth,
                rightHeight,
                0.0d,
                HPos.CENTER, VPos.CENTER);
        // layout border - NOTE: ignores left/right padding.
        border.resize(getWidth(), height - titleHalfHeight);
        positionInArea(border, 0.0d, top + titlePH, getWidth(), height - titleHalfHeight, 0.0, HPos.CENTER, VPos.CENTER);
        // layout rest of children
        for (Node child : managed) {
            layoutInArea(child,
                    left,
                    top + titlePH + titleHalfHeight,
                    width,
                    height - titlePH - titleHalfHeight,
                    0.0d,
                    HPos.CENTER, VPos.CENTER);
        }

//        super.layoutChildren(); //To change body of generated methods, choose Tools | Templates.
    }

    //== stylesheet handling ==========================================================================================
    private static class StyleableProperties {
        // text position
        private static final StyleableProperty<FieldSetLayout, HPos> TITLE_POSITION = new StyleableProperty<FieldSetLayout, HPos>(
                CSS_PROPERTY_TITLE_POSITION, new EnumConverter(HPos.class), HPos.LEFT) {
                    @Override
                    public boolean isSettable(FieldSetLayout fieldSet) {
                        return fieldSet.titlePosition == null || !fieldSet.titlePosition.isBound();
                    }

                    @Override
                    public WritableValue<HPos> getWritableValue(FieldSetLayout fieldSet) {
                        return fieldSet.titlePositionProperty();
                    }
                };

        // edge distance
        private static final StyleableProperty<FieldSetLayout, Number> EDGE_DISTANCE = new StyleableProperty<FieldSetLayout, Number>(
                CSS_PROPERTY_EDGE_DISTANCE, SizeConverter.getInstance(), 20.0d) {
                    @Override
                    public boolean isSettable(FieldSetLayout fieldSet) {
                        return fieldSet.edgeDistance == null
                        || !fieldSet.edgeDistance.isBound();
                    }

                    @Override
                    public WritableValue<Number> getWritableValue(FieldSetLayout fieldSet) {
                        return fieldSet.edgeDistanceProperty();
                    }
                };

        private static final List<StyleableProperty> STYLEABLE_PROPERTY_LIST;

        static {
            final List<StyleableProperty> list = new ArrayList<>(StackPane.impl_CSS_STYLEABLES());
            Collections.addAll(list,
                    TITLE_POSITION,
                    EDGE_DISTANCE
            );
            STYLEABLE_PROPERTY_LIST = Collections.unmodifiableList(list);
        }
    }

    // <This will be changed in future versions of jfx> 
    @Override
    @Deprecated
    public List<StyleableProperty> impl_getStyleableProperties() {
        return StyleableProperties.STYLEABLE_PROPERTY_LIST;
    }

    @Deprecated
    public static List<StyleableProperty> impl_CSS_STYLEABLES() {
        return StyleableProperties.STYLEABLE_PROPERTY_LIST;
    }
    // </This will be changed in future versions of jfx>
}
