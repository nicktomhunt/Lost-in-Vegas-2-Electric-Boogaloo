package com.coopgame;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class BlackJackView extends BorderPane {

    private final BlackJackEngine engine = new BlackJackEngine();

    private final Label p1Label = new Label();
    private final Label p2Label = new Label();
    private final Label dealerLabel = new Label();
    private final Label statusLabel = new Label();

    private final HBox p1CardsBox = new HBox(5);
    private final HBox p2CardsBox = new HBox(5);
    private final HBox dealerCardsBox = new HBox(5);

    public BlackJackView() {
        Button hitButton = new Button("Hit");
        Button standButton = new Button("Stand");
        Button newGameButton = new Button("New Game");
        Button backButton = new Button("Back to Menu");

        VBox center = new VBox(10,
                new Label("Dealer:"),
                dealerCardsBox,
                dealerLabel,
                new Label("Player 1:"),
                p1CardsBox,
                p1Label,
                new Label("Player 2:"),
                p2CardsBox,
                p2Label,
                statusLabel
        );
        center.setPadding(new Insets(10));

        HBox buttons = new HBox(10, hitButton, standButton, newGameButton, backButton);
        buttons.setPadding(new Insets(10));

        setCenter(center);
        setBottom(buttons);

        newGameButton.setOnAction(e -> {
            engine.startNewGame();
            refresh();
        });

        hitButton.setOnAction(e -> {
            switch (engine.getState()) {
                case PLAYER1_TURN -> engine.player1Hit();
                case PLAYER2_TURN -> engine.player2Hit();
                default -> { /* ignore if dealer/finished */ }
            }
            refresh();
        });

        standButton.setOnAction(e -> {
            switch (engine.getState()) {
                case PLAYER1_TURN -> engine.player1Stand();
                case PLAYER2_TURN -> engine.player2Stand();
                default -> { /* ignore */ }
            }
            refresh();
        });

        backButton.setOnAction(e -> {
            Main.showMainMenu();
        });

        engine.startNewGame();
        refresh();
    }

    private void refresh() {
        p1Label.setText("P1 total: " + engine.getP1Total());
        p2Label.setText("P2 total: " + engine.getP2Total());
        dealerLabel.setText("Dealer total: " + engine.getDealerTotal());
        statusLabel.setText(engine.getLastMessage());

        p1CardsBox.getChildren().clear();
        p2CardsBox.getChildren().clear();
        dealerCardsBox.getChildren().clear();

        int[] p1Nums = engine.getP1CardNums();
        int[] p1Suits = engine.getP1CardSuits();
        int[] p2Nums = engine.getP2CardNums();
        int[] p2Suits = engine.getP2CardSuits();
        int[] dNums  = engine.getDealerCardNums();
        int[] dSuits = engine.getDealerCardSuits();

        for (int i = 1; i < p1Nums.length; i++) {
            if (p1Nums[i] == 0) continue;
            p1CardsBox.getChildren().add(createCardView(p1Nums[i], p1Suits[i]));
        }
        for (int i = 1; i < p2Nums.length; i++) {
            if (p2Nums[i] == 0) continue;
            p2CardsBox.getChildren().add(createCardView(p2Nums[i], p2Suits[i]));
        }
        for (int i = 1; i < dNums.length; i++) {
            if (dNums[i] == 0) continue;
            dealerCardsBox.getChildren().add(createCardView(dNums[i], dSuits[i]));
        }
    }

    private ImageView createCardView(int rank, int suit) {
        String path = CardImages.pathFor(rank, suit);
        var url = getClass().getResource(path);

        // Safety so a missing file doesn’t crash the game
        if (url == null) {
            System.out.println("Missing card image for rank=" + rank +
                    ", suit=" + suit + " at path " + path);
            return new ImageView();
        }

        Image img = new Image(url.toExternalForm());
        ImageView iv = new ImageView(img);
        iv.setFitHeight(120);
        iv.setPreserveRatio(true);
        return iv;
    }
}
