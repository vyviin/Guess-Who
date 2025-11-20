/**
 * @author daniel.yang
 */
package guessWho;
/**
 * This abstract class is used to inherit methods for the Human and Bot classes
 */
public abstract class Player {
	private GameController gc;
	
	// Constructor
	public Player (GameController gc) {
		this.gc = gc;
	}
}
