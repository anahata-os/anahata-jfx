package com.anahata.jfx.layout;

import com.anahata.util.cdi.Cdi;
import com.anahata.jfx.JfxUtils;
import com.anahata.jfx.navigation.NavigationConfirmation;
import com.anahata.jfx.navigation.Navigator;
import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *
 * @author Robert Nagajek <robert@anahata-it.com.au>
 */
public class ScreensController extends StackPane {
    /**
     * A list of all managed screens indexed by screen name.
     */
    private Map<String, ScreenInfo> screens = new HashMap<>();

    /**
     * The managed screen being displayed.
     */
    private ScreenInfo current;

    private Navigator navigator;

    private ScreensController parentScreensController;

    public ScreensController() {
        super();
        navigator = Cdi.get(Navigator.class);
    }

    /**
     * Load a screen to manage navigation for.
     *
     * @param screenName The name of the screen.
     * @param fxml       The FXML defining the UI of the screen.
     */
    public void addScreen(String screenName, String fxml) {
        ScreenInfo sci = new ScreenInfo(screenName, fxml, null, null, false);

        screens.put(screenName, sci);
    }

    /**
     * Add a screen to the controller.
     *
     * @param name       The screen name. Required.
     * @param screen     The screen node.
     * @param controller The screen controller.
     */
    public void addScreen(String name, Node screen, Object controller) {
        screens.put(name, new ScreenInfo(name, null, screen, controller, true));

        if (screen instanceof NavigationConfirmation) {
            navigator.registerConfirmation((NavigationConfirmation)screen);
        }
    }

    /**
     * Get the controller of a given screen.
     *
     * @param <T>        The type of the controller.
     * @param screenName The screen name.
     * @return The controller, or null if the screen or controller weren't found.
     */
    public <T> T getController(final String screenName) {
        ScreenInfo info = screens.get(screenName);
        return info == null ? null : (T)info.getController();
    }

    public DialogInfo newDialog(final Stage owner, final String screenName, String title, double width) {
        DialogInfo info = new DialogInfo(owner, this, screenName, title, width, null);
        return info;
    }

    public DialogInfo newDialog(final Stage owner, final String screenName, String title, double width, double height) {
        DialogInfo info = new DialogInfo(owner, this, screenName, title, width, height);
        return info;
    }

    /**
     * Navigate to a screen.
     *
     * @param name The screen name.
     * @throws IllegalArgumentException if there is no screen with such name
     */
    public void navigate(final String name) {
        ScreenInfo requested = screens.get(name);

        if (requested != null) {
            // In case it was lazy loaded.

            if (!getChildren().contains(requested.getNode())) {
                getChildren().add(requested.getNode());
            }

            if (current != null) {
                current.getNode().setVisible(false);
            }

            requested.getNode().setVisible(true);
            current = requested;
        } else {
            throw new IllegalArgumentException("Could not navigate to screen " + name);
        }
    }

    /**
     * Removes a given screen from the screen list.
     *
     * @param name the screen name
     * @return true if the screen was sucessfully removed, false if there was no screen with such name
     */
    public boolean unloadScreen(String name) {
        ScreenInfo si = screens.remove(name);

        if (si == null) {
            return false;
        } else {
            getChildren().remove(si.getNode());
        }

        return true;
    }

    public boolean isDialog() {
        return current.dialog != null;
    }

    public void closeDialog() {
        if (isDialog()) {
            current.dialog.close();
        }
    }

    private class ScreenInfo {
        @Getter
        private String screenName;

        @Getter
        private String fxmlFile;

        private Node node;

        private Object controller;

        private boolean loaded;

        public ScreenInfo(String screenName, String fxmlFile, Node node, Object controller, boolean loaded) {
            this.screenName = screenName;
            this.fxmlFile = fxmlFile;
            this.node = node;
            this.controller = controller;
            this.loaded = loaded;
        }

        private Stage dialog;

        public <T> T getController() {
            load();
            return (T)controller;
        }

        public Node getNode() {
            load();
            return node;
        }

        @Override
        public ScreenInfo clone() {
            return new ScreenInfo(screenName, fxmlFile, null, null, false);
        }

        private void load() {
            if (loaded) {
                return;
            }

            FXMLLoader loader = JfxUtils.load(fxmlFile);
            node = loader.getRoot();
            ControlledScreen cs = loader.getController();
            cs.setScreensController(ScreensController.this);
            controller = cs;

            if (controller instanceof NavigationConfirmation) {
                navigator.registerConfirmation((NavigationConfirmation)controller);
            }

            loaded = true;
        }
    }

    @AllArgsConstructor
    public class DialogInfo {
        private ControlledScreen controller;

        @Getter
        private Stage stage;

        private ScreensController screensController;

        public DialogInfo(Stage owner, ScreensController parent, String screenName, String screenTitle, Double width,
                Double height) {
            parentScreensController = parent;
            screensController = new ScreensController();
            screensController.screens = new HashMap<>();

            for (Map.Entry<String, ScreenInfo> entry : ScreensController.this.screens.entrySet()) {
                screensController.screens.put(entry.getKey(), entry.getValue().clone());
            }

            ScreenInfo screenInfo = screensController.screens.get(screenName);
            controller = screenInfo.getController();
            stage = new Stage();
            stage.setResizable(true);
            stage.setTitle(screenTitle);

            if (owner == null) {
                stage.centerOnScreen();
            } else {
                stage.setX(owner.getX() + 20);
                stage.setY(owner.getY() + 20);
            }

            //temporarily hardcoding width
            if (width != null) {
                stage.setWidth(width);
            }

            if (height != null) {
                stage.setHeight(height);
            }

            stage.initModality(Modality.APPLICATION_MODAL);
            //Scene scene = new Scene((Parent)screenInfo.node);
            SceneFactory sceneFactory = Cdi.get(SceneFactory.class);
            Scene scene = sceneFactory.newScene((Parent)screenInfo.node);
            stage.setScene(scene);
        }

        public void showAndWait() {
            stage.showAndWait();
        }

        public <T> T getController() {
            return (T)controller;
        }
    }
}
