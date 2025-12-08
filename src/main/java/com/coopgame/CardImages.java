package com.coopgame;

public class CardImages {

    public static String pathFor(int rank, int suit) {
        // rank: 1...13, suit: 1=spade, 2=heart, 3=club, 4=diamond

        String rankPart = switch (rank) {
            case 1 -> "A";
            case 11 -> "J";
            case 12 -> "Q";
            case 13 -> "K";
            default -> String.valueOf(rank);
        };

        String suitPart = switch (suit) {
            case 1 -> "S";
            case 2 -> "H";
            case 3 -> "C";
            case 4 -> "D";
            default -> "X";
        };

        return "/cards/" + rankPart + suitPart + ".png";
    }
}
