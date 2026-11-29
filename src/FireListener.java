//Nathan Todd, Lucas, Alexander Aguilar
//CSC 331
//Program: FireListener
//Listens for clicks on one square of the computer's board and tells the
//game window to fire at that square.

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

//One FireListener is attached to each square of the computer's board. It
//remembers which cell its square stands for, so a click knows where to fire.
//Swing requires the ActionListener interface for button clicks.

public class FireListener implements ActionListener {

    //The game window that handles the shot.

    private BattleshipGUI gameWindow;

    //The cell on the computer's board this listener's square stands for.

    private Coordinate target;

    //Constructor: receives the game window and the cell for this square.

    public FireListener(BattleshipGUI gameWindow, Coordinate target) {
        this.gameWindow = gameWindow;
        this.target = target;

        return;
    }


    //Runs when the square is clicked: takes your turn at this square's cell.

    @Override
    public void actionPerformed(ActionEvent event) {
        gameWindow.humanTurn(target);

        return;
    }
}
