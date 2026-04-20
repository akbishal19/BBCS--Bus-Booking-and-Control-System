package bus.reservation;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    
    private static final String URL = "jdbc:mysql://localhost:3306/terminal";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static Connection connection = null;
    
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Database connected successfully!");
                createAdminTable();
            }
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
        }
        return connection;
    }
    
    private static void createAdminTable() {
        try (Statement stmt = connection.createStatement()) {
            String createTableSQL = "CREATE TABLE IF NOT EXISTS admin_credentials (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(255) NOT NULL, " +
                "role ENUM('admin', 'manager') NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
            stmt.execute(createTableSQL);
            createDefaultAdmin();
        } catch (SQLException e) {
            System.out.println("Admin table may already exist");
        }
    }
    
    private static void createDefaultAdmin() {
        try {
            PreparedStatement pst = connection.prepareStatement("SELECT COUNT(*) FROM admin_credentials WHERE username = ?");
            
            pst.setString(1, "admin");
            ResultSet rs = pst.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                String hashedPassword = PasswordUtils.hexHash("123");
                pst = connection.prepareStatement("INSERT INTO admin_credentials (username, password, role) VALUES (?, ?, ?)");
                pst.setString(1, "admin");
                pst.setString(2, hashedPassword);
                pst.setString(3, "admin");
                pst.executeUpdate();
                System.out.println("Default admin created with PIN: 123");
            }
            
            pst.setString(1, "manager");
            rs = pst.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                String hashedPassword = PasswordUtils.hexHash("456");
                pst = connection.prepareStatement("INSERT INTO admin_credentials (username, password, role) VALUES (?, ?, ?)");
                pst.setString(1, "manager");
                pst.setString(2, hashedPassword);
                pst.setString(3, "manager");
                pst.executeUpdate();
                System.out.println("Default manager created with PIN: 456");
            }
        } catch (SQLException e) {
            System.out.println("Error creating default admin: " + e.getMessage());
        }
    }
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}