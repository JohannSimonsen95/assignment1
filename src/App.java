
import bombastic.Controller;
import bombastic.Model;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Model model = new Model();

        new Controller(stage, model);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
