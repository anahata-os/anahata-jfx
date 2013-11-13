/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.anahata.jfx.scene.control;

import com.sun.javafx.css.StyleableObjectProperty;
import com.sun.javafx.css.StyleableProperty;
import com.sun.javafx.css.converters.EnumConverter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.beans.DefaultProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.WritableValue;
import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.Control;

/**
 *
 * Control that adds border and title to content.
 * Default style class is field-set.
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 * @version 1.0
 * DONE! TODO: titlePosition on layout
 * NOT NEEDED! TODO: add spacing property -> spacing between title and content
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

    // -----------------------------------------------------------------
    // PROPERTIES
    // -----------------------------------------------------------------
    // ------------------
    // TITlE PROPERTY
    // -----------------
    private ObjectProperty<Node> title;

    /**
     * Title Property
     *
     * @return title JFX property
     */
    public ObjectProperty<Node> titleProperty() {
        if (title == null) {
            title = new SimpleObjectProperty(this, "title");
        }
        return title;
    }

    public final void setTitle(Node value) {
        titleProperty().set(value);
    }

    public final Node getTitle() {
        return title == null ? null : title.get();
    }

    // ------------------
    // CONTENT PROPERTY
    // -----------------
    private ObjectProperty<Node> content;

    /**
     * Content Property
     *
     * @return content JFX property
     */
    public ObjectProperty<Node> contentProperty() {
        if (content == null) {
            content = new SimpleObjectProperty<>(this, "content");
        }
        return content;
    }

    public final void setContent(Node value) {
        contentProperty().set(value);
    }

    public final Node getContent() {
        return content == null ? null : content.get();
    }

    // ------------------------
    // TEXT POSITION PROPERTY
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
                    return "titilePosition";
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

    private static class StyleableProperties {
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

        private static final List<StyleableProperty> STYLEABLE_PROPERTY_LIST;

        static {
            final List<StyleableProperty> list
                    = new ArrayList<>(Control.impl_CSS_STYLEABLES());
            Collections.addAll(list,
                    TEXT_POSITION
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
