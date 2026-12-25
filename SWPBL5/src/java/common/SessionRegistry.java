package common;

import jakarta.servlet.http.HttpSession;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory session revocation for a single Tomcat instance. */
public final class SessionRegistry {
    private static final ConcurrentHashMap<Integer, Set<HttpSession>> SESSIONS = new ConcurrentHashMap<>();

    private SessionRegistry() { }

    public static void register(int userId, HttpSession session) {
        if (session != null) SESSIONS.computeIfAbsent(userId, ignored -> ConcurrentHashMap.newKeySet()).add(session);
    }

    public static void unregister(int userId, HttpSession session) {
        if (session == null) return;
        Set<HttpSession> sessions = SESSIONS.get(userId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) SESSIONS.remove(userId, sessions);
        }
    }

    public static int invalidateAll(int userId) {
        Set<HttpSession> sessions = SESSIONS.remove(userId);
        if (sessions == null) return 0;
        int invalidated = 0;
        for (HttpSession session : sessions) {
            try { session.invalidate(); invalidated++; }
            catch (IllegalStateException ignored) { }
        }
        return invalidated;
    }

    /** Removes entries whose container sessions expired or were invalidated elsewhere. */
    public static void cleanup() {
        SESSIONS.forEach((userId, sessions) -> {
            sessions.removeIf(session -> {
                try { session.getCreationTime(); return false; }
                catch (IllegalStateException ex) { return true; }
            });
            if (sessions.isEmpty()) SESSIONS.remove(userId, sessions);
        });
    }
}
