package cl.duoc.fotolumen.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestiona la conexion JDBC hacia la base de datos relacional MySQL de FotoLumen.
 */
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/fotolumen_db?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}