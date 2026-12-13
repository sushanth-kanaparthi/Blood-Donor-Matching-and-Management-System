import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class User {

    private String username;
    private String password;
    private String role;

    // MySQL connection details
    private static final String URL =
            "jdbc:mysql://localhost:3306/blood_donor_db";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "Sushanth@2622";

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // Validate user using MySQL database
    public boolean validateUser() {

        if (username == null || username.trim().isEmpty()) {
            System.out.println("Email cannot be empty.");
            return false;
        }

        if (password == null || password.trim().isEmpty()) {
            System.out.println("Password cannot be empty.");
            return false;
        }

        String sql = "SELECT name, role FROM users WHERE email = ? AND password = ?";

        try {
            Connection connection = DriverManager.getConnection(
                    URL,
                    DB_USERNAME,
                    DB_PASSWORD
            );

            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setString(1, username);
            statement.setString(2, password);

            ResultSet result = statement.executeQuery();

            if (result.next()) {

                username = result.getString("name");
                role = result.getString("role");

                result.close();
                statement.close();
                connection.close();

                return true;
            }

            result.close();
            statement.close();
            connection.close();

            return false;

        } catch (Exception e) {
            System.out.println("Database connection error.");
            e.printStackTrace();
            return false;
        }
    }

    public void displayUser() {
        System.out.println("Username: " + username);
        System.out.println("Role: " + role);
    }
}