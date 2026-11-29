//Nathan Todd, Lucas, Alexander Aguilar
//CSC 331
//Program: BattleshipGUI
//Runs Battleship in a window made with Swing, you against the computer.
//Your board is on the left; click a square on the computer's board to fire.

import javax.swing.*;
import java.awt.*;

//Creates and manages the game window. Holds the buttons for both boards and
//the status message, and passes each shot to the Battleship game.

public class BattleshipGUI {

    //The size of the game window, in pixels.

    private static final int WINDOW_WIDTH = 950;
    private static final int WINDOW_HEIGHT = 600;

    //The space around the status message and boards, between the two boards,
    //and between the squares of one board, in pixels.

    private static final int WINDOW_GAP = 10;
    private static final int BOARD_GAP = 15;
    private static final int SQUARE_GAP = 3;

    //The size of the X and O shown on hit and miss squares.

    private static final int SQUARE_FONT_SIZE = 18;

    //The color of each kind of square.

    private static final Color OCEAN_COLOR = Color.CYAN;
    private static final Color SHIP_COLOR = Color.GRAY;
    private static final Color HIT_COLOR = Color.RED;
    private static final Color MISS_COLOR = Color.WHITE;

    //The board files for each side and the window icon, read from the project folder.

    private static final String HUMAN_FILE = "testfile1.txt";
    private static final String COMPUTER_FILE = "testfile2.txt";
    private static final String ICON_FILE = "battleshipicon.png";

    //The buttons that make up every square of the human player's board.

    private JButton[][] humanButtons = new JButton[GameDefaults.BOARD_SIZE][GameDefaults.BOARD_SIZE];

    //The buttons that make up every square of the computer's board.

    private JButton[][] computerButtons = new JButton[GameDefaults.BOARD_SIZE][GameDefaults.BOARD_SIZE];

    //Displays whose turn it is, what each shot hit and who won.

    private JLabel statusLabel;

    //Connects the GUI to the Battleship game logic.

    private Battleship game;

    //Constructor: creates the game, builds both boards and shows the window.
    //Throws an Exception if a board file is missing or has a mistake.

    public BattleshipGUI() throws Exception {

        //Create the game using the two board files.

        game = new Battleship(HUMAN_FILE, COMPUTER_FILE);

        //Create the main game window and set its icon. On a Mac the
        //Dock icon is set separately.

        JFrame frame = new JFrame("Battleship");
        ImageIcon icon = new ImageIcon(ICON_FILE);
        frame.setIconImage(icon.getImage());

        if (Taskbar.isTaskbarSupported()
                && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            Taskbar.getTaskbar().setIconImage(icon.getImage());
        }

        //Show the turn message at the top of the window.

        frame.setLayout(new BorderLayout(WINDOW_GAP, WINDOW_GAP));
        statusLabel = new JLabel("Your turn! Choose a square on the computer's board.",
                SwingConstants.CENTER);
        frame.add(statusLabel, BorderLayout.NORTH);

        //Create a panel for each board with a title above it.

        JPanel humanPanel = new JPanel(new BorderLayout());
        humanPanel.add(new JLabel("Your Board", SwingConstants.CENTER), BorderLayout.NORTH);
        humanPanel.add(buildBoard(humanButtons, false), BorderLayout.CENTER);

        JPanel computerPanel = new JPanel(new BorderLayout());
        computerPanel.add(new JLabel("Computer's Board", SwingConstants.CENTER), BorderLayout.NORTH);
        computerPanel.add(buildBoard(computerButtons, true), BorderLayout.CENTER);

        //Place the two boards side by side in the center of the window.

        JPanel boardsPanel = new JPanel(new GridLayout(1, 2, BOARD_GAP, WINDOW_GAP));
        boardsPanel.add(humanPanel);
        boardsPanel.add(computerPanel);
        frame.add(boardsPanel, BorderLayout.CENTER);

        //Color both boards, then size, center and show the window.
        //Closing the window ends the program.

        refreshBoards(false);
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        return;
    }


    //Makes one button for every square, stores it in buttons and lays the
    //buttons out in a grid. When clickable is true each button gets a
    //FireListener, otherwise it is turned off so it cannot be clicked.
    //Returns the panel that holds the board.

