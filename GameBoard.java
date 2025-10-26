import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.*;

public class GameBoard extends BorderPane {

    private final int TILE_SIZE = 70;
    private final int BOARD_SIZE = 10;
    private final List<Player> players = new ArrayList<>();
    private final Map<Integer, Integer> snakes = new HashMap<>();
    private final Map<Integer, Integer> ladders = new HashMap<>();
    private int currentPlayer = 0;
    private final Dice dice = new Dice();
    private final Label status = new Label();
    private final Label diceDisplay = new Label("🎲");
    private final Label turnLabel = new Label();
    private final Label rollNumberLabel = new Label("");
    private Button rollButton;
    private boolean gameOver = false;
    private final Random random = new Random();
    private GridPane grid;
    private Pane boardPane;
    private StackPane container;

    public GameBoard(int playerCount) {
        createSnakesAndLadders();
        createBoard();
        createPlayers(playerCount);
    }

    private void createBoard() {
        grid = new GridPane();
        grid.setAlignment(Pos.CENTER);

        boolean leftToRight = true;
        int number = 100;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int displayCol = leftToRight ? col : (BOARD_SIZE - 1 - col);
                
                StackPane cell = new StackPane();
                Rectangle tile = new Rectangle(TILE_SIZE, TILE_SIZE);
                tile.setFill((row + col) % 2 == 0 ? Color.web("#f1faee") : Color.web("#a8dadc"));
                tile.setStroke(Color.web("#457b9d"));
                tile.setStrokeWidth(2);
                
                Label num = new Label(String.valueOf(number));
                num.setStyle("-fx-font-size: 14px; -fx-text-fill: #1d3557; -fx-font-weight: bold;");
                
                cell.getChildren().addAll(tile, num);
                StackPane.setAlignment(num, Pos.TOP_LEFT);
                num.setTranslateX(5);
                num.setTranslateY(5);
                
                grid.add(cell, displayCol, row);
                number--;
            }
            leftToRight = !leftToRight;
        }

      
        boardPane = new Pane();
        StackPane layeredBoard = new StackPane();
        layeredBoard.getChildren().add(grid);
        layeredBoard.getChildren().add(boardPane);
        
        
        container = new StackPane(layeredBoard);
        container.setAlignment(Pos.CENTER);
        

        drawSnakesAndLadders();
        
        HBox mainLayout = new HBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.getChildren().addAll(container, setupControls());
        mainLayout.setStyle("-fx-padding: 20;");
        
        setCenter(mainLayout);
    }

    private void drawSnakesAndLadders() {
     
        boardPane.getChildren().clear();
        
        
        for (Map.Entry<Integer, Integer> entry : snakes.entrySet()) {
            int startPos = entry.getKey();
            int endPos = entry.getValue();
            
            double[] start = getTileCenter(startPos);
            double[] end = getTileCenter(endPos);
            
            Line snakeLine = new Line(start[0], start[1], end[0], end[1]);
            snakeLine.setStroke(Color.rgb(255, 0, 0)); 
            snakeLine.setStrokeWidth(8);
            snakeLine.getStrokeDashArray().addAll(15.0, 10.0);
            
           
            Label snakeEmoji = new Label("🐍");
            snakeEmoji.setStyle("-fx-font-size: 25px;");
            snakeEmoji.setLayoutX(start[0] - 12);
            snakeEmoji.setLayoutY(start[1] - 20);
            
          
            Label snakeLabel = new Label(startPos + "→" + endPos);
            snakeLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: red; -fx-background-color: white; -fx-padding: 2;");
            snakeLabel.setLayoutX(start[0] - 15);
            snakeLabel.setLayoutY(start[1] + 5);
            
            boardPane.getChildren().addAll(snakeLine, snakeEmoji, snakeLabel);
        }
        
       
        for (Map.Entry<Integer, Integer> entry : ladders.entrySet()) {
            int startPos = entry.getKey();
            int endPos = entry.getValue();
            
            double[] start = getTileCenter(startPos);
            double[] end = getTileCenter(endPos);
            
            Line ladderLine = new Line(start[0], start[1], end[0], end[1]);
            ladderLine.setStroke(Color.rgb(139, 69, 19)); 
            ladderLine.setStrokeWidth(8);
            
            Label ladderEmoji = new Label("🪜");
            ladderEmoji.setStyle("-fx-font-size: 25px;");
            ladderEmoji.setLayoutX(start[0] - 12);
            ladderEmoji.setLayoutY(start[1] - 20);
            
            
            Label ladderLabel = new Label(startPos + "→" + endPos);
            ladderLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: brown; -fx-background-color: white; -fx-padding: 2;");
            ladderLabel.setLayoutX(start[0] - 15);
            ladderLabel.setLayoutY(start[1] + 5);
            
            boardPane.getChildren().addAll(ladderLine, ladderEmoji, ladderLabel);
        }
    }

    private double[] getTileCenter(int position) {
        if (position < 1 || position > 100) {
            return new double[]{0, 0};
        }
        
      
        int row = (position - 1) / BOARD_SIZE;  
        int col = (position - 1) % BOARD_SIZE;  
      
        if (row % 2 == 1) {
            col = BOARD_SIZE - 1 - col;
        }
        
        
        int gridRow = BOARD_SIZE - 1 - row;
        
       
        StackPane tile = getTileAt(position);
        if (tile != null && container != null) {
          
            double localX = TILE_SIZE / 2.0;
            double localY = TILE_SIZE / 2.0;
            
            
            javafx.geometry.Point2D sceneCoords = tile.localToScene(localX, localY);
            javafx.geometry.Point2D boardCoords = boardPane.sceneToLocal(sceneCoords);
            
            return new double[]{boardCoords.getX(), boardCoords.getY()};
        }
        
       
        double x = col * TILE_SIZE + TILE_SIZE / 2.0;
        double y = gridRow * TILE_SIZE + TILE_SIZE / 2.0;
        
        return new double[]{x, y};
    }

    private void createSnakesAndLadders() {
        
        snakes.put(98, 78);
        snakes.put(95, 75);
        snakes.put(93, 73);
        snakes.put(87, 24);
        snakes.put(64, 60);
        snakes.put(62, 19);
        snakes.put(54, 34);
        snakes.put(17, 7);

        
        ladders.put(1, 38);
        ladders.put(4, 14);
        ladders.put(9, 31);
        ladders.put(21, 42);
        ladders.put(28, 84);
        ladders.put(36, 44);
        ladders.put(51, 67);
        ladders.put(71, 91);
    }

    private void createPlayers(int count) {
        Color[] colors = { Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW };
        
        
        StackPane startTile = getTileAt(1);
        
        for (int i = 0; i < count; i++) {
            Circle token = new Circle(TILE_SIZE / 5.0, colors[i]);
            token.setStroke(Color.BLACK);
            token.setStrokeWidth(2);
            
            Player p = new Player(colors[i], TILE_SIZE);
            p.setToken(token);
            players.add(p);
            
           
            token.setTranslateX((i % 2) * 15 - 7);
            token.setTranslateY((i / 2) * 15 - 7);
            
            startTile.getChildren().add(token);
        }
    }

    private VBox setupControls() {
        rollButton = new Button("🎲 Roll Dice");
        rollButton.setStyle("-fx-font-size: 20px; -fx-background-color: #f4a261; -fx-text-fill: white; -fx-padding: 15 30; -fx-font-weight: bold;");
        
       
        rollNumberLabel.setStyle("-fx-font-size: 40px; -fx-text-fill: #e63946; -fx-font-weight: bold;");
        
        VBox diceBox = new VBox(10, diceDisplay, rollNumberLabel);
        diceBox.setAlignment(Pos.CENTER);
        diceBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #457b9d; -fx-border-width: 4; -fx-padding: 30; -fx-border-radius: 15; -fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 3);");
        diceBox.setMinWidth(200);
        diceDisplay.setStyle("-fx-font-size: 100px;");
        
        status.setStyle("-fx-font-size: 16px; -fx-padding: 15; -fx-text-fill: #1d3557; -fx-font-weight: bold; -fx-background-color: white; -fx-border-radius: 5; -fx-background-radius: 5; -fx-wrap-text: true;");
        status.setMaxWidth(250);
        
        turnLabel.setStyle("-fx-font-size: 22px; -fx-padding: 15; -fx-font-weight: bold; -fx-text-fill: #e63946; -fx-background-color: #fff3cd; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        updateTurnLabel();
        
        VBox box = new VBox(20, turnLabel, rollButton, diceBox, status);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-padding: 25; -fx-background-color: #f1faee; -fx-border-radius: 10; -fx-background-radius: 10;");
        box.setMinWidth(300);

        rollButton.setOnAction(e -> playTurn());
        return box;
    }

    private void updateTurnLabel() {
        if (!gameOver) {
            String[] playerNames = {"🔴 Red", "🔵 Blue", "🟢 Green", "🟡 Yellow"};
            turnLabel.setText(playerNames[currentPlayer] + "'s Turn");
        }
    }

    private void playTurn() {
        if (gameOver) return;
        
        rollButton.setDisable(true);
        Player player = players.get(currentPlayer);
        int startPosition = player.getPosition();
        
      
        SequentialTransition diceAnimation = new SequentialTransition();
        for (int i = 0; i < 8; i++) {
            PauseTransition pause = new PauseTransition(Duration.millis(100));
            pause.setOnFinished(e -> {
                diceDisplay.setText(getDiceEmoji(random.nextInt(6) + 1));
                rollNumberLabel.setText("Rolling...");
            });
            diceAnimation.getChildren().add(pause);
        }
        
        diceAnimation.setOnFinished(e -> {
            int roll = dice.roll();
            diceDisplay.setText(getDiceEmoji(roll));
            rollNumberLabel.setText("Rolled: " + roll);
            
            status.setText("Player " + (currentPlayer + 1) + " rolled a " + roll);
            
            int targetPosition = startPosition + roll;
            
            
            if (targetPosition > 100) {
                status.setText("Player " + (currentPlayer + 1) + " rolled " + roll + " - too high! Need exactly " + (100 - startPosition));
                PauseTransition delay = new PauseTransition(Duration.seconds(2));
                delay.setOnFinished(ev -> nextTurn());
                delay.play();
                return;
            }
            
            
            movePlayerStepByStep(player, startPosition, targetPosition);
        });
        
        diceAnimation.play();
    }

    private void movePlayerStepByStep(Player player, int from, int to) {
        if (from == to) {
            checkForSnakeOrLadder(player, to);
            return;
        }
        
        SequentialTransition sequence = new SequentialTransition();
        
        for (int step = from + 1; step <= to; step++) {
            int currentStep = step;
            PauseTransition pause = new PauseTransition(Duration.millis(150));
            pause.setOnFinished(e -> {
                movePlayerToTile(player, currentStep);
                player.setPosition(currentStep);
            });
            
            sequence.getChildren().add(pause);
        }
        
        sequence.setOnFinished(e -> checkForSnakeOrLadder(player, to));
        sequence.play();
    }

    private void checkForSnakeOrLadder(Player player, int position) {
        int finalPosition = position;
        String message = "";
        
        if (snakes.containsKey(position)) {
            finalPosition = snakes.get(position);
            message = "🐍 Oh no! Bitten by a snake! Down to " + finalPosition;
        } else if (ladders.containsKey(position)) {
            finalPosition = ladders.get(position);
            message = "🪜 Great! Climbed a ladder! Up to " + finalPosition;
        }
        
        if (finalPosition != position) {
            status.setText(message);
            int dest = finalPosition;
            PauseTransition pause = new PauseTransition(Duration.millis(800));
            pause.setOnFinished(e -> {
                movePlayerToTile(player, dest);
                player.setPosition(dest);
                
                if (dest == 100) {
                    checkWinCondition(dest);
                } else {
                    PauseTransition delay = new PauseTransition(Duration.seconds(1.5));
                    delay.setOnFinished(ev -> nextTurn());
                    delay.play();
                }
            });
            pause.play();
        } else {
            checkWinCondition(finalPosition);
        }
    }

    private void checkWinCondition(int position) {
        if (position == 100) {
            gameOver = true;
            status.setText("🎉🏆 Player " + (currentPlayer + 1) + " WINS! 🏆🎉");
            turnLabel.setText("GAME OVER");
            rollButton.setDisable(true);
            rollButton.setText("Game Over");
        } else {
            PauseTransition delay = new PauseTransition(Duration.seconds(1.5));
            delay.setOnFinished(e -> nextTurn());
            delay.play();
        }
    }

    private void nextTurn() {
        currentPlayer = (currentPlayer + 1) % players.size();
        updateTurnLabel();
        status.setText("");
        diceDisplay.setText("🎲");
        rollNumberLabel.setText("");
        rollButton.setDisable(false);
    }

    private void movePlayerToTile(Player player, int position) {
        StackPane tile = getTileAt(position);
        Circle token = player.getToken();
        
        // Remove from old parent
        if (token.getParent() != null) {
            ((StackPane) token.getParent()).getChildren().remove(token);
        }
        
        // Reset translations
        token.setTranslateX(0);
        token.setTranslateY(0);
        
        // Add to new tile
        tile.getChildren().add(token);
    }

    private StackPane getTileAt(int position) {
        int row = (position - 1) / BOARD_SIZE;
        int col = (position - 1) % BOARD_SIZE;
        if (row % 2 == 1) col = 9 - col;
        
        int gridRow = 9 - row;
        
        for (javafx.scene.Node node : grid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            Integer nodeCol = GridPane.getColumnIndex(node);
            if (nodeRow == null) nodeRow = 0;
            if (nodeCol == null) nodeCol = 0;
            
            if (nodeRow == gridRow && nodeCol == col) {
                return (StackPane) node;
            }
        }
        return null;
    }

    private String getDiceEmoji(int value) {
        return switch (value) {
            case 1 -> "⚀";
            case 2 -> "⚁";
            case 3 -> "⚂";
            case 4 -> "⚃";
            case 5 -> "⚄";
            case 6 -> "⚅";
            default -> "🎲";
        };
    }

    
    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        
        drawSnakesAndLadders();
    }
}