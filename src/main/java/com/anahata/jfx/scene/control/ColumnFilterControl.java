/*
 *  Copyright © - 2014 Links Surveying. All rights reserved.
 */
package com.anahata.jfx.scene.control;

import java.util.Set;
import java.util.TreeSet;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;

/**
 * Component to filter the columns in the provided tableview.
 *
 * @author Sai Pradeep Dandem <sai@anahata-it.com.au>
 */
public class ColumnFilterControl extends Button {
    private static final Image SETTINGS = new Image("/com/anahata/jfx/internal/scene/control/settings.png");

    private final TableView tableView;

    private final Set<ColumnWrapper> columnsSet = new TreeSet<>();

    private Popup popup;

    private VBox popupContent;

    public ColumnFilterControl(TableView tableView) {
        super();
        setGraphic(new ImageView(SETTINGS));
        setStyle("-fx-background-radius:5 5 0 0;");
        setMinWidth(22);
        setFocusTraversable(false);
        this.tableView = tableView;

        this.popupContent = new VBox();
        this.popupContent.setMinWidth(150);
        this.popupContent.setStyle("-fx-background-color:#000000,#383838;-fx-background-insets:0,1;");
        this.popupContent.setSpacing(10);
        this.popupContent.setPadding(new Insets(10));

        this.popup = new Popup();
        this.popup.setAutoHide(true);
        this.popup.setAutoFix(true);
        this.popup.setHideOnEscape(true);
        this.popup.getContent().add(this.popupContent);

        int i = 0;
        for (Object col : tableView.getColumns()) {
            ColumnWrapper cw = new ColumnWrapper((TableColumn)col, i);
            this.columnsSet.add(cw);
            CheckBox cb = new CheckBox(((TableColumn)col).getText());
            cb.setSelected(true);
            cb.selectedProperty().addListener((a, b, c) -> {
                if (c) {
                    columnsSet.add(cw);
                } else {
                    columnsSet.remove(cw);
                }
                reload();
            });
            this.popupContent.getChildren().add(cb);
            i++;
        }

        setOnAction((e) -> showPopup());
    }

    /**
     * Method to show the pop up.
     */
    private void showPopup() {
        Parent parent = getParent();
        Bounds childBounds = getBoundsInParent();
        Bounds parentBounds = parent.localToScene(parent.getBoundsInLocal());
        double layoutX = childBounds.getMinX() + parentBounds.getMinX() + parent.getScene().getX() + parent.getScene().getWindow().getX();
        double layoutY = childBounds.getMaxY() + parentBounds.getMinY() + parent.getScene().getY() + parent.getScene().getWindow().getY();
        popup.show(this, layoutX, layoutY);
        popup.show(this, layoutX - (popupContent.getWidth() - this.getWidth()), layoutY);
    }

    /**
     * Method to hide the pop up.
     */
    public void hidePopup() {
        popup.hide();
    }

    private void reload() {
        tableView.getColumns().clear();
        for (ColumnWrapper c : columnsSet) {
            tableView.getColumns().add(c.getColumn());
        }
    }

    /**
     * Wrapper class to the columns to main the order.
     */
    class ColumnWrapper implements Comparable<ColumnWrapper> {
        private Integer index;

        private TableColumn column;

        public ColumnWrapper(TableColumn column, Integer index) {
            this.column = column;
            this.index = index;
        }

        public Integer getIndex() {
            return index;
        }

        public TableColumn getColumn() {
            return column;
        }

        @Override
        public int compareTo(ColumnWrapper t) {
            return this.getIndex().compareTo(t.getIndex());
        }
    }
}
