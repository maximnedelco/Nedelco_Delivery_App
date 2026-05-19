package com.nedelco.delivery.ui;

import com.nedelco.delivery.dao.CurierDao;
import com.nedelco.delivery.model.Curier;
import com.nedelco.delivery.model.TipVehicul;
import com.nedelco.delivery.service.ExportService;
import javafx.beans.property.SimpleStringProperty;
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

import java.io.File;

public class CurieriPanel extends BasePanel {

    private final CurierDao dao = new CurierDao();
    private TableView<Curier> table;
    private ObservableList<Curier> data;

    @Override public String getTitle() { return "Curieri"; }

    @Override
    public Node build() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(4));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("Căutare curier...");
        searchField.setPrefWidth(260);
        searchField.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #D4EDCA;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1;" +
                        "-fx-padding: 10 14 10 14;" +
                        "-fx-font-size: 13px;"
        );

        ImageView searchIcon = iconView("/images/search.png", 16);
        HBox searchBox = new HBox(8);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(0, 12, 0, 12));
        searchBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #D4EDCA;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1;"
        );
        if (searchIcon != null) {
            searchBox.getChildren().add(searchIcon);
        }
        searchBox.getChildren().add(searchField);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, o, n) -> search(n));

        Button addBtn    = primaryBtn("＋  Adaugă Curier");
        Button exportBtn = secondaryBtn("↓ Export CSV");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        toolbar.getChildren().addAll(searchBox, spacer, exportBtn, addBtn);

        table = styledTable();
        table.setFixedCellSize(-1);
        buildColumns();

        data = FXCollections.observableArrayList();
        table.setItems(data);
        loadData();

        addBtn.setOnAction(e -> openForm(null));
        exportBtn.setOnAction(e -> exportCSV());

        root.getChildren().addAll(toolbar, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return root;
    }

    private void buildColumns() {
        TableColumn<Curier, String> colId    = col("ID", 50);
        TableColumn<Curier, String> colNume  = col("Nume Complet", 230);
        TableColumn<Curier, String> colTel   = col("Telefon", 140);
        TableColumn<Curier, String> colEmail = col("Email", 250);
        TableColumn<Curier, String> colVeh   = col("Vehicul", 130);
        TableColumn<Curier, String> colSt    = col("Status", 130);
        TableColumn<Curier, String> colAct   = col("Acțiuni", 150);

        colId.setCellValueFactory(r    -> new SimpleStringProperty(String.valueOf(r.getValue().getId())));
        colNume.setCellValueFactory(r  -> new SimpleStringProperty(r.getValue().getNumeComplet()));
        colTel.setCellValueFactory(r   -> new SimpleStringProperty(r.getValue().getTelefon()));
        colEmail.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getEmail()));
        colVeh.setCellValueFactory(r   -> new SimpleStringProperty(
                r.getValue().getVehicul() != null ? r.getValue().getVehicul().toString() : "—"));
        colSt.setCellValueFactory(r    -> new SimpleStringProperty(r.getValue().getStatus()));

        colNume.setCellFactory(c  -> wrapCell());
        colEmail.setCellFactory(c -> wrapCell());

        colSt.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); return; }
                String color = switch (item) {
                    case "DISPONIBIL" -> MainWindow.ACCENT_MINT;
                    case "IN_LIVRARE" -> MainWindow.ACCENT;
                    default           -> MainWindow.TEXT_GRAY;
                };
                String label = switch (item) {
                    case "DISPONIBIL" -> "Disponibil";
                    case "IN_LIVRARE" -> "În livrare";
                    default           -> "Inactiv";
                };
                setGraphic(new Badge(label, color));
                setText(null);
            }
        });

        colAct.setCellFactory(col -> new TableCell<>() {
            final Button edit = new Button();
            final Button del  = new Button();
            final HBox box    = new HBox(6, edit, del);
            {
                ImageView editView = iconView("/images/edit.png", 18);
                if (editView != null) edit.setGraphic(editView);
                else edit.setText("Edit");
                edit.setStyle("-fx-padding: 6; -fx-background-color: #E8F5E9;");

                ImageView delView = iconView("/images/bin.png", 18);
                if (delView != null) del.setGraphic(delView);
                else del.setText("Delete");
                del.setStyle("-fx-padding: 6; -fx-background-color: #FFEBEE;");
                
                box.setAlignment(Pos.CENTER);
                edit.setOnAction(e -> openForm(getTableView().getItems().get(getIndex())));
                del.setOnAction(e  -> deleteRow(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
                setText(null);
            }
        });

        table.getColumns().addAll(colId, colNume, colTel, colEmail, colVeh, colSt, colAct);
    }

    private TableCell<Curier, String> wrapCell() {
        return new TableCell<>() {
            private final Label label = new Label();
            {
                label.setWrapText(true);
                label.setMaxWidth(Double.MAX_VALUE);
                label.setPrefHeight(Control.USE_COMPUTED_SIZE);
                label.setStyle(
                        "-fx-text-fill: " + MainWindow.TEXT_DARK + "; -fx-font-size: 13px;" +
                                "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
                );
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                setPrefHeight(Control.USE_COMPUTED_SIZE);
                label.maxWidthProperty().bind(widthProperty().subtract(18));
            }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isBlank()) setGraphic(null);
                else { label.setText(item); setGraphic(label); }
            }
        };
    }

    private void loadData() {
        try { data.setAll(dao.findAll()); table.refresh(); }
        catch (Exception e) { showError("Eroare: " + e.getMessage()); }
    }

    private void search(String q) {
        try {
            if (q == null || q.isBlank()) data.setAll(dao.findAll());
            else data.setAll(dao.search(q.trim()));
            table.refresh();
        } catch (Exception e) { showError("Eroare: " + e.getMessage()); }
    }

    private void openForm(Curier existing) {
        Dialog<Curier> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Adaugă Curier Nou" : "Editează Curier");
        dialog.setHeaderText(null);
        styleDialogPane(dialog.getDialogPane());

        TextField tfNume    = inputField("Nume");
        TextField tfPrenume = inputField("Prenume");
        TextField tfTelefon = inputField("+373 69 000000");
        TextField tfEmail   = inputField("email@exemplu.com");

        ComboBox<TipVehicul> cbVehicul = new ComboBox<>(
                FXCollections.observableArrayList(TipVehicul.values()));
        cbVehicul.setMaxWidth(Double.MAX_VALUE);
        cbVehicul.setValue(TipVehicul.SCUTER);

        ComboBox<String> cbStatus = new ComboBox<>(
                FXCollections.observableArrayList("DISPONIBIL", "IN_LIVRARE", "INACTIV"));
        cbStatus.setMaxWidth(Double.MAX_VALUE);
        cbStatus.setValue("DISPONIBIL");

        if (existing != null) {
            tfNume.setText(existing.getNume());
            tfPrenume.setText(existing.getPrenume());
            tfTelefon.setText(existing.getTelefon());
            tfEmail.setText(existing.getEmail());
            if (existing.getVehicul() != null) cbVehicul.setValue(existing.getVehicul());
            cbStatus.setValue(existing.getStatus());
        }

        GridPane grid = buildFormGrid();
        grid.add(formLabel("Nume *"),    0, 0); grid.add(tfNume,    1, 0);
        grid.add(formLabel("Prenume *"), 0, 1); grid.add(tfPrenume, 1, 1);
        grid.add(formLabel("Telefon *"), 0, 2); grid.add(tfTelefon, 1, 2);
        grid.add(formLabel("Email"),     0, 3); grid.add(tfEmail,   1, 3);
        grid.add(formLabel("Vehicul *"), 0, 4); grid.add(cbVehicul, 1, 4);
        grid.add(formLabel("Status"),    0, 5); grid.add(cbStatus,  1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (tfNume.getText().isBlank() || tfPrenume.getText().isBlank()
                    || tfTelefon.getText().isBlank()) {
                showError("Câmpurile marcate cu * sunt obligatorii!");
                return null;
            }
            Curier c = existing != null ? existing : new Curier();
            c.setNume(tfNume.getText().trim());
            c.setPrenume(tfPrenume.getText().trim());
            c.setTelefon(tfTelefon.getText().trim());
            c.setEmail(tfEmail.getText().trim());
            c.setVehicul(cbVehicul.getValue());
            c.setStatus(cbStatus.getValue());
            return c;
        });

        dialog.showAndWait().ifPresent(curier -> {
            if (curier == null) return;
            try {
                if (existing == null) { dao.save(curier); showInfo("Curier adăugat!"); }
                else { dao.update(curier); showInfo("Curier actualizat!"); }
                loadData();
            } catch (Exception e) { showError("Eroare la salvare: " + e.getMessage()); }
        });
    }

    private void deleteRow(Curier c) {
        if (!confirmDelete(c.getNumeComplet())) return;
        try { dao.delete(c.getId()); loadData(); }
        catch (Exception e) { showError("Nu se poate șterge: " + e.getMessage()); }
    }

    private void exportCSV() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Salvează CSV");
        fc.setInitialFileName("curieri.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fc.showSaveDialog(null);
        if (file != null) {
            try {
                new ExportService().exportCurieriCSV(data, file);
                showInfo("Exportat: " + file.getName());
            } catch (Exception e) { showError("Eroare export: " + e.getMessage()); }
        }
    }

    private GridPane buildFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setPrefWidth(420);
        grid.setStyle("-fx-background-color: #FAFDF8;");
        ColumnConstraints c1 = new ColumnConstraints(95);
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

    private ImageView iconView(String resourcePath, double size) {
        var url = getClass().getResource(resourcePath);
        if (url == null) return null;
        ImageView view = new ImageView(new Image(url.toExternalForm()));
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        return view;
    }
}
