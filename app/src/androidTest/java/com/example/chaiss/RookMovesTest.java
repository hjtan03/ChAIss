package com.example.chaiss;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import java.util.Arrays;

public class RookMovesTest {
    private ChessEngine chessEngine;

    @Before
    public void setUp() {
        chessEngine = new ChessEngine();
    }

    @Test
    public void testRookUnblockedMoves() {

        String customFEN = "8/8/8/8/8/8/8/R7 w - - 0 1";


        String[] expectedMoves = {
                // Horizontal moves along the 1st rank
                "a1b1", "a1c1", "a1d1", "a1e1", "a1f1", "a1g1", "a1h1",
                // Vertical moves along the a-file
                "a1a2", "a1a3", "a1a4", "a1a5", "a1a6", "a1a7", "a1a8"
        };

        // Get all legal moves
        String[] allLegalMoves = chessEngine.getLegalMoves(customFEN);

        // Filter moves related to the rook on a1
        String[] rookMoves = filterMovesBySquare(allLegalMoves, "a1");


        Arrays.sort(expectedMoves);
        Arrays.sort(rookMoves);

        // Assert that the filtered moves match the expected rook moves
        assertArrayEquals(expectedMoves, rookMoves);
    }


    private String[] filterMovesBySquare(String[] allMoves, String square) {
        return Arrays.stream(allMoves)
                .filter(move -> move.startsWith(square))
                .toArray(String[]::new);
    }
}
