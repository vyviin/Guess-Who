/**
 * @author daniel.yang
 */
package guessWho;
/**
 * This is the GuessWho class for the Guess Who Game
 * It it used to make the main method more clear (initialize a new instance of guess who instead of a gamecontroller)
 */
public class GuessWho {
	
	
	// Constructor
	public GuessWho() {
		GameController gc = new GameController();
		gc.playGame();
	}
}
