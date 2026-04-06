package hive.commons;

public final class Constants {
	// Exceptions message
	public static final String NOT_A_PIECE = "There is no piece in that position";
	public static final String INVALID_HIVE = "This table does not represent an Hive";
	public static final String INVALID_TABLE = "This string does not represent a table";
	public static final String INVALID_ANIMAL = "This name does not represent a possible animal";
	public static final String INVALID_COLOR = "This color seems does not exists";
	public static final String INVALID_ACTION = "This action can't be completed";
	public static final String INVALID_MESSAGE = "Unknown message from the user";
	public static final String INVALID_EVENT = "This event does not exists";
	public static final String NOT_IMPLEMENTED = "This feature was not implemented";
	
	// Network Stuff
	public static final String NUMBER_OF_PLAYER_EXCEEDED = "Number of players exceeded";
	public static final String GAME_ERROR = "Game Error";
	public static final String CRASH_OF_A_PLAYER = "A player crashed";
	public static final String CONNECTION_ERROR = "Error during the connection...";
	public static final String CLOSING_CONNECTION = "Closing the connection";
	
	// Utils
	public static final String VALID_HIVE_CHARS = "^[ qbgsalmQBGSALM/;]*$";
	public static final String VALID_NICKNAME_CHARS = "[A-Za-z0-9\\u00C0-\\u017F]+";
	public static final Integer MAX_PIECE_NUMBER = 26;
	public static final Integer NUMBER_OF_PLAYERS = 2;
	
	// Possibles game status
	public static final String CREATING = "Creating";
	public static final String ACTIVE = "Active";
	public static final String BLACK_WON = "BLack Won";
	public static final String WHITE_WON = "White Won";
	public static final String DRAW = "Draw";
	
	// Templates
	public static final String PIECE_TEMPLATE = "{color: %s, animal: %s, x: %d, y: %d, z: %d}";
	public static final String COORDINATES_TEMPLATE = "{x: %d, y: %d, z: %d}";
	public static final String THREAD_NAME_TEMPLATE = "Player_%d";
	
	// Message types
	public static final String OK_RESPONSE = "OK";
	public static final String ERROR_MESSAGE = "Error";
	public static final String PLAYER_ID_MESSAGE = "PlayerID";
	public static final String NICKNAME_MESSAGE = "Nickname";
	public static final String PLACING_MESSAGE = "Put a piece";
	public static final String MOVING_MESSAGE = "Move a piece";
	public static final String SKIP_MESSAGE = "Skip";
	public static final String UPDATE_MESSAGE = "Update Data";
	public static final String PING_MESSAGE = "Ping";
}