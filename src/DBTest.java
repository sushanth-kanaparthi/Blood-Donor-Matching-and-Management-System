import java.sql.Connection;

import main.java.database.DatabaseConnection;

public class DBTest {

    public static void main(String[] args) {

        try {
            Connection connection = DatabaseConnection.getConnection();

            System.out.println("MySQL connection successful!");

            connection.close();

        } catch (Exception e) {
            System.out.println("MySQL connection failed.");
            e.printStackTrace();
        }
    }
}