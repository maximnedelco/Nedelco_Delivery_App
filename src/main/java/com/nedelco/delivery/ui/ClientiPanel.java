// ════════════════════════════════════════════════════════════════
// ClientiPanel.java — Sage Green Theme
// ════════════════════════════════════════════════════════════════
package com.nedelco.delivery.ui;

import com.nedelco.delivery.dao.ClientDao;
import com.nedelco.delivery.model.Client;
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
import java.util.List;

public class ClientiPanel extends BasePanel {

    private final ClientDao dao = new ClientDao();
    private TableView<Client> table;
    private ObservableList<Client> data;
    private TextField searchField;

    @Override public String getTitle() { return "Clienți"; }

    @Override
    public Node build() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(4));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        // Build search field with icon (replace emoji with image)
        searchField = new TextField();
        searchField.setPromptText("Căutare după nume sau email...");
        searchField.textProperty().addListener((obs, o, n) -> search(n));
        ImageView searchIcon = null;
        try {
            Image img = new Image(getClass().getResourceAsStream("/images/search.png"));
            searchIcon = new ImageView(img);
            searchIcon.setFitWidth(18);
            searchIcon.setFitHeight(18);
            searchIcon.setPreserveRatio(true);
        } catch (Exception ignored) { /* fallback: no icon */ }
        HBox searchBox = new HBox(8);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        if (searchIcon != null) searchBox.getChildren().add(searchIcon);
        searchBox.getChildren().add(searchField);

        Button addBtn    = primaryBtn("＋  Adaugă Client");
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
        TableColumn<Client, String> colId     = col("ID", 55);
        TableColumn<Client, String> colNume   = col("Nume", 130);
        TableColumn<Client, String> colPrenum = col("Prenume", 130);
        TableColumn<Client, String> colEmail  = col("Email", 280);
        TableColumn<Client, String> colTel    = col("Telefon", 140);
        TableColumn<Client, String> colAdresa = col("Adresă", 320);
        TableColumn<Client, String> colActiuni= col("Acțiuni", 150);

        colId.setCellValueFactory(r     -> new SimpleStringProperty(String.valueOf(r.getValue().getId())));
        colNume.setCellValueFactory(r   -> new SimpleStringProperty(r.getValue().getNume()));
        colPrenum.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getPrenume()));
        colEmail.setCellValueFactory(r  -> new SimpleStringProperty(r.getValue().getEmail()));
        colTel.setCellValueFactory(r    -> new SimpleStringProperty(r.getValue().getTelefon()));
        colAdresa.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getAdresa()));

        colEmail.setCellFactory(c -> wrapCell());
        colAdresa.setCellFactory(c -> wrapCell());

        colActiuni.setCellFactory(col -> new TableCell<Client, String>() {
            final Button edit = secondaryBtn("");
            final Button del  = dangerBtn("");
            final HBox box    = new HBox(6, edit, del);
            {
                box.setAlignment(Pos.CENTER);
                try {
                    Image editImg = new Image(getClass().getResourceAsStream("/images/edit.png"));
                    ImageView editIcon = new ImageView(editImg);
                    editIcon.setFitWidth(16);
                    editIcon.setFitHeight(16);
                    editIcon.setPreserveRatio(true);
                    edit.setGraphic(editIcon);
                } catch (Exception e) {
                    edit.setText("✏ Edit");
                }
                try {
                    Image binImg = new Image(getClass().getResourceAsStream("/images/bin.png"));
                    ImageView binIcon = new ImageView(binImg);
                    binIcon.setFitWidth(16);
                    binIcon.setFitHeight(16);
                    binIcon.setPreserveRatio(true);
                    del.setGraphic(binIcon);
                } catch (Exception e) {
                    del.setText("🗑");
                }
                edit.setOnAction(e -> openForm(getTableView().getItems().get(getIndex())));
                del.setOnAction(e  -> deleteRow(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
                setText(null);
            }
        });

        table.getColumns().addAll(colId, colNume, colPrenum, colEmail, colTel, colAdresa, colActiuni);
    }

    private TableCell<Client, String> wrapCell() {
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
                if (empty || item == null || item.isBlank()) { setGraphic(null); }
                else { label.setText(item); setGraphic(label); }
            }
        };
    }

    private void loadData() {
        try { data.setAll(dao.findAll()); }
        catch (Exception e) { showError("Eroare la încărcarea clienților:\n" + e.getMessage()); }
    }

    private void search(String query) {
        try {
            if (query == null || query.isBlank()) data.setAll(dao.findAll());
            else data.setAll(dao.search(query.trim()));
        } catch (Exception e) { showError("Eroare căutare: " + e.getMessage()); }
    }

    private void openForm(Client existing) {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Adaugă Client Nou" : "Editează Client");
        dialog.setHeaderText(null);
        styleDialogPane(dialog.getDialogPane());

        TextField tfNume    = inputField("Nume");
        TextField tfPrenume = inputField("Prenume");
        TextField tfEmail   = inputField("email@exemplu.com");
        TextField tfTelefon = inputField("+373 69 000000");
        TextField tfAdresa  = inputField("Strada, numărul, orașul");

        if (existing != null) {
            tfNume.setText(existing.getNume());
            tfPrenume.setText(existing.getPrenume());
            tfEmail.setText(existing.getEmail());
            tfTelefon.setText(existing.getTelefon());
            tfAdresa.setText(existing.getAdresa());
        }

        GridPane grid = buildFormGrid();
        grid.add(formLabel("Nume *"),    0, 0); grid.add(tfNume,    1, 0);
        grid.add(formLabel("Prenume *"), 0, 1); grid.add(tfPrenume, 1, 1);
        grid.add(formLabel("Email *"),   0, 2); grid.add(tfEmail,   1, 2);
        grid.add(formLabel("Telefon"),   0, 3); grid.add(tfTelefon, 1, 3);
        grid.add(formLabel("Adresă *"),  0, 4); grid.add(tfAdresa,  1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (tfNume.getText().isBlank() || tfPrenume.getText().isBlank()
                    || tfEmail.getText().isBlank() || tfAdresa.getText().isBlank()) {
                showError("Câmpurile marcate cu * sunt obligatorii!");
                return null;
            }
            if (!tfEmail.getText().matches("^[\\w.+-]+@[\\w-]+\\.[a-z]{2,}$")) {
                showError("Adresa de email nu este validă!");
                return null;
            }
            Client cl = existing != null ? existing : new Client();
            cl.setNume(tfNume.getText().trim());
            cl.setPrenume(tfPrenume.getText().trim());
            cl.setEmail(tfEmail.getText().trim());
            cl.setTelefon(tfTelefon.getText().trim());
            cl.setAdresa(tfAdresa.getText().trim());
            return cl;
        });

        dialog.showAndWait().ifPresent(client -> {
            if (client == null) return;
            try {
                if (existing == null) { dao.save(client); showInfo("Clientul a fost adăugat!"); }
                else { dao.update(client); showInfo("Clientul a fost actualizat!"); }
                loadData();
            } catch (Exception e) { showError("Eroare la salvare:\n" + e.getMessage()); }
        });
    }

    private void deleteRow(Client c) {
        if (!confirmDelete(c.getNumeComplet())) return;
        try { dao.delete(c.getId()); loadData(); }
        catch (Exception e) { showError("Nu se poate șterge (are comenzi asociate):\n" + e.getMessage()); }
    }

    private void exportCSV() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Salvează CSV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fc.setInitialFileName("clienti.csv");
        File file = fc.showSaveDialog(null);
        if (file != null) {
            try {
                new ExportService().exportClientiCSV(data, file);
                showInfo("Exportat cu succes: " + file.getAbsolutePath());
            } catch (Exception e) { showError("Eroare la export: " + e.getMessage()); }
        }
    }

    private GridPane buildFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setPrefWidth(440);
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
}
