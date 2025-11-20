/**
 * @author daniel.yang
 */

package guessWho;
import java.util.*;
/**
 * This class is used to create the Bot object and holds its corresponding methods
 * @return void
 */
public class Bot extends Player {
	private ArrayList<CharacterCard> availableCharacters;
	private CharacterCard[] characterCards;
	private int secretCharacterIndex;
	private String lastQuestionAsked; 
	// Constructor
	public Bot(GameController GC, CharacterCard[] characterCards) {
		super(GC);
		this.characterCards = characterCards;
		this.lastQuestionAsked = "Is your character male?";
	}
	
	
	/**
	 * This method initializes the Bot class values
	 * It is done separately from the constructor as the GameController's charactercards have to be initialized 
	 * before this object is created
	 * @return void
	 */
	public void initialize() {
		availableCharacters = new ArrayList<>();
		for (CharacterCard card : characterCards) {
			if (card != null) {
				availableCharacters.add(card);
			}
		}
		secretCharacterIndex = (int)(Math.random() * availableCharacters.size());
	}
	
	/**
	 * This method generates a question for the player based off of the current best question
	 * The best question is determined by the question where the yes and no answers are as close as possible to a 50/50 split
	 * The goal of the AI is essentially binary search, find the question that splits the characters in half and then try  to delete
	 * half the characters with each question asked
	 * @return String lastQuestionAsked, which is the question that the AI wants to ask the player
	 */
	public String askQuestion() {

		if (availableCharacters.size() == 0) { // Catch any errors that may happen if there are no available characters left
			return "Cannot be determined";
		}
		if (availableCharacters.size() <= 1) { // Last character must be guessed
			lastQuestionAsked = "Is your character's name " + availableCharacters.get(0).getName() + "?"; 
			return lastQuestionAsked;
		}

		String bestQuestion = null;
		int bestDifference = availableCharacters.size();

		// Check string attributes
		String[] stringAttrs = {"sex", "hairColor", "eyeColor", "skinColor"};
		for (String attr : stringAttrs) {
			ArrayList<String> values = new ArrayList<>();

			// Collect unique values (It won't check questions if no characters currently have that attribute)
			for (CharacterCard c : availableCharacters) {
				String val = getStringAttribute(c, attr);
				if (!values.contains(val)) {
					values.add(val);
				}
			}

			// Check balance for each value
			for (String value : values) {
				int yes = 0;
				for (CharacterCard c : availableCharacters) {
					if (getStringAttribute(c, attr).equals(value)) {
						yes++;
					}
				}
				int no = availableCharacters.size() - yes;
				int diff = Math.abs(yes - no);

				if (diff < bestDifference) {
					bestDifference = diff;
					bestQuestion = formatQuestion(attr, value);
				}
			}
		}

		// Check boolean attributes
		String[] boolAttrs = {"isSmiling", "wearingHat", "wearingGlasses", "hasFacialHair"};
		for (String attr : boolAttrs) {
			int yes = 0;
			for (CharacterCard c : availableCharacters) {
				if (getBooleanAttribute(c, attr)) {
					yes++;
				}
			}
			int no = availableCharacters.size() - yes;
			int diff = Math.abs(yes - no);

			if (diff < bestDifference) {
				bestDifference = diff;
				bestQuestion = formatQuestion(attr, null);
			}
		}

		if (!bestQuestion.equals(null)) {
			lastQuestionAsked = bestQuestion;
			return lastQuestionAsked;
		} else {
			lastQuestionAsked = "Is your character male?";
			return lastQuestionAsked;
		}

	}
	
	/**
	 * This method initializes properly formats the question to display to the player
	 * @param String attribute (the attribute being looked at), String value, the quality of the attribute (ex: "brown" hair)
	 * @return void
	 */
	private String formatQuestion(String attribute, String value) {
		if (attribute.equals("sex")) {
			return "Is your character " + value + "?";
		} else if (value != null) {
			
			/*
			 * Eyecolor, skinColor and hairColor are formatted differently to make it easier for the player to read
			 * Without the formatting questions would appear as: "Is your characters eyeColor ..."
			 */
			if (attribute.equals("eyeColor")) {
				attribute = "eyes"; 
			} else if (attribute.equals("hairColor")) {
				attribute = "hair";
			} else if (attribute.equals("skinColor")) {
				attribute = "skin";
			}
			
			
			return "Is your character's " + attribute + " " + value + "?";
		} else {
			return "Does your character " + booleanQuestionText(attribute) + "?";
		}
	}
	
	
	/**
	 * This method processes the answer given to the AI based off the previous question and eliminates the characters
	 * that are obsolete. (Ex: If the player says their character is not male, the AI eliminates all male characters)
	 * @param boolean answer (the player's answer to the question)
	 */
	public void processAnswer(boolean answer) {

		ArrayList<CharacterCard> newList = new ArrayList<>();
		for (CharacterCard c : availableCharacters) {
			boolean matches = checkCharacterMatch(c, lastQuestionAsked);
			if (matches == answer) {
				newList.add(c);
			}
		}
		
		if (newList.size() == 0) {
			newList.add(availableCharacters.get(0));
			return;
		}
		availableCharacters = newList;
		

	}
	
