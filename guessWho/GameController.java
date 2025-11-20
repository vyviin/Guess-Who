/**
 * @author daniel.yang
 */
package guessWho;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
/**
 * This is the GameController class for a GuessWho game
 * It is the core of the program and connects all objects (ex: GUI, turn and the player and bot objects)
 * Many of the objects in this program use circular dependencies so that they are able to access data among each other
 * An example of when this is important is when GUI needs to access a Bot, and then the Bot needs to access GUI back
 */
public class GameController {
	private Human p1;
	private Bot b1;
	private GuessWhoGUI board;
	private boolean turn = true;
	private CharacterCard characterCards[];
	
	// Constructor
	public GameController() {
		characterCards = new CharacterCard[24];
		loadCharacters();
		
		this.p1 = new Human(this);
		this.b1 = new Bot(this, characterCards);
		this.board = new GuessWhoGUI(this, characterCards);

		this.b1.initialize();

	}

	/**
	 * This method gets the current turn value with true being the human's turn and false being the ai's turn
	 * @return turn, a boolean that denotes the current turn
	 */
	public boolean getTurn() {
		return turn;
	}
	
	
	/**
	 * This method swaps the turn whenever the turn changes
	 * @return void
	 */
	public void switchTurn() {
		turn = !turn;
	}

	/**
	 * This method returns the current point value
	 * @return the number of points the player has (integer)
	 */
	public int getPoints() {
		return p1.getPoints();
	}
	
	
	/**
	 * This method uses the AI's methods to create question
	 * @param String question, the question that is being asked
	 * @return void
	 */
	public boolean askAI(String question) {
		return b1.receiveQuestion(question);
	}
	
	/**
	 * This method runs the first turn of the program which kick starts the game
	 * @return void
	 */
	public void playGame() {
		board.doTurn();
	}

	/**
	 * This method loads all character information from a .txt file
	 * @return void
	 */
	private void loadCharacters() {
		try {
			File file = new File("src/guessWho/characterinfo.txt");
			Scanner scanner = new Scanner(file);
			int i = 0;

			while (scanner.hasNextLine() && i < 25) {
				String line = scanner.nextLine().trim();
				if (line.isEmpty())
					continue; // Skip empty lines

				String[] parts = line.split(" ");

				String name = parts[0];
				String sex = parts[1];
				String eyeColor = parts[2];
				String skinColor = parts[3];
				String hairColor = parts[4];
				String imagePath = "images/GW" + name + ".png";
								
				boolean isSmiling = parts[5].equalsIgnoreCase("yes");
				boolean wearingHat = parts[6].equalsIgnoreCase("yes");
				boolean wearingGlasses = parts[7].equalsIgnoreCase("yes");
				boolean hasFacialHair = parts[8].equalsIgnoreCase("yes");
				boolean eliminated = false; // Characters always begin as not eliminated

				CharacterCard card = new CharacterCard(name, sex, eyeColor, skinColor, hairColor, imagePath, isSmiling,
						wearingHat, wearingGlasses, hasFacialHair, eliminated);
				characterCards[i++] = card;
			}

			scanner.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
	}

	/**
	 * This is a method to access the the name of the bot's secret character, it is used to check if the user's guess is correct
	 * @return A string containing the name of the bot's secret character
	 */
	public String getSecretName() {
		return b1.getSecretCharacterName();
	}
	
	
	/**
	 * This is a method that gets a question from the AI
	 * @return The question from the AI
	 */
	public String getAIQuestion() {
	    return b1.askQuestion(); // Add this method to get the bot's question
	}
	
	/**
	 * This is a method that gives the answer to the AI so that it can be processed
	 * @return The question from the AI
	 */
	public void processAIAnswer(boolean answer) {
	    b1.processAnswer(answer);
	}
	
	/** 
	 * This method modifies the player's points by a certain amount
	 * @param int a, the amount of points being added / subtracted can be negative
	 */
	public void setPoints(int a) {
		p1.setPoints(a);
		
	}
}
