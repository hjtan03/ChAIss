package com.example.chaiss;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;

public class BishopMovesTest {
    private ChessEngine chessEngine;

    @Before
    public void setUp() {
        chessEngine = new ChessEngine();
    }

    @Test
    public void testBishopMoves() {
        // Bishop in the center of the board at d5
        String bishopFEN = "8/8/8/3B4/8/8/8/8 w - - 0 1";

        String[] expectedMoves = {
                "d5e6", "d5f7", "d5g8",     // diagonal up-right
                "d5c6", "d5b7", "d5a8",     // diagonal up-left
                "d5e4", "d5f3", "d5g2", "d5h1", // diagonal down-right
                "d5c4", "d5b3", "d5a2"      // diagonal down-left
        };

        String[] allLegalMoves = chessEngine.getLegalMoves(bishopFEN);
        String[] bishopMoves = filterMovesBySquare(allLegalMoves, "d5");
        java.util.Arrays.sort(bishopMoves);
        java.util.Arrays.sort(expectedMoves);
        assertArrayEquals(expectedMoves, bishopMoves);
    }

    private String[] filterMovesBySquare(String[] allMoves, String square) {
        return java.util.Arrays.stream(allMoves)
                .filter(move -> move.startsWith(square))
                .toArray(String[]::new);
    }
}
