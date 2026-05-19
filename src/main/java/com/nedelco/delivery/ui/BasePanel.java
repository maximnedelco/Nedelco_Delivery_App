package com.nedelco.delivery.ui;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public abstract class BasePanel {

    public abstract String getTitle();
    public abstract Node build();

    // ── Butoane ──────────────────────────────────────────────────

    protected Button primaryBtn(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("primary-btn");
        addButtonRipple(btn);
        return btn;
    }

    protected Button dangerBtn(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("danger-btn");
        return btn;
    }

    protected Button secondaryBtn(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("secondary-btn");
        return btn;
    }

    /** Micro-interacțiune: scalare ușoară la hover */
    private void addButtonRipple(Button btn) {
        btn.setOnMouseEntered(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(120), btn);
            s.setToX(1.03); s.setToY(1.03);
            s.play();
        });
        btn.setOnMouseExited(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(120), btn);
            s.setToX(1.0); s.setToY(1.0);
            s.play();
        });
    }

    // ── Search field ─────────────────────────────────────────────

    protected TextField searchField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText("🔍   " + prompt);
        tf.setPrefWidth(300);
        tf.getStyleClass().add("text-field");
        return tf;
    }

    // ── Card ─────────────────────────────────────────────────────

    protected VBox card(String title) {
        VBox card = new VBox(14);
        card.getStyleClass().add("card");

        if (title != null && !title.isEmpty()) {
            HBox titleRow = new HBox(10);
            titleRow.setAlignment(Pos.CENTER_LEFT);

            Rectangle bar = new Rectangle(4, 20);
            bar.setFill(Color.web(MainWindow.ACCENT));
            bar.setArcWidth(4); bar.setArcHeight(4);

            Label lbl = new Label(title);
            lbl.setStyle(
                    "-fx-font-size: 15px; -fx-font-weight: bold;" +
                            "-fx-text-fill: " + MainWindow.TEXT_DARK + ";" +
                            "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
            );
            titleRow.getChildren().addAll(bar, lbl);
            card.getChildren().add(titleRow);
        }

        // Animație fadeIn la construire
        card.setOpacity(0);
        card.setTranslateY(10);
        Timeline anim = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(card.opacityProperty(), 0),
                        new KeyValue(card.translateYProperty(), 10)),
                new KeyFrame(Duration.millis(380),
                        new KeyValue(card.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(card.translateYProperty(), 0, Interpolator.SPLINE(0.25, 0.46, 0.45, 0.94)))
        );
        anim.play();

        return card;
    }

    protected Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle(
                "-fx-font-size: 17px; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + MainWindow.TEXT_DARK + ";" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        return l;
    }

    // ── Tabel stilizat ───────────────────────────────────────────

    protected <T> TableView<T> styledTable() {
        TableView<T> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
        return table;
    }

    protected <T> TableColumn<T, String> col(String header, int minW) {
        TableColumn<T, String> col = new TableColumn<>(header);
        col.setMinWidth(minW);
        col.setStyle("-fx-alignment: CENTER-LEFT;");
        return col;
    }

    // ── Alerte ───────────────────────────────────────────────────

    protected void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.setTitle("Informație");
        styleDialog(a);
        a.showAndWait();
    }

    protected void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText("Eroare");
        a.setTitle("Eroare");
        styleDialog(a);
        a.showAndWait();
    }

    protected boolean confirmDelete(String item) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Doriți să ștergeți: " + item + "?",
                ButtonType.YES, ButtonType.NO);
        a.setHeaderText("Confirmare ștergere");
        a.setTitle("Confirmare");
        styleDialog(a);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void styleDialog(Alert alert) {
        alert.getDialogPane().setStyle(
                "-fx-background-color: #FAFDF8;" +
                        "-fx-border-color: #D4EDCA;" +
                        "-fx-border-radius: 16;" +
                        "-fx-border-width: 1;" +
                        "-fx-effect: dropshadow(gaussian, rgba(132,177,121,0.20), 28, 0, 0, 10);"
        );
    }

    // ── Stat Card (Dashboard) ────────────────────────────────────

    protected VBox statCard(String icon, String value, String label, String color) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(22));
        card.getStyleClass().add("stat-card");
        HBox.setHgrow(card, Priority.ALWAYS);

        // Icon box rotunjit
        StackPane iconBox = new StackPane();
        Rectangle bg = new Rectangle(46, 46);
        bg.setArcWidth(14); bg.setArcHeight(14);

        Color c;
        try { c = Color.web(color); } catch (Exception ex) { c = Color.web(MainWindow.ACCENT); }
        bg.setFill(new Color(c.getRed(), c.getGreen(), c.getBlue(), 0.15));

        Rectangle bgBorder = new Rectangle(46, 46);
        bgBorder.setArcWidth(14); bgBorder.setArcHeight(14);
        bgBorder.setFill(Color.TRANSPARENT);
        bgBorder.setStroke(new Color(c.getRed(), c.getGreen(), c.getBlue(), 0.30));
        bgBorder.setStrokeWidth(1);

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 20px;");
        iconBox.getChildren().addAll(bg, bgBorder, iconLbl);

        Label valLbl = new Label(value);
        valLbl.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + MainWindow.TEXT_DARK + ";" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);
        top.getChildren().addAll(iconBox, valLbl);

        Label labelLbl = new Label(label);
        labelLbl.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: " + MainWindow.TEXT_GRAY + ";" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );

        // Accent bar de jos — animat
        Rectangle bottomBar = new Rectangle(0, 3);
        bottomBar.setArcWidth(3); bottomBar.setArcHeight(3);
        bottomBar.setFill(Color.web(color));

        card.getChildren().addAll(top, labelLbl, bottomBar);

        // Animație: linia crește la mount
        Timeline barAnim = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(bottomBar.widthProperty(), 0)),
                new KeyFrame(Duration.millis(500),
                        new KeyValue(bottomBar.widthProperty(), 40, Interpolator.SPLINE(0.25, 0.46, 0.45, 0.94)))
        );

        // Card fade-up staggered
        card.setOpacity(0);
        card.setTranslateY(14);
        Timeline cardAnim = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(card.opacityProperty(), 0),
                        new KeyValue(card.translateYProperty(), 14)),
                new KeyFrame(Duration.millis(400),
                        new KeyValue(card.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(card.translateYProperty(), 0, Interpolator.SPLINE(0.25, 0.46, 0.45, 0.94)))
        );

        SequentialTransition seq = new SequentialTransition(cardAnim, barAnim);
        seq.play();

        return card;
    }

    // ── Input field ──────────────────────────────────────────────

    protected TextField inputField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("text-field");
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    protected Label formLabel(String text) {
        Label l = new Label(text);
        l.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: " + MainWindow.TEXT_GRAY + ";" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        return l;
    }

    // ── Badge ─────────────────────────────────────────────────────

    protected Badge statusBadge(String text, String color) {
        return new Badge(text, color);
    }

    public static class Badge extends StackPane {
        public Badge(String text, String bgColor) {
            Color c;
            try { c = Color.web(bgColor); } catch (Exception ex) { c = Color.web(MainWindow.ACCENT); }
            String rgba = String.format("rgba(%d,%d,%d,0.16)",
                    (int)(c.getRed()*255), (int)(c.getGreen()*255), (int)(c.getBlue()*255));
            String border = String.format("rgba(%d,%d,%d,0.38)",
                    (int)(c.getRed()*255), (int)(c.getGreen()*255), (int)(c.getBlue()*255));

            setStyle(
                    "-fx-background-color: " + rgba + ";" +
                            "-fx-background-radius: 20;" +
                            "-fx-padding: 4 12;" +
                            "-fx-border-color: " + border + ";" +
                            "-fx-border-radius: 20;" +
                            "-fx-border-width: 1;"
            );

            Label lbl = new Label(text);
            lbl.setStyle(
                    "-fx-text-fill: " + bgColor + ";" +
                            "-fx-font-size: 11px; -fx-font-weight: bold;" +
                            "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
            );
            getChildren().add(lbl);

            // Micro fade-in pe badge
            setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(280), this);
            ft.setFromValue(0); ft.setToValue(1);
            ft.play();
        }
    }
}
