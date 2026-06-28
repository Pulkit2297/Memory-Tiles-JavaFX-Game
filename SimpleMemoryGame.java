import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SimpleMemoryGame {
    public static void main(String[] args) {
        // Create and show the game on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> createAndShowGUI());
    }
    
    private static void createAndShowGUI() {
        // Create the main frame
        JFrame frame = new JFrame("Simple Memory Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 600);
        
        // Create a panel for the game grid
        JPanel gamePanel = new JPanel(new GridLayout(4, 4, 10, 10));
        gamePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        gamePanel.setBackground(new Color(50, 50, 50));
        
        // Create the cards
        ArrayList<Integer> cardValues = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            cardValues.add(i);
            cardValues.add(i);
        }
        Collections.shuffle(cardValues);
        
        // Add cards to the grid
        for (int value : cardValues) {
            JButton card = createCard(value);
            gamePanel.add(card);
        }
        
        // Add the game panel to the frame
        frame.add(gamePanel);
        
        // Add a status panel at the bottom
        JPanel statusPanel = new JPanel();
        statusPanel.setBackground(new Color(70, 70, 70));
        JLabel statusLabel = new JLabel("Find matching pairs! Pairs found: 0/8");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusPanel.add(statusLabel);
        frame.add(statusPanel, BorderLayout.SOUTH);
        
        // Add a title at the top
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(30, 30, 30));
        JLabel titleLabel = new JLabel("Memory Game");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        frame.add(titlePanel, BorderLayout.NORTH);
        
        // Center the frame on the screen
        frame.setLocationRelativeTo(null);
        
        // Show the frame
        frame.setVisible(true);
        
        // Store the status label for updates
        CardListener.statusLabel = statusLabel;
        
        // Show instructions
        JOptionPane.showMessageDialog(frame,
                "Welcome to Memory Game!\n\n" +
                "Click on cards to flip them and find matching pairs.\n" +
                "The game is complete when all pairs are found.",
                "How to Play",
                JOptionPane.INFORMATION_MESSAGE);
    }
    
    private static JButton createCard(int value) {
        JButton card = new JButton("?");
        card.setFont(new Font("Arial", Font.BOLD, 24));
        card.setBackground(new Color(100, 149, 237)); // Cornflower blue
        card.setForeground(Color.WHITE);
        card.setFocusPainted(false);
        card.setBorder(BorderFactory.createRaisedBevelBorder());
        
        // Store the card's value as a client property
        card.putClientProperty("value", value);
        card.putClientProperty("flipped", false);
        
        // Add action listener
        card.addActionListener(new CardListener());
        
        // Add hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!(boolean)card.getClientProperty("flipped")) {
                    card.setBackground(new Color(65, 105, 225)); // Royal blue
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (!(boolean)card.getClientProperty("flipped")) {
                    card.setBackground(new Color(100, 149, 237)); // Cornflower blue
                }
            }
        });
        
        return card;
    }
    
    private static class CardListener implements ActionListener {
        private static JButton firstCard = null;
        private static JButton secondCard = null;
        private static boolean processing = false;
        private static int pairsFound = 0;
        public static JLabel statusLabel;
        
        @Override
        public void actionPerformed(ActionEvent e) {
            JButton card = (JButton) e.getSource();
            
            // Ignore clicks if we're processing a turn or the card is already flipped
            if (processing || (boolean) card.getClientProperty("flipped")) {
                return;
            }
            
            // Flip the card with animation effect
            animateFlip(card, true);
            
            // Process the turn
            if (firstCard == null) {
                // This is the first card flipped
                firstCard = card;
            } else {
                // This is the second card flipped
                secondCard = card;
                processing = true;
                
                // Check if the cards match
                if (firstCard.getClientProperty("value").equals(secondCard.getClientProperty("value"))) {
                    // Match found
                    pairsFound++;
                    updateStatus();
                    
                    // Highlight matched cards
                    Timer highlightTimer = new Timer(200, new ActionListener() {
                        private int flashCount = 0;
                        private final Color matchColor = new Color(50, 205, 50); // Lime green
                        
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            if (flashCount < 6) {
                                if (flashCount % 2 == 0) {
                                    firstCard.setBackground(matchColor);
                                    secondCard.setBackground(matchColor);
                                } else {
                                    firstCard.setBackground(Color.WHITE);
                                    secondCard.setBackground(Color.WHITE);
                                }
                                flashCount++;
                            } else {
                                // Stop the timer
                                ((Timer)e.getSource()).stop();
                                
                                // Set final color for matched cards
                                firstCard.setBackground(new Color(144, 238, 144)); // Light green
                                secondCard.setBackground(new Color(144, 238, 144));
                                
                                // Reset for next turn
                                firstCard = null;
                                secondCard = null;
                                processing = false;
                                
                                // Check if game is over
                                if (pairsFound == 8) {
                                    JOptionPane.showMessageDialog(card.getTopLevelAncestor(),
                                            "Congratulations! You found all pairs!",
                                            "Game Over",
                                            JOptionPane.INFORMATION_MESSAGE);
                                }
                            }
                        }
                    });
                    highlightTimer.setRepeats(true);
                    highlightTimer.start();
                } else {
                    // No match, flip cards back after a delay
                    Timer timer = new Timer(1000, new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            animateFlip(firstCard, false);
                            animateFlip(secondCard, false);
                            firstCard = null;
                            secondCard = null;
                            processing = false;
                        }
                    });
                    timer.setRepeats(false);
                    timer.start();
                }
            }
        }
        
        private void updateStatus() {
            if (statusLabel != null) {
                statusLabel.setText("Find matching pairs! Pairs found: " + pairsFound + "/8");
            }
        }
        
        private void animateFlip(JButton card, boolean flipped) {
            card.putClientProperty("flipped", flipped);
            
            // Create a timer for animation
            Timer animTimer = new Timer(5, null);
            final int[] step = {0};
            final int totalSteps = 20;
            
            if (flipped) {
                // Flipping to show value
                animTimer.addActionListener(e -> {
                    step[0]++;
                    
                    if (step[0] <= totalSteps / 2) {
                        // First half of animation - card shrinks horizontally
                        int width = 100 - (step[0] * 100 / (totalSteps / 2));
                        card.setText("");
                        card.setMargin(new Insets(0, width, 0, width));
                    } else if (step[0] <= totalSteps) {
                        // Second half - card expands and shows value
                        if (step[0] == (totalSteps / 2) + 1) {
                            // Change text and color at the midpoint
                            card.setText(String.valueOf(card.getClientProperty("value")));
                            card.setBackground(Color.WHITE);
                            card.setForeground(Color.BLACK);
                        }
                        
                        int width = (step[0] - totalSteps / 2) * 100 / (totalSteps / 2);
                        card.setMargin(new Insets(0, width, 0, width));
                    }
                    
                    if (step[0] >= totalSteps) {
                        // End of animation
                        card.setMargin(new Insets(0, 0, 0, 0));
                        ((Timer)e.getSource()).stop();
                    }
                });
            } else {
                // Flipping back to hide value
                animTimer.addActionListener(e -> {
                    step[0]++;
                    
                    if (step[0] <= totalSteps / 2) {
                        // First half of animation - card shrinks horizontally
                        int width = 100 - (step[0] * 100 / (totalSteps / 2));
                        card.setMargin(new Insets(0, width, 0, width));
                    } else if (step[0] <= totalSteps) {
                        // Second half - card expands and shows back
                        if (step[0] == (totalSteps / 2) + 1) {
                            // Change text and color at the midpoint
                            card.setText("?");
                            card.setBackground(new Color(100, 149, 237)); // Cornflower blue
                            card.setForeground(Color.WHITE);
                        }
                        
                        int width = (step[0] - totalSteps / 2) * 100 / (totalSteps / 2);
                        card.setMargin(new Insets(0, width, 0, width));
                    }
                    
                    if (step[0] >= totalSteps) {
                        // End of animation
                        card.setMargin(new Insets(0, 0, 0, 0));
                        ((Timer)e.getSource()).stop();
                    }
                });
            }
            
            animTimer.start();
        }
    }
}