import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.Timer;

public class MemoryGameSwing extends JFrame {
    // Game settings
    private int gridSize = 4; // Default 4x4 grid
    private int numPairs;
    private int score = 0;
    private int attempts = 0;
    private int timeElapsed = 0;
    private boolean gameStarted = false;
    
    // UI components
    private JPanel tilesGrid;
    private JLabel scoreLabel;
    private JLabel attemptsLabel;
    private JLabel timeLabel;
    private JButton startButton;
    private JComboBox<String> difficultyComboBox;
    
    // Game state
    private List<Integer> cardValues;
    private MemoryCard firstCard = null;
    private MemoryCard secondCard = null;
    private boolean processingTurn = false;
    private Timer timer;
    private TimerTask timerTask;
    
    public MemoryGameSwing() {
        // Set up the frame
        super("Memory Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout(10, 10));
        
        // Top section - Game title
        JLabel titleLabel = new JLabel("Memory Tiles Game", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);
        
        // Center section - Game grid
        tilesGrid = new JPanel(new GridLayout(gridSize, gridSize, 10, 10));
        tilesGrid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(tilesGrid, BorderLayout.CENTER);
        
        // Right section - Game info
        JPanel infoPane = new JPanel();
        infoPane.setLayout(new BoxLayout(infoPane, BoxLayout.Y_AXIS));
        infoPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Difficulty selector
        JLabel difficultyLabel = new JLabel("Difficulty:");
        difficultyComboBox = new JComboBox<>(new String[]{"Easy (4x4)", "Medium (6x6)", "Hard (8x8)"});
        difficultyComboBox.addActionListener(e -> {
            String selected = (String) difficultyComboBox.getSelectedItem();
            if (selected.contains("4x4")) {
                gridSize = 4;
            } else if (selected.contains("6x6")) {
                gridSize = 6;
            } else if (selected.contains("8x8")) {
                gridSize = 8;
            }
        });
        
        // Game controls
        startButton = new JButton("Start Game");
        startButton.addActionListener(e -> startGame());
        
        // Game stats
        scoreLabel = new JLabel("Score: 0");
        attemptsLabel = new JLabel("Attempts: 0");
        timeLabel = new JLabel("Time: 0s");
        
        // Add components to info pane
        infoPane.add(difficultyLabel);
        infoPane.add(difficultyComboBox);
        infoPane.add(Box.createVerticalStrut(20));
        infoPane.add(startButton);
        infoPane.add(Box.createVerticalStrut(20));
        infoPane.add(scoreLabel);
        infoPane.add(attemptsLabel);
        infoPane.add(timeLabel);
        
        add(infoPane, BorderLayout.EAST);
        
        // Initialize timer
        timer = new Timer();
        
        // Center the frame on the screen
        setLocationRelativeTo(null);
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
        if (timerTask != null) {
            timerTask.cancel();
        }
        timerTask = new TimerTask() {
            @Override
            public void run() {
                if (gameStarted) {
                    timeElapsed++;
                    SwingUtilities.invokeLater(() -> timeLabel.setText("Time: " + timeElapsed + "s"));
                }
            }
        };
        timer.scheduleAtFixedRate(timerTask, 1000, 1000);
        
        // Setup game grid
        setupGameGrid();
        
        // Disable difficulty selector and change start button to restart
        difficultyComboBox.setEnabled(false);
        startButton.setText("Restart Game");
    }
    
    private void setupGameGrid() {
        tilesGrid.removeAll();
        tilesGrid.setLayout(new GridLayout(gridSize, gridSize, 10, 10));
        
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
        for (int i = 0; i < cardValues.size(); i++) {
            MemoryCard card = new MemoryCard(cardValues.get(i));
            tilesGrid.add(card);
        }
        
        // Refresh the layout
        tilesGrid.revalidate();
        tilesGrid.repaint();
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
                Timer flipBackTimer = new Timer();
                flipBackTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        SwingUtilities.invokeLater(() -> {
                            firstCard.flip();
                            secondCard.flip();
                            firstCard = null;
                            secondCard = null;
                            processingTurn = false;
                        });
                    }
                }, 1000);
            }
        }
    }
    
    private void endGame() {
        // Stop the timer
        if (timerTask != null) {
            timerTask.cancel();
        }
        gameStarted = false;
        
        // Show game over dialog
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                    "Congratulations! You completed the game in " + attempts + " attempts and " + timeElapsed + " seconds!",
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE);
            
            // Reset for a new game
            difficultyComboBox.setEnabled(true);
        });
    }
    
    // Inner class for memory cards
    private class MemoryCard extends JPanel {
        private int value;
        private boolean flipped = false;
        private JLabel label;
        private Color defaultBackground = new Color(173, 216, 230); // Light blue
        private Color flippedBackground = Color.WHITE;
        private Color hoverBackground = new Color(135, 206, 235); // Sky blue
        
        public MemoryCard(int value) {
            this.value = value;
            
            setPreferredSize(new Dimension(80, 80));
            setBackground(defaultBackground);
            setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
            setLayout(new BorderLayout());
            
            label = new JLabel(String.valueOf(value), JLabel.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 24));
            label.setVisible(false);
            add(label, BorderLayout.CENTER);
            
            // Add mouse listeners
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    handleCardClick(MemoryCard.this);
                }
                
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!flipped) {
                        setBackground(hoverBackground);
                    }
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    if (!flipped) {
                        setBackground(defaultBackground);
                    }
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
                setBackground(flippedBackground);
                label.setVisible(true);
            } else {
                setBackground(defaultBackground);
                label.setVisible(false);
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MemoryGameSwing game = new MemoryGameSwing();
            game.setVisible(true);
        });
    }
}