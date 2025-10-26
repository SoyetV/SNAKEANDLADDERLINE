import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Snake and Ladder - Line Edition");

        Label title = new Label("🎲 Snake and Ladder");
        title.setStyle("-fx-font-size: 30px; -fx-text-fill: #444; -fx-font-weight: bold;");

        Label chooseLabel = new Label("Choose number of players:");
        chooseLabel.setStyle("-fx-font-size: 18px;");

        ComboBox<Integer> playerCountBox = new ComboBox<>();
        playerCountBox.getItems().addAll(1, 2, 3, 4);
        playerCountBox.setValue(2);

        Button startButton = new Button("Start Game");
        startButton.setStyle("-fx-background-color: #a8dadc; -fx-text-fill: #1d3557; -fx-font-size: 16px;");

        VBox layout = new VBox(20, title, chooseLabel, playerCountBox, startButton);
        layout.setStyle("-fx-alignment: center; -fx-padding: 60;");
        Scene menuScene = new Scene(layout, 600, 400);

        startButton.setOnAction(e -> {
            int players = playerCountBox.getValue();
            GameBoard board = new GameBoard(players);
            Scene gameScene = new Scene(board);
            primaryStage.setScene(gameScene);
        });

        primaryStage.setScene(menuScene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
