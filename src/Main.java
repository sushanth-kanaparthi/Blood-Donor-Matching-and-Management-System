public class Main {

    public static void main(String[] args) {

        // Login credentials from MySQL users table
        User user = new User(
            "admin@gmail.com",
            "admin123"
        );

        if (user.validateUser()) {
            System.out.println("User validation successful.");
            user.displayUser();
        } else {
            System.out.println("Invalid email or password.");
        }
    }
}