package guessWho;

/**
 * @author vivian.yang & daniel.yang
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.sound.sampled.*;



/**
 * This is the GuessWhoGUI class for a GuessWho game
 * It contains all the GUI and handles the logic for the player and AI turns
 */
public class GuessWhoGUI extends JFrame {
	private JPanel characterPanel, aiResponsePanel;
	private JTextArea logArea;
	private JTextField pointsArea;
	private JComboBox<String> questionBox;
	private JButton askButton, guessButton, restartButton, yesButton, noButton;
	private CharacterCard[] characterCards;
	private GameController GC;
	AudioInputStream bgStream;
	Clip bgClip;
	// Constructor
	public GuessWhoGUI(GameController GC, CharacterCard[] characterCards) {
		// Play the background music of GUI
		try {
			bgStream = AudioSystem.getAudioInputStream(new File("src/song.wav"));
			bgClip = AudioSystem.getClip();
			bgClip.open(bgStream);
			bgClip.loop(Clip.LOOP_CONTINUOUSLY);

		} catch (Exception e) {
			System.out.println("could not find song");
		}

		this.GC = GC;
		this.characterCards = characterCards;

		// Setting up the JFrame
		setTitle("Guess Who?");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		// Characters panel
		characterPanel = new JPanel(new GridLayout(4, 6));
		Color myCyan = new Color(185, 251, 255);
		characterPanel.setBackground(myCyan);
		characterCards = new CharacterCard[25];
		loadCharacters();

		// Log area --> records questions asked and answers
		logArea = new JTextArea(20, 30);
		logArea.setBackground(Color.white);
		logArea.setEditable(false);

		// Questions
		String[] questions = { "Is your character male?", "Is your character female?",
				"Does your character have brown eyes?", "Does your character have blue eyes?",
				"Is your character's skin dark?", "Is your character's skin light?",
				"Is your character's hair blonde?", "Is your character's hair brown?",
				"Is your character's hair white?", "Is your character's hair orange?",
				"Is your character smiling?", "Is your character wearing a hat?", 
				"Is your character wearing glasses?", "Does your character have facial hair?" };

		questionBox = new JComboBox<>(questions);

		// Buttons
		askButton = new JButton("Ask");
		guessButton = new JButton("Make a guess");
		restartButton = new JButton("Restart game");

		// Question Panel
		JPanel questionPanel = new JPanel();
		questionPanel.add(questionBox);
		questionPanel.add(askButton);
		questionPanel.add(guessButton);
		questionPanel.add(restartButton);

		// Scroll pane for log area
		JScrollPane logScroll = new JScrollPane(logArea);
		JPanel logAndResponsePanel = new JPanel();
		logAndResponsePanel.setLayout(new BorderLayout());
		logAndResponsePanel.add(logScroll, BorderLayout.CENTER);

		// initially hidden AI response buttons
		aiResponsePanel = new JPanel();
		yesButton = new JButton("Yes");
		noButton = new JButton("No");
		aiResponsePanel.add(yesButton);
		aiResponsePanel.add(noButton);
		aiResponsePanel.setVisible(false); // hide until AI turn

		// points tracker
		pointsArea = new JTextField();
		pointsArea.setText("Points: " + GC.getPoints());
		pointsArea.setHorizontalAlignment(JTextField.CENTER);

		pointsArea.setEditable(false);
		logAndResponsePanel.add(pointsArea, BorderLayout.NORTH);

		logAndResponsePanel.add(aiResponsePanel, BorderLayout.SOUTH);
		add(logAndResponsePanel, BorderLayout.EAST);
		add(characterPanel, BorderLayout.CENTER);
		add(questionPanel, BorderLayout.SOUTH);
		setVisible(true);

		// Add action listener for askButton
		askButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				handlePlayerQuestion();
			}
		});

		// Add action listener for restartButton
		restartButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				restart();
			}
		});
		
		// Add action listener for guessButton
		guessButton.addActionListener(new ActionListener()  {
			public void actionPerformed(ActionEvent e) {
				playButtonSound();
				guess();
			}
		});
	}
	
	/**
	 * This method plays the button sound effect when needed
	 * @return void
	 */
	private void playButtonSound() {
		try {

			AudioInputStream buttonStream = AudioSystem.getAudioInputStream(new File("src/buttonSFX.wav"));
			Clip buttonSound = AudioSystem.getClip();
			buttonSound.open(buttonStream);
			buttonSound.start();
		} catch (Exception e) {
			System.out.println("could not find song");
		}
	}
	/**
	 * This method eliminates characters if the answer doesn't match their characteristic
	 * Based on the question it checks if each character's attribute matches the answer 
	 * Ex: If the question is "What sex is your character?" with an answer of false, it eliminates all characters that match the attribute "male"
	 * @param String question, the actual question in the array
	 * @param String answer, the answer that the AI gave to the player
	 * @return void
	 */
	private void eliminateCharacters(String question, boolean answer) {
		for (CharacterCard card : characterCards) {
			boolean matches = false;
			if (question.equals("Is your character male?")) matches = card.getSex().equals("male");
			if (question.equals("Is your character female?")) matches = card.getSex().equals("female");
			if (question.equals("Does your character have brown eyes?")) matches = card.getEyeColor().equals("brown");
			if (question.equals("Does your character have blue eyes?")) matches = card.getEyeColor().equals("blue");
			if (question.equals("Is your character's skin dark?")) matches = card.getSkinColor().equals("dark");
			if (question.equals("Is your character's skin light?")) matches = card.getSkinColor().equals("light");
			if (question.equals("Is your character's hair blonde?")) matches = card.getHairColor().equals("blonde");
			if (question.equals("Is your character's hair brown?")) matches = card.getHairColor().equals("brown");
			if (question.equals("Is your character's hair white?")) matches = card.getHairColor().equals("white");
			if (question.equals("Is your character's hair orange?")) matches = card.getHairColor().equals("orange");
			if (question.equals("Is your character smiling?")) matches = card.getIsSmiling();
			if (question.equals("Is your character wearing a hat?")) matches = card.getWearingHat();
			if (question.equals("Is your character wearing glasses?")) matches = card.getWearingGlasses();
			if (question.equals("Does your character have facial hair?")) matches = card.getHasFacialHair();
			if (matches != answer) {
				card.eliminateCharacter();
			}
		}
	}



	/**
	 * This method processes user's guess for a named character 
	 * If the user successfully guesses the character, it displays a win message and adds 500 points to their score
	 * If the user is not able to guess the character, it ends the game as the player has now lost
	 * @return void
	 */
	private void guess() {
		playButtonSound();
		String guess = JOptionPane.showInputDialog(this, "Enter the character's name:");
		
		if (guess == null || guess.trim().isEmpty()) {
			return; // Exit without showing win/lose message
		}

		if (guess.equalsIgnoreCase(GC.getSecretName())) { 
			GC.setPoints(500);
			JOptionPane.showMessageDialog(this, "YOU WIN! \nYour Points: " + GC.getPoints());
		} else {
			JOptionPane.showMessageDialog(this, "Wrong! YOU LOSE!");
			
		}
		playAgain();
	}
	
	/**
	 * This method opens the restart option in the GUI
	 * If the user decides to restart, the current GuessWho is deleted and a new GuessWho is initialized 
	 * @return void
	 */
	private void restart() {
		playButtonSound();
		int restart = JOptionPane.showConfirmDialog(null, "Would you like to restart?", // Message
				"Confirmation", // Title
				JOptionPane.YES_NO_OPTION // Button options
				);

		if (restart == JOptionPane.YES_OPTION) {
			bgClip.close();
			playButtonSound();
			this.dispose();
			GuessWho newGame = new GuessWho();
		} else if (restart == JOptionPane.NO_OPTION) {
			playButtonSound();
			logArea.append("User clicked NO\n");
		}
	}
	
	
	/**
	 * This method manages the play again option in the GUI
	 * It checks if the user wants to play again and if they do, it creates a new instance of GuessWho
	 * This method is different from the restart method as the user may choose to play again after winning 
	 * or losing a game and because it displays different text.
	 * @return void
	 */
	private void playAgain() {
		int restart = JOptionPane.showConfirmDialog(null, "Would you like to play again?", // Message
				"Confirmation", // Title
				JOptionPane.YES_NO_OPTION // Button options
				);

		if (restart == JOptionPane.YES_OPTION) {
			bgClip.close();
			this.dispose();
			GuessWho newGame = new GuessWho();
		} else if (restart == JOptionPane.NO_OPTION) {
			logArea.append("User clicked NO\n");
			this.dispose();
		}
	}

	
	/**
	 * This method checks the current turn in the game
	 * the getTurn() method is used with true corresponding to the player's turn and false corresponds to the AI turn
	 * @return void
	 */
	public void doTurn() {
		if (GC.getTurn()) { // Player's turn
			enablePlayerControls(true);
		} else { // Bot's turn
			enablePlayerControls(false);
			handleAITurn();
		}

	}
	
	/**
	 * This method takes in a boolean and uses it to enable or disable parts of the GUI
	 * It is needed as the player does not need to access certain buttons when its the AI's turn and vice versa
	 * @param boolean enable, used to enable or disable various parts of the GUI that are not needed during the current turn
	 * @return void
	 */
	private void enablePlayerControls(boolean enable) {
		questionBox.setEnabled(enable);
		askButton.setEnabled(enable);
		guessButton.setEnabled(enable);
		pointsArea.setText("Points: " + GC.getPoints());
		aiResponsePanel.setVisible(!enable);
	}
	
	
	/**
	 * This method handles the AI turn by getting a question from the AI and then prompting a user response (either yes or no)
	 * It tells the AI to process an answer of true if the user presses the yes button 
	 * and false if the user presses the no button.
	 * 
	 * If the question has "Is your character's name" in it that means that it is the AI's final question
	 * Instead of continuing onto a new turn, it runs the handleFinalQuestion method
	 * @return void 
	 */
	private void handleAITurn() {
		String aiQuestion = GC.getAIQuestion();
		logArea.append("AI asks: " + aiQuestion + "\n");
		logArea.append("Your answer: ");
		
		
		if (aiQuestion.contains("Is your character's name")) { 
			// Clear previous listeners to prevent duplicate listeners from running a method multiple times
			for (ActionListener al : yesButton.getActionListeners()) {
				yesButton.removeActionListener(al);
			}
			for (ActionListener al : noButton.getActionListeners()) {
				noButton.removeActionListener(al);
			}

			// Add new listeners
			yesButton.addActionListener(e -> handleFinalQuestion(true));
			noButton.addActionListener(e -> handleFinalQuestion(false));
			return;
		}


		// Clear previous listeners
		for (ActionListener al : yesButton.getActionListeners()) {
			yesButton.removeActionListener(al);
		}
		for (ActionListener al : noButton.getActionListeners()) {
			noButton.removeActionListener(al);
		}

		// Add new listeners
		yesButton.addActionListener(e -> answerAIQuestion(true));
		noButton.addActionListener(e -> answerAIQuestion(false));


		// Allow the user to access the response panel
		aiResponsePanel.setVisible(true);
	}
	
	
	/**
	 * This method handles the final AI question when it guesses a character directly
	 * If the guess was correct (and affirmed by the player), display that the player won and display their points
	 * If the guess is not correct, display that the player lost
	 * @param boolean answer, whether or not the AI guessed it correctly
	 * @return void
	 */
	private void handleFinalQuestion(boolean answer) {
		if (answer) {
			playButtonSound();
			JOptionPane.showMessageDialog(this, "The AI guessed your character! YOU LOSE!");
		} else {
			playButtonSound();
			JOptionPane.showMessageDialog(this, "The AI couldn't guess! YOU WIN! \n Your points:" + GC.getPoints());
		}

		playAgain();
	}
	
	/** 
	 * This method handles a player question by sending a question to the AI and then prints out the 
	 * AI's response to the log area. It then eliminates characters based off the question asked.
	 * Ex: If the player asks if the character is male and the AI says yes, it removes all female characters
	 * @return void
	 */
	private void handlePlayerQuestion() {
		playButtonSound();
		String question = (String) questionBox.getSelectedItem();
		int index = questionBox.getSelectedIndex();
		GC.setPoints(-50); // Player loses 50 points per turn

		logArea.append("You asked: " + question + "\n");

		boolean answer = GC.askAI(question);
		logArea.append("AI says: ");
		if (answer) {
			logArea.append("Yes\n");
		} else {
			logArea.append("No\n");
		}

		questionBox.removeItemAt(index);
		eliminateCharacters(question, answer);
		GC.switchTurn();
		doTurn(); // Move to bot's turn
	}
	
	
	/** 
	 * This method allows the player to answer  the AI's question displayed on the log using a yes or no button
	 * @return void
	 */
	private void answerAIQuestion(boolean answer) {
		playButtonSound();
		if (answer) {
			logArea.append("Yes\n");
		} else {
			logArea.append("No\n");
		}


		// Remove duplicate actionlisteners
		for (ActionListener al : yesButton.getActionListeners()) {
			yesButton.removeActionListener(al);
		}
		for (ActionListener al : noButton.getActionListeners()) {
			noButton.removeActionListener(al);
		}
		GC.processAIAnswer(answer);
		GC.switchTurn();
		doTurn(); // Continue to next turn
	}

	/**
	 * This method loads the GUI by adding all the buttons (and their icons) to the GUI
	 * @return void
	 */
	public void loadCharacters() {
		for (CharacterCard card : characterCards) {
			if (card != null) {
				characterPanel.add(card.getButton());
			}
		}
	}








}