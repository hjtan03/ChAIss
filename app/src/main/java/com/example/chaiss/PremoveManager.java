package com.example.chaiss;

import java.util.List;

public class PremoveManager {
    private String premove;

    public void setPremove(String from, String to) {
        this.premove = from + to;
    }

    public String getPremove() {
        return premove;
    }

    public boolean hasPremove() {
        return premove != null;
    }

    public void clearPremove() {
        this.premove = null;
    }

    public boolean isPremoveLegal(List<String> legalMoves) {
        if (premove == null) return false;
        return legalMoves.contains(premove);
    }
}
