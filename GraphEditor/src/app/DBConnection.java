package app;

import java.sql.Connection;

import java.sql.DriverManager;

import java.sql.SQLException;

import java.sql.Statement;



public class DBConnection {

    private static DBConnection instance;

    private Connection conn;



    private static final String URL = "jdbc:mysql://localhost:3306/graphdb?useSSL=false&serverTimezone=UTC";

    private static final String USER = "root";  // Replace with your username

    private static final String PASSWORD = "";  // Replace with your password



    private DBConnection() {

        try {

            // Load MySQL JDBC driver (optional for newer versions, but safe)

            Class.forName("com.mysql.cj.jdbc.Driver");



            // Establish connection

            conn = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("✅ Connected to MySQL successfully.");



            // Create table if not exists

            try (Statement stmt = conn.createStatement()) {

                String sql = """

                    CREATE TABLE IF NOT EXISTS actions (

                        id INT AUTO_INCREMENT PRIMARY KEY,

                        action TEXT NOT NULL,

                        timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP

                    );

                """;

                stmt.executeUpdate(sql);

                System.out.println("Table 'actions' checked/created.");

            }

        } catch (ClassNotFoundException e) {

            System.err.println("❌ MySQL JDBC Driver not found.");

            e.printStackTrace();

        } catch (SQLException e) {

            System.err.println("❌ MySQL connection or SQL error.");

            e.printStackTrace();

        }

    }



    public static DBConnection getInstance() {

        if (instance == null) {

            instance = new DBConnection();

        }

        return instance;

    }



    public Connection getConnection() {

        return conn;

    }

}
