package com.example.chaiss;

public class MoveItem {
    private int moveNumber;
    private String player;  // "White" or "Black"
    private String notation; // e.g., "e2e4"

    public MoveItem(int moveNumber, String player, String notation) {
        this.moveNumber = moveNumber;
        this.player = player;
        this.notation = notation;
    }

    public int getMoveNumber() {
        return moveNumber;
    }

    public String getPlayer() {
        return player;
    }

    public String getNotation() {
        return notation;
    }
}
