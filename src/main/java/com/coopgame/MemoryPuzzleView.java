package com.coopgame;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MemoryPuzzleView extends BorderPane {

    private final MemoryPuzzleEngine engine = new MemoryPuzzleEngine();

    private final Label status = new Label();
    private final Label turnLabel = new Label();
    private final Button[][] grid = new Button[4][4];



    public MemoryPuzzleView() {
        GridPane board = new GridPane();
        board.setHgap(10);
        board.setVgap(10);
        board.setPadding(new Insets(20));

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                Button b = new Button();
                b.setMinSize(80, 100);
                int rr = r, cc = c;
                b.setOnAction(e -> {
                    engine.pick(rr, cc);
                    refresh();
                });
                grid[r][c] = b;
                board.add(b, c, r);
            }
        }

        Button newGameButton = new Button("New Game");
        newGameButton.setOnAction(e -> {
            engine.reset();
            refresh();
        });

        Button backButton = new Button("Back to Menu");
        backButton.setOnAction(e -> Main.showMainMenu());

        HBox controls = new HBox(10, newGameButton, backButton);
        controls.setPadding(new Insets(10));

        VBox bottom = new VBox(5, turnLabel, status, controls);
        bottom.setPadding(new Insets(10));

        setCenter(board);
        setBottom(bottom);

        refresh();
    }

    private void refresh() {
        turnLabel.setText("Current turn: Player " + (engine.isPlayerOneTurn() ? "1" : "2"));
        status.setText(engine.getStatus());

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                Button b = grid[r][c];

                if (engine.isMatched(r, c) || engine.isRevealed(r, c)) {
                    int rank = engine.getRank(r, c);
                    int suit = engine.getSuit(r, c);
                    b.setGraphic(createCardView(rank, suit));
                    b.setStyle("-fx-background-color: transparent;");
                } else {
                    // face-down / hidden card
                    b.setGraphic(null);
                    b.setStyle("-fx-background-color: darkgreen; -fx-border-color: black;");
                }
            }
        }
    }

    private ImageView createCardView(int rank, int suit) {
        String path = CardImages.pathFor(rank, suit);
        var url = getClass().getResource(path);

        if (url == null) {
            System.out.println("Missing card image for rank=" + rank +
                    ", suit=" + suit + " at path " + path);
            return new ImageView();
        }

        Image img = new Image(url.toExternalForm());
        ImageView iv = new ImageView(img);
        iv.setFitHeight(100);   // smaller than blackjack so it fits in grid
        iv.setPreserveRatio(true);
        return iv;
    }
}
