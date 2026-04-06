package hive.model.entity;

import hive.model.enums.Animal;
import hive.model.enums.Color;

import java.util.ArrayList;
import java.util.List;

import static hive.commons.Config.STARTING_INVENTORY;
import static hive.model.enums.Animal.QUEEN;

public class Player {
	private String nickname;
	private Color color;
	private List<Animal> inventory;
	
	{
		inventory = new ArrayList<>();
		inventory.addAll(STARTING_INVENTORY);
	}
	
	public Player(String nickname, Color color){
		this.nickname = nickname;
		this.color = color;
	}
	
	// Getters and Setters
	
	public String getNickname(){
		return nickname;
	}
	
	public Color getColor(){
		return color;
	}
	
	public List<Animal> getInventory(){
		return inventory;
	}
	
	public void resetInventory(){
		inventory.clear();
		inventory.addAll(STARTING_INVENTORY);
	}
	
	public int getId(){
		return color.id;
	}
	
	public void setNickname(String nickname){
		this.nickname = nickname;
	}
	
	public void setInventory(List<Animal> inventory){
		this.inventory.clear();
		this.inventory.addAll(inventory);
	}
	
	// Info methods
	
	/**
	 * @return true if the player has a queen in their inventory, false otherwise.
	 */
	public boolean hasAQueen(){
		return inventory.contains(QUEEN);
	}
	
	/**
	 * @param animal The type of animal to check for in the inventory.
	 * @return true if the specified animal is in the player's inventory, false otherwise.
	 */
	public boolean hasAnimal(Animal animal){
		return inventory.contains(animal);
	}
	
	public void removeFromInventory(Animal animal){
		inventory.remove(animal);
	}
}