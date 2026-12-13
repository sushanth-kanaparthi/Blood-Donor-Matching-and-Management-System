package main.java.user;

public interface UserOperations {

    boolean validateUser(User user)
            throws InvalidUserException;

    boolean authenticate(String email, String password)
            throws InvalidUserException;
}