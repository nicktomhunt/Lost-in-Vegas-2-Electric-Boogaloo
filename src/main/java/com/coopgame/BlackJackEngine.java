package com.coopgame;

import java.util.Random;

public class BlackJackEngine {

    private final Random random = new Random();

    private final int[] p1CardNum   = new int[6];
    private final int[] p1CardValue = new int[6];
    private final int[] p1CardSuit  = new int[6];
    private int p1Has = 0;
    private int p1TotalValue = 0;

    private final int[] p2CardNum   = new int[6];
    private final int[] p2CardValue = new int[6];
    private final int[] p2CardSuit  = new int[6];
    private int p2Has = 0;
    private int p2TotalValue = 0;

    private final int[] dealerCardNum   = new int[6];
    private final int[] dealerCardValue = new int[6];
    private final int[] dealerCardSuit  = new int[6];
    private int dealerHas = 0;
    private int dealerTotalValue = 0;

    private boolean p1Done;
    private boolean p2Done;

    public enum State {
        PLAYER1_TURN,
        PLAYER2_TURN,
        DEALER_TURN,
        FINISHED
    }

    private State state = State.PLAYER1_TURN;
    private String lastMessage = "";


    public void startNewGame() {
        // reset all fields
        for (int i = 0; i < 6; i++) {
            p1CardNum[i] = p1CardValue[i] = p1CardSuit[i] = 0;
            p2CardNum[i] = p2CardValue[i] = p2CardSuit[i] = 0;
            dealerCardNum[i] = dealerCardValue[i] = dealerCardSuit[i] = 0;
        }

        p1Has = p2Has = dealerHas = 0;
        p1TotalValue = p2TotalValue = dealerTotalValue = 0;
        p1Done = p2Done = false;

        state = State.PLAYER1_TURN;
        lastMessage = "";

        // Initial deal: dealer 2, P1 2, P2 2
        dealerDraw();
        dealerDraw();
        playerDraw(1);
        playerDraw(1);
        playerDraw(2);
        playerDraw(2);

        boolean p1Natural = (p1TotalValue == 21 && p1Has == 2);
        boolean p2Natural = (p2TotalValue == 21 && p2Has == 2);

        if (!p1Natural && !p2Natural) {
            state = State.PLAYER1_TURN;
            lastMessage = "Player 1: Hit or Stand?";
            return;
        }

        if (p1Natural && p2Natural) {
            p1Done = p2Done = true;
            state = State.DEALER_TURN;
            lastMessage = "Both players blackjack! Dealer's turn.";
            startDealerTurn();
            return;
        }

        if (p1Natural) {
            p1Done = true;
            state = State.PLAYER2_TURN;
            lastMessage = "Player 1 blackjack! Player 2: Hit or Stand?";
            return;
        }

        if (p2Natural) {
            p2Done = true;
            state = State.PLAYER1_TURN;
            lastMessage = "Player 2 blackjack! Player 1: Hit or Stand?";
        }
    }

    // Player 1 actions

    public void player1Hit() {
        if (state != State.PLAYER1_TURN) return;

        playerDraw(1);

        if (p1TotalValue > 21 || p1Has == 5) {
            p1Done = true;
            state = State.PLAYER2_TURN;
            lastMessage = (p1TotalValue > 21)
                    ? "Player 1 busts. Player 2: Hit or Stand?"
                    : "Player 1 stands with 5 cards. Player 2: Hit or Stand?";
        } else {
            lastMessage = "Player 1: Hit or Stand?";
        }
    }

    public void player1Stand() {
        if (state != State.PLAYER1_TURN) return;

        p1Done = true;
        state = State.PLAYER2_TURN;
        lastMessage = "Player 1 stands. Player 2: Hit or Stand?";
    }

    // Player 2 actions

    public void player2Hit() {
        if (state != State.PLAYER2_TURN) return;

        playerDraw(2);

        if (p2TotalValue > 21 || p2Has == 5) {
            p2Done = true;
            startDealerTurn();
        } else {
            lastMessage = "Player 2: Hit or Stand?";
        }
    }

    public void player2Stand() {
        if (state != State.PLAYER2_TURN) return;

        p2Done = true;
        startDealerTurn();
    }