    private JPanel buildBoard(JButton[][] buttons, boolean clickable) {
        JPanel boardPanel = new JPanel(new GridLayout(GameDefaults.BOARD_SIZE,
                GameDefaults.BOARD_SIZE, SQUARE_GAP, SQUARE_GAP));

        //Create the 100 squares, row by row.

        for (int row = 0; row < buttons.length; row++) {
            for (int column = 0; column < buttons[row].length; column++) {
                JButton square = new JButton();

                //Let the square show its background color and a bold X or O.
                //The margin is removed so the letter fits inside the square.

                square.setOpaque(true);
                square.setFocusPainted(false);
                square.setMargin(new Insets(0, 0, 0, 0));
                square.setFont(new Font(Font.SANS_SERIF, Font.BOLD, SQUARE_FONT_SIZE));

                //Squares on the computer's board fire at their own cell when
                //clicked. Squares on your own board cannot be clicked.

                if (clickable) {
                    square.addActionListener(new FireListener(this, new Coordinate(row, column)));
                }
                else {
                    square.setEnabled(false);
                }

                buttons[row][column] = square;
                boardPanel.add(square);
            }
        }

        return boardPanel;
    }


    //Handles the human player's turn: fires at target on the computer's
    //board, then lets the computer fire back unless you already won.
    //Called by FireListener when a square on the computer's board is clicked.

    public void humanTurn(Coordinate target) {

        //Fire at the square, then turn it off so it cannot be picked twice.

        String turnMessage = game.fireAtComputer(target);
        computerButtons[target.getRow()][target.getColumn()].setEnabled(false);

        //If your shot sank the last computer ship cell you win, otherwise
        //the computer takes its turn and may sink your last ship cell.

        if (game.computerHasLost()) {
            turnMessage = turnMessage + " You sank all the computer's ships! You win!";
        }
        else {
            turnMessage = turnMessage + " " + game.computerTakeTurn();

            if (game.humanHasLost()) {
                turnMessage = turnMessage + " The computer sank all your ships. You lose!";
            }
        }

        //Once either side has lost, stop all shots and show the computer's ships.

        boolean gameOver = game.computerHasLost() || game.humanHasLost();

        if (gameOver) {
            disableComputerBoard();
        }

        statusLabel.setText(turnMessage);
        refreshBoards(gameOver);

        return;
    }


    //Colors both boards from the game. The computer's ships stay hidden
    //until revealComputerShips is true at the end of the game.

    private void refreshBoards(boolean revealComputerShips) {

        //Color every square on both boards, row by row.

        for (int row = 0; row < GameDefaults.BOARD_SIZE; row++) {
            for (int column = 0; column < GameDefaults.BOARD_SIZE; column++) {
                Coordinate cell = new Coordinate(row, column);

                updateSquare(humanButtons[row][column], game.getHumanCellCode(cell), true);
                updateSquare(computerButtons[row][column], game.getComputerCellCode(cell),
                        revealComputerShips);
            }
        }

        return;
    }


    //Sets one square's color and text from its cell code: a red X for a hit,
    //a white O for a miss, gray for a ship when showShip is true, and ocean
    //for everything else.

    private void updateSquare(JButton square, String cellCode, boolean showShip) {

        //Pick the color and text that match the cell code.

        if (cellCode.equals(GameDefaults.HIT_CODE)) {
            square.setBackground(HIT_COLOR);
            square.setText(GameDefaults.HIT_CODE);
        }
        else if (cellCode.equals(GameDefaults.MISS_CODE)) {
            square.setBackground(MISS_COLOR);
            square.setText(GameDefaults.MISS_CODE);
        }
        else if (cellCode.equals(GameDefaults.SHIP_CODE) && showShip) {
            square.setBackground(SHIP_COLOR);
            square.setText("");
        }
        else {
            square.setBackground(OCEAN_COLOR);
            square.setText("");
        }

        return;
    }


    //Turns off every square on the computer's board so no more shots can
    //be taken once the game has ended.

    private void disableComputerBoard() {

        //Turn off each square, row by row.

        for (int row = 0; row < computerButtons.length; row++) {
            for (int column = 0; column < computerButtons[row].length; column++) {
                computerButtons[row][column].setEnabled(false);
            }
        }

        return;
    }


    //Starts the game window. If a board file is missing or has a mistake,
    //shows the problem in a message box instead of crashing.

    public static void main(String[] args) {

        //Use Java's own look on every computer. The Mac and Windows looks
        //ignore button colors, so the squares would not show their colors.
        //Loading a board throws an Exception if its file is missing or wrong.

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

            //Squares that cannot be clicked still show a black X or O
            //instead of the faint gray Swing normally uses.

            UIManager.put("Button.disabledText", Color.BLACK);
            new BattleshipGUI();
        }
        catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "The game could not start: " + ex.getMessage(),
                    "Battleship", JOptionPane.ERROR_MESSAGE);
        }

        return;
    }
}
