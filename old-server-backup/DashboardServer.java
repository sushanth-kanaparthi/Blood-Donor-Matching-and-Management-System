package main.java.server;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import main.java.database.DatabaseConnection;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;

public class DashboardServer {

    private static final int PORT = 8081;

    private static final Map<String, Integer> sessions =
            new HashMap<>();

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT),
                0
        );

        // ==============================
        // FRONTEND PAGES
        // ==============================

        server.createContext("/dashboard",DashboardServer::handleDashboard);

        server.createContext("/logout",DashboardServer::handleLogout);
       
        server.createContext("/register",DashboardServer::handleRegister);

        // ==============================
        // CSS AND JAVASCRIPT
        // ==============================

        server.createContext(
                "/css/style.css",
                DashboardServer::handleCSS
        );

        server.createContext(
                "/js/script.js",
                DashboardServer::handleJS
        );

        // ==============================
        // API
        // ==============================

        server.createContext(
                "/api/stats",
                DashboardServer::handleStats
        );

        server.createContext(
                "/api/donors",
                DashboardServer::handleDonors
        );

        server.createContext(
                "/api/match",
                DashboardServer::handleMatch
        );

        server.createContext(
                "/api/register",
                DashboardServer::handleRegisterUser
);

        server.setExecutor(null);

        server.start();

        System.out.println("------------------------------------------");
        System.out.println("Dashboard Server Started");
        System.out.println("Port: " + PORT);
        System.out.println("------------------------------------------");
        System.out.println("Dashboard:");
        System.out.println("http://localhost:8081/dashboard");
        System.out.println();
        System.out.println("Register:");
        System.out.println("http://localhost:8081/register");
        System.out.println("------------------------------------------");
    }

    // ============================================================
    // DASHBOARD PAGE
    // ============================================================

    private static void handleDashboard(
            HttpExchange exchange
    ) throws IOException {
        // Check whether the user is logged in
String sessionId = getSessionId(exchange);

Integer userId = SessionManager.getUserId(sessionId);

if (userId == null) {

    exchange.getResponseHeaders().set(
            "Location",
            "login"
    );

    exchange.sendResponseHeaders(302, -1);
    exchange.close();

    return;
}

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            sendResponse(
                    exchange,
                    "Method Not Allowed",
                    405
            );

            return;
        }

        try {

            Path filePath = Path.of(
                    "..",
                    "Frontend",
                    "dashboard.html"
            );

            if (!Files.exists(filePath)) {

                sendResponse(
                        exchange,
                        "dashboard.html not found.",
                        404
                );

                return;
            }

            String html = Files.readString(
                    filePath,
                    StandardCharsets.UTF_8
            );

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "text/html; charset=UTF-8"
            );

            sendResponse(
                    exchange,
                    html,
                    200
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    "Unable to load dashboard.",
                    500
            );
        }
    }


    // ============================================================
// LOGOUT
// ============================================================

