package com.nedelco.delivery.ui;

import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

/**
 * SplashScreen — Typing Effect
 *
 * Secventa:
 *  1. Fundalul apare (fade in)
 *  2. "Nedelco's Food" se scrie litera cu litera
 *  3. Cursorul clipeste o secunda
 *  4. Subtitlul apare cu fade
 *  5. Loading bar se umple
 *  6. Totul dispare, se deschide aplicatia
 */
public class SplashScreen {

    private static final String BG      = "#082E28";
    private static final String TEAL    = "#0A7C6E";
    private static final String AMBER   = "#F59E0B";
    private static final String WHITE   = "#FAFAFA";
    private static final String TEXT    = "Nedelco's Food";

    public void show(Stage stage, Runnable onFinished) {

        // ── Layout principal ──────────────────────────────────────
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setPrefSize(640, 380);

        // ── Titlu cu typing effect ────────────────────────────────
        HBox titleRow = new HBox(0);
        titleRow.setAlignment(Pos.CENTER);

        Label titleLbl = new Label("");
        titleLbl.setStyle(
                "-fx-font-family: 'DM Sans', 'Nunito', 'Segoe UI', sans-serif;" +
                        "-fx-font-size: 54px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: " + WHITE + ";"
        );

        // Cursor care clipeste
        Label cursor = new Label("|");
        cursor.setStyle(
                "-fx-font-family: 'DM Sans', 'Nunito', 'Segoe UI', sans-serif;" +
                        "-fx-font-size: 54px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-text-fill: " + AMBER + ";"
        );

        titleRow.getChildren().addAll(titleLbl, cursor);

        // ── Subtitlu ──────────────────────────────────────────────
        Label subtitle = new Label("\uD83C\uDF54  Livrare rapida  |  Gustos garantat");
        subtitle.setStyle(
                "-fx-font-family: 'DM Sans', 'Nunito', 'Segoe UI', sans-serif;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: 500;" +
                        "-fx-text-fill: rgba(250,250,250,0.50);"
        );
        subtitle.setOpacity(0);

        // ── Loading bar ───────────────────────────────────────────
        StackPane barWrap = new StackPane();
        barWrap.setMaxWidth(300);
        barWrap.setAlignment(Pos.CENTER_LEFT);

        Rectangle barBg = new Rectangle(300, 3);
        barBg.setArcWidth(3); barBg.setArcHeight(3);
        barBg.setFill(Color.web(TEAL, 0.22));

        Rectangle barFill = new Rectangle(0, 3);
        barFill.setArcWidth(3); barFill.setArcHeight(3);
        barFill.setFill(Color.web(AMBER));
        StackPane.setAlignment(barFill, Pos.CENTER_LEFT);

        barWrap.getChildren().addAll(barBg, barFill);
        barWrap.setOpacity(0);

        // ── Linie decorativa sub titlu ────────────────────────────
        Rectangle divider = new Rectangle(0, 2);
        divider.setArcWidth(2); divider.setArcHeight(2);
        divider.setFill(Color.web(TEAL, 0.40));
        divider.setOpacity(0);

        root.getChildren().addAll(titleRow, divider, subtitle, barWrap);

        // ── Scene / Stage ─────────────────────────────────────────
        Scene scene = new Scene(root, 640, 380);
        scene.setFill(Color.web(BG));
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

        // ══════════════════════════════════════════════════════════
        //  ANIMATII
        // ══════════════════════════════════════════════════════════

        // 1. Typing: adauga cate o litera la fiecare 80ms
        Timeline typing = new Timeline();
        for (int i = 0; i <= TEXT.length(); i++) {
            final String partial = TEXT.substring(0, i);
            KeyFrame kf = new KeyFrame(
                    Duration.millis(i * 80),
                    e -> titleLbl.setText(partial)
            );
            typing.getKeyFrames().add(kf);
        }

        // 2. Cursor clipeste dupa typing
        Timeline cursorBlink = new Timeline(
                new KeyFrame(Duration.ZERO,     e -> cursor.setOpacity(1)),
                new KeyFrame(Duration.millis(500), e -> cursor.setOpacity(0)),
                new KeyFrame(Duration.millis(1000),e -> cursor.setOpacity(1))
        );
        cursorBlink.setCycleCount(3);
        cursorBlink.setOnFinished(e -> cursor.setOpacity(0)); // ascunde cursorul la final

        // 3. Linia decorativa creste
        Timeline dividerAnim = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(divider.widthProperty(), 0),
                        new KeyValue(divider.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(400),
                        new KeyValue(divider.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(divider.widthProperty(), 200, Interpolator.EASE_OUT))
        );

        // 4. Subtitlu apare
        FadeTransition subtitleFade = new FadeTransition(Duration.millis(500), subtitle);
        subtitleFade.setFromValue(0); subtitleFade.setToValue(1);

        // 5. Bara de loading apare si se umple
        FadeTransition barFadeIn = new FadeTransition(Duration.millis(300), barWrap);
        barFadeIn.setFromValue(0); barFadeIn.setToValue(1);

        Timeline barFill2 = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(barFill.widthProperty(), 0)),
                new KeyFrame(Duration.millis(1200),
                        new KeyValue(barFill.widthProperty(), 300, Interpolator.EASE_BOTH))
        );

        ParallelTransition barAnim = new ParallelTransition(barFadeIn, barFill2);

        // 6. Fade out final
        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), root);
        fadeOut.setFromValue(1); fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            stage.close();
            onFinished.run();
        });

        // ── Secventa completa ─────────────────────────────────────
        SequentialTransition seq = new SequentialTransition(
                typing,                                    // scrie textul
                new ParallelTransition(cursorBlink,        // clipeste cursorul
                        dividerAnim),       // + linia apare
                new ParallelTransition(subtitleFade,       // subtitlul apare
                        barAnim),           // + bara loading
                new PauseTransition(Duration.millis(600)), // pauza scurta
                fadeOut                                    // dispare
        );
        seq.play();
    }
}