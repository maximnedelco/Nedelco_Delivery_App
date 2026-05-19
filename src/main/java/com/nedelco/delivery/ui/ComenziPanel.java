package com.nedelco.delivery.ui;

import com.nedelco.delivery.dao.*;
import com.nedelco.delivery.model.*;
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
import javafx.scene.text.Text;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Panoul CRUD pentru Comenzi.
 * Extinde BasePanel (POLIMORFISM).
 */
public class ComenziPanel extends BasePanel {

    private final ComandaDao dao = new ComandaDao();
    private final ClientDao clientDao = new ClientDao();
    private final CurierDao curierDao = new CurierDao();
    private final ProdusDao produsDao = new ProdusDao();

    private TableView<Comanda> table;
    private ObservableList<Comanda> data;
    private ComboBox<String> filterStatus;
    private TextField searchField;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Override
    public String getTitle() {
        return "Comenzi";
    }

    @Override
    public Node build() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(4));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        // Build search field with icon (replace emoji with search.png)
        searchField = new TextField();
        searchField.setPromptText("Căutare după client...");
        searchField.setStyle("-fx-background-radius: 8; -fx-padding: 6;");
        searchField.textProperty().addListener((obs, o, n) -> loadFiltered());

        ImageView searchIcon = new ImageView();
        try (var is = getClass().getResourceAsStream("/images/search.png")) {
            if (is != null) {
                Image img = new Image(is);
                searchIcon.setImage(img);
                searchIcon.setFitWidth(18);
                searchIcon.setFitHeight(18);
                searchIcon.setPreserveRatio(true);
            }
        } catch (Exception ignored) {
        }

        HBox searchBox = new HBox(8, searchIcon, searchField);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setStyle("-fx-background-radius: 8;");

        filterStatus = new ComboBox<>(FXCollections.observableArrayList(
                "Toate", "NOUA", "CONFIRMATA", "IN_PREPARARE", "IN_LIVRARE", "LIVRATA", "ANULATA"));
        filterStatus.setValue("Toate");
        filterStatus.setStyle("-fx-background-radius: 8; -fx-padding: 6;");
        filterStatus.valueProperty().addListener((obs, o, n) -> loadFiltered());

        Button addBtn = primaryBtn("➕  Comandă Nouă");
        Button exportBtn = secondaryBtn("↓ Export CSV");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        toolbar.getChildren().addAll(searchBox, filterStatus, spacer, exportBtn, addBtn);

        table = styledTable();
        table.setFixedCellSize(-1); // permite înălțime dinamică pentru celule wrapped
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
        TableColumn<Comanda, String> colId = col("ID", 55);
        TableColumn<Comanda, String> colClient = col("Client", 180);
        TableColumn<Comanda, String> colCurier = col("Curier", 160);
        TableColumn<Comanda, String> colStatus = col("Status", 130);
        TableColumn<Comanda, String> colTotal = col("Total", 100);
        TableColumn<Comanda, String> colAdresa = col("Adresă", 240);
        TableColumn<Comanda, String> colData = col("Data", 140);
        TableColumn<Comanda, String> colAct = col("Acțiuni", 170);

        colId.setCellValueFactory(r -> new SimpleStringProperty("#" + r.getValue().getId()));
        colClient.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getClientNume()));
        colCurier.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue().getCurierNume() != null ? r.getValue().getCurierNume() : "—"));
        colStatus.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getStatus().getLabel()));
        colTotal.setCellValueFactory(r -> new SimpleStringProperty(String.format("%.2f MDL", r.getValue().getTotal())));
        colAdresa.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getAdresaLivrare()));
        colData.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue().getCreatLa() != null ? r.getValue().getCreatLa().format(FMT) : "—"));

        // Fix text tăiat: wrapping pe coloanele lungi
        colClient.setCellFactory(c -> wrapCell());
        colCurier.setCellFactory(c -> wrapCell());
        colAdresa.setCellFactory(c -> wrapCell());

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Comanda c = getTableView().getItems().get(getIndex());
                setGraphic(new Badge(item, statusColor(c.getStatus())));
                setText(null);
            }
        });


        colAct.setCellFactory(col -> new TableCell<>() {
            final Button edit = secondaryBtn("");
            final Button view = primaryBtn("Vezi");
            final Button del = dangerBtn("");
            final HBox box = new HBox(4, view, edit, del);

            {
                box.setAlignment(Pos.CENTER);
                view.setStyle(view.getStyle() + "-fx-padding: 7 10;");
                
                // Load edit.png for edit button
                try {
                    var editStream = getClass().getResourceAsStream("/images/edit.png");
                    if (editStream != null) {
                        Image editImg = new Image(editStream);
                        ImageView editView = new ImageView(editImg);
                        editView.setFitHeight(16);
                        editView.setFitWidth(16);
                        edit.setGraphic(editView);
                    } else {
                        edit.setText("✏ Edit");
                    }
                } catch (Exception e) {
                    edit.setText("✏ Edit");
                }
                
                // Load bin.png for delete button
                try {
                    var binStream = getClass().getResourceAsStream("/images/bin.png");
                    if (binStream != null) {
                        Image binImg = new Image(binStream);
                        ImageView binView = new ImageView(binImg);
                        binView.setFitHeight(16);
                        binView.setFitWidth(16);
                        del.setGraphic(binView);
                    } else {
                        del.setText("🗑");
                    }
                } catch (Exception e) {
                    del.setText("🗑");
                }
                
                edit.setOnAction(e -> openForm(getTableView().getItems().get(getIndex())));
                del.setOnAction(e -> deleteRow(getTableView().getItems().get(getIndex())));
                view.setOnAction(e -> viewDetails(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
                setText(null);
            }
        });

        table.getColumns().addAll(colId, colClient, colCurier, colStatus, colTotal, colAdresa, colData, colAct);
    }

    private TableCell<Comanda, String> wrapCell() {
        return new TableCell<>() {
            private final Text text = new Text();

            {
                text.wrappingWidthProperty().bind(widthProperty().subtract(16));
                text.getStyleClass().add("table-cell");
                setGraphic(text);
                setPrefHeight(Control.USE_COMPUTED_SIZE);
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    text.setText("");
                    setGraphic(null);
                } else {
                    text.setText(item);
                    setGraphic(text);
                }
            }
        };
    }

    private String statusColor(StatusComanda s) {
        return switch (s) {
            case NOUA -> "#3498DB";
            case CONFIRMATA -> "#9B59B6";
            case IN_PREPARARE -> "#F39C12";
            case IN_LIVRARE -> "#1ABC9C";
            case LIVRATA -> "#27AE60";
            case ANULATA -> "#E74C3C";
        };
    }

    private void loadData() {
        try {
            data.setAll(dao.findAll());
        } catch (Exception e) {
            showError("Eroare: " + e.getMessage());
        }
    }

    private void loadFiltered() {
        try {
            String q = searchField.getText();
            String st = filterStatus.getValue();

            List<Comanda> all;
            if ("Toate".equals(st) || st == null) all = dao.findAll();
            else all = dao.findByStatus(StatusComanda.fromString(st));

            if (q != null && !q.isBlank()) {
                String lower = q.toLowerCase();
                all.removeIf(c -> !c.getClientNume().toLowerCase().contains(lower));
            }
            data.setAll(all);
        } catch (Exception e) {
            showError("Eroare filtrare: " + e.getMessage());
        }
    }

    private void viewDetails(Comanda c) {
        try {
            Comanda full = dao.findById(c.getId()).orElse(c);
            StringBuilder sb = new StringBuilder();
            sb.append("Comanda #").append(full.getId()).append("\n");
            sb.append("Client: ").append(full.getClientNume()).append("\n");
            sb.append("Curier: ").append(full.getCurierNume() != null ? full.getCurierNume() : "Neasignat").append("\n");
            sb.append("Status: ").append(full.getStatus().getLabel()).append("\n");
            sb.append("Adresă: ").append(full.getAdresaLivrare()).append("\n");
            sb.append("Observații: ").append(full.getObservatii() != null ? full.getObservatii() : "—").append("\n\n");
            sb.append("─── Produse Comandate ───\n");
            for (DetaliiComanda d : full.getDetalii()) {
                sb.append(String.format("  • %s x%d @ %.2f MDL = %.2f MDL\n",
                        d.getProdusNume(), d.getCantitate(), d.getPretUnitar(), d.getSubtotal()));
            }
            sb.append("\nTOTAL: ").append(String.format("%.2f MDL", full.getTotal()));

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Detalii Comandă #" + full.getId());
            alert.setHeaderText("Comandă plasată de: " + full.getClientNume());
            TextArea ta = new TextArea(sb.toString());
            ta.setEditable(false);
            ta.setPrefSize(450, 300);
            alert.getDialogPane().setContent(ta);
            alert.showAndWait();
        } catch (Exception e) {
            showError("Eroare: " + e.getMessage());
        }
    }

    private void openForm(Comanda existing) {
        Dialog<Comanda> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Comandă Nouă" : "Editează Comanda #" + existing.getId());

        ComboBox<Client> cbClient = new ComboBox<>();
        cbClient.setMaxWidth(Double.MAX_VALUE);
        ComboBox<Curier> cbCurier = new ComboBox<>();
        cbCurier.setMaxWidth(Double.MAX_VALUE);
        ComboBox<StatusComanda> cbStatus = new ComboBox<>(FXCollections.observableArrayList(StatusComanda.values()));
        cbStatus.setMaxWidth(Double.MAX_VALUE);
        cbStatus.setValue(StatusComanda.NOUA);
        TextField tfAdresa = inputField("Strada, numărul, orașul");
        TextArea taObs = new TextArea();
        taObs.setPromptText("Observații opționale...");
        taObs.setPrefRowCount(2);

        Label prodLabel = new Label("Produse adăugate:");
        prodLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        ObservableList<DetaliiComanda> detaliiList = FXCollections.observableArrayList();
        ListView<DetaliiComanda> lv = new ListView<>(detaliiList);
        lv.setPrefHeight(120);
        lv.setCellFactory(v -> new ListCell<>() {
            @Override
            protected void updateItem(DetaliiComanda d, boolean empty) {
                super.updateItem(d, empty);
                setText(empty || d == null ? null : d.toString());
            }
        });

        ComboBox<Produs> cbProdus = new ComboBox<>();
        cbProdus.setMaxWidth(Double.MAX_VALUE);
        cbProdus.setPromptText("Selectați produs...");
        TextField tfCantitate = inputField("Cantitate");
        tfCantitate.setText("1");
        Button btnAdd = secondaryBtn("➕ Adaugă");
        Button btnRemove = dangerBtn("🗑 Elimină");
        HBox prodBar = new HBox(8, cbProdus, tfCantitate, btnAdd, btnRemove);
        prodBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(cbProdus, Priority.ALWAYS);

        try {
            cbClient.getItems().addAll(clientDao.findAll());
            cbCurier.getItems().add(null);
            cbCurier.getItems().addAll(curierDao.findAll());
            cbProdus.getItems().addAll(produsDao.findAll());
        } catch (Exception e) {
            showError("Eroare încărcare: " + e.getMessage());
        }

        if (existing != null) {
            cbStatus.setValue(existing.getStatus());
            tfAdresa.setText(existing.getAdresaLivrare());
            taObs.setText(existing.getObservatii());
            cbClient.getItems().stream()
                    .filter(c -> c != null && c.getId() == existing.getClientId())
                    .findFirst().ifPresent(cbClient::setValue);
            if (existing.getCurierId() != null) {
                int cid = existing.getCurierId();
                cbCurier.getItems().stream()
                        .filter(c -> c != null && c.getId() == cid)
                        .findFirst().ifPresent(cbCurier::setValue);
            }
            try {
                detaliiList.addAll(dao.findDetalii(existing.getId()));
            } catch (Exception ignored) {
            }
        }

        btnAdd.setOnAction(e -> {
            Produs p = cbProdus.getValue();
            if (p == null) {
                showError("Selectați un produs!");
                return;
            }
            int cant;
            try {
                cant = Integer.parseInt(tfCantitate.getText().trim());
                if (cant <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                showError("Cantitatea trebuie să fie un număr pozitiv!");
                return;
            }
            DetaliiComanda d = new DetaliiComanda(0, 0, p.getId(), p.getNume(), cant, p.getPret());
            detaliiList.add(d);
        });

        btnRemove.setOnAction(e -> {
            DetaliiComanda sel = lv.getSelectionModel().getSelectedItem();
            if (sel != null) detaliiList.remove(sel);
        });

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setPrefWidth(500);
        grid.add(formLabel("Client *"), 0, 0);
        grid.add(cbClient, 1, 0);
        grid.add(formLabel("Curier"), 0, 1);
        grid.add(cbCurier, 1, 1);
        grid.add(formLabel("Status"), 0, 2);
        grid.add(cbStatus, 1, 2);
        grid.add(formLabel("Adresă *"), 0, 3);
        grid.add(tfAdresa, 1, 3);
        grid.add(formLabel("Observații"), 0, 4);
        grid.add(taObs, 1, 4);
        grid.add(prodLabel, 0, 5, 2, 1);
        grid.add(prodBar, 0, 6, 2, 1);
        grid.add(lv, 0, 7, 2, 1);

        ColumnConstraints c1 = new ColumnConstraints(100);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(540);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (cbClient.getValue() == null || tfAdresa.getText().isBlank()) {
                showError("Clientul și adresa de livrare sunt obligatorii!");
                return null;
            }
            if (existing == null && detaliiList.isEmpty()) {
                showError("Adăugați cel puțin un produs la comandă!");
                return null;
            }
            Comanda c = existing != null ? existing : new Comanda();
            c.setClientId(cbClient.getValue().getId());
            c.setClientNume(cbClient.getValue().getNumeComplet());
            c.setCurierId(cbCurier.getValue() != null ? cbCurier.getValue().getId() : null);
            c.setCurierNume(cbCurier.getValue() != null ? cbCurier.getValue().getNumeComplet() : null);
            c.setStatus(cbStatus.getValue());
            c.setAdresaLivrare(tfAdresa.getText().trim());
            c.setObservatii(taObs.getText().trim());
            c.setDetalii(new ArrayList<>(detaliiList));
            c.recalculeazaTotal();
            return c;
        });

        dialog.showAndWait().ifPresent(comanda -> {
            if (comanda == null) return;
            try {
                if (existing == null) {
                    dao.save(comanda);
                    showInfo("Comandă plasată cu succes!");
                } else {
                    dao.update(comanda);
                    showInfo("Comandă actualizată!");
                }
                loadData();
            } catch (Exception e) {
                showError("Eroare: " + e.getMessage());
            }
        });
    }

    private void deleteRow(Comanda c) {
        if (!confirmDelete("Comanda #" + c.getId())) return;
        try {
            dao.delete(c.getId());
            loadData();
        } catch (Exception e) {
            showError("Eroare ștergere: " + e.getMessage());
        }
    }

    private void exportCSV() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Salvează CSV");
        fc.setInitialFileName("comenzi.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fc.showSaveDialog(null);
        if (file != null) {
            try {
                new ExportService().exportComenziCSV(data, file);
                showInfo("Exportat: " + file.getName());
            } catch (Exception e) {
                showError("Eroare export: " + e.getMessage());
            }
        }
    }
}