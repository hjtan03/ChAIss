package com.example.chaiss;

import java.util.List;

/**
 * Manages premove functionality for a chess game.
 * A premove is a move inputted by the player during the opponent's turn,
 * which executes automatically if it is legal once their turn starts.
 */
public class PremoveManager {
    private String premove; // Stores the premove as a concatenated "from" + "to" string (e.g., "e2e4")

    /**
     * Sets a premove using the source and destination squares.
     * @param from The starting square (e.g., "e2")
     * @param to The destination square (e.g., "e4")
     */
    public void setPremove(String from, String to) {
        this.premove = from + to;
    }

    /**
     * Retrieves the current premove.
     * @return The premove string (e.g., "e2e4"), or null if none is set.
     */
    public String getPremove() {
        return premove;
    }

    /**
     * Checks whether a premove is currently set.
     * @return true if a premove exists, false otherwise.
     */
    public boolean hasPremove() {
        return premove != null;
    }

    /**
     * Clears the currently stored premove.
     */
    public void clearPremove() {
        this.premove = null;
    }

    /**
     * Checks whether the stored premove is legal given the current list of legal moves.
     * @param legalMoves A list of all legal moves in UCI format (e.g., "e2e4", "g1f3")
     * @return true if the premove is a legal move, false otherwise.
     */
    public boolean isPremoveLegal(List<String> legalMoves) {
        if (premove == null) return false;
        return legalMoves.contains(premove);
    }
}
