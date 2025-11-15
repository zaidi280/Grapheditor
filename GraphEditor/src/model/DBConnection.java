// model/DBConnection.java
package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static DBConnection instance;
    private Connection connection;

    private final String url = "jdbc:mysql://localhost:3306/graphdb";
    private final String user = "root";
    private final String password = "";

    private DBConnection() {
        try {
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connexion réussie à la base de données !");
            createTablesIfNotExist();
        } catch (SQLException e) {
            System.out.println("❌ Échec de la connexion : " + e.getMessage());
        }
    }

    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void createTablesIfNotExist() {
        try (Statement stmt = connection.createStatement()) {
            String logsTable = """
                CREATE TABLE IF NOT EXISTS logs (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    action VARCHAR(255),
                    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """;

            String nodesTable = """
                CREATE TABLE IF NOT EXISTS nodes (
                    id VARCHAR(50) PRIMARY KEY
                );
            """;

            String edgesTable = """
                CREATE TABLE IF NOT EXISTS edges (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    from_node VARCHAR(50),
                    to_node VARCHAR(50),
                    weight DOUBLE,
                    FOREIGN KEY (from_node) REFERENCES nodes(id),
                    FOREIGN KEY (to_node) REFERENCES nodes(id)
                );
            """;

            stmt.execute(logsTable);
            stmt.execute(nodesTable);
            stmt.execute(edgesTable);

            System.out.println("✅ Tables vérifiées ou créées !");
        } catch (SQLException e) {
            System.err.println("❌ Erreur de création de tables : " + e.getMessage());
        }
    }
}