private static void handleLogout(HttpExchange exchange) 
        throws IOException {
System.out.println("LOGOUT REQUEST RECEIVED");
    if (!exchange.getRequestMethod()
            .equalsIgnoreCase("POST")) {

        sendResponse(
                exchange,
                "Method Not Allowed",
                405
        );

        return;
    }

    // Get current session ID
    String sessionId = getSessionId(exchange);

    // Remove session
    SessionManager.removeSession(sessionId);

    // Clear browser cookie
    exchange.getResponseHeaders().add(
            "Set-Cookie",
            "SESSION_ID=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax"
    );

    // Return success instead of redirecting
    sendResponse(
            exchange,
            "Logout successful",
            200
    );
}
    // ============================================================
    // REGISTER PAGE
    // ============================================================

    private static void handleRegister(
            HttpExchange exchange
    ) throws IOException {

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            sendResponse(
                    exchange,
                    "Method Not Allowed",
                    405
            );

            return;
        }

        try {

            Path filePath = Path.of(
                    "..",
                    "Frontend",
                    "register.html"
            );

            if (!Files.exists(filePath)) {

                sendResponse(
                        exchange,
                        "register.html not found. " +
                        "Create Frontend/register.html first.",
                        404
                );

                return;
            }

            String html = Files.readString(
                    filePath,
                    StandardCharsets.UTF_8
            );

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "text/html; charset=UTF-8"
            );

            sendResponse(
                    exchange,
                    html,
                    200
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    "Unable to load registration page.",
                    500
            );
        }
    }

    // ============================================================
    // CSS
    // ============================================================

    private static void handleCSS(
            HttpExchange exchange
    ) throws IOException {

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            sendResponse(
                    exchange,
                    "Method Not Allowed",
                    405
            );

            return;
        }

        try {

            Path filePath = Path.of(
                    "..",
                    "Frontend",
                    "css",
                    "style.css"
            );

            if (!Files.exists(filePath)) {

                sendResponse(
                        exchange,
                        "style.css not found.",
                        404
                );

                return;
            }

            String css = Files.readString(
                    filePath,
                    StandardCharsets.UTF_8
            );

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "text/css; charset=UTF-8"
            );

            sendResponse(
                    exchange,
                    css,
                    200
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    "Unable to load CSS.",
                    500
            );
        }
    }

    // ============================================================
    // JAVASCRIPT
    // ============================================================

    private static void handleJS(
            HttpExchange exchange
    ) throws IOException {

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            sendResponse(
                    exchange,
                    "Method Not Allowed",
                    405
            );

            return;
        }

        try {

            Path filePath = Path.of(
                    "..",
                    "Frontend",
                    "js",
                    "script.js"
            );

            if (!Files.exists(filePath)) {

                sendResponse(
                        exchange,
                        "script.js not found.",
                        404
                );

                return;
            }

            String js = Files.readString(
                    filePath,
                    StandardCharsets.UTF_8
            );

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "application/javascript; charset=UTF-8"
            );

            sendResponse(
                    exchange,
                    js,
                    200
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    "Unable to load JavaScript.",
                    500
            );
        }
    }

    // ============================================================
    // STATISTICS API
    // ============================================================

    private static void handleStats(
            HttpExchange exchange
    ) throws IOException {

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            sendResponse(
                    exchange,
                    "Method Not Allowed",
                    405
            );

            return;
        }

        int totalDonors = 0;
        int availableDonors = 0;
        int totalRequests = 0;
        int pendingRequests = 0;

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            // Total donors
            String donorSQL =
                    "SELECT COUNT(*) FROM donors";

            try (PreparedStatement ps =
                         conn.prepareStatement(donorSQL);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    totalDonors = rs.getInt(1);
                }
            }

            // Available donors
            String availableSQL =
                    "SELECT COUNT(*) FROM donors " +
                    "WHERE availability = 'AVAILABLE'";

            try (PreparedStatement ps =
                         conn.prepareStatement(availableSQL);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    availableDonors = rs.getInt(1);
                }
            }

            // Total blood requests
            String requestSQL =
                    "SELECT COUNT(*) FROM blood_requests";

            try (PreparedStatement ps =
                         conn.prepareStatement(requestSQL);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    totalRequests = rs.getInt(1);
                }
            }

            // Pending requests
            String pendingSQL =
                    "SELECT COUNT(*) FROM blood_requests " +
                    "WHERE request_status = 'PENDING'";

            try (PreparedStatement ps =
                         conn.prepareStatement(pendingSQL);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    pendingRequests = rs.getInt(1);
                }
            }

            String json =
                    "{"
                    + "\"totalDonors\":" + totalDonors + ","
                    + "\"availableDonors\":" + availableDonors + ","
                    + "\"totalRequests\":" + totalRequests + ","
                    + "\"pendingRequests\":" + pendingRequests
                    + "}";

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            sendResponse(
                    exchange,
                    json,
                    200
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    "{\"error\":\"Database error\"}",
                    500
            );
        }
    }

    // ============================================================
    // DONORS API
    // ============================================================

    private static void handleDonors(
            HttpExchange exchange
    ) throws IOException {

        String method =
                exchange.getRequestMethod();

        if (method.equalsIgnoreCase("POST")) {

            registerDonor(exchange);

        } else if (method.equalsIgnoreCase("GET")) {

            getDonors(exchange);

        } else if (method.equalsIgnoreCase("DELETE")) {

            deleteDonor(exchange);

        } else {

            sendResponse(
                    exchange,
                    "Method Not Allowed",
                    405
            );
        }
    }

    // ============================================================
    // REGISTER DONOR
    // ============================================================

    private static void registerDonor(
        HttpExchange exchange
) throws IOException {

    try {
        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        Map<String, String> data = parseFormData(body);

        String name = data.get("name");
        String bloodGroup = data.get("bloodGroup");
        String ageText = data.get("age");
        String gender = data.get("gender");
        String phone = data.get("phone");
        String city = data.get("city");
        String availability = data.get("availability");
        String lastDonationDate = data.get("lastDonationDate");

        // Validate required fields
        if (name == null || name.isBlank()
                || bloodGroup == null || bloodGroup.isBlank()
                || ageText == null || ageText.isBlank()
                || gender == null || gender.isBlank()
                || phone == null || phone.isBlank()
                || city == null || city.isBlank()) {

            sendResponse(
                    exchange,
                    "All required donor fields must be provided.",
                    400
            );
            return;
        }

        int age;

        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            sendResponse(exchange, "Age must be a number.", 400);
            return;
        }

        if (age < 18 || age > 65) {
            sendResponse(
                    exchange,
                    "Donor age must be between 18 and 65.",
                    400
            );
            return;
        }

        String sql =
                "INSERT INTO donors " +
                "(name, user_id, blood_group, age, gender, phone, city, availability, last_donation_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name.trim());

            // Keep the existing user ID for this initial fix.
            ps.setInt(2, 1);

            ps.setString(3, bloodGroup);
            ps.setInt(4, age);
            ps.setString(5, gender);
            ps.setString(6, phone);
            ps.setString(7, city);

            if (availability == null || availability.isBlank()) {
                availability = "AVAILABLE";
            }

            ps.setString(8, availability);

            if (lastDonationDate == null || lastDonationDate.isBlank()) {
                ps.setNull(9, Types.DATE);
            } else {
                ps.setDate(
                        9,
                        java.sql.Date.valueOf(lastDonationDate)
                );
            }

            ps.executeUpdate();

            sendResponse(
                    exchange,
                    "Donor registered successfully.",
                    200
            );
        }

    } catch (Exception e) {
        e.printStackTrace();

        sendResponse(
                exchange,
                "Unable to register donor: " + e.getMessage(),
                500
        );
    }
}
    // ============================================================
    // GET DONORS
    // ============================================================

    private static void getDonors(
            HttpExchange exchange
    ) throws IOException {

        try {

            String sql =
                    "SELECT d.donor_id, " +
                    "d.user_id, " +
                    "d.name AS name, " +
                    "u.email, " +
                    "d.blood_group, " +
                    "d.age, " +
                    "d.gender, " +
                    "d.phone, " +
                    "d.city, " +
                    "d.availability, " +
                    "d.last_donation_date " +
                    "FROM donors d " +
                    "LEFT JOIN users u " +
                    "ON d.user_id = u.user_id";

            try (Connection conn =
                         DatabaseConnection.getConnection();
                 PreparedStatement ps =
                         conn.prepareStatement(sql);
                 ResultSet rs =
                         ps.executeQuery()) {

                StringBuilder json =
                        new StringBuilder();

                json.append("[");

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        json.append(",");
                    }

                    first = false;

                    json.append("{");

                    json.append(
                            "\"donorId\":"
                                    + rs.getInt("donor_id")
                    );

                    json.append(",");

                    json.append(
                            "\"userId\":"
                                    + rs.getInt("user_id")
                    );

                    json.append(",");

                    json.append(
                            "\"name\":\""
                                    + escapeJson(
                                    rs.getString("name")
                            )
                                    + "\""
                    );

                    json.append(",");

                    json.append(
                            "\"email\":\""
                                    + escapeJson(
                                    rs.getString("email")
                            )
                                    + "\""
                    );

                    json.append(",");

                    json.append(
                            "\"bloodGroup\":\""
                                    + escapeJson(
                                    rs.getString("blood_group")
                            )
                                    + "\""
                    );

                    json.append(",");

                    json.append(
                            "\"age\":"
                                    + rs.getInt("age")
                    );

                    json.append(",");

                    json.append(
                            "\"gender\":\""
                                    + escapeJson(
                                    rs.getString("gender")
                            )
                                    + "\""
                    );

                    json.append(",");

                    json.append(
                            "\"phone\":\""
                                    + escapeJson(
                                    rs.getString("phone")
                            )
                                    + "\""
                    );

                    json.append(",");

                    json.append(
                            "\"city\":\""
                                    + escapeJson(
                                    rs.getString("city")
                            )
                                    + "\""
                    );

                    json.append(",");

                    json.append(
                            "\"availability\":\""
                                    + escapeJson(
                                    rs.getString("availability")
                            )
                                    + "\""
                    );

                    json.append(",");

                    java.sql.Date date =
                            rs.getDate(
                                    "last_donation_date"
                            );

                    if (date == null) {

                        json.append(
                                "\"lastDonationDate\":null"
                        );

                    } else {

                        json.append(
                                "\"lastDonationDate\":\""
                                        + date
                                        + "\""
                        );
                    }

                    json.append("}");
                }

                json.append("]");

                exchange.getResponseHeaders().set(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                sendResponse(
                        exchange,
                        json.toString(),
                        200
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    "{\"error\":\"Unable to retrieve donors\"}",
                    500
            );
        }
    }

    // ============================================================
    // DELETE DONOR
    // ============================================================

    private static void deleteDonor(
            HttpExchange exchange
    ) throws IOException {

        try {

            URI uri =
                    exchange.getRequestURI();

            String query =
                    uri.getQuery();

            if (query == null ||
                    !query.contains("id=")) {

                sendResponse(
                        exchange,
                        "Donor ID is required.",
                        400
                );

                return;
            }

            Map<String, String> params =
                    parseQuery(query);

            String idText =
                    params.get("id");

            if (idText == null) {

                sendResponse(
                        exchange,
                        "Donor ID is required.",
                        400
                );

                return;
            }

            int donorId;

            try {

                donorId =
                        Integer.parseInt(idText);

            } catch (NumberFormatException e) {

                sendResponse(
                        exchange,
                        "Invalid donor ID.",
                        400
                );

                return;
            }

            String sql =
                    "DELETE FROM donors " +
                    "WHERE donor_id = ?";

            try (Connection conn =
                         DatabaseConnection.getConnection();
                 PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setInt(
                        1,
                        donorId
                );

                int rows =
                        ps.executeUpdate();

                if (rows > 0) {

                    sendResponse(
                            exchange,
                            "Donor deleted successfully.",
                            200
                    );

                } else {

                    sendResponse(
                            exchange,
                            "Donor not found.",
                            404
                    );
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    "Unable to delete donor: "
                            + e.getMessage(),
                    500
            );
        }
    }

    // ============================================================
    // FIND / MATCH DONOR
    // ============================================================

    private static void handleMatch(
            HttpExchange exchange
    ) throws IOException {

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            sendResponse(
                    exchange,
                    "Method Not Allowed",
                    405
            );

            return;
        }

        try {

            URI uri =
                    exchange.getRequestURI();

            String query =
                    uri.getQuery();

            Map<String, String> params =
                    parseQuery(
                            query == null
                                    ? ""
                                    : query
                    );

            String bloodGroup =
                    params.get("bloodGroup");

            String city =
                    params.get("city");

            if (bloodGroup == null ||
                    bloodGroup.isBlank()) {

                sendResponse(
                        exchange,
                        "Blood group is required.",
                        400
                );

                return;
            }

            String sql;

            if (city == null ||
                    city.isBlank()) {

                sql =
                        "SELECT d.donor_id, " +
                        "u.name, " +
                        "u.email, " +
                        "d.blood_group, " +
                        "d.age, " +
                        "d.gender, " +
                        "d.phone, " +
                        "d.city, " +
                        "d.availability " +
                        "FROM donors d " +
                        "LEFT JOIN users u " +
                        "ON d.user_id = u.user_id " +
                        "WHERE d.blood_group = ? " +
                        "AND d.availability = 'AVAILABLE'";

            } else {

                sql =
                        "SELECT d.donor_id, " +
                        "u.name, " +
                        "u.email, " +
                        "d.blood_group, " +
                        "d.age, " +
                        "d.gender, " +
                        "d.phone, " +
                        "d.city, " +
                        "d.availability " +
                        "FROM donors d " +
                        "LEFT JOIN users u " +
                        "ON d.user_id = u.user_id " +
                        "WHERE d.blood_group = ? " +
                        "AND d.city = ? " +
                        "AND d.availability = 'AVAILABLE'";
            }

            try (Connection conn =
                         DatabaseConnection.getConnection();
                 PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setString(
                        1,
                        bloodGroup
                );

                if (city != null &&
                        !city.isBlank()) {

                    ps.setString(
                            2,
                            city
                    );
                }

                try (ResultSet rs =
                             ps.executeQuery()) {

                    StringBuilder json =
                            new StringBuilder();

                    json.append("[");

                    boolean first = true;

                    while (rs.next()) {

                        if (!first) {
                            json.append(",");
                        }

                        first = false;

                        json.append("{");

                        json.append(
                                "\"donorId\":"
                                        + rs.getInt(
                                        "donor_id"
                                )
                        );

                        json.append(",");

                        json.append(
                                "\"name\":\""
                                        + escapeJson(
                                        rs.getString("name")
                                )
                                        + "\""
                        );

                        json.append(",");

                        json.append(
                                "\"email\":\""
                                        + escapeJson(
                                        rs.getString("email")
                                )
                                        + "\""
                        );

                        json.append(",");

                        json.append(
                                "\"bloodGroup\":\""
                                        + escapeJson(
                                        rs.getString("blood_group")
                                )
                                        + "\""
                        );

                        json.append(",");

                        json.append(
                                "\"age\":"
                                        + rs.getInt("age")
                        );

                        json.append(",");

                        json.append(
                                "\"gender\":\""
                                        + escapeJson(
                                        rs.getString("gender")
                                )
                                        + "\""
                        );

                        json.append(",");

                        json.append(
                                "\"phone\":\""
                                        + escapeJson(
                                        rs.getString("phone")
                                )
                                        + "\""
                        );

                        json.append(",");

                        json.append(
                                "\"city\":\""
                                        + escapeJson(
                                        rs.getString("city")
                                )
                                        + "\""
                        );

                        json.append(",");

                        json.append(
                                "\"availability\":\""
                                        + escapeJson(
                                        rs.getString("availability")
                                )
                                        + "\""
                        );

                        json.append("}");
                    }

                    json.append("]");

                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "application/json; charset=UTF-8"
                    );

                    sendResponse(
                            exchange,
                            json.toString(),
                            200
                    );
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    "{\"error\":\"Unable to find matching donors\"}",
                    500
            );
        }
    }

    // ============================================================
