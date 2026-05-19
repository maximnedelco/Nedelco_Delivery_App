package com.nedelco.delivery;

import com.nedelco.delivery.db.DatabaseManager;
import com.nedelco.delivery.ui.MainWindow;
import com.nedelco.delivery.ui.SplashScreen;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        if (!DatabaseManager.getInstance().testConnection()) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR
            );
            alert.setTitle("Eroare conexiune");
            alert.setHeaderText("Nu s-a putut conecta la baza de date!");
            alert.setContentText(
                    "Asigurati-va ca MySQL ruleaza si ca baza de date\n" +
                            "'nedelco_delivery_db' exista.\n\n" +
                            "Verificati setarile in DatabaseManager.java:\n" +
                            "  URL: jdbc:mysql://localhost:3306/nedelco_delivery_db\n" +
                            "  User: root\n" +
                            "  Parola: (maxim_Nedelco)"
            );
            alert.showAndWait();
        }

        new SplashScreen().show(new Stage(), () -> {
            new MainWindow().show(primaryStage);
        });
    }

    @Override
    public void stop() {
        DatabaseManager.getInstance().closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}