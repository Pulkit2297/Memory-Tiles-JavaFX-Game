import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryGameWithImages extends Application {
    // Game settings
    private int gridSize = 4; // Default 4x4 grid
    private int numPairs;
    private int score = 0;
    private int attempts = 0;
    private int timeElapsed = 0;
    private boolean gameStarted = false;
    
    // UI components
    private GridPane tilesGrid;
    private Label scoreLabel;
    private Label attemptsLabel;
    private Label timeLabel;
    private Button startButton;
    private ComboBox<String> difficultyComboBox;
    
    // Game state
    private List<Integer> cardValues;
    private MemoryCard firstCard = null;
    private MemoryCard secondCard = null;
    private boolean processingTurn = false;
    private Timeline timer;
    
    // Image paths - these would need to be created or downloaded
    private final String[] imagePaths = {
        "apple.png", "banana.png", "cherry.png", "grape.png", 
        "lemon.png", "orange.png", "pear.png", "strawberry.png",
        "blueberry.png", "watermelon.png", "pineapple.png", "mango.png",
        "kiwi.png", "peach.png", "coconut.png", "avocado.png",
        "fig.png", "plum.png", "raspberry.png", "blackberry.png",
        "pomegranate.png", "papaya.png", "guava.png", "dragonfruit.png",
        "passionfruit.png", "apricot.png", "lime.png", "melon.png",
        "nectarine.png", "tangerine.png", "cranberry.png", "starfruit.png"
    };
    
    // Default card back image
    private final String cardBackPath = "card_back.png";
    
    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        
        // Top section - Game title
        Text titleText = new Text("Memory Tiles Game");
        titleText.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        StackPane titlePane = new StackPane(titleText);
        titlePane.setPadding(new Insets(10));
        root.setTop(titlePane);
        
        // Center section - Game grid
        tilesGrid = new GridPane();
        tilesGrid.setAlignment(Pos.CENTER);
        tilesGrid.setHgap(10);
        tilesGrid.setVgap(10);
        tilesGrid.setPadding(new Insets(10));
        root.setCenter(tilesGrid);
        
        // Right section - Game info
        VBox infoPane = new VBox(10);
        infoPane.setPadding(new Insets(10));
        infoPane.setAlignment(Pos.TOP_CENTER);
        
        // Difficulty selector
        Label difficultyLabel = new Label("Difficulty:");
        difficultyComboBox = new ComboBox<>();
        difficultyComboBox.getItems().addAll("Easy (4x4)", "Medium (6x6)", "Hard (8x8)");
        difficultyComboBox.setValue("Easy (4x4)");
        difficultyComboBox.setOnAction(e -> {
            String selected = difficultyComboBox.getValue();
            if (selected.contains("4x4")) {
                gridSize = 4;
            } else if (selected.contains("6x6")) {
                gridSize = 6;
            } else if (selected.contains("8x8")) {
                gridSize = 8;
            }
        });
        
        // Game controls
        startButton = new Button("Start Game");
        startButton.setOnAction(e -> startGame());
        
        // Game stats
        scoreLabel = new Label("Score: 0");
        attemptsLabel = new Label("Attempts: 0");
        timeLabel = new Label("Time: 0s");
        
        infoPane.getChildren().addAll(
            difficultyLabel, difficultyComboBox, 
            new Label(""), // spacer
            startButton,
            new Label(""), // spacer
            scoreLabel, attemptsLabel, timeLabel
        );
        
        root.setRight(infoPane);
        
        // Create scene
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Memory Game");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Initialize timer
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (gameStarted) {
                timeElapsed++;
                timeLabel.setText("Time: " + timeElapsed + "s");
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        
        // Show a message about missing images
        showMissingImagesWarning();
    }
    
    private void showMissingImagesWarning() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Image Information");
        alert.setHeaderText("Image Files Required");
        alert.setContentText("This game requires image files for the cards. " +
                "Please create a folder named 'images' in the same directory as the game, " +
                "and add fruit images named as listed in the code (apple.png, banana.png, etc.).\n\n" +
                "For now, the game will use numbers instead of images if the files are not found.");
        alert.showAndWait();
    }
    
    private void startGame() {
        // Reset game state
        gameStarted = true;
        score = 0;
        attempts = 0;
        timeElapsed = 0;
        firstCard = null;
        secondCard = null;
        processingTurn = false;
        
        // Update UI
        scoreLabel.setText("Score: " + score);
        attemptsLabel.setText("Attempts: " + attempts);
        timeLabel.setText("Time: " + timeElapsed + "s");
        
        // Start timer
        timer.stop();
        timer.play();
        
        // Setup game grid
        setupGameGrid();
        
        // Disable difficulty selector and change start button to restart
        difficultyComboBox.setDisable(true);
        startButton.setText("Restart Game");
    }
    
    private void setupGameGrid() {
        tilesGrid.getChildren().clear();
        
        // Calculate number of pairs based on grid size
        numPairs = (gridSize * gridSize) / 2;
        
        // Create card values (pairs of numbers)
        cardValues = new ArrayList<>();
        for (int i = 0; i < numPairs; i++) {
            cardValues.add(i);
            cardValues.add(i);
        }
        
        // Shuffle the cards
        Collections.shuffle(cardValues);
        
        // Create the grid of cards
        int index = 0;
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                if (index < cardValues.size()) {
                    MemoryCard card = new MemoryCard(cardValues.get(index));
                    card.setOnMouseClicked(e -> handleCardClick(card));
                    tilesGrid.add(card, col, row);
                    index++;
                }
            }
        }
    }
    
    private void handleCardClick(MemoryCard card) {
        // Ignore clicks if we're processing a turn or the card is already flipped
        if (processingTurn || card.isFlipped()) {
            return;
        }
        
        // Flip the card
        card.flip();
        
        // Process the turn
        if (firstCard == null) {
            // This is the first card flipped
            firstCard = card;
        } else {
            // This is the second card flipped
            secondCard = card;
            processingTurn = true;
            attempts++;
            attemptsLabel.setText("Attempts: " + attempts);
            
            // Check if the cards match
            if (firstCard.getValue() == secondCard.getValue()) {
                // Match found
                score++;
                scoreLabel.setText("Score: " + score);
                
                // Reset for next turn
                firstCard = null;
                secondCard = null;
                processingTurn = false;
                
                // Check if game is over
                if (score == numPairs) {
                    endGame();
                }
            } else {
                // No match, flip cards back after a delay
                Timeline flipBackTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
                    firstCard.flip();
                    secondCard.flip();
                    firstCard = null;
                    secondCard = null;
                    processingTurn = false;
                }));
                flipBackTimer.setCycleCount(1);
                flipBackTimer.play();
            }
        }
    }
    
    private void endGame() {
        // Stop the timer
        timer.stop();
        gameStarted = false;
        
        // Show game over dialog
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Game Over");
            alert.setHeaderText("Congratulations!");
            alert.setContentText("You completed the game in " + attempts + " attempts and " + timeElapsed + " seconds!");
            alert.showAndWait();
            
            // Reset for a new game
            difficultyComboBox.setDisable(false);
        });
    }
    
    // Inner class for memory cards
    private class MemoryCard extends StackPane {
        private int value;
        private boolean flipped = false;
        private Rectangle background;
        private ImageView imageView;
        private Text text;
        private boolean useImages = false;
        
        public MemoryCard(int value) {
            this.value = value;
            
            // Create card background
            background = new Rectangle(80, 80);
            background.setFill(Color.LIGHTBLUE);
            background.setStroke(Color.BLUE);
            background.setArcWidth(15);
            background.setArcHeight(15);
            
            // Try to load image
            try {
                Image frontImage = new Image("file:images/" + imagePaths[value]);
                Image backImage = new Image("file:images/" + cardBackPath);
                
                imageView = new ImageView(backImage);
                imageView.setFitWidth(70);
                imageView.setFitHeight(70);
                imageView.setPreserveRatio(true);
                
                useImages = true;
            } catch (Exception e) {
                // If image loading fails, use text instead
                text = new Text(String.valueOf(value));
                text.setFont(Font.font("Arial", FontWeight.BOLD, 24));
                text.setVisible(false);
                
                useImages = false;
            }
            
            if (useImages) {
                getChildren().addAll(background, imageView);
            } else {
                getChildren().addAll(background, text);
            }
            
            // Add hover effect
            setOnMouseEntered(e -> {
                if (!flipped) {
                    background.setFill(Color.LIGHTSKYBLUE);
                }
            });
            
            setOnMouseExited(e -> {
                if (!flipped) {
                    background.setFill(Color.LIGHTBLUE);
                }
            });
        }
        
        public int getValue() {
            return value;
        }
        
        public boolean isFlipped() {
            return flipped;
        }
        
        public void flip() {
            flipped = !flipped;
            if (flipped) {
                background.setFill(Color.WHITE);
                if (useImages) {
                    try {
                        Image frontImage = new Image("file:images/" + imagePaths[value]);
                        imageView.setImage(frontImage);
                    } catch (Exception e) {
                        // Fallback to text if image fails to load
                        getChildren().remove(imageView);
                        text = new Text(String.valueOf(value));
                        text.setFont(Font.font("Arial", FontWeight.BOLD, 24));
                        getChildren().add(text);
                        useImages = false;
                    }
                } else {
                    text.setVisible(true);
                }
            } else {
                background.setFill(Color.LIGHTBLUE);
                if (useImages) {
                    try {
                        Image backImage = new Image("file:images/" + cardBackPath);
                        imageView.setImage(backImage);
                    } catch (Exception e) {
                        // Just hide the text if we're using text mode
                        if (text != null) {
                            text.setVisible(false);
                        }
                    }
                } else {
                    text.setVisible(false);
                }
            }
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}