	/** 
	 * This method checks if a given character matches an attribute based off the question asked
	 * Ex: Does a character C have green hair
	 * @param CharacterCard c, a CharacterCard that is currently being checked
	 * @param String question, a string that contains the question being asked
	 * @return a boolean value for for whether or not that character matches the question
	 */

	private boolean checkCharacterMatch(CharacterCard c, String question) {

		if (question.contains("male")) return c.getSex().equals("male");
		if (question.contains("female")) return c.getSex().equals("female");
		if (question.contains("brown eyes?") || question.contains("eyes brown?")) return c.getEyeColor().equals("brown");
		if (question.contains("blue eyes") || question.contains("eyes blue?")) return c.getEyeColor().equals("blue");
		if (question.contains("skin dark?")) return c.getSkinColor().equals("dark");
		if (question.contains("skin light?")) return c.getSkinColor().equals("light");
		if (question.contains("hair blonde?")) return c.getHairColor().equals("blonde");
		if (question.contains("hair brown?")) return c.getHairColor().equals("brown");
		if (question.contains("hair white?")) return c.getHairColor().equals("white");
		if (question.contains("hair orange?")) return c.getHairColor().equals("orange");
		if (question.contains("smiling?") || question.contains("smile")) return c.getIsSmiling();
		if (question.contains("hat?") ) return c.getWearingHat();
		if (question.contains("glasses?")) return c.getWearingGlasses();
		if (question.contains("facial hair?")) return c.getHasFacialHair();
		return false;
	}
	
	/** 
	 * This method gets a string attribute of a character
	 * @param CharacterCard c, the character being checked
	 * @param String attr, the attribute being looked for
	 * @return The attribute that the user is looking for (String)
	 */
	
	private String getStringAttribute(CharacterCard c, String attr) {
		if (attr.equals("sex")) return c.getSex();
		if (attr.equals("hairColor")) return c.getHairColor();
		if (attr.equals("eyeColor")) return c.getEyeColor();
		if (attr.equals("skinColor")) return c.getSkinColor();
		return "";
	}
	
	/** 
	 * This method gets a boolean attribute of a character
	 * @param CharacterCard c, the character being checked
	 * @param String attr, the attribute being looked for
	 * @return The attribute that the user is looking for (boolean)
	 */
	private boolean getBooleanAttribute(CharacterCard c, String attr) {
		if (attr.equals("isSmiling")) return c.getIsSmiling();
		if (attr.equals("wearingHat")) return c.getWearingHat();
		if (attr.equals("wearingGlasses")) return c.getWearingGlasses();
		if (attr.equals("hasFacialHair")) return c.getHasFacialHair();
		return false;
	}
	
	/** 
	 * This methods provides the text for boolean questions
	 * @param Boolean attr, the attribute being looked for
	 * @return The proper formatting for the question that the user is looking for (string)
	 */
	private String booleanQuestionText(String attr) {
		if (attr.equals("isSmiling")) return "have a smile";
		if (attr.equals("wearingHat")) return "wear a hat";
		if (attr.equals("wearingGlasses")) return "wear glasses";
		if (attr.equals("hasFacialHair")) return "have facial hair";
		return attr;
	}

	/** 
	 * This methods allow the AI to receive a question and check through it's secret character's attributes to get the answer
	 * @param String question, the question the user is asking the AI
	 * @return Whether or not the AI's secret character has this attribute (boolean)
	 */
	public boolean receiveQuestion (String question) {
		CharacterCard secret = characterCards[secretCharacterIndex];

		if (question.equals("Is your character male?")) return secret.getSex().equals("male");
		if (question.equals("Is your character female?")) return secret.getSex().equals("female");
		if (question.equals("Does your character have brown eyes?")) return secret.getEyeColor().equals("brown");
		if (question.equals("Does your character have blue eyes?")) return secret.getEyeColor().equals("blue");
		if (question.equals("Is your character's skin dark?")) return secret.getSkinColor().equals("dark");
		if (question.equals("Is your character's skin light?")) return secret.getSkinColor().equals("light");
		if (question.equals("Is your character's hair blonde?")) return secret.getHairColor().equals("blonde");
		if (question.equals("Is your character's hair brown?")) return secret.getHairColor().equals("brown");
		if (question.equals("Is your character's hair white?")) return secret.getHairColor().equals("white");
		if (question.equals("Is your character's hair orange?")) return secret.getHairColor().equals("orange");
		if (question.equals("Is your character smiling?")) return secret.getIsSmiling();
		if (question.equals("Is your character wearing a hat?")) return secret.getWearingHat();
		if (question.equals("Is your character wearing glasses?")) return secret.getWearingGlasses();
		if (question.equals("Does your character have facial hair?")) return secret.getHasFacialHair();
		return false;

	}
	
	/** 
	 * This methods returns the secret character's name 
	 * @return The secret character's name (String)
	*/
	public String getSecretCharacterName() {
		// TODO Auto-generated method stub
		return characterCards[secretCharacterIndex].getName();
	}
}