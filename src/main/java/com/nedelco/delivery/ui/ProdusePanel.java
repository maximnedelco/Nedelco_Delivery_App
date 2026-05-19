package com.nedelco.delivery.ui;

import com.nedelco.delivery.dao.ProdusDao;
import com.nedelco.delivery.model.Categorie;
import com.nedelco.delivery.model.Produs;
import com.nedelco.delivery.service.ExportService;
import javafx.animation.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.util.List;

public class ProdusePanel extends BasePanel {

    private final ProdusDao dao = new ProdusDao();
    private VBox produseContainer;
    private TextField searchField;
    private ComboBox<Categorie> filterCategorie;

    @Override public String getTitle() { return "Produse (Meniu)"; }

    @Override
    public Node build() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(4));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        searchField = searchField("Căutare produs...");
        searchField.textProperty().addListener((obs, o, n) -> loadFiltered());
        
        // Wrap search field with search icon
        HBox searchBox = new HBox(8);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(0, 12, 0, 12));
        searchBox.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #E0E0E0; -fx-border-radius: 8; -fx-border-width: 1;");
        try {
            Image searchImg = new Image(getClass().getResourceAsStream("/images/search.png"));
            ImageView searchView = new ImageView(searchImg);
            searchView.setFitWidth(18);
            searchView.setFitHeight(18);
            searchView.setPreserveRatio(true);
            searchBox.getChildren().add(searchView);
        } catch (Exception ignored) {}
        searchBox.getChildren().add(searchField);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        filterCategorie = new ComboBox<>();
        filterCategorie.setPromptText("Toate categoriile");
        filterCategorie.getStyleClass().add("combo-box");
        loadCategorii();
        filterCategorie.valueProperty().addListener((obs, o, n) -> loadFiltered());

        Button addBtn    = primaryBtn("＋  Adaugă Produs");
        Button exportBtn = secondaryBtn("↓ Export CSV");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        toolbar.getChildren().addAll(searchBox, filterCategorie, spacer, exportBtn, addBtn);
        addBtn.setOnAction(e -> openForm(null));
        exportBtn.setOnAction(e -> exportCSV());

        VBox card = card("🍔   Produse");

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-control-inner-background: transparent;");

        produseContainer = new VBox(6);
        produseContainer.setPadding(new Insets(0, 0, 8, 0));
        scroll.setContent(produseContainer);

        card.getChildren().add(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        loadData();

        root.getChildren().addAll(toolbar, card);
        VBox.setVgrow(card, Priority.ALWAYS);
        return root;
    }

    private HBox buildProdusRow(Produs p, int index) {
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

        Label lId = new Label("#" + p.getId());
        lId.setMinWidth(45);
        lId.setStyle(
                "-fx-font-weight: bold; -fx-text-fill: " + MainWindow.ACCENT + ";" +
                        "-fx-font-size: 12px; -fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );

        Label lNume = new Label(p.getNume());
        lNume.setMinWidth(120);
        lNume.setWrapText(true);
        lNume.setStyle(
                "-fx-text-fill: " + MainWindow.TEXT_DARK + ";" +
                        "-fx-font-size: 13px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );

        Label lDesc = new Label(p.getCategorieNume() + " • " + p.getDescriere());
        lDesc.setWrapText(true);
        lDesc.setStyle(
                "-fx-text-fill: " + MainWindow.TEXT_GRAY + "; -fx-font-size: 11px;" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        HBox.setHgrow(lDesc, Priority.ALWAYS);

        Label lPret = new Label(String.format("%.2f MDL", p.getPret()));
        lPret.setMinWidth(90);
        lPret.setStyle(
                "-fx-font-weight: bold; -fx-text-fill: #5BA88A; -fx-font-size: 12px;" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );

        String statusText  = p.isDisponibil() ? "Disponibil" : "Indisponibil";
        String statusColor = p.isDisponibil() ? MainWindow.ACCENT_MINT : "#C45050";
        Badge badge = new Badge(statusText, statusColor);

        Button editBtn = secondaryBtn("");
        editBtn.setPrefWidth(40);
        editBtn.setPrefHeight(40);
        try {
            Image editImg = new Image(getClass().getResourceAsStream("/images/edit.png"));
            ImageView editView = new ImageView(editImg);
            editView.setFitWidth(20);
            editView.setFitHeight(20);
            editView.setPreserveRatio(true);
            editBtn.setGraphic(editView);
        } catch (Exception ignored) {}
        editBtn.setOnAction(e -> openForm(p));

        Button delBtn = dangerBtn("");
        delBtn.setPrefWidth(40);
        delBtn.setPrefHeight(40);
        try {
            Image binImg = new Image(getClass().getResourceAsStream("/images/bin.png"));
            ImageView binView = new ImageView(binImg);
            binView.setFitWidth(20);
            binView.setFitHeight(20);
            binView.setPreserveRatio(true);
            delBtn.setGraphic(binView);
        } catch (Exception ignored) {}
        delBtn.setOnAction(e -> deleteRow(p));

        row.getChildren().addAll(lId, lNume, lDesc, lPret, badge, editBtn, delBtn);
        addRowHover(row);

        // Animație staggered
        row.setOpacity(0);
        row.setTranslateX(-10);
        PauseTransition pause = new PauseTransition(Duration.millis(index * 45));
        pause.setOnFinished(e -> {
            Timeline t = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(row.opacityProperty(), 0),
                            new KeyValue(row.translateXProperty(), -10)),
                    new KeyFrame(Duration.millis(300),
                            new KeyValue(row.opacityProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(row.translateXProperty(), 0, Interpolator.SPLINE(0.25, 0.46, 0.45, 0.94)))
            );
            t.play();
        });
        pause.play();

        return row;
    }

    private void addRowHover(HBox row) {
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
            ScaleTransition s = new ScaleTransition(Duration.millis(130), row);
            s.setToX(1.005); s.setToY(1.005);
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
            ScaleTransition s = new ScaleTransition(Duration.millis(130), row);
            s.setToX(1.0); s.setToY(1.0);
            s.play();
        });
    }

    private void loadData() {
        try {
            List<Produs> produse = dao.findAll();
            produseContainer.getChildren().clear();
            for (int i = 0; i < produse.size(); i++) {
                produseContainer.getChildren().add(buildProdusRow(produse.get(i), i));
            }
            if (produse.isEmpty()) {
                Label empty = new Label("📂 Nu există produse. Adaugă unul nou!");
                empty.setStyle("-fx-text-fill: " + MainWindow.TEXT_GRAY + "; -fx-font-size: 13px; -fx-font-family: 'DM Sans', 'Nunito', sans-serif;");
                produseContainer.getChildren().add(empty);
            }
        } catch (Exception e) { showError("Eroare la încărcarea produselor: " + e.getMessage()); }
    }

    private void loadFiltered() {
        try {
            String q = searchField.getText();
            Categorie cat = filterCategorie.getValue();
            List<Produs> filtered;
            if (cat != null) {
                filtered = dao.findByCategorie(cat.getId());
                if (q != null && !q.isBlank()) {
                    String lower = q.toLowerCase();
                    filtered.removeIf(p -> !p.getNume().toLowerCase().contains(lower));
                }
            } else if (q != null && !q.isBlank()) {
                filtered = dao.search(q.trim());
            } else {
                filtered = dao.findAll();
            }
            produseContainer.getChildren().clear();
            for (int i = 0; i < filtered.size(); i++) {
                produseContainer.getChildren().add(buildProdusRow(filtered.get(i), i));
            }
            if (filtered.isEmpty()) {
                Label empty = new Label("🔍 Nicio potrivire găsită.");
                empty.setStyle("-fx-text-fill: " + MainWindow.TEXT_GRAY + "; -fx-font-family: 'DM Sans', 'Nunito', sans-serif;");
                produseContainer.getChildren().add(empty);
            }
        } catch (Exception e) { showError("Eroare filtrare: " + e.getMessage()); }
    }

    private void loadCategorii() {
        try {
            List<Categorie> cats = dao.getCategorieDao().findAll();
            filterCategorie.getItems().clear();
            filterCategorie.getItems().add(null);
            filterCategorie.getItems().addAll(cats);
        } catch (Exception ignored) {}
    }

    private void openForm(Produs existing) {
        Dialog<Produs> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Adaugă Produs" : "Editează Produs");
        styleDialogPane(dialog.getDialogPane());

        TextField tfNume = inputField("Numele produsului");
        TextField tfPret = inputField("0.00");
        TextArea  taDesc = new TextArea();
        taDesc.setPromptText("Descriere scurtă...");
        taDesc.setPrefRowCount(3);
        taDesc.getStyleClass().add("text-area");

        ComboBox<Categorie> cbCat = new ComboBox<>();
        cbCat.setMaxWidth(Double.MAX_VALUE);
        cbCat.getStyleClass().add("combo-box");
        try { cbCat.getItems().addAll(dao.getCategorieDao().findAll()); } catch (Exception ignored) {}

        CheckBox chkDisp = new CheckBox("Disponibil");
        chkDisp.setSelected(true);
        chkDisp.getStyleClass().add("check-box");

        if (existing != null) {
            tfNume.setText(existing.getNume());
            tfPret.setText(String.valueOf(existing.getPret()));
            taDesc.setText(existing.getDescriere());
            chkDisp.setSelected(existing.isDisponibil());
            cbCat.getItems().stream()
                    .filter(c -> c.getId() == existing.getCategorieId())
                    .findFirst().ifPresent(cbCat::setValue);
        }

        GridPane grid = buildFormGrid();
        grid.add(formLabel("Nume *"),       0, 0); grid.add(tfNume,  1, 0);
        grid.add(formLabel("Preț (MDL)*"),  0, 1); grid.add(tfPret,  1, 1);
        grid.add(formLabel("Categorie *"),  0, 2); grid.add(cbCat,   1, 2);
        grid.add(formLabel("Descriere"),    0, 3); grid.add(taDesc,  1, 3);
        grid.add(new Label(""),             0, 4); grid.add(chkDisp, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (tfNume.getText().isBlank() || cbCat.getValue() == null) {
                showError("Câmpurile marcate cu * sunt obligatorii!"); return null;
            }
            double pret;
            try {
                pret = Double.parseDouble(tfPret.getText().replace(",", "."));
                if (pret < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                showError("Prețul trebuie să fie un număr pozitiv!"); return null;
            }
            Produs p = existing != null ? existing : new Produs();
            p.setNume(tfNume.getText().trim());
            p.setPret(pret);
            p.setDescriere(taDesc.getText().trim());
            p.setCategorieId(cbCat.getValue().getId());
            p.setCategorieNume(cbCat.getValue().getNume());
            p.setDisponibil(chkDisp.isSelected());
            return p;
        });

        dialog.showAndWait().ifPresent(produs -> {
            if (produs == null) return;
            try {
                if (existing == null) { dao.save(produs); showInfo("Produs adăugat!"); }
                else { dao.update(produs); showInfo("Produs actualizat!"); }
                loadData();
            } catch (Exception e) { showError("Eroare: " + e.getMessage()); }
        });
    }

    private void deleteRow(Produs p) {
        if (!confirmDelete(p.getNume())) return;
        try { dao.delete(p.getId()); loadData(); }
        catch (Exception e) { showError("Nu se poate șterge: " + e.getMessage()); }
    }

    private void exportCSV() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Salvează CSV");
        fc.setInitialFileName("produse.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fc.showSaveDialog(null);
        if (file != null) {
            try {
                new ExportService().exportProduseCSV(
                        FXCollections.observableArrayList(dao.findAll()), file);
                showInfo("Exportat: " + file.getName());
            } catch (Exception e) { showError("Eroare: " + e.getMessage()); }
        }
    }

    private GridPane buildFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setPrefWidth(440);
        grid.setStyle("-fx-background-color: #FAFDF8;");
        ColumnConstraints c1 = new ColumnConstraints(105);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);
        return grid;
    }

    private void styleDialogPane(DialogPane pane) {
        pane.setStyle(
                "-fx-background-color: #FAFDF8;" +
                        "-fx-border-color: #D4EDCA;" +
                        "-fx-border-radius: 16;" +
                        "-fx-border-width: 1;"
        );
    }
}
