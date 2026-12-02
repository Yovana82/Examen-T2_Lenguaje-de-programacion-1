package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class MysqlConexion {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/dbBembos";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "1234";

    private MysqlConexion() {
    }

    public static Connection abrir() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("No se encontró MySQL Connector/J.", ex);
        }
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