// REGISTER USER + DONOR
// ============================================================

private static void handleRegisterUser(
        HttpExchange exchange
) throws IOException {

    if (!exchange.getRequestMethod()
            .equalsIgnoreCase("POST")) {

        sendResponse(
                exchange,
                "Method Not Allowed",
                405
        );

        return;
    }

    try {

        String body =
                new String(
                        exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8
                );

        Map<String, String> data =
                parseFormData(body);


        String name =
                data.get("name");

        String email =
                data.get("email");

        String password =
                data.get("password");

        String bloodGroup =
                data.get("bloodGroup");

        String ageText =
                data.get("age");

        String gender =
                data.get("gender");

        String phone =
                data.get("phone");

        String city =
                data.get("city");

        String lastDonationDate =
                data.get("lastDonationDate");


        // =========================
        // VALIDATION
        // =========================

        if (name == null ||
                email == null ||
                password == null ||
                bloodGroup == null ||
                ageText == null ||
                gender == null ||
                phone == null ||
                city == null) {

            sendResponse(
                    exchange,
                    "All required fields must be provided.",
                    400
            );

            return;
        }


        int age;

        try {

            age =
                    Integer.parseInt(ageText);

        } catch (NumberFormatException e) {

            sendResponse(
                    exchange,
                    "Age must be a number.",
                    400
            );

            return;
        }


        // =========================
        // DATABASE TRANSACTION
        // =========================

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);


            // =========================
            // CHECK EMAIL
            // =========================

            String checkSQL =
                    "SELECT user_id FROM users WHERE email = ?";

            try (PreparedStatement checkPS =
                         conn.prepareStatement(checkSQL)) {

                checkPS.setString(1, email);

                try (ResultSet rs =
                             checkPS.executeQuery()) {

                    if (rs.next()) {

                        sendResponse(
                                exchange,
                                "Email already registered.",
                                409
                        );

                        return;
                    }
                }
            }


            // =========================
            // INSERT USER
            // =========================

            String userSQL =
                    "INSERT INTO users " +
                    "(name, email, password, role) " +
                    "VALUES (?, ?, ?, 'DONOR')";

            int userId;


            try (PreparedStatement userPS =
                         conn.prepareStatement(
                                 userSQL,
                                 Statement.RETURN_GENERATED_KEYS
                         )) {

                userPS.setString(1, name);
                userPS.setString(2, email);
                userPS.setString(3, password);

                userPS.executeUpdate();


                try (ResultSet keys =
                             userPS.getGeneratedKeys()) {

                    if (!keys.next()) {

                        conn.rollback();

                        sendResponse(
                                exchange,
                                "Unable to create user account.",
                                500
                        );

                        return;
                    }

                    userId =
                            keys.getInt(1);
                }
            }


            // =========================
            // INSERT DONOR
            // =========================

            // =========================
// INSERT DONOR
// =========================

String donorSQL =
        "INSERT INTO donors " +
        "(name, user_id, blood_group, age, gender, phone, city, availability, last_donation_date) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

try (PreparedStatement donorPS =
             conn.prepareStatement(donorSQL)) {

    donorPS.setString(1, name);

    donorPS.setInt(2, userId);

    donorPS.setString(3, bloodGroup);

    donorPS.setInt(4, age);

    donorPS.setString(5, gender);

    donorPS.setString(6, phone);

    donorPS.setString(7, city);

    donorPS.setString(8, "AVAILABLE");

    if (lastDonationDate == null ||
            lastDonationDate.isBlank()) {

        donorPS.setNull(
                9,
                Types.DATE
        );

    } else {

        donorPS.setDate(
                9,
                java.sql.Date.valueOf(
                        lastDonationDate
                )
        );
    }

    donorPS.executeUpdate();
}


            // =========================
            // COMMIT
            // =========================

            conn.commit();


            sendResponse(
                    exchange,
                    "Registration successful.",
                    200
            );

        }

    } catch (SQLIntegrityConstraintViolationException e) {

        e.printStackTrace();

        sendResponse(
                exchange,
                "Email already exists.",
                409
        );

    } catch (Exception e) {

        e.printStackTrace();

        sendResponse(
                exchange,
                "Registration failed: "
                        + e.getMessage(),
                500
        );
    }
}
    // ============================================================
    // PARSE FORM DATA
    // ============================================================

    private static Map<String, String> parseFormData(
            String body
    ) {

        Map<String, String> data =
                new HashMap<>();

        if (body == null ||
                body.isBlank()) {

            return data;
        }

        String[] pairs =
                body.split("&");

        for (String pair : pairs) {

            String[] parts =
                    pair.split(
                            "=",
                            2
                    );

            if (parts.length == 2) {

                String key =
                        URLDecoder.decode(
                                parts[0],
                                StandardCharsets.UTF_8
                        );

                String value =
                        URLDecoder.decode(
                                parts[1],
                                StandardCharsets.UTF_8
                        );

                data.put(
                        key,
                        value
                );
            }
        }

        return data;
    }

    // ============================================================
    // PARSE QUERY PARAMETERS
    // ============================================================

    private static Map<String, String> parseQuery(
            String query
    ) {

        Map<String, String> params =
                new HashMap<>();

        if (query == null ||
                query.isBlank()) {

            return params;
        }

        String[] pairs =
                query.split("&");

        for (String pair : pairs) {

            String[] parts =
                    pair.split(
                            "=",
                            2
                    );

            if (parts.length == 2) {

                String key =
                        URLDecoder.decode(
                                parts[0],
                                StandardCharsets.UTF_8
                        );

                String value =
                        URLDecoder.decode(
                                parts[1],
                                StandardCharsets.UTF_8
                        );

                params.put(
                        key,
                        value
                );
            }
        }

        return params;
    }

    // ============================================================
    // ESCAPE JSON
    // ============================================================

    private static String escapeJson(
            String value
    ) {

        if (value == null) {
            return "";
        }

        return value
                .replace(
                        "\\",
                        "\\\\"
                )
                .replace(
                        "\"",
                        "\\\""
                )
                .replace(
                        "\n",
                        "\\n"
                )
                .replace(
                        "\r",
                        "\\r"
                );
    }

    // ============================================================
    // SEND RESPONSE
    // ============================================================

    private static void sendResponse(
        HttpExchange exchange,
        String response,
        int statusCode
) throws IOException {

    byte[] bytes =
            response.getBytes(
                    StandardCharsets.UTF_8
            );

    // CORS
    exchange.getResponseHeaders().set(
            "Access-Control-Allow-Origin",
            "*"
    );

    exchange.getResponseHeaders().set(
            "Access-Control-Allow-Methods",
            "GET, POST, DELETE, OPTIONS"
    );

    exchange.getResponseHeaders().set(
            "Access-Control-Allow-Headers",
            "Content-Type"
    );

    // Set default content type only if one
    // has not already been specified.
    if (exchange.getResponseHeaders()
            .getFirst("Content-Type") == null) {

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain; charset=UTF-8"
        );
    }

    exchange.sendResponseHeaders(
            statusCode,
            bytes.length
    );

    try (OutputStream os =
                 exchange.getResponseBody()) {

        os.write(bytes);
    }
}
private static String getSessionId(
        HttpExchange exchange
) {

    String cookieHeader =
            exchange.getRequestHeaders().getFirst("Cookie");

    if (cookieHeader == null) {
        return null;
    }

    String[] cookies = cookieHeader.split(";");

    for (String cookie : cookies) {

        String[] parts = cookie.trim().split("=", 2);

        if (parts.length == 2 &&
                parts[0].equals("SESSION_ID")) {

            return parts[1];
        }
    }

    return null;
}
}