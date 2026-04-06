package hive.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static hive.model.enums.Animal.ANT;
import static hive.model.enums.Animal.QUEEN;
import static hive.model.enums.Color.BLACK;
import static hive.model.enums.Color.WHITE;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PieceTest {
	@Nested
	class PieceEqualsTest {
		@Test
		public void testBothPiecesNull(){
			assertTrue(Piece.equals(null, null));
		}
		
		@Test
		public void testOnePieceNull(){
			Piece piece = new Piece(1, 2, WHITE, ANT);
			assertFalse(Piece.equals(piece, null));
			assertFalse(Piece.equals(null, piece));
		}
		
		@Test
		public void testDifferentColors(){
			Piece piece1 = new Piece(1, 2, WHITE, ANT);
			Piece piece2 = new Piece(1, 2, BLACK, ANT);
			assertFalse(Piece.equals(piece1, piece2));
		}
		
		@Test
		public void testDifferentAnimals(){
			Piece piece1 = new Piece(1, 2, WHITE, ANT);
			Piece piece2 = new Piece(1, 2, WHITE, QUEEN);
			assertFalse(Piece.equals(piece1, piece2));
		}
		
		@Test
		public void testDifferentCoordinates(){
			Piece piece1 = new Piece(1, 2, WHITE, ANT);
			Piece piece2 = new Piece(4, 5, WHITE, ANT);
			assertFalse(Piece.equals(piece1, piece2));
		}
		
		@Test
		public void testIdenticalPieces(){
			Piece piece1 = new Piece(1, 2, WHITE, ANT);
			Piece piece2 = new Piece(1, 2, WHITE, ANT);
			assertTrue(Piece.equals(piece1, piece2));
		}
		
		@Test
		public void testSameInstance(){
			Piece piece = new Piece(1, 2, WHITE, ANT);
			assertTrue(Piece.equals(piece, piece));
		}
	}
}