package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import database.DatabaseConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(urlPatterns = {
        "/api/donors",
        "/api/match",
        "/api/stats"
})
public class DonorServlet extends HttpServlet {

    // Check whether an admin is logged in
    private boolean isLoggedIn(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null
                && session.getAttribute("userId") != null;
    }

    // GET REQUESTS
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        if (!isLoggedIn(request)) {
            response.sendError(401, "Please login first.");
            return;
        }

        String path = request.getServletPath();

        if (path.equals("/api/donors")) {
            loadDonors(response);
        }

        else if (path.equals("/api/match")) {
            findDonors(request, response);
        }

        else if (path.equals("/api/stats")) {
            loadStats(response);
        }
    }

    // LOAD ALL DONORS
    private void loadDonors(HttpServletResponse response)
            throws IOException {

        String sql = "SELECT donor_id, name, blood_group, city, "
                + "availability FROM donors ORDER BY donor_id DESC";

        StringBuilder json = new StringBuilder("[");

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            boolean first = true;

            while (rs.next()) {

                if (!first) {
                    json.append(",");
                }

                first = false;

                json.append("{")
                    .append("\"donorId\":")
                    .append(rs.getInt("donor_id"))
                    .append(",\"name\":\"")
                    .append(escape(rs.getString("name")))
                    .append("\",\"bloodGroup\":\"")
                    .append(escape(rs.getString("blood_group")))
                    .append("\",\"city\":\"")
                    .append(escape(rs.getString("city")))
                    .append("\",\"availability\":\"")
                    .append(escape(rs.getString("availability")))
                    .append("\"}");
            }

            json.append("]");

            sendJson(response, json.toString());

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(500, "Unable to load donors.");
        }
    }

    // ADD DONOR
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        if (!isLoggedIn(request)) {
            response.sendError(401, "Please login first.");
            return;
        }

        HttpSession session = request.getSession(false);

        int userId = (Integer) session.getAttribute("userId");

        String name = request.getParameter("name");
        String bloodGroup = request.getParameter("bloodGroup");
        String ageValue = request.getParameter("age");
        String gender = request.getParameter("gender");
        String phone = request.getParameter("phone");
        String city = request.getParameter("city");
        String availability = request.getParameter("availability");
        String lastDonationDate =
                request.getParameter("lastDonationDate");

        if (name == null || bloodGroup == null || ageValue == null
                || name.isBlank() || bloodGroup.isBlank()
                || ageValue.isBlank()) {

            response.sendError(400, "Required donor details are missing.");
            return;
        }

        int age;

        try {
            age = Integer.parseInt(ageValue);
        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid age.");
            return;
        }

        if (age < 18 || age > 65) {
            response.sendError(400, "Age must be between 18 and 65.");
            return;
        }

        String sql = "INSERT INTO donors "
                + "(name, user_id, blood_group, age, gender, phone, "
                + "city, availability, last_donation_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.trim());
            ps.setInt(2, userId);
            ps.setString(3, bloodGroup);
            ps.setInt(4, age);
            ps.setString(5, gender);
            ps.setString(6, phone);
            ps.setString(7, city);
            ps.setString(8,
                    availability == null || availability.isBlank()
                            ? "AVAILABLE" : availability);

            if (lastDonationDate == null
                    || lastDonationDate.isBlank()) {
                ps.setNull(9, java.sql.Types.DATE);
            } else {
                ps.setDate(9, Date.valueOf(lastDonationDate));
            }

            ps.executeUpdate();

            response.setContentType("text/plain");
            response.getWriter().write("Donor registered successfully!");

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(500, "Unable to register donor.");
        }
    }

    // DELETE DONOR
    @Override
    protected void doDelete(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        if (!isLoggedIn(request)) {
            response.sendError(401, "Please login first.");
            return;
        }

        String idValue = request.getParameter("id");

        try {

            int donorId = Integer.parseInt(idValue);

            String sql = "DELETE FROM donors WHERE donor_id = ?";

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, donorId);

                int deleted = ps.executeUpdate();

                response.setContentType("text/plain");

                if (deleted > 0) {
                    response.getWriter().write(
                            "Donor deleted successfully."
                    );
                } else {
                    response.sendError(404, "Donor not found.");
                }
            }

        } catch (NumberFormatException e) {

            response.sendError(400, "Invalid donor ID.");

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(500, "Unable to delete donor.");
        }
    }

    // FIND MATCHING DONORS
    private void findDonors(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        String bloodGroup = request.getParameter("blood_group");
        String city = request.getParameter("city");

        String sql = "SELECT name, blood_group, city, phone "
                + "FROM donors WHERE blood_group = ? "
                + "AND availability = 'AVAILABLE'";

        if (city != null && !city.isBlank()) {
            sql += " AND city = ?";
        }

        StringBuilder json = new StringBuilder("[");

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, bloodGroup);

            if (city != null && !city.isBlank()) {
                ps.setString(2, city.trim());
            }

            try (ResultSet rs = ps.executeQuery()) {

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        json.append(",");
                    }

                    first = false;

                    json.append("{")
                        .append("\"name\":\"")
                        .append(escape(rs.getString("name")))
                        .append("\",\"blood_group\":\"")
                        .append(escape(rs.getString("blood_group")))
                        .append("\",\"city\":\"")
                        .append(escape(rs.getString("city")))
                        .append("\",\"phone\":\"")
                        .append(escape(rs.getString("phone")))
                        .append("\"}");
                }
            }

            json.append("]");

            sendJson(response, json.toString());

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(500, "Unable to find matching donors.");
        }
    }

    // DASHBOARD STATISTICS
    private void loadStats(HttpServletResponse response)
            throws IOException {

        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM donors) AS totalDonors, "
                + "(SELECT COUNT(*) FROM donors "
                + "WHERE availability = 'AVAILABLE') AS availableDonors, "
                + "(SELECT COUNT(*) FROM blood_requests) AS totalRequests, "
                + "(SELECT COUNT(*) FROM blood_requests "
                + "WHERE request_status = 'PENDING') AS pendingRequests";

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {

                String json = "{"
                        + "\"totalDonors\":" + rs.getInt("totalDonors") + ","
                        + "\"availableDonors\":" + rs.getInt("availableDonors") + ","
                        + "\"totalRequests\":" + rs.getInt("totalRequests") + ","
                        + "\"pendingRequests\":" + rs.getInt("pendingRequests")
                        + "}";

                sendJson(response, json);
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(500, "Unable to load dashboard statistics.");
        }
    }

    // JSON RESPONSE
    private void sendJson(
            HttpServletResponse response,
            String json) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    // ESCAPE JSON TEXT
    private String escape(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}