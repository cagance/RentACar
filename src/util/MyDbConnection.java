package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyDbConnection {

    public static final String DB_URL = "jdbc:postgresql://localhost:5432/rent-a-car";
    public static final String DB_USER = "postgres";
    public static final String DB_PASSWORD = "123456";

    public static Connection getConnection(){
        try {
            Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            return connection;
        } catch (SQLException e) {
            System.out.println("Db bağlantısı oluşmadı! " + e.getMessage());
        }
        return null;
    }

}
