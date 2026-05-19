package com.nedelco.delivery.db;

import java.sql.*;


public class DatabaseManager {

    private static final String URL      = "jdbc:mysql://localhost:3306/nedelco_delivery_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "maxim_Nedelco";

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        connect();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("✅ Conectat la baza de date MySQL.");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver MySQL nu a fost găsit: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("❌ Eroare conexiune BD: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            System.err.println("Eroare verificare conexiune: " + e.getMessage());
        }
        return connection;
    }

    public boolean testConnection() {
        return getConnection() != null;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Conexiunea la BD a fost închisă.");
            }
        } catch (SQLException e) {
            System.err.println("Eroare la închiderea conexiunii: " + e.getMessage());
        }
    }
}
