package com.nedelco.delivery.ui;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * ════════════════════════════════════════════════════════
 *  MainWindow — Nedelco's Food
 *  Layout: Header sus + continut central + DOCK JOS
 *  (navigare ca iPhone dock, unica fata de orice coleg)
 * ════════════════════════════════════════════════════════
 */
public class MainWindow {

    // ── Paleta noua ───────────────────────────────────────────────
    static final String ACCENT       = "#0A7C6E";   // teal principal
    static final String ACCENT_MINT  = "#F59E0B";   // amber accent
    static final String ACCENT_LIGHT = "#FF6B35";   // orange accent
    static final String ACCENT_PALE  = "#FAFAFA";   // alb cald
    static final String CONTENT_BG   = "#F0FAF8";   // fundal pagina
    static final String TEXT_DARK    = "#0A3D37";   // text principal
    static final String TEXT_GRAY    = "#7DBFB7";   // text secundar
    static final String BORDER       = "#C8EDE8";   // borduri
    static final String SIDEBAR_BG   = "#082E28";   // dark teal
    static final String CARD_BG      = "#FFFFFF";   // fundal card

    private BorderPane root;
    private BorderPane contentArea;
    private HBox dock;
    private DockItem activeItem;

    public void show(Stage stage) {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + CONTENT_BG + ";");

        buildHeader();

        contentArea = new BorderPane();
        contentArea.setStyle("-fx-background-color: " + CONTENT_BG + ";");
        contentArea.setPadding(new Insets(24, 28, 24, 28));
        root.setCenter(contentArea);

        buildDock();
        showDashboard();

        Scene scene = new Scene(root, 1280, 800);
        var stylesheet = getClass().getResource("/styles/app.css");
        if (stylesheet != null) scene.getStylesheets().add(stylesheet.toExternalForm());

        stage.setTitle("Nedelco's Food  \uD83C\uDF54");
        stage.setScene(scene);
        stage.setMinWidth(1020);
        stage.setMinHeight(660);
        stage.show();

