package servlet;

import database.DatabaseConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;

@WebServlet(urlPatterns = {"/register", "/api/register"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/register.html")
               .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String bloodGroup = request.getParameter("bloodGroup");
        String ageValue = request.getParameter("age");
        String gender = request.getParameter("gender");
        String phone = request.getParameter("phone");
        String city = request.getParameter("city");
        String lastDonationDate =
                request.getParameter("lastDonationDate");

        if (name == null || email == null || password == null
                || bloodGroup == null || ageValue == null
                || gender == null || phone == null || city == null
                || name.trim().isEmpty()
                || email.trim().isEmpty()
                || password.isEmpty()) {

            response.setStatus(400);
            response.getWriter().write("Please fill all required fields.");
            return;
        }

        int age;

        try {
            age = Integer.parseInt(ageValue);
        } catch (NumberFormatException e) {
            response.setStatus(400);
            response.getWriter().write("Invalid age.");
            return;
        }

        if (age < 18 || age > 65) {
            response.setStatus(400);
            response.getWriter().write("Age must be between 18 and 65.");
            return;
        }

        String insertUser =
                "INSERT INTO users (name, email, password, role) "
                + "VALUES (?, ?, ?, 'DONOR')";

        String insertDonor =
                "INSERT INTO donors "
                + "(name, user_id, blood_group, age, gender, phone, "
                + "city, availability, last_donation_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'AVAILABLE', ?)";

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int userId;

                try (PreparedStatement userStatement =
                        connection.prepareStatement(
                                insertUser,
                                Statement.RETURN_GENERATED_KEYS)) {

                    userStatement.setString(1, name.trim());
                    userStatement.setString(2, email.trim());
                    userStatement.setString(3, password);

                    userStatement.executeUpdate();

                    try (ResultSet keys =
                            userStatement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Unable to create user account."
                            );
                        }

                        userId = keys.getInt(1);
                    }
                }

                try (PreparedStatement donorStatement =
                        connection.prepareStatement(insertDonor)) {

                    donorStatement.setString(1, name.trim());
                    donorStatement.setInt(2, userId);
                    donorStatement.setString(3, bloodGroup);
                    donorStatement.setInt(4, age);
                    donorStatement.setString(5, gender);
                    donorStatement.setString(6, phone.trim());
                    donorStatement.setString(7, city.trim());

                    if (lastDonationDate == null
                            || lastDonationDate.isBlank()) {
                        donorStatement.setNull(8, java.sql.Types.DATE);
                    } else {
                        donorStatement.setDate(
                                8, Date.valueOf(lastDonationDate)
                        );
                    }

                    donorStatement.executeUpdate();
                }

                connection.commit();

                response.getWriter().write(
                        "Registration successful!"
                );

            } catch (Exception e) {

                connection.rollback();

                if (e instanceof SQLException
                        && "23000".equals(
                                ((SQLException) e).getSQLState())) {

                    response.setStatus(409);
                    response.getWriter().write(
                            "This email address is already registered."
                    );

                } else {
                    e.printStackTrace();
                    response.setStatus(500);
                    response.getWriter().write(
                            "Registration failed. Please try again."
                    );
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(500);
            response.getWriter().write(
                    "Database connection error."
            );
        }
    }
}