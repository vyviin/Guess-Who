/**
 * @author daniel.yang
 */
package guessWho;
/**
 * This Class provides the framework for a Human object that is able to track points
 */
public class Human extends Player{
	private GameController GC;
	private int points;
	
	// Constructor
	public Human (GameController GC) {
		super(GC);
		points = 1000;
	}
	
	/**
	 * This method gets the current point count of the player
	 * @return points, the point count of the player
	 */
	public int getPoints() {
		return points;
	}
	
	/**
	 * This method modifies the current point count of the player
	 * @param The amount the points is being modified by
	 * @return void
	 */
	public void setPoints(int a) {
		points += a;
	}

	
	
}
