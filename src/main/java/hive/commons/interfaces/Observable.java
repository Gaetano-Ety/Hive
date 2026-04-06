package hive.commons.interfaces;

public interface Observable {
	void updateAllObservers();
	
	void addObserver(Observer obs);
}