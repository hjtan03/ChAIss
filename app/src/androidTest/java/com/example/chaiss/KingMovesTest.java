package com.example.chaiss;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;

public class KingMovesTest {
    private ChessEngine chessEngine;

    @Before
    public void setUp() {
        chessEngine = new ChessEngine();
    }

    @Test
    public void testKingMoves() {
        // King in the center of the board at e4
        String kingFEN = "8/8/8/4K3/8/8/8/8 w - - 0 1";

        String[] expectedMoves = {
                "e5d6", "e5e6", "e5f6", // upward
                "e5d5",        "e5f5", // sideways
                "e5d4", "e5e4", "e5f4"  // downward
        };

        String[] allLegalMoves = chessEngine.getLegalMoves(kingFEN);
        String[] kingMoves = filterMovesBySquare(allLegalMoves, "e5");
        java.util.Arrays.sort(kingMoves);
        java.util.Arrays.sort(expectedMoves);
        assertArrayEquals(expectedMoves, kingMoves);
    }

    private String[] filterMovesBySquare(String[] allMoves, String square) {
        return java.util.Arrays.stream(allMoves)
                .filter(move -> move.startsWith(square))
                .toArray(String[]::new);
    }
}
