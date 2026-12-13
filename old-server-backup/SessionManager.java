package main.java.server;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {

    private static final Map<String, Integer> sessions =
            new ConcurrentHashMap<>();

    public static String createSession(int userId) {

        String sessionId = UUID.randomUUID().toString();

        sessions.put(sessionId, userId);

        return sessionId;
    }

    public static Integer getUserId(String sessionId) {

        if (sessionId == null || sessionId.isEmpty()) {
            return null;
        }

        return sessions.get(sessionId);
    }

    public static void removeSession(String sessionId) {

        if (sessionId != null) {
            sessions.remove(sessionId);
        }
    }
}