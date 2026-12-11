package lab2;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    private static final String URL = "jdbc:postgresql://localhost:5432/sms";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Gicanda123@";

    private DBConnection() { }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}