    private void startDealerTurn() {
        state = State.DEALER_TURN;

        // Dealer hits while:
        // - dealer < 17 AND
        // - at least one player has not busted AND
        // - dealer has fewer than 5 cards
        while (dealerTotalValue < 17 &&
                (p1TotalValue <= 21 || p2TotalValue <= 21) &&
                dealerHas < 5) {
            dealerDraw();
        }

        decideResult();
        state = State.FINISHED;
    }

    private void decideResult() {
        StringBuilder sb = new StringBuilder();

        sb.append(resultForPlayer("P1", p1TotalValue, dealerTotalValue))
                .append("  ")
                .append(resultForPlayer("P2", p2TotalValue, dealerTotalValue));

        lastMessage = sb.toString();
    }

    private String resultForPlayer(String label, int playerTotal, int dealerTotal) {
        if (playerTotal > 21) return label + " busts (loses).";
        if (dealerTotal > 21) return label + " wins (dealer busts).";
        if (playerTotal > dealerTotal) return label + " wins.";
        if (playerTotal < dealerTotal) return label + " loses.";
        return label + " draws.";
    }


    private void playerDraw(int playerIndex) {
        int pickedNum = random.nextInt(13) + 1;
        int pickedSuit = random.nextInt(4) + 1;
        int value = cardValueFromNumber(pickedNum);

        if (playerIndex == 1) {
            p1Has++;
            p1CardNum[p1Has] = pickedNum;
            p1CardSuit[p1Has] = pickedSuit;
            p1CardValue[p1Has] = value;
            recalcP1Total();
        } else {
            p2Has++;
            p2CardNum[p2Has] = pickedNum;
            p2CardSuit[p2Has] = pickedSuit;
            p2CardValue[p2Has] = value;
            recalcP2Total();
        }
    }

    private void dealerDraw() {
        dealerHas++;

        int pickedNum = random.nextInt(13) + 1;
        int pickedSuit = random.nextInt(4) + 1;

        dealerCardNum[dealerHas] = pickedNum;
        dealerCardSuit[dealerHas] = pickedSuit;
        dealerCardValue[dealerHas] = cardValueFromNumber(pickedNum);

        recalcDealerTotal();
    }

    private int cardValueFromNumber(int number) {
        if (number == 1) return 11;      // Ace
        if (number > 10) return 10;      // J, Q, K
        return number;
    }

    private void recalcP1Total() {
        p1TotalValue = 0;
        for (int i = 1; i <= 5; i++) p1TotalValue += p1CardValue[i];

        if (p1TotalValue > 21) adjustAceValues(p1CardNum, p1CardValue);
        p1TotalValue = 0;
        for (int i = 1; i <= 5; i++) p1TotalValue += p1CardValue[i];
    }

    private void recalcP2Total() {
        p2TotalValue = 0;
        for (int i = 1; i <= 5; i++) p2TotalValue += p2CardValue[i];

        if (p2TotalValue > 21) adjustAceValues(p2CardNum, p2CardValue);
        p2TotalValue = 0;
        for (int i = 1; i <= 5; i++) p2TotalValue += p2CardValue[i];
    }

    private void recalcDealerTotal() {
        dealerTotalValue = 0;
        for (int i = 1; i <= 5; i++) dealerTotalValue += dealerCardValue[i];

        if (dealerTotalValue > 21) adjustAceValues(dealerCardNum, dealerCardValue);
        dealerTotalValue = 0;
        for (int i = 1; i <= 5; i++) dealerTotalValue += dealerCardValue[i];
    }

    private void adjustAceValues(int[] nums, int[] vals) {
        for (int i = 1; i < 6; i++) {
            if (nums[i] == 1 && vals[i] == 11) {
                vals[i] = 1;
            }
        }
    }


    public int getP1Total()    { return p1TotalValue; }
    public int getP2Total()    { return p2TotalValue; }
    public int getDealerTotal(){ return dealerTotalValue; }

    public int[] getP1CardNums()   { return p1CardNum.clone(); }
    public int[] getP1CardSuits()  { return p1CardSuit.clone(); }
    public int[] getP2CardNums()   { return p2CardNum.clone(); }
    public int[] getP2CardSuits()  { return p2CardSuit.clone(); }
    public int[] getDealerCardNums()  { return dealerCardNum.clone(); }
    public int[] getDealerCardSuits() { return dealerCardSuit.clone(); }

    public State getState()        { return state; }
    public String getLastMessage() { return lastMessage; }
}