        animateEntry();
    }

    // ══════════════════════════════════════════════════════════════
    //  HEADER
    // ══════════════════════════════════════════════════════════════
    private void buildHeader() {
        HBox header = new HBox();
        header.getStyleClass().add("app-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 28, 0, 24));
        header.setMinHeight(58);
        header.setSpacing(14);

        // Logo box
        StackPane logoBox = new StackPane();
        Rectangle logoBg = new Rectangle(34, 34);
        logoBg.setArcWidth(10); logoBg.setArcHeight(10);
        logoBg.setFill(Color.web(ACCENT));
        Label logoIcon = new Label("\uD83C\uDF54");
        logoIcon.setStyle("-fx-font-size: 17px;");
        logoBox.getChildren().addAll(logoBg, logoIcon);

        Label brand1 = new Label("Nedelco's");
        brand1.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        Label brand2 = new Label("Food.");
        brand2.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: 800; -fx-text-fill: " + ACCENT + ";" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        HBox brandBox = new HBox(4, logoBox, brand1, brand2);
        brandBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Status indicator
        StackPane statusDot = new StackPane();
        Circle outer = new Circle(6, Color.web(ACCENT, 0.22));
        Circle inner = new Circle(3.5, Color.web(ACCENT));
        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1.6), outer);
        pulse.setFromX(1.0); pulse.setFromY(1.0);
        pulse.setToX(1.5);   pulse.setToY(1.5);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();
        statusDot.getChildren().addAll(outer, inner);

        Label onlineLbl = new Label("Online");
        onlineLbl.setStyle(
                "-fx-text-fill: " + ACCENT + "; -fx-font-size: 12px; -fx-font-weight: 600;" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        HBox statusBox = new HBox(6, statusDot, onlineLbl);
        statusBox.setAlignment(Pos.CENTER);
        statusBox.setPadding(new Insets(5, 14, 5, 14));
        statusBox.setStyle(
                "-fx-background-color: rgba(10,124,110,0.08);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(10,124,110,0.22);" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-width: 1;"
        );

        // Avatar
        StackPane avatar = new StackPane();
        Circle avatarCircle = new Circle(19);
        avatarCircle.setFill(Color.web(ACCENT_MINT));
        avatarCircle.setStroke(Color.web(ACCENT_LIGHT, 0.5));
        avatarCircle.setStrokeWidth(2);
        Label initials = new Label("N");
        initials.setStyle(
                "-fx-text-fill: #082E28; -fx-font-weight: bold; -fx-font-size: 14px;" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        avatar.getChildren().addAll(avatarCircle, initials);
        avatar.setOnMouseEntered(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(150), avatar);
            s.setToX(1.08); s.setToY(1.08); s.play();
        });
        avatar.setOnMouseExited(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(150), avatar);
            s.setToX(1.0); s.setToY(1.0); s.play();
        });

        Label userName = new Label("Nedelco");
        userName.getStyleClass().add("header-user");
        userName.setPadding(new Insets(0, 8, 0, 6));

        header.getChildren().addAll(brandBox, spacer, statusBox, userName, avatar);
        root.setTop(header);
    }

    // ══════════════════════════════════════════════════════════════
    //  DOCK JOS  — navigare unica, ca iPhone dock
    // ══════════════════════════════════════════════════════════════
    private void buildDock() {
        // Wrapper care centreaza dock-ul
        HBox dockWrapper = new HBox();
        dockWrapper.setAlignment(Pos.CENTER);
        dockWrapper.setPadding(new Insets(10, 0, 16, 0));
        dockWrapper.setStyle("-fx-background-color: " + CONTENT_BG + ";");

        // Dock-ul propriu-zis
        dock = new HBox(4);
        dock.setAlignment(Pos.CENTER);
        dock.setPadding(new Insets(8, 16, 8, 16));
        dock.setStyle(
                "-fx-background-color: " + SIDEBAR_BG + ";" +
                        "-fx-background-radius: 28;" +
                        "-fx-border-color: rgba(10,124,110,0.30);" +
                        "-fx-border-radius: 28;" +
                        "-fx-border-width: 1;" +
                        "-fx-effect: dropshadow(gaussian, rgba(8,46,40,0.40), 28, 0, 0, 8);"
        );

        // Definire iteme de navigare
        Object[][] items = {
                {"", "Acasa",    (Runnable) this::showDashboard},
                {"", "Comenzi",  (Runnable) () -> showPanel(new ComenziPanel())},
                {"", "Produse",  (Runnable) () -> showPanel(new ProdusePanel())},
                {null, null, null},  // separator
                {"", "Clienti",  (Runnable) () -> showPanel(new ClientiPanel())},
                {"", "Curieri",  (Runnable) () -> showPanel(new CurieriPanel())},
                {"", "Rapoarte", (Runnable) () -> showPanel(new RapoartePanel())},
        };

        DockItem firstItem = null;
        for (Object[] item : items) {
            if (item[0] == null) {
                // Separator vertical
                dock.getChildren().add(makeDockSeparator());
                continue;
            }
            DockItem di = new DockItem((String) item[0], (String) item[1], (Runnable) item[2]);
            dock.getChildren().add(di);
            if (firstItem == null) firstItem = di;
        }

        dockWrapper.getChildren().add(dock);
        root.setBottom(dockWrapper);

        // Activeaza primul item
        if (firstItem != null) setActiveDockItem(firstItem);
    }

    private Rectangle makeDockSeparator() {
        Rectangle sep = new Rectangle(1, 36);
        sep.setArcWidth(1); sep.setArcHeight(1);
        sep.setFill(Color.web(ACCENT, 0.28));
        HBox.setMargin(sep, new Insets(0, 6, 0, 6));
        return sep;
    }

    private void setActiveDockItem(DockItem item) {
        if (activeItem != null) activeItem.setActive(false);
        activeItem = item;
        item.setActive(true);
    }

    // ── Clasa interna DockItem ─────────────────────────────────────
    class DockItem extends VBox {
        private final Label iconLbl;
        private final Label textLbl;
        private final Runnable action;
        private boolean isActive = false;

        DockItem(String icon, String label, Runnable action) {
            super(3);
            this.action = action;
            setAlignment(Pos.CENTER);
            setPadding(new Insets(7, 14, 7, 14));
            setMinWidth(60);
            setCursor(javafx.scene.Cursor.HAND);

            iconLbl = new Label(icon);
            iconLbl.setStyle("-fx-font-size: 20px;");

            textLbl = new Label(label);
            textLbl.setStyle(
                    "-fx-font-size: 9px; -fx-font-weight: 700;" +
                            "-fx-text-fill: rgba(250,250,250,0.40);" +
                            "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
            );

            getChildren().addAll(iconLbl, textLbl);
            setStyle("-fx-background-radius: 18;");

            setOnMouseEntered(e -> {
                if (!isActive) {
                    setStyle("-fx-background-color: rgba(10,124,110,0.20); -fx-background-radius: 18;");
                    textLbl.setStyle(
                            "-fx-font-size: 9px; -fx-font-weight: 700;" +
                                    "-fx-text-fill: rgba(250,250,250,0.75);" +
                                    "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
                    );
                }
                ScaleTransition s = new ScaleTransition(Duration.millis(120), this);
                s.setToX(1.08); s.setToY(1.08); s.play();
            });
            setOnMouseExited(e -> {
                if (!isActive) {
                    setStyle("-fx-background-radius: 18;");
                    textLbl.setStyle(
                            "-fx-font-size: 9px; -fx-font-weight: 700;" +
                                    "-fx-text-fill: rgba(250,250,250,0.40);" +
                                    "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
                    );
                }
                ScaleTransition s = new ScaleTransition(Duration.millis(120), this);
                s.setToX(1.0); s.setToY(1.0); s.play();
            });
            setOnMouseClicked(e -> {
                setActiveDockItem(this);
                animatePageTransition(action);
                // Animatie bounce la click
                ScaleTransition bounce = new ScaleTransition(Duration.millis(80), iconLbl);
                bounce.setToX(0.80); bounce.setToY(0.80);
                bounce.setAutoReverse(true);
                bounce.setCycleCount(2);
                bounce.play();
            });
        }

        void setActive(boolean active) {
            this.isActive = active;
            if (active) {
                setStyle(
                        "-fx-background-color: " + ACCENT + ";" +
                                "-fx-background-radius: 18;"
                );
                textLbl.setStyle(
                        "-fx-font-size: 9px; -fx-font-weight: 700;" +
                                "-fx-text-fill: rgba(250,250,250,0.92);" +
                                "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
                );
                // Animatie pop la activare
                ScaleTransition pop = new ScaleTransition(Duration.millis(180), this);
                pop.setFromX(0.90); pop.setFromY(0.90);
                pop.setToX(1.0); pop.setToY(1.0);
                pop.setInterpolator(Interpolator.SPLINE(0.34, 0.97, 0.64, 1.0));
                pop.play();
            } else {
                setStyle("-fx-background-radius: 18;");
                textLbl.setStyle(
                        "-fx-font-size: 9px; -fx-font-weight: 700;" +
                                "-fx-text-fill: rgba(250,250,250,0.40);" +
                                "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
                );
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  ANIMATII
    // ══════════════════════════════════════════════════════════════

    private void animateEntry() {
        // Header coboara din sus
        Node header = root.getTop();
        header.setTranslateY(-58);
        header.setOpacity(0);
        Timeline headerAnim = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(header.translateYProperty(), -58),
                        new KeyValue(header.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(380),
                        new KeyValue(header.translateYProperty(), 0,Interpolator.EASE_OUT),
                        new KeyValue(header.opacityProperty(), 1, Interpolator.EASE_OUT))
        );

        // Dock urca din jos
        Node bottom = root.getBottom();
        bottom.setTranslateY(80);
        bottom.setOpacity(0);
        Timeline dockAnim = new Timeline(
                new KeyFrame(Duration.millis(120),
                        new KeyValue(bottom.translateYProperty(), 80),
                        new KeyValue(bottom.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(520),
                        new KeyValue(bottom.translateYProperty(), 0, Interpolator.EASE_OUT),
                        new KeyValue(bottom.opacityProperty(), 1, Interpolator.EASE_OUT))
        );

        // Continut fade-up
        contentArea.setOpacity(0);
        contentArea.setTranslateY(16);
        Timeline contentAnim = new Timeline(
                new KeyFrame(Duration.millis(200),
                        new KeyValue(contentArea.opacityProperty(), 0),
                        new KeyValue(contentArea.translateYProperty(), 16)),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(contentArea.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(contentArea.translateYProperty(), 0, Interpolator.EASE_OUT))
        );

        ParallelTransition par = new ParallelTransition(headerAnim, dockAnim, contentAnim);
        par.setOnFinished(e -> {
            header.setTranslateY(0); header.setOpacity(1);
            bottom.setTranslateY(0); bottom.setOpacity(1);
            contentArea.setTranslateY(0); contentArea.setOpacity(1);
        });
        par.play();
    }

    private void animatePageTransition(Runnable action) {
        contentArea.setDisable(true);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(130), contentArea);
        fadeOut.setFromValue(1.0); fadeOut.setToValue(0.0);

        TranslateTransition slideOut = new TranslateTransition(Duration.millis(130), contentArea);
        slideOut.setFromX(0); slideOut.setToX(-16);

        ParallelTransition exit = new ParallelTransition(fadeOut, slideOut);
        exit.setOnFinished(e -> {
            action.run();
            contentArea.setTranslateX(16);
            contentArea.setOpacity(0);

            FadeTransition fadeIn = new FadeTransition(Duration.millis(240), contentArea);
            fadeIn.setToValue(1.0);

            TranslateTransition slideIn = new TranslateTransition(Duration.millis(240), contentArea);
            slideIn.setToX(0);
            slideIn.setInterpolator(Interpolator.EASE_OUT);

            ParallelTransition entry = new ParallelTransition(fadeIn, slideIn);
            entry.setOnFinished(e2 -> {
                contentArea.setDisable(false);
                contentArea.setTranslateX(0);
            });
            entry.play();
        });
        exit.play();
    }

    // ══════════════════════════════════════════════════════════════
    //  NAVIGARE
    // ══════════════════════════════════════════════════════════════

    private void showDashboard() {
        setContent(new DashboardPanel().build());
    }

    private void showPanel(BasePanel panel) {
        setContent(panel.build());
    }

    private void setContent(Node node) {
        contentArea.setCenter(node);
    }
}
