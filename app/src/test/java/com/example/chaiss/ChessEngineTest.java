import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;

public class ChessEngineTest {
    private ChessEngine chessEngine;

    @Before
    public void setUp() {
        chessEngine = new ChessEngine();
    }

    @Test
    public void testPawnMoves() {
        // Initialize the board
        String initialFEN = chessEngine.createBoard();

        // Position: pawns in their initial positions
        // Testing pawn moves from e2 (start position for the white pawn)
        String square = "e2";
        String[] expectedMoves = {"e3", "e4"}; // The two possible initial moves for a pawn

        // Get the legal moves for the pawn
        String[] actualMoves = chessEngine.getLegalMoves(initialFEN, square);

        // Assert that the legal moves match the expected moves
        assertArrayEquals(expectedMoves, actualMoves);
    }
}
