package com.anahata.jfx.internal.scene.control.skin;

import com.anahata.jfx.internal.scene.control.behavior.FieldSetControlBehavior;
import com.anahata.jfx.scene.control.FieldSetControl;
import com.sun.javafx.scene.control.skin.SkinBase;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

/**
 *
 * @author Goran Lochert <goran@anahata-it.com.au>
 */
public class FieldSetControlSkin extends SkinBase<FieldSetControl, FieldSetControlBehavior<FieldSetControl>> {

    private StackPane leftCorner;

    private StackPane rightCorner;

    private ContentContainer contentContainer;

    private ContentContainer titleContainer;

    // -----------------------------------------------------------------
    // CONSTRUCTOR
    // -----------------------------------------------------------------
    public FieldSetControlSkin(FieldSetControl fieldSetControl) {
        super(fieldSetControl, new FieldSetControlBehavior<>(fieldSetControl));
        init();
        initListeners();
    }

    // -----------------------------------------------------------------
    // PRIVATE API
    // -----------------------------------------------------------------
    private void init() {
        //
        leftCorner = new StackPane();
        leftCorner.getStyleClass().add("left-corner");
        //
        rightCorner = new StackPane();
        rightCorner.getStyleClass().add("right-corner");
        //
        contentContainer = new ContentContainer();
        contentContainer.getStyleClass().add("content-area");
        //
        titleContainer = new ContentContainer();
        titleContainer.getStyleClass().add("title-area");
        //
        updateContent();
        updateTitle();
        //
        getChildren().addAll(contentContainer, leftCorner, titleContainer, rightCorner);
    }

    private void updateContent() {
        contentContainer.setContent(getSkinnable().getContent());
    }

    private void updateTitle() {
        titleContainer.setContent(getSkinnable().getTitle());
    }

    private void updateTitlePosition() {
        requestLayout();
    }

    private void initListeners() {
        registerChangeListener(getSkinnable().contentProperty(), "CONTENT");
        registerChangeListener(getSkinnable().titleProperty(), "TITLE");
        registerChangeListener(getSkinnable().titlePositionProperty(), "TITLE_POSITION");
    }

    // -----------------------------------------------------------------
    // OVERRIDES
    // -----------------------------------------------------------------
    @Override
    protected void handleControlPropertyChanged(String string) {
        super.handleControlPropertyChanged(string);
    }

    @Override
    protected void layoutChildren() {
        double top = getInsets().getTop();
        double right = getInsets().getRight();
        double bottom = getInsets().getBottom();
        double left = getInsets().getLeft();
        double width = getWidth() - left - right;
        double height = getHeight() - top - bottom;
        // PW = prefHeight
        // PH = prefWidth

        //
        double titlePW = titleContainer.prefWidth(-1);
        double titlePH = titleContainer.prefHeight(-1);

        double contentWidth = width;
        double contentHeight = height - titlePH;
        //
        // CENTER title pos
        double titleHalfHeight = titlePH / 2.0d;
        double leftWidth = (contentWidth - titlePW) / 2.0d;
        double leftHeight = titleHalfHeight;
        double rightWidth = (contentWidth - titlePW) / 2.0d;
        double rightHeight = titleHalfHeight;
        //
        System.out.println("insets= " + getInsets());
        System.out.println("titlleHsfH= " + titleHalfHeight);
        System.out.println("leftW= " + leftWidth + " leftH= " + leftHeight);
        System.out.println("rightW= " + rightWidth + " rightH= " + rightHeight);
        System.out.println("w= " + width + " h= " + height);
        System.out.println("titleW= " + titlePW + " titleH= " + titlePH);
        System.out.println("contentW= " + contentWidth + " contentH= " + contentHeight);

        // layout left corner
        leftCorner.resize(leftWidth, leftHeight);
        positionInArea(leftCorner,
                left,
                top + titleHalfHeight,
                leftWidth,
                leftHeight,
                0.0d,
                HPos.CENTER, VPos.CENTER);
        // layout title
        titleContainer.resize(titlePW, titlePH);
        positionInArea(titleContainer,
                left + leftWidth,
                top,
                titlePW,
                titlePH,
                0.0d,
                HPos.CENTER, VPos.CENTER);
        // layout right corener
        rightCorner.resize(rightWidth, rightHeight);
        positionInArea(rightCorner,
                left + leftWidth + titlePW,
                //                top,
                top + titleHalfHeight,
                rightWidth,
                rightHeight,
                0.0d,
                HPos.CENTER, VPos.CENTER);
        // layout content
        contentContainer.resize(contentWidth, contentHeight);
        positionInArea(contentContainer,
                left,
                titlePH,
                contentWidth,
                contentHeight,
                0.0d,
                HPos.CENTER, VPos.CENTER);
    }

    @Override
    protected double computePrefHeight(double d) {
        double ph = contentContainer.prefHeight(-1) + titleContainer.prefHeight(-1);
        return ph + getInsets().getTop() + getInsets().getBottom();
    }

    @Override
    protected double computePrefWidth(double d) {
        return super.computePrefWidth(d);
    }

    // -----------------------------------------------------------------
    // HELPERS
    // -----------------------------------------------------------------
    class ContentContainer extends StackPane {
        private final Rectangle clipRect = new Rectangle();

        public ContentContainer() {            
            setClip(clipRect);
        }

        public void setContent(Node content) {
            getChildren().setAll(content);
        }

        @Override
        protected void setWidth(double d) {
            super.setWidth(d);
            clipRect.setWidth(d);
        }

        @Override
        protected void setHeight(double d) {
            super.setHeight(d);
            clipRect.setHeight(d);
        }

    }
}
