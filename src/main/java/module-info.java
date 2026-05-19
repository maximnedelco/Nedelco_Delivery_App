module com.nedelco.delivery {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;

    opens com.nedelco.delivery       to javafx.fxml;
    opens com.nedelco.delivery.ui    to javafx.fxml;
    opens com.nedelco.delivery.model to javafx.base;

    exports com.nedelco.delivery;
    exports com.nedelco.delivery.ui;
    exports com.nedelco.delivery.model;
    exports com.nedelco.delivery.dao;
    exports com.nedelco.delivery.service;
}