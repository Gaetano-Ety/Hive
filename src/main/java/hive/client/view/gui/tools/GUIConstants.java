package hive.client.view.gui.tools;

public final class GUIConstants {
	// Titles
	public static final String TITLE = "Hive";
	
	// File name
	public static final String PIECES_PATH = "pictures/pieces/";
	public static final String LOGO_URI = "pictures/logo.png";
	public static final String EMPTY_CELL = "pictures/pieces/hexagon.png";
	public static final String HIGHLIGHTED_CELL = "pictures/pieces/hexagon_highlighted.png";
	public static final String CORNERS_URI = "pictures/corners.png";
	
	// Extensions
	public static final String PNG = ".png";
	
	// Default sizes //
	
	// Launch Window
	public final static int WAITING_WINDOW_LENGTH = 1120;
	public final static int WAITING_WINDOW_HIGH = 640;
	
	// Nickname Window
	public final static int LITTLE_WINDOW_LENGTH = 800;
	public final static int LITTLE_WINDOW_HIGH = 600;

	// Main Window
	public final static int BIG_WINDOW_LENGTH = 1600;
	public final static int BIG_WINDOW_HIGH = 900;

	// Math stuff
	/**
	 * Represents the shifting factor used in positioning rows of the hive.
	 * <p>
	 * Given:
	 * <ul>
	 *   <li>{@code L = 1}: The side length of the square enclosing the hexagon.</li>
	 *   <li>{@code n}: The side length of the hexagon.</li>
	 *   <li>{@code h}: The height of the isosceles triangle with two sides {@code n} and one side {@code L}.</li>
	 * </ul>
	 * The shifting factor is equivalent to {@code h}, representing how much each row of the hive displayed to the user
	 * should overlap the adjacent row.
	 */
	public final static double SHIFTING_FACTOR = 0.28867513459;
}
