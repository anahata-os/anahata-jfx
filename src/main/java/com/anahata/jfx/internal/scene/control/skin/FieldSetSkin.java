package com.anahata.jfx.internal.scene.control.skin;

import com.anahata.jfx.internal.scene.control.behavior.FieldSetBehavior;
import com.anahata.jfx.scene.control.FieldSet;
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
public class FieldSetSkin extends SkinBase<FieldSet, FieldSetBehavior<FieldSet>> {
    private StackPane leftCorner;

    private StackPane rightCorner;

    private ContentContainer contentContainer;

    private ContentContainer titleContainer;

    // -----------------------------------------------------------------
    // CONSTRUCTOR
    // -----------------------------------------------------------------
    public FieldSetSkin(FieldSet fieldSetControl) {
        super(fieldSetControl, new FieldSetBehavior<>(fieldSetControl));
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
        getChildren().addAll(contentContainer, leftCorner, rightCorner, titleContainer);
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

    private void updateEdgeDistance() {
        requestLayout();
    }

    private void initListeners() {
        registerChangeListener(getSkinnable().contentProperty(), "CONTENT");
        registerChangeListener(getSkinnable().titleProperty(), "TITLE");
        registerChangeListener(getSkinnable().titlePositionProperty(), "TITLE_POSITION");
        registerChangeListener(getSkinnable().edgeDistanceProperty(), "EDGE_DISTANCE");
    }

    private double computeLeftWidth(double width, double titleWidth) {
        HPos titlePosition = getSkinnable().getTitlePosition();
        double edgeDistance = getSkinnable().getEdgeDistance();
        // assume it is center
        double delta = width - titleWidth;
        double leftWidth = delta / 2.0d; // 50% width        
        if (titlePosition == HPos.LEFT) {
            leftWidth = edgeDistance;
        } else if (titlePosition == HPos.RIGHT) {
            leftWidth = delta - edgeDistance;
        }
        return leftWidth;
    }

    private double computeRightWidth(double width, double titleWidth) {
        HPos titlePosition = getSkinnable().getTitlePosition();
        double edgeDistance = getSkinnable().getEdgeDistance();
        // assume it is center
        double delta = width - titleWidth;
        double rightWidth = delta / 2.0d; // 50% width
        if (titlePosition == HPos.LEFT) {
            rightWidth = delta - edgeDistance;
        } else if (titlePosition == HPos.RIGHT) {
            rightWidth = edgeDistance;
        }
        return rightWidth;
    }

    // -----------------------------------------------------------------
    // OVERRIDES
    // -----------------------------------------------------------------
    @Override
    protected void handleControlPropertyChanged(String property) {
        super.handleControlPropertyChanged(property);
        switch (property) {
            case "CONTENT":
                updateContent();
                break;
            case "TITLE":
                updateTitle();
                break;
            case "TITLE_POSITION":
                updateTitlePosition();
                break;
            case "EDGE_DISTANCE":
                updateEdgeDistance();
                break;
        }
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
        double titleHalfHeight = titlePH / 2.0d;
        double leftHeight = titleHalfHeight;
        double rightHeight = titleHalfHeight;

        // CENTER title pos
        double leftWidth = computeLeftWidth(width, titlePW);
        double rightWidth = computeRightWidth(width, titlePW);

        //
//        System.out.println("insets= " + getInsets());
//        System.out.println("titlleHsfH= " + titleHalfHeight);
//        System.out.println("leftW= " + leftWidth + " leftH= " + leftHeight);
//        System.out.println("rightW= " + rightWidth + " rightH= " + rightHeight);
//        System.out.println("w= " + width + " h= " + height);
//        System.out.println("titleW= " + titlePW + " titleH= " + titlePH);
//        System.out.println("contentW= " + contentWidth + " contentH= " + contentHeight);

        // layout left corner
        leftCorner.resize(leftWidth, leftHeight);
        positionInArea(leftCorner,
                left,
                top + titleHalfHeight + leftCorner.getInsets().getTop(), // add inset cuz border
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
                top + titleHalfHeight + rightCorner.getInsets().getTop(), // add insets also cuz border
                rightWidth,
                rightHeight,
                0.0d,
                HPos.CENTER, VPos.CENTER);
        // layout content
        contentContainer.resize(contentWidth, contentHeight);
        positionInArea(contentContainer,
                left,
                top + titleHalfHeight,
                contentWidth,
                height,
                0.0d,
                HPos.CENTER, VPos.CENTER);
    }

    @Override
    protected double computePrefHeight(double width) {
//        return super.computePrefHeight(width);
        double ph = contentContainer.prefHeight(width) + titleContainer.prefHeight(width);
        return ph + getInsets().getTop() + getInsets().getBottom();
    }

    @Override
    protected double computePrefWidth(double height) {
//        return super.computePrefWidth(d);
        double titlePW = titleContainer.prefWidth(height);
        double contentPW = contentContainer.prefWidth(height);
        double minW = Math.max(titlePW, contentPW);
        return minW + getInsets().getLeft() + getInsets().getRight();
    }

    @Override
    protected double computeMaxWidth(double d) {
        return computePrefWidth(d);
    }

    @Override
    protected double computeMaxHeight(double d) {
        return computePrefHeight(d);
    }

//    @Override
//    protected double computeMinWidth(double d) {
//        return computePrefWidth(d);
//    }
//
//    @Override
//    protected double computeMinHeight(double d) {
//        return computePrefHeight(d);
//    }

    // -----------------------------------------------------------------
    // HELPERS
    // -----------------------------------------------------------------
    class ContentContainer extends StackPane {
        private final Rectangle clipRect = new Rectangle();

        public ContentContainer() {
//            setClip(clipRect);
        }

        public void setContent(Node content) {
            getChildren().clear();
            if (content != null) {
                getChildren().add(content);
            }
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
