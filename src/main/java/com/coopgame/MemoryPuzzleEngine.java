package com.coopgame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryPuzzleEngine {

    private static final int ROWS = 4;
    private static final int COLS = 4;

    private boolean pendingHide = false;
    private int h1r, h1c, h2r, h2c;

    // For each cell, which card (rank/suit) is there
    private final int[][] cardRank = new int[ROWS][COLS];
    private final int[][] cardSuit = new int[ROWS][COLS];

    private final boolean[][] revealed = new boolean[ROWS][COLS];
    private final boolean[][] matched  = new boolean[ROWS][COLS];

    // selection state
    private int currentlyRevealed = 0;
    private int r1, c1, r2, c2;

    private boolean playerOneTurn = true;
    private String status = "";

    public MemoryPuzzleEngine() {
        reset();
    }

    public void reset() {
        // Choose 8 card faces (rank/suit pairs) to use as pairs.
        int[] ranks = {1, 13, 10, 7, 5, 2, 9, 3};
        int[] suits = {1, 1, 2, 2, 3, 3, 4, 4};

        // Build a list of pair indices
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < ranks.length; i++) {
            indices.add(i);
            indices.add(i);
        }
        Collections.shuffle(indices);

        // Assign shuffled pairs to the grid
        int idx = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                int pairIndex = indices.get(idx++);
                cardRank[r][c] = ranks[pairIndex];
                cardSuit[r][c] = suits[pairIndex];
                revealed[r][c] = false;
                matched[r][c] = false;
            }
        }

        currentlyRevealed = 0;
        playerOneTurn = true;
        status = "Player 1: pick a card.";
    }

    // For the UI

    public boolean isRevealed(int r, int c) { return revealed[r][c]; }
    public boolean isMatched(int r, int c)  { return matched[r][c]; }
    public int getRank(int r, int c)        { return cardRank[r][c]; }
    public int getSuit(int r, int c)        { return cardSuit[r][c]; }
    public boolean isPlayerOneTurn()        { return playerOneTurn; }
    public String getStatus()               { return status; }

    public void pick(int r, int c) {
        // If there is a previous mismatched pair still showing,
        // hide it first when the next card is selected.
        if (currentlyRevealed == 0 && pendingHide) {
            revealed[h1r][h1c] = false;
            revealed[h2r][h2c] = false;
            pendingHide = false;
        }

        if (matched[r][c] || revealed[r][c]) return; // ignore clicks on shown/matched cards

        if (currentlyRevealed == 0) {
            // First card of the pair
            r1 = r; c1 = c;
            revealed[r][c] = true;
            currentlyRevealed = 1;
            status = "Player " + (playerOneTurn ? "1" : "2") + ": pick another card.";
        } else {
            // Second card of the pair
            r2 = r; c2 = c;
            revealed[r][c] = true;
            currentlyRevealed = 2;

            if (cardRank[r1][c1] == cardRank[r2][c2]
                    && cardSuit[r1][c1] == cardSuit[r2][c2]) {
                matched[r1][c1] = matched[r2][c2] = true;

                if (allMatched()) {
                    status = "Match! All pairs found – you solved it!";
                } else {
                    status = "Match! Player " + (playerOneTurn ? "1" : "2") + " goes again.";
                }
                // No pending hide – they stay revealed as matched
                pendingHide = false;
            } else {
                // Not a match: leave them revealed FOR NOW,
                // but remember to hide them on the next pick.
                h1r = r1; h1c = c1;
                h2r = r2; h2c = c2;
                pendingHide = true;

                playerOneTurn = !playerOneTurn;
                status = "Not a match. Player " + (playerOneTurn ? "1" : "2") + ": pick a card.";
            }
            currentlyRevealed = 0;
        }
    }

    private boolean allMatched() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (!matched[r][c]) return false;
            }
        }
        return true;
    }
}
