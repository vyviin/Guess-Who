/**
 * @author vivianyang
 */
package guessWho;


import javax.swing.*;
import java.awt.*;

public class CharacterCard {
	
	// Character attributes as variables for ease of reading
	private String name, sex, eyeColor, skinColor, hairColor, imagePath;
	private boolean isSmiling, wearingHat, wearingGlasses, hasFacialHair, eliminated;
	private JButton button;		
	
	// Constructor
	public CharacterCard(String name, String sex, String eyeColor, String skinColor, String hairColor, String imagePath, boolean isSmiling, 
			boolean wearingHat, boolean wearingGlasses, boolean hasFacialHair, boolean eliminated) {
		this.name = name;
		this.sex = sex;
		this.eyeColor = eyeColor;
		this.skinColor = skinColor;
		this.hairColor = hairColor;
		this.isSmiling = isSmiling;
		this.wearingHat = wearingHat;
		this.wearingGlasses = wearingGlasses;
		this.hasFacialHair = hasFacialHair;
		this.imagePath = imagePath;
		this.eliminated = false;
		
		button = new JButton();
        button.setPreferredSize(new Dimension(180, 270));
        button.setMargin(new Insets(10, 10, 10, 10));
        loadImage();
	}
	
	/*
	 * The following is a list of all the getters and setters for each attribute in a CharacterCard.
	 */
	
	// Name
	public String getName() {
		return name;
	} public void setName(String name) {
		this.name = name;
	}
	
	// Sex
	public String getSex() {
		return sex;
	} public void setSex(String sex) {
		this.sex = sex;
	}
	
	// Eye color
	public String getEyeColor() {
		return eyeColor;
	} public void setEyeColor(String eyeColor) {
		this.eyeColor = eyeColor;
	}
	
	// Skin color
	public String getSkinColor() {
		return skinColor;
	} public void setSkinColor(String skinColor) {
		this.skinColor = skinColor;
	}
	
	// Hair color
	public String getHairColor() {
		return hairColor;
	} public void setHairColor(String hairColor) {
		this.hairColor = hairColor;
	}
	
	// Is smiling
	public boolean getIsSmiling() {
		return isSmiling;	
	} public void setIsSmiling(boolean isSmiling) {
		this.isSmiling = isSmiling;
	}
	
	// Is wearing hat
	public boolean getWearingHat() {
		return wearingHat;
	} public void setWearingHat(boolean wearingHat) {
		this.wearingHat = wearingHat;
	}
	
	// Is wearing glasses
	public boolean getWearingGlasses() {
		return wearingGlasses;
	} public void setWearingGlasses(boolean wearingGlasses) {
		this.wearingGlasses = wearingGlasses;
	}
	
	// Has facial hair
	public boolean getHasFacialHair() {
		return hasFacialHair;
	} public void setHasFacialHair(boolean hasFacialHair) {
		this.hasFacialHair = hasFacialHair;
	}
	
	// Is this character eliminated
	public boolean getEliminated() {
		return eliminated;
	}
	
	// Access the button that is attached to this character
    public JButton getButton() {
        return button;
    }
	
	/*
	 * This method loads the image of a character by getting the file path and setting it as the icon
	 */
	
	private void loadImage() {
	    try { 
	        ImageIcon icon = new ImageIcon(getClass().getResource("/guesswho/images/GW" + name + ".png")); // Load from file path
	        Image scaled = icon.getImage().getScaledInstance(155, 155, Image.SCALE_SMOOTH);
	        button.setIcon(new ImageIcon(scaled));
	        button.setText(name);
	        button.setFont(new Font("SansSerif", Font.BOLD, 16));
	        button.setForeground(Color.BLACK);
	        button.setHorizontalTextPosition(SwingConstants.CENTER);
	        button.setVerticalTextPosition(SwingConstants.BOTTOM);   // Text below image
	        button.setToolTipText(name);
	    } catch (Exception e) {
	        button.setText(name); // fallback
	        System.out.println("Failed to load image: " + imagePath);
	    }
	} 
	
	
    
	// Disables character's JButton and prints an X over it.
	public void eliminateCharacter() {
		eliminated = true;
		button.setEnabled(false);
		button.setText("X");
	}
	


	
	

}
