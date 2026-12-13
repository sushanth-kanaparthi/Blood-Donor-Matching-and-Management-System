package main.java.server;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import main.java.database.DatabaseConnection;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class LoginServer {
       
    public static void main(String[] args) {

        try {

            HttpServer server =
                    HttpServer.create(
                            new InetSocketAddress(8080),
                            0
                    );

            // Login page
            server.createContext(
                    "/login",
                    LoginServer::handleLogin
            );

            // Login CSS
            server.createContext(
                    "/css/style.css",
                    LoginServer::handleCSS
            );

            // Login JavaScript
            server.createContext(
                    "/js/login.js",
                    LoginServer::handleJS
            );

            server.setExecutor(null);

            System.out.println(
                    "Login server started."
            );

            System.out.println(
                    "Open:login"
            );

            server.start();

        } catch (Exception e) {

            System.out.println(
                    "Failed to start Login Server."
            );

            e.printStackTrace();
        }
    }


    // ==================================================
    // LOGIN PAGE + LOGIN API
    // ==================================================

    private static void handleLogin(
            HttpExchange exchange)
            throws IOException {

        String method =
                exchange.getRequestMethod();


        // ==================================================
        // GET → SHOW LOGIN PAGE
        // ==================================================

        if (method.equalsIgnoreCase("GET")) {

            File file =
                    new File(
                            "../Frontend/login.html"
                    );


            if (!file.exists()) {

                sendResponse(
                        exchange,
                        404,
                        "login.html not found.",
                        "text/plain; charset=UTF-8"
                );

                return;
            }


            byte[] bytes =
                    Files.readAllBytes(
                            file.toPath()
                    );


            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "text/html; charset=UTF-8"
            );


            exchange.getResponseHeaders().set(
                    "Cache-Control",
                    "no-cache"
            );


            exchange.sendResponseHeaders(
                    200,
                    bytes.length
            );


            try (
                    OutputStream output =
                            exchange.getResponseBody()
            ) {

                output.write(bytes);
            }

            return;
        }


        // ==================================================
        // OPTIONS
        // ==================================================

        if (method.equalsIgnoreCase("OPTIONS")) {

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Methods",
                    "GET, POST, OPTIONS"
            );

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Headers",
                    "Content-Type"
            );

            exchange.sendResponseHeaders(
                    204,
                    -1
            );

            exchange.close();

            return;
        }


        // ==================================================
        // POST → LOGIN
        // ==================================================

        if (!method.equalsIgnoreCase("POST")) {

            sendResponse(
                    exchange,
                    405,
                    "Method not allowed.",
                    "text/plain; charset=UTF-8"
            );

            return;
        }


        try {

            // ------------------------------------------
            // CORS
            // ------------------------------------------

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Origin",
                    "*"
            );

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Methods",
                    "GET, POST, OPTIONS"
            );

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Headers",
                    "Content-Type"
            );


            // ------------------------------------------
            // Read request body
            // ------------------------------------------

            String body =
                    new String(
                            exchange.getRequestBody()
                                    .readAllBytes(),
                            StandardCharsets.UTF_8
                    );


            // ------------------------------------------
            // Get email and password
            // ------------------------------------------

            String email =
                    getValue(
                            body,
                            "email"
                    );


            String password =
                    getValue(
                            body,
                            "password"
                    );


            // ------------------------------------------
            // Validation
            // ------------------------------------------

            if (email.isEmpty() ||
                password.isEmpty()) {

                sendResponse(
                        exchange,
                        400,
                        "Email and password are required.",
                        "text/plain; charset=UTF-8"
                );

                return;
            }


            // ------------------------------------------
            // JDBC
            // ------------------------------------------

            String sql = "SELECT * FROM users WHERE email = ? AND password = ? AND role = 'ADMIN'";


            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        email
                );

                statement.setString(
                        2,
                        password
                );


                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (resultSet.next()) {

                        int userId =
                                resultSet.getInt(
                                        "user_id"
                                );
                                String sessionId = SessionManager.createSession(userId);

        exchange.getResponseHeaders().add(
        "Set-Cookie",
        "SESSION_ID=" + sessionId + "; Path=/; HttpOnly"
        );

                        String name =
                                resultSet.getString(
                                        "name"
                                );


                        String role =
                                resultSet.getString(
                                        "role"
                                );


                        String response =
                                "LOGIN_SUCCESS|"
                                + userId
                                + "|"
                                + name
                                + "|"
                                + role;


                        sendResponse(
                                exchange,
                                200,
                                response,
                                "text/plain; charset=UTF-8"
                        );


                    } else {

                        sendResponse(
                                exchange,
                                401,
                                "Invalid email or password.",
                                "text/plain; charset=UTF-8"
                        );
                    }
                }
            }


        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "Login server error.",
                    "text/plain; charset=UTF-8"
            );
        }
    }


    // ==================================================
    // CSS
    // ==================================================

    private static void handleCSS(
            HttpExchange exchange)
            throws IOException {

        File file =
                new File(
                        "../Frontend/css/style.css"
                );


        if (!file.exists()) {

            sendResponse(
                    exchange,
                    404,
                    "style.css not found.",
                    "text/plain; charset=UTF-8"
            );

            return;
        }


        byte[] bytes =
                Files.readAllBytes(
                        file.toPath()
                );


        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/css; charset=UTF-8"
        );


        exchange.sendResponseHeaders(
                200,
                bytes.length
        );


        try (
                OutputStream output =
                        exchange.getResponseBody()
        ) {

            output.write(bytes);
        }
    }


    // ==================================================
    // LOGIN JAVASCRIPT
    // ==================================================

    private static void handleJS(
            HttpExchange exchange)
            throws IOException {

        File file =
                new File(
                        "../Frontend/js/login.js"
                );


        if (!file.exists()) {

            sendResponse(
                    exchange,
                    404,
                    "login.js not found.",
                    "text/plain; charset=UTF-8"
            );

            return;
        }


        byte[] bytes =
                Files.readAllBytes(
                        file.toPath()
                );


        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/javascript; charset=UTF-8"
        );


        exchange.sendResponseHeaders(
                200,
                bytes.length
        );


        try (
                OutputStream output =
                        exchange.getResponseBody()
        ) {

            output.write(bytes);
        }
    }


    // ==================================================
    // GET FORM VALUE
    // ==================================================

    private static String getValue(
            String body,
            String key) {

        if (body == null ||
            body.isEmpty()) {

            return "";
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

                try {

                    String currentKey =
                            URLDecoder.decode(
                                    parts[0],
                                    StandardCharsets.UTF_8
                            );


                    String currentValue =
                            URLDecoder.decode(
                                    parts[1],
                                    StandardCharsets.UTF_8
                            );


                    if (currentKey.equals(key)) {

                        return currentValue;
                    }

                } catch (Exception e) {

                    return "";
                }
            }
        }


        return "";
    }


    // ==================================================
    // SEND RESPONSE
    // ==================================================

    private static void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response,
            String contentType)
            throws IOException {

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin",
                "*"
        );


        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods",
                "GET, POST, OPTIONS"
        );


        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers",
                "Content-Type"
        );


        exchange.getResponseHeaders().set(
                "Content-Type",
                contentType
        );


        byte[] bytes =
                response.getBytes(
                        StandardCharsets.UTF_8
                );


        exchange.sendResponseHeaders(
                statusCode,
                bytes.length
        );


        try (
                OutputStream output =
                        exchange.getResponseBody()
        ) {

            output.write(bytes);
        }
    }
}