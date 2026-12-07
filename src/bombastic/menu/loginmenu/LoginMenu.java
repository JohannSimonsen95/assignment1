
package bombastic.menu.loginmenu;

import bombastic.Model;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginMenu extends VBox {

    private final TextField usernameInput = new TextField();
    private final TextField addressInput = new TextField("localhost");
    private final TextField portInput = new TextField("8888");

    private final Button loginButton = new Button("Login");
    private final Button backButton = new Button("Main menu");

    private final Label statusLabel = new Label();

    public interface LoginAction {
        void login(String username, String address, int port);
    }

    public LoginMenu(
        Model model,
        LoginAction onLogin,
        Runnable onBack
    ) {
        backgroundProperty().bind(model.activeBackgroundProperty());

        setAlignment(Pos.CENTER);
        setSpacing(15);

        Label title = new Label("Chat login");

        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px;");
        statusLabel.setStyle("-fx-text-fill: white;");

        usernameInput.setPromptText("Username");
        addressInput.setPromptText("Server address");
        portInput.setPromptText("Port");

        usernameInput.setMaxWidth(200);
        addressInput.setMaxWidth(200);
        portInput.setMaxWidth(200);

        loginButton.setPrefWidth(200);
        backButton.setPrefWidth(200);

        loginButton.setOnAction(event -> {
            String username = usernameInput.getText().trim();
            String address = addressInput.getText().trim();

            if (username.isEmpty() || address.isEmpty()) {
                statusLabel.setText("Enter username and server address");
                return;
            }

            int port;

            try {
                port = Integer.parseInt(portInput.getText().trim());
            } catch (NumberFormatException exception) {
                statusLabel.setText("Invalid port number");
                return;
            }

            if (port < 1 || port > 65535) {
                statusLabel.setText("Invalid port number");
                return;
            }

            statusLabel.setText("Connecting...");
            loginButton.setDisable(true);

            onLogin.login(username, address, port);
        });

        backButton.setOnAction(event -> {
            statusLabel.setText("");
            loginButton.setDisable(false);
            onBack.run();
        });

        getChildren().addAll(
            title,
            usernameInput,
            addressInput,
            portInput,
            loginButton,
            backButton,
            statusLabel
        );
    }

    public void showLoginError(String message) {
        statusLabel.setText(message);
        loginButton.setDisable(false);
    }

    public void reset() {
        statusLabel.setText("");
        loginButton.setDisable(false);
    }
}
