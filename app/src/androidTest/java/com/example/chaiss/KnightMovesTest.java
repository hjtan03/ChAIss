package com.example.chaiss;

import org.junit.Before;
import org.junit.Test;
import com.example.chaiss.ChessEngine;
import static org.junit.Assert.assertArrayEquals;

public class KnightMovesTest {
    private ChessEngine chessEngine;

    @Before
    public void setUp() {
        chessEngine = new ChessEngine();
    }

    @Test
    public void testKnightMoves() {
        // Custom board with knight in center (e4)
        String knightFEN = "8/8/8/4N3/8/8/8/8 w - - 0 1";

        String[] expectedMoves = {
                "e5d7", "e5f7", "e5c6", "e5g6",
                "e5c4", "e5g4", "e5d3", "e5f3"
        };

        String[] allLegalMoves = chessEngine.getLegalMoves(knightFEN);
        String[] knightMoves = filterMovesBySquare(allLegalMoves, "e5");
        java.util.Arrays.sort(knightMoves);
        java.util.Arrays.sort(expectedMoves);
        assertArrayEquals(expectedMoves, knightMoves);
    }

    private String[] filterMovesBySquare(String[] allMoves, String square) {
        return java.util.Arrays.stream(allMoves)
                .filter(move -> move.startsWith(square))
                .toArray(String[]::new);
    }
}
