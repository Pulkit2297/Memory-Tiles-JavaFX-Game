# Memory Tiles Game

A JavaFX-based memory tiles flipping game where you match pairs of tiles.

## Features

- Basic matching pairs gameplay
- Multiple difficulty levels (4x4, 6x6, 8x8 grids)
- Timer to track how long it takes to complete the game
- Score tracking (pairs matched and attempts)
- Two versions: basic (with numbers) and advanced (with images)

## Prerequisites

1. Java Development Kit (JDK) 11 or newer
2. JavaFX SDK (version 11 or newer)

## Game Versions

This project includes two versions of the game:

1. **Basic Version (MemoryGame.java)** - Uses numbers for the tiles
2. **Image Version (MemoryGameWithImages.java)** - Uses fruit images for the tiles (requires image files)

## How to Run

### Using the Batch Files (Windows)

1. Download and install JavaFX SDK from [https://gluonhq.com/products/javafx/](https://gluonhq.com/products/javafx/)
2. Run one of the batch files, providing the path to your JavaFX lib folder:
   ```
   run_game.bat "C:\path\to\javafx-sdk\lib"
   ```
   or for the image version:
   ```
   run_game_with_images.bat "C:\path\to\javafx-sdk\lib"
   ```

### Manual Compilation and Running

1. Compile the game:
   ```
   javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml MemoryGame.java
   ```
2. Run the game:
   ```
   java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml MemoryGame
   ```

Replace `/path/to/javafx-sdk/lib` with the actual path to your JavaFX SDK library folder.

## Image Version Setup

For the image version to display images instead of numbers:

1. Create a folder named `images` in the same directory as the game files (already done)
2. Add the following images to the folder:
   - `card_back.png` - The back side of all cards
   - Fruit images for the card faces (apple.png, banana.png, etc.)
   
If the images are not found, the game will fall back to displaying numbers.

## How to Play

1. Select a difficulty level from the dropdown menu
2. Click "Start Game" to begin
3. Click on tiles to flip them and reveal their values/images
4. Try to match pairs of tiles with the same value/image
5. The game ends when all pairs are matched
6. Your score and time will be displayed

## Game Controls

- Click on tiles to flip them
- Use the "Start Game" button to begin a new game
- Use the "Restart Game" button to restart the current game
- Select difficulty from the dropdown menu before starting a game