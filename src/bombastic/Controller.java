
package bombastic;

import bombastic.game.GameModel;
import bombastic.game.GameView;
import bombastic.game.GameController;

import bombastic.menu.mainmenu.MainMenu;
import bombastic.menu.settingsmenu.SettingsMenu;
import bombastic.menu.chatmenu.ChatMenu;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Controller {

    private final Stage stage;
    private final Model model;

    private final MainMenu mainMenu;
    private final SettingsMenu settingsMenu;
    private final ChatMenu chatMenu;

    private GameController gameController;

    public Controller(Stage stage, Model model) {
        this.stage = stage;
        this.model = model;

        mainMenu = new MainMenu(
            model,
            () -> startGame(),
            () -> showChat(),
            () -> showSettings(),
            () -> exit()
        );

        settingsMenu = new SettingsMenu(
            model,
            () -> showMainMenu()
        );

        chatMenu = new ChatMenu(
            model,
            message -> model.sendMessage(message),
            () -> showMainMenu()
        );

        Scene scene = new Scene(mainMenu, 800, 600);

        stage.setTitle("Bombastic");
        stage.setScene(scene);

        stage.setOnCloseRequest(event -> exit());
    }

    private void showMainMenu() {
        stage.getScene().setRoot(mainMenu);
    }

    private void showSettings() {
        stage.getScene().setRoot(settingsMenu);
    }

    private void showChat() {
        stage.getScene().setRoot(chatMenu);
    }

    private void startGame() {
        if (gameController != null) {
            gameController.stop();
        }

        GameModel gameModel = new GameModel();
        GameView gameView = new GameView(gameModel);

        gameController = new GameController(
            gameModel,
            gameView
        );

        gameController.setRestartAction(() -> startGame());

        stage.getScene().setRoot(gameView);
        gameController.start();
    }

    private void exit() {
        if (gameController != null) {
            gameController.stop();
        }

        Platform.exit();
    }
}
