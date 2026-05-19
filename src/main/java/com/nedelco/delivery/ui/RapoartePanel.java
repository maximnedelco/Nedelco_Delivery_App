package com.nedelco.delivery.ui;

import com.nedelco.delivery.dao.ComandaDao;
import com.nedelco.delivery.service.ExportService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

public class RapoartePanel extends BasePanel {

    private final ComandaDao dao = new ComandaDao();

    @Override public String getTitle() { return "Rapoarte"; }

    @Override
    public Node build() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox content = new VBox(20);
        content.setPadding(new Insets(4));

        content.getChildren().addAll(
                buildRaport1(),
                buildRaport2(),
                buildRaport3()
        );

        scroll.setContent(content);
        return scroll;
    }

    private VBox buildRaport1() {
        VBox card = card("📊   Raport 1 — Vânzări pe Status Comandă");
        try {
            List<String[]> rows = dao.raportVanzariPeStatus();
            card.getChildren().add(buildSimpleTable(
                    new String[]{"Status", "Nr. Comenzi", "Valoare Totală"}, rows));
            card.getChildren().add(exportRow(
                    "Vânzări pe Status",
                    new String[]{"Status", "Nr. Comenzi", "Valoare Totală"},
                    rows, "raport_vanzari_status.txt"));
        } catch (Exception e) { card.getChildren().add(errorLabel(e.getMessage())); }
        return card;
    }

    private VBox buildRaport2() {
        VBox card = card("🏆   Raport 2 — Top 5 Clienți după Valoarea Comenzilor");
        try {
            List<String[]> rows = dao.raportTopClienti();
            card.getChildren().add(buildSimpleTable(
                    new String[]{"Client", "Nr. Comenzi", "Total Cheltuit"}, rows));
            card.getChildren().add(exportRow(
                    "Top Clienți",
                    new String[]{"Client", "Nr. Comenzi", "Total Cheltuit"},
                    rows, "raport_top_clienti.txt"));
        } catch (Exception e) { card.getChildren().add(errorLabel(e.getMessage())); }
        return card;
    }

    private VBox buildRaport3() {
        VBox card = card("🛵   Raport 3 — Activitatea Curierilor");
        try {
            List<String[]> rows = dao.raportCurieri();
            card.getChildren().add(buildSimpleTable(
                    new String[]{"Curier", "Vehicul", "Nr. Livrări", "Total Livrat"}, rows));
            card.getChildren().add(exportRow(
                    "Activitatea Curierilor",
                    new String[]{"Curier", "Vehicul", "Nr. Livrări", "Total Livrat"},
                    rows, "raport_curieri.txt"));
        } catch (Exception e) { card.getChildren().add(errorLabel(e.getMessage())); }
        return card;
    }

    @SuppressWarnings("unchecked")
    private TableView<String[]> buildSimpleTable(String[] coloane, List<String[]> date) {
        TableView<String[]> table = new TableView<>();
        table.setStyle(
                "-fx-background-color: #F6FCF2;" +
                        "-fx-border-color: #DFF0D5;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;"
        );
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(200);

        for (int i = 0; i < coloane.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(coloane[i]);
            col.setCellValueFactory(r -> {
                String[] row = r.getValue();
                return new javafx.beans.property.SimpleStringProperty(
                        idx < row.length && row[idx] != null ? row[idx] : "—");
            });
            col.setStyle("-fx-alignment: CENTER-LEFT;");
            table.getColumns().add(col);
        }

        table.getItems().addAll(date);
        if (date.isEmpty()) {
            Label lbl = new Label("Nu există date disponibile.");
            lbl.setStyle(
                    "-fx-text-fill: " + MainWindow.TEXT_GRAY + ";" +
                            "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
            );
            table.setPlaceholder(lbl);
        }
        return table;
    }

    private HBox exportRow(String titlu, String[] coloane, List<String[]> date, String filename) {
        Button exportBtn = secondaryBtn("↓ Export TXT");
        exportBtn.setOnAction(e -> exportTXT(titlu, coloane, date, filename));
        HBox row = new HBox(exportBtn);
        row.setAlignment(Pos.CENTER_RIGHT);
        return row;
    }

    private Label errorLabel(String msg) {
        Label l = new Label("⚠ Eroare la încărcarea raportului: " + msg);
        l.setStyle(
                "-fx-text-fill: #C45050; -fx-font-size: 12px;" +
                        "-fx-font-family: 'DM Sans', 'Nunito', sans-serif;"
        );
        return l;
    }

    private void exportTXT(String titlu, String[] coloane, List<String[]> date, String filename) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Salvează Raport");
        fc.setInitialFileName(filename);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
        File file = fc.showSaveDialog(null);
        if (file != null) {
            try {
                new ExportService().exportRaportTXT(titlu, coloane, date, file);
                showInfo("Raport exportat: " + file.getName());
            } catch (Exception e) { showError("Eroare la export: " + e.getMessage()); }
        }
    }
}
