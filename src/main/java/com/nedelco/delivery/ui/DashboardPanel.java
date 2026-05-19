package com.nedelco.delivery.ui;

import com.nedelco.delivery.dao.ClientDao;
import com.nedelco.delivery.dao.ComandaDao;
import com.nedelco.delivery.dao.CurierDao;
import com.nedelco.delivery.dao.ProdusDao;
import com.nedelco.delivery.model.Comanda;
import com.nedelco.delivery.model.StatusComanda;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.List;

public class DashboardPanel extends BasePanel {

    @Override public String getTitle() { return "Dashboard"; }

    @Override
    public Node build() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox content = new VBox(24);
        content.setPadding(new Insets(4));

        // ── Titlu ─────────────────────────────────────────────────
        HBox titleRow = new HBox(8);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label mainTitle = new Label("Dashboard");
        mainTitle.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + MainWindow.TEXT_DARK + ";" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );

        // Separator decorativ vertical
        Rectangle sep = new Rectangle(1.5, 22);
        sep.setFill(Color.web(MainWindow.ACCENT, 0.45));
        HBox.setMargin(sep, new Insets(0, 4, 0, 4));

        Label subTitle = new Label("Prezentare generală");
        subTitle.setStyle(
                "-fx-font-size: 14px; -fx-text-fill: " + MainWindow.TEXT_GRAY + ";" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        titleRow.getChildren().addAll(mainTitle, sep, subTitle);

        // Animație titlu
        titleRow.setOpacity(0);
        titleRow.setTranslateX(-8);
        Timeline titleAnim = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(titleRow.opacityProperty(), 0),
                        new KeyValue(titleRow.translateXProperty(), -8)),
                new KeyFrame(Duration.millis(350),
                        new KeyValue(titleRow.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(titleRow.translateXProperty(), 0, Interpolator.SPLINE(0.25, 0.46, 0.45, 0.94)))
        );
        titleAnim.play();

        content.getChildren().add(titleRow);

        // ── Statistici ────────────────────────────────────────────
        int totalClienti = 0, totalComenzi = 0, totalCurieri = 0, totalProduse = 0;
        double totalVenituri = 0;

        try {
            totalClienti  = new ClientDao().findAll().size();
            totalCurieri  = new CurierDao().findAll().size();
            totalProduse  = new ProdusDao().findAll().size();
            List<Comanda> comenzi = new ComandaDao().findAll();
            totalComenzi  = comenzi.size();
            totalVenituri = comenzi.stream()
                    .filter(c -> c.getStatus() == StatusComanda.LIVRATA)
                    .mapToDouble(Comanda::getTotal).sum();
        } catch (Exception e) {
            System.err.println("Dashboard stats error: " + e.getMessage());
        }

        HBox stats = new HBox(14);
        stats.setFillHeight(true);

        // Staggered delay pentru fiecare stat card
        // Card pentru burger cu imagine din resources
        VBox burgerCard = createStatCardWithImage(
                "/images/burger.png",
                String.valueOf(totalProduse),
                "Produse",
                MainWindow.ACCENT_MINT
        );

        VBox[] cards = {
                // Use images instead of emoji icons as requested
                createStatCardWithImage("/images/controler.png", String.valueOf(totalComenzi),  "Total Comenzi",    MainWindow.ACCENT),
                createStatCardWithImage("/images/profile.png",  String.valueOf(totalClienti),  "Clienți",          MainWindow.ACCENT_MINT),
                createStatCardWithImage("/images/scooter.png",  String.valueOf(totalCurieri),  "Curieri",          "#C45050"),
                burgerCard,
                createStatCardWithImage("/images/sac.png",      String.format("%.0f MDL", totalVenituri), "Venituri Livrate", "#5BA88A"),
        };

        for (int i = 0; i < cards.length; i++) {
            final VBox c = cards[i];
            final int delay = i;
            // Reset, vor fi animate cu delay
            c.setOpacity(0);
            c.setTranslateY(18);
            PauseTransition pause = new PauseTransition(Duration.millis(60 + delay * 70));
            pause.setOnFinished(e -> {
                Timeline t = new Timeline(
                        new KeyFrame(Duration.ZERO,
                                new KeyValue(c.opacityProperty(), 0),
                                new KeyValue(c.translateYProperty(), 18)),
                        new KeyFrame(Duration.millis(380),
                                new KeyValue(c.opacityProperty(), 1, Interpolator.EASE_OUT),
                                new KeyValue(c.translateYProperty(), 0, Interpolator.SPLINE(0.25, 0.46, 0.45, 0.94)))
                );
                t.play();
            });
            pause.play();
            stats.getChildren().add(c);
        }

        content.getChildren().add(stats);

        // ── Comenzi recente ───────────────────────────────────────
        VBox recentCard = card("📦   Comenzi Recente");

        try {
            List<Comanda> comenzi = new ComandaDao().findAll();
            int limit = Math.min(10, comenzi.size());
            for (int i = 0; i < limit; i++) {
                HBox row = buildComandaRow(comenzi.get(i));
                // Staggered fade-in rânduri
                row.setOpacity(0);
                row.setTranslateX(-8);
                final int idx = i;
                PauseTransition pause = new PauseTransition(Duration.millis(400 + idx * 50));
                pause.setOnFinished(e -> {
                    Timeline t = new Timeline(
                            new KeyFrame(Duration.ZERO,
                                    new KeyValue(row.opacityProperty(), 0),
                                    new KeyValue(row.translateXProperty(), -8)),
                            new KeyFrame(Duration.millis(280),
                                    new KeyValue(row.opacityProperty(), 1, Interpolator.EASE_OUT),
                                    new KeyValue(row.translateXProperty(), 0, Interpolator.SPLINE(0.25, 0.46, 0.45, 0.94)))
                    );
                    t.play();
                });
                pause.play();
                recentCard.getChildren().add(row);
            }

            if (comenzi.isEmpty()) {
                Label empty = new Label("Nu există comenzi înregistrate.");
                empty.setStyle("-fx-text-fill: " + MainWindow.TEXT_GRAY + "; -fx-font-family: 'DM Sans', 'Nunito', sans-serif;");
                recentCard.getChildren().add(empty);
            }
        } catch (Exception e) {
            Label err = new Label("Eroare: " + e.getMessage());
            err.setStyle("-fx-text-fill: #C45050;");
            recentCard.getChildren().add(err);
        }

        content.getChildren().add(recentCard);
        scroll.setContent(content);
        return scroll;
    }

    private HBox buildComandaRow(Comanda c) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setStyle(
                "-fx-background-color: #F6FCF2;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #DFF0D5;" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;"
        );

        Label id = new Label("#" + c.getId());
        id.setMinWidth(48);
        id.setStyle(
                "-fx-font-weight: bold; -fx-text-fill: " + MainWindow.ACCENT + ";" +
                        "-fx-font-size: 13px; -fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );

        Label client = new Label(c.getClientNume());
        client.setMinWidth(120);
        client.setStyle(
                "-fx-text-fill: " + MainWindow.TEXT_DARK + "; -fx-font-size: 13px;" +
                        "-fx-font-weight: 600; -fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );

        Label adresa = new Label(c.getAdresaLivrare());
        adresa.setWrapText(true);
        adresa.setStyle(
                "-fx-text-fill: " + MainWindow.TEXT_GRAY + "; -fx-font-size: 11px;" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        HBox.setHgrow(adresa, Priority.ALWAYS);

        Label total = new Label(String.format("%.2f MDL", c.getTotal()));
        total.setMinWidth(95);
        total.setStyle(
                "-fx-font-weight: bold; -fx-text-fill: #5BA88A; -fx-font-size: 13px;" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );

        Badge badge = new Badge(c.getStatus().getLabel(), statusColor(c.getStatus()));
        row.getChildren().addAll(id, client, adresa, total, badge);

        // Hover smooth
        row.setOnMouseEntered(e -> {
            row.setStyle(
                    "-fx-background-color: #EEF9E8;" +
                            "-fx-background-radius: 12;" +
                            "-fx-border-color: " + MainWindow.ACCENT + ";" +
                            "-fx-border-radius: 12;" +
                            "-fx-border-width: 1;" +
                            "-fx-cursor: hand;" +
                            "-fx-effect: dropshadow(gaussian, rgba(132,177,121,0.18), 14, 0, 0, 4);"
            );
            ScaleTransition s = new ScaleTransition(Duration.millis(120), row);
            s.setToX(1.006); s.setToY(1.006);
            s.play();
        });
        row.setOnMouseExited(e -> {
            row.setStyle(
                    "-fx-background-color: #F6FCF2;" +
                            "-fx-background-radius: 12;" +
                            "-fx-border-color: #DFF0D5;" +
                            "-fx-border-radius: 12;" +
                            "-fx-border-width: 1;" +
                            "-fx-cursor: hand;"
            );
            ScaleTransition s = new ScaleTransition(Duration.millis(120), row);
            s.setToX(1.0); s.setToY(1.0);
            s.play();
        });

        return row;
    }

    private String statusColor(StatusComanda s) {
        return switch (s) {
            case NOUA         -> MainWindow.ACCENT_MINT;
            case CONFIRMATA   -> MainWindow.ACCENT;
            case IN_PREPARARE -> "#E8A838";
            case IN_LIVRARE   -> "#5BA88A";
            case LIVRATA      -> "#4AAF82";
            case ANULATA      -> "#C45050";
        };
    }

    private VBox createStatCardWithImage(String imagePath, String value, String label, String accentColor) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(24, 16, 24, 16));
        card.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 16; " +
                        "-fx-border-color: #E8E8E8; " +
                        "-fx-border-radius: 16; " +
                        "-fx-border-width: 1; " +
                        "-fx-cursor: hand;"
        );
        card.setPrefWidth(160);

        try {
            var imageStream = getClass().getResourceAsStream(imagePath);
            if (imageStream != null) {
                Image image = new Image(imageStream);
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(32);
                imageView.setFitHeight(32);
                imageView.setPreserveRatio(true);
                card.getChildren().add(imageView);
            } else {
                throw new IllegalArgumentException("Resource not found: " + imagePath);
            }
        } catch (Exception e) {
            System.err.println("Failed to load image: " + imagePath + " - " + e.getMessage());
            Label fallback = new Label("🍔");
            fallback.setStyle("-fx-font-size: 32px;");
            card.getChildren().add(fallback);
        }

        Label valueLabel = new Label(value);
        valueLabel.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold; " +
                        "-fx-text-fill: " + accentColor + "; " +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        card.getChildren().add(valueLabel);

        Label labelText = new Label(label);
        labelText.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: " + MainWindow.TEXT_GRAY + "; " +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        card.getChildren().add(labelText);

        return card;
    }
}
