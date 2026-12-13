package main.java.user;

public class UserOperationsImpl implements UserOperations {

    @Override
    public boolean validateUser(User user)
            throws InvalidUserException {

        if (user == null) {
            throw new InvalidUserException(
                    "User cannot be null."
            );
        }

        if (user.getName() == null ||
                user.getName().isBlank()) {

            throw new InvalidUserException(
                    "Name cannot be empty."
            );
        }

        if (user.getEmail() == null ||
                user.getEmail().isBlank()) {

            throw new InvalidUserException(
                    "Email cannot be empty."
            );
        }

        if (!user.getEmail().contains("@")) {

            throw new InvalidUserException(
                    "Invalid email format."
            );
        }

        if (user.getPassword() == null ||
                user.getPassword().isBlank()) {

            throw new InvalidUserException(
                    "Password cannot be empty."
            );
        }

        if (user.getPassword().length() < 8) {

            throw new InvalidUserException(
                    "Password must contain at least 8 characters."
            );
        }

        return true;
    }

    @Override
    public boolean authenticate(
            String email,
            String password)
            throws InvalidUserException {

        if (email == null || email.isBlank()) {

            throw new InvalidUserException(
                    "Email cannot be empty."
            );
        }

        if (password == null || password.isBlank()) {

            throw new InvalidUserException(
                    "Password cannot be empty."
            );
        }

        return true;
    }
}