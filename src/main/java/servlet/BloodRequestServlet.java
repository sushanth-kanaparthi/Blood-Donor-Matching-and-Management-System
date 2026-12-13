
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import database.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/blood-requests")
public class BloodRequestServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(
                "{\"success\":false,\"message\":\"Please log in again.\"}"
            );
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String patientName = request.getParameter("patient_name");
        String bloodGroup = request.getParameter("blood_group");
        String units = request.getParameter("units_required");
        String hospitalName = request.getParameter("hospital_name");
        String hospitalCity = request.getParameter("hospital_city");
        String contactNumber = request.getParameter("contact_number");

        if (patientName == null || patientName.isBlank()
                || bloodGroup == null || bloodGroup.isBlank()
                || units == null || hospitalName == null
                || hospitalName.isBlank()
                || hospitalCity == null || hospitalCity.isBlank()
                || contactNumber == null || contactNumber.isBlank()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"success\":false,\"message\":\"Please fill all fields.\"}"
            );
            return;
        }

        int unitsRequired;

        try {
            unitsRequired = Integer.parseInt(units);
            if (unitsRequired < 1) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"success\":false,\"message\":\"Enter valid units.\"}"
            );
            return;
        }

        String sql = """
            INSERT INTO blood_requests
            (user_id, patient_name, blood_group, units_required,
             hospital_name, hospital_city, contact_number)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, patientName.trim());
            ps.setString(3, bloodGroup);
            ps.setInt(4, unitsRequired);
            ps.setString(5, hospitalName.trim());
            ps.setString(6, hospitalCity.trim());
            ps.setString(7, contactNumber.trim());

            int result = ps.executeUpdate();

            if (result > 0) {
                response.getWriter().write(
                    "{\"success\":true,\"message\":\"Blood request saved successfully.\"}"
                );
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write(
                    "{\"success\":false,\"message\":\"Request could not be saved.\"}"
                );
            }

        } catch (Exception e) {
    e.printStackTrace();

    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    response.getWriter().write(
        "{\"success\":false,\"message\":\"Database error while saving request.\"}"
    );
}
    }

    @Override
protected void doGet(HttpServletRequest request,
                     HttpServletResponse response)
        throws ServletException, IOException {

    response.setContentType("application/json");
    response.setCharacterEncoding("UTF-8");

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("userId") == null) {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write(
            "{\"success\":false,\"message\":\"Please log in again.\"}"
        );
        return;
    }

    int userId = (Integer) session.getAttribute("userId");

    String sql = """
        SELECT request_id, patient_name, blood_group,
               units_required, hospital_name, hospital_city,
               request_status
        FROM blood_requests
        WHERE user_id = ?
        ORDER BY request_date DESC
        """;

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {

                if (!first) {
                    json.append(",");
                }

                first = false;

                json.append("{")
                    .append("\"request_id\":").append(rs.getInt("request_id")).append(",")
                    .append("\"patient_name\":\"")
                    .append(escapeJson(rs.getString("patient_name"))).append("\",")
                    .append("\"blood_group\":\"")
                    .append(escapeJson(rs.getString("blood_group"))).append("\",")
                    .append("\"units_required\":").append(rs.getInt("units_required")).append(",")
                    .append("\"hospital_name\":\"")
                    .append(escapeJson(rs.getString("hospital_name"))).append("\",")
                    .append("\"hospital_city\":\"")
                    .append(escapeJson(rs.getString("hospital_city"))).append("\",")
                    .append("\"request_status\":\"")
                    .append(escapeJson(rs.getString("request_status"))).append("\"")
                    .append("}");
            }

            json.append("]");
            response.getWriter().write(json.toString());
        }

    } catch (Exception e) {
        e.printStackTrace();

        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.getWriter().write(
            "{\"success\":false,\"message\":\"Unable to load blood requests.\"}"
        );
    }
}

private String escapeJson(String value) {
    if (value == null) return "";

    return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
}
}
