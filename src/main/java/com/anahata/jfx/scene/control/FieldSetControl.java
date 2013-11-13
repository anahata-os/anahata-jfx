package com.anahata.jfx.scene.control;

import com.sun.javafx.css.StyleableDoubleProperty;
import com.sun.javafx.css.StyleableObjectProperty;
import com.sun.javafx.css.StyleableProperty;
import com.sun.javafx.css.converters.EnumConverter;
import com.sun.javafx.css.converters.SizeConverter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.beans.DefaultProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.WritableValue;
import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.Control;

/**
 * Control that adds border and title to content. Default style class is field-set.
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
@DefaultProperty(value = "content")
public class FieldSetControl extends Control {
    // -----------------------------------------------------------------
    // CONSTRUCTORS
    // -----------------------------------------------------------------
    public FieldSetControl(Node title, Node content) {
        setTitle(title);
        setContent(content);
        init();
        initListeners();
    }

    public FieldSetControl(Node content) {
        this(null, content);
    }

    public FieldSetControl() {
        this(null, null);
    }

    // -----------------------------------------------------------------
    // PROPERTIES
    // -----------------------------------------------------------------
    // ------------------
    // TITlE PROPERTY
    // -----------------
    private final ObjectProperty<Node> title = new SimpleObjectProperty(this, "title");

    ;

    /**
     * Title Property
     *
     * @return title JFX property
     */
    public ObjectProperty<Node> titleProperty() {
        return title;
    }

    public final void setTitle(Node value) {
        title.set(value);
    }

    public final Node getTitle() {
        return title.get();
    }

    // ------------------
    // CONTENT PROPERTY
    // -----------------
    private final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "content");

    /**
     * Content Property
     *
     * @return content JFX property
     */
    public ObjectProperty<Node> contentProperty() {
        return content;
    }

    public final void setContent(Node value) {
        content.set(value);
    }

    public final Node getContent() {
        return content.get();
    }

    // ------------------------
    // TITLE POSITION PROPERTY
    // ------------------------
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
                    return FieldSetControl.this;
                }

                @Override
                public String getName() {
                    return "titlePosition";
                }

                @Override
                public StyleableProperty getStyleableProperty() {
                    return StyleableProperties.TEXT_POSITION;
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
            edgeDistance = new StyleableDoubleProperty(10.0d) {

                @Override
                public Object getBean() {
                    return FieldSetControl.this;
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

    // -----------------------------------------------------------------
    // PUBLIC API
    // -----------------------------------------------------------------
    // -----------------------------------------------------------------
    // PRIVATE API
    // -----------------------------------------------------------------
    private void init() {
        getStyleClass().add(DEFAULT_STYLE_CLASS);
    }

    private void initListeners() {
    }

    // -----------------------------------------------------------------
    // OVERRIDES
    // -----------------------------------------------------------------
    @Override
    protected String getUserAgentStylesheet() {
        return "/com/anahata/jfx/internal/scene/control/" + getClass().getSimpleName() + ".css";
    }

    // -----------------------------------------------------------------
    // STYLESHEET HANDLING
    // -----------------------------------------------------------------
    // default style class
    private static final String DEFAULT_STYLE_CLASS = "field-set";

    private static final String CSS_PROPERTY_TITLE_POSITION = "-fx-title-position";

    private static final String CSS_PROPERTY_EDGE_DISTANCE = "-fx-edge-distance";

    private static class StyleableProperties {
        // text position
        private static final StyleableProperty<FieldSetControl, HPos> TEXT_POSITION
                = new StyleableProperty<FieldSetControl, HPos>(CSS_PROPERTY_TITLE_POSITION,
                        new EnumConverter<HPos>(HPos.class),
                        HPos.CENTER) {

                    @Override
                    public boolean isSettable(FieldSetControl fieldSetControl) {
                        return fieldSetControl.titlePosition == null
                        || !fieldSetControl.titlePosition.isBound();
                    }

                    @Override
                    public WritableValue<HPos> getWritableValue(FieldSetControl fieldSetControl) {
                        return fieldSetControl.titlePositionProperty();
                    }
                };

        // edge distance
        private static final StyleableProperty<FieldSetControl, Number> EDGE_DISTANCE
                = new StyleableProperty<FieldSetControl, Number>(CSS_PROPERTY_EDGE_DISTANCE,
                        SizeConverter.getInstance(),
                        10.0d) {

                    @Override
                    public boolean isSettable(FieldSetControl fieldSetControl) {
                        return fieldSetControl.edgeDistance == null
                        || !fieldSetControl.edgeDistance.isBound();
                    }

                    @Override
                    public WritableValue<Number> getWritableValue(FieldSetControl fieldSetControl) {
                        return fieldSetControl.edgeDistanceProperty();
                    }
                };

        private static final List<StyleableProperty> STYLEABLE_PROPERTY_LIST;

        static {
            final List<StyleableProperty> list
                    = new ArrayList<>(Control.impl_CSS_STYLEABLES());
            Collections.addAll(list,
                    TEXT_POSITION,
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
        return FieldSetControl.StyleableProperties.STYLEABLE_PROPERTY_LIST;
    }
    // </This will be changed in future versions of jfx>
}
