
package bombastic;

import bombastic.game.GameModel;
import bombastic.game.GameView;
import bombastic.game.GameController;

import bombastic.menu.mainmenu.MainMenu;
import bombastic.menu.settingsmenu.SettingsMenu;
import bombastic.menu.chatmenu.ChatMenu;
import bombastic.menu.loginmenu.LoginMenu;

import bombastic.networking.Client;
import bombastic.networking.Message;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Controller {

    private final Stage stage;
    private final Model model;

    private final MainMenu mainMenu;
    private final SettingsMenu settingsMenu;
    private final ChatMenu chatMenu;
    private final LoginMenu loginMenu;

    private GameController gameController;
    private Client client;

    private int connectionId;

    public Controller(Stage stage, Model model) {
        this.stage = stage;
        this.model = model;

        mainMenu = new MainMenu(
            model,
            () -> startGame(),
            () -> showLogin(),
            () -> showSettings(),
            () -> exit()
        );

        settingsMenu = new SettingsMenu(
            model,
            () -> showMainMenu()
        );

        chatMenu = new ChatMenu(
            model,
            message -> sendMessage(message),
            () -> showMainMenu()
        );

        loginMenu = new LoginMenu(
            model,
            (username, address, port) ->
                login(username, address, port),
            () -> showMainMenu()
        );

        Scene scene = new Scene(mainMenu, 800, 600);

        stage.setTitle("Bombastic");
        stage.setScene(scene);

        stage.setOnCloseRequest(event -> exit());
    }

    private void showMainMenu() {
        disconnectClient();
        model.clearChat();
        loginMenu.reset();

        stage.getScene().setRoot(mainMenu);
    }

    private void showSettings() {
        stage.getScene().setRoot(settingsMenu);
    }

    private void showLogin() {
        disconnectClient();
        model.clearChat();
        loginMenu.reset();

        stage.getScene().setRoot(loginMenu);
    }

    private void login(String username, String address, int port) {
        disconnectClient();
        model.clearChat();

        int currentId = connectionId;

        client = new Client(
            message -> {
                if (currentId == connectionId) {
                    receiveMessage(message);
                }
            },
            error -> {
                if (currentId == connectionId) {
                    handleConnectionError(error);
                }
            }
        );

        client.connect(address, port, username);
    }

    private void receiveMessage(Message message) {
        if (message.getType() == Message.Type.LOGIN_SUCCESS) {
            loginMenu.reset();
            stage.getScene().setRoot(chatMenu);
        } else {
            model.receiveMessage(message);
        }
    }

    private void sendMessage(String message) {
        if (client != null && client.isConnected()) {
            client.sendMessage(message);
        }
    }

    private void handleConnectionError(String error) {
        disconnectClient();
        model.clearChat();

        stage.getScene().setRoot(loginMenu);
        loginMenu.showLoginError(error);
    }

    private void disconnectClient() {
        connectionId++;

        if (client != null) {
            client.disconnect();
            client = null;
        }
    }

    private void startGame() {
        if (gameController != null) {
            gameController.stop();
        }

        GameModel gameModel = new GameModel();
        GameView gameView = new GameView(gameModel);

        gameController = new GameController(
            gameModel, gameView
        );

        gameController.setRestartAction(() -> startGame());

        stage.getScene().setRoot(gameView);
        gameController.start();
    }

    private void exit() {
        disconnectClient();

        if (gameController != null) {
            gameController.stop();
        }

        Platform.exit();
    }
}
