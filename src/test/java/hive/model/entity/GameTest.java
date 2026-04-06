package hive.model.entity;

import hive.model.Hive;
import hive.model.Piece;
import hive.model.enums.Animal;
import hive.model.enums.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static hive.client.view.console.Logger.log;
import static hive.commons.Config.STARTING_INVENTORY;
import static hive.commons.Constants.*;
import static hive.model.enums.Animal.*;
import static hive.model.enums.Color.BLACK;
import static hive.model.enums.Color.WHITE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GameTest {
	
	private Game game;
	
	@BeforeEach
	void setUp(){
		game = new Game();
	}
	
	@Nested
	class CreatePlayerTests {
		@Test
		void shouldCreatePlayerWithValidNicknameAndColor(){
			String validNickname = "Player1";
			Color validColor = BLACK;
			
			game.createPlayer(validNickname, validColor);
			
			assertNotNull(game.getPlayer(validColor));
			assertEquals(validNickname, game.getPlayer(validColor).getNickname());
			assertEquals(validColor, game.getPlayer(validColor).getColor());
		}
		
		@ParameterizedTest
		@ValueSource(strings = {"", ".", " ", "Gigi Project"})
		void shouldThrowExceptionForInvalidNickname(String invalidNickname){
			assertThrows(RuntimeException.class, () -> game.createPlayer(invalidNickname, BLACK));
		}
		
		@Test
		void shouldThrowExceptionWhenColorAlreadyExists(){
			String firstNickname = "Player1";
			String secondNickname = "Player2";
			Color validColor = BLACK;
			
			game.createPlayer(firstNickname, validColor);
			
			assertThrows(RuntimeException.class, () -> game.createPlayer(secondNickname, validColor));
		}
		
		@Test
		void shouldThrowExceptionWhenNicknameAlreadyExists(){
			String firstNickname = "Player1";
			String secondNickname = "Player1";
			
			game.createPlayer(firstNickname, BLACK);
			
			assertThrows(RuntimeException.class, () -> game.createPlayer(secondNickname, WHITE));
		}
		
		@Test
		void shouldResetInventoryWhenPlayerIsCreated(){
			String validNickname = "Player1";
			Color validColor = Color.BLACK;
			
			game.createPlayer(validNickname, validColor);
			List<Animal> inventory = game.getPlayer(validColor).getInventory();
			
			log("The inventory is: ", inventory);
			assertEquals(STARTING_INVENTORY, inventory);
		}
	}
	
	@Nested
	class UpdateStatusTests {
		private Hive mockHive;
		
		@BeforeEach
		void setUp(){
			mockHive = mock(Hive.class);
			game.setHive(mockHive);
			game.createPlayer("TT", BLACK);
			game.createPlayer("TTT", WHITE);
		}
		
		@ParameterizedTest
		@ValueSource(ints = {0, 1, 2, 9, -1})
		void updateStatusTest(int i){
			when(mockHive.whoWon()).thenReturn(-1);
			
			assertEquals(CREATING, game.getStatus());
			
			game.updateStatus();
			assertEquals(ACTIVE, game.getStatus());
			
			when(mockHive.whoWon()).thenReturn(i);
			game.updateStatus();
			
			if(i == -1){
				game.setSkipCounter(10);
				game.updateStatus();
				assertEquals(DRAW, game.getStatus());
				
				game.setSkipCounter(1);
				game.updateStatus();
				assertEquals(ACTIVE, game.getStatus());
			}else{
				if(i == 0)
					assertEquals(WHITE_WON, game.getStatus());
				else if(i == 1)
					assertEquals(BLACK_WON, game.getStatus());
				else
					assertEquals(DRAW, game.getStatus());
			}
		}
	}
	
	@Nested
	class PutPieceTests {
		
		@BeforeEach
		void setUp(){
			Hive mockHive = new Hive();
			game.setHive(mockHive);
			game.createPlayer("Black", BLACK);
			game.createPlayer("White", WHITE);
		}
		
		@Nested
		class ExceptionTests {
			@Test
			void coordinatesAreDuplicated(){
				// Arrange
				int[] coordinates = {0, 0};
				game.putAPiece(coordinates, QUEEN, WHITE);
				game.nextTurn(false);
				
				// Act & Assert
				Exception exception = assertThrows(RuntimeException.class, () -> game.putAPiece(coordinates, ANT, WHITE));
				
				assertEquals(INVALID_ACTION, exception.getMessage());
			}
			
			@Test
			void coordinatesInvalid_1(){
				// Arrange
				int[] coordinates1 = {0, 0};
				int[] coordinates2 = {10, 5};
				game.putAPiece(coordinates1, QUEEN, WHITE);
				game.nextTurn(false);
				
				// Act & Assert
				Exception exception = assertThrows(RuntimeException.class, () -> game.putAPiece(coordinates2, ANT, WHITE));
				
				assertEquals(INVALID_ACTION, exception.getMessage());
			}
			
			@Test
			void coordinatesInvalid_2(){
				// Arrange
				int[] coordinates1 = {0, 0};
				int[] coordinates2 = {0, 1};
				int[] coordinates3 = {0, 2};
				game.putAPiece(coordinates1, QUEEN, WHITE);
				game.putAPiece(coordinates2, ANT, WHITE);
				game.nextTurn(false);
				
				// Act & Assert
				Exception exception = assertThrows(RuntimeException.class, () -> game.putAPiece(coordinates3, ANT, BLACK));
				
				assertEquals(INVALID_ACTION, exception.getMessage());
			}
			
			@Test
			void animalIsNotInInventory(){
				// Arrange
				int[] coordinates = {0, 0};
				Color color = BLACK;
				
				// Simulate the player inventory without the specified animal
				game.getPlayer(color).getInventory().clear();
				
				// Act & Assert
				Exception exception = assertThrows(RuntimeException.class, () -> game.putAPiece(coordinates, GRASSHOPPER, color));
				assertEquals(INVALID_ACTION, exception.getMessage());
			}
			
			@ParameterizedTest
			@ValueSource(ints = {3, 4, 5})
			void queenTooLate(int turns){
				// Arrange
				int[] coordinates1 = {0, 2};
				int[] coordinates2 = {0, 1};
				
				game.putAPiece(coordinates1, ANT, BLACK);
				
				for(int c = 0; c < turns * 2; c++)
					game.nextTurn(false);
				
				// Act & Assert
				Exception exception = assertThrows(RuntimeException.class, () ->
					game.putAPiece(coordinates2, GRASSHOPPER, BLACK));
				assertEquals(INVALID_ACTION, exception.getMessage());
				
				assertDoesNotThrow(() -> game.putAPiece(coordinates2, QUEEN, BLACK));
			}
		}
		
		@Test
		void insertTest1(){
			// Arrange
			int[] coordinates = {0, 0};
			game.putAPiece(coordinates, QUEEN, WHITE);
			
			Piece piece = game.getHive().getPiece(0, 0, 0);
			assertNotNull(piece);
			assertEquals(WHITE, piece.getColor());
			assertEquals(QUEEN, piece.getAnimal());
			assertFalse(game.getPlayer(WHITE).hasAQueen());
		}
		
		@Test
		void insertTest2(){
			// Arrange
			int[] coordinates_1 = {0, 0};
			int[] coordinates_2 = {0, 1};
			game.putAPiece(coordinates_1, QUEEN, WHITE);
			game.putAPiece(coordinates_2, QUEEN, BLACK);
			
			Piece piece_1 = game.getHive().getPiece(0, 0, 0);
			Piece piece_2 = game.getHive().getPiece(0, 1, 0);
			assertNotNull(piece_1);
			assertEquals(WHITE, piece_1.getColor());
			assertEquals(QUEEN, piece_1.getAnimal());
			assertFalse(game.getPlayer(WHITE).hasAQueen());
			assertNotNull(piece_2);
			assertEquals(BLACK, piece_2.getColor());
			assertEquals(QUEEN, piece_2.getAnimal());
			assertFalse(game.getPlayer(BLACK).hasAQueen());
		}
	}
	
	@Nested
	class MovePieceTests {
		
		@BeforeEach
		void setUp(){
			Hive mockHive = new Hive();
			game.setHive(mockHive);
			game.createPlayer("Black", BLACK);
			game.createPlayer("White", WHITE);
		}
		
		@Nested
		class ExceptionTest {
			@Test
			void noPieceToMove(){
				int[] start = {0, 0, 0};
				int[] end = {0, 1, 0};
				
				assertThrows(RuntimeException.class, () -> game.moveAPiece(start, end, WHITE));
			}
			
			@Test
			void wrongColorToMove(){
				int[] start = {0, 0, 0};
				int[] end = {0, 1, 0};
				game.setHive("aaa");
				
				assertThrows(RuntimeException.class, () -> game.moveAPiece(start, end, WHITE));
			}
			
			@Test
			void occupiedSpot(){
				int[] start = {0, 0, 0};
				int[] end = {1, 0, 0};
				game.setHive("aaa");
				
				assertThrows(RuntimeException.class, () -> game.moveAPiece(start, end, BLACK));
			}
			
			@Test
			void moveBeforePlacingQueen(){
				int[] start = {0, 0, 0};
				int[] end = {0, 1, 0};
				game.setHive("aaa");
				
				assertThrows(RuntimeException.class, () -> game.moveAPiece(start, end, BLACK));
			}
		}
		
		@Test
		void movingTest1(){
			int[] start = {0, 0, 0};
			int[] end = {0, 1, 0};
			game.getPlayer(BLACK).removeFromInventory(Q);
			game.setHive("aaa");
			
			game.moveAPiece(start, end, BLACK);
			assertEquals(" aa/a  ", game.getHive().toString());
		}
	}
	
	@Nested
	class NextTurnTests {
		@Test
		void nextTurnTest_1(){
			game.setTurn(BLACK);
			game.setTurnCounter(1);
			
			game.nextTurn(false);
			
			Color turn = Color.getById(game.getTurn());
			int counter = game.getTurnCounter();
			int passCounter = game.getSkipCounter();
			
			assertEquals(WHITE, turn);
			assertEquals(2, counter);
			assertEquals(0, passCounter);
		}
		
		@Test
		void nextTurnTest_2(){
			game.setTurn(BLACK);
			game.setTurnCounter(1);
			
			game.nextTurn(true);
			game.nextTurn(true);
			game.nextTurn(true);
			
			Color turn = Color.getById(game.getTurn());
			int counter = game.getTurnCounter();
			int passCounter = game.getSkipCounter();
			
			assertEquals(WHITE, turn);
			assertEquals(3, counter);
			assertEquals(3, passCounter);
		}
	}
}