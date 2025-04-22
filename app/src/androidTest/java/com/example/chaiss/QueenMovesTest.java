package com.example.chaiss;

import org.junit.Before;
import org.junit.Test;
import com.example.chaiss.ChessEngine;
import static org.junit.Assert.assertArrayEquals;

public class QueenMovesTest {
    private ChessEngine chessEngine;

    @Before
    public void setUp() {
        chessEngine = new ChessEngine();
    }

    @Test
    public void testQueenMoves() {
        // Custom board with Queen in center
        String queenFEN = "8/8/8/3Q4/8/8/8/8 w - - 0 1";

        String[] expectedMoves = {
                "d5d6", "d5d7", "d5d8", // vertical up
                "d5d4", "d5d3", "d5d2", "d5d1", // vertical down
                "d5c5", "d5b5", "d5a5", // horizontal left
                "d5e5", "d5f5", "d5g5", "d5h5", // horizontal right
                "d5e6", "d5f7", "d5g8", // diagonal up-right
                "d5c6", "d5b7", "d5a8", // diagonal up-left
                "d5c4", "d5b3", "d5a2", // diagonal down-left
                "d5e4", "d5f3", "d5g2", "d5h1" // diagonal down-right
        };

        String[] allLegalMoves = chessEngine.getLegalMoves(queenFEN);
        String[] queenMoves = filterMovesBySquare(allLegalMoves, "d5");
        java.util.Arrays.sort(queenMoves);
        java.util.Arrays.sort(expectedMoves);
        assertArrayEquals(expectedMoves, queenMoves);
    }

    private String[] filterMovesBySquare(String[] allMoves, String square) {
        return java.util.Arrays.stream(allMoves)
                .filter(move -> move.startsWith(square))
                .toArray(String[]::new);
    }
}
