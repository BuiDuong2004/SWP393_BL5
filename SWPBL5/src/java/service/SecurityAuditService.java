package service;

import dao.SecurityAuditDAO;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.User;

public class SecurityAuditService {
    private static final Logger LOG = Logger.getLogger(SecurityAuditService.class.getName());
    private static final SecurityAuditDAO WRITER = new SecurityAuditDAO();
    private final SecurityAuditDAO dao = new SecurityAuditDAO();

    public static void login(HttpServletRequest request, Integer userId, String email, String status, String reason) {
        try {
            WRITER.insertLogin(userId, clean(email, 255), ip(request), clean(request.getHeader("User-Agent"), 512), status, clean(reason, 120));
        } catch (Exception ex) { LOG.log(Level.WARNING, "Cannot write login audit event", ex); }
    }

    public static void event(HttpServletRequest request, User actor, String action,
            String resourceType, String resourceId, String details) {
        eventWithStatus(request, actor, action, resourceType, resourceId, "SUCCESS", details);
    }

    public static void eventWithStatus(HttpServletRequest request, User actor, String action,
            String resourceType, String resourceId, String status, String details) {
        try {
            WRITER.insertEvent(actor == null ? null : actor.getUserId(), actor == null ? null : actor.getRoleName(),
                    action, resourceType, clean(resourceId, 180), clean(request.getMethod(), 10), ip(request),
                    clean(request.getHeader("User-Agent"), 512), clean(status, 20), clean(details, 1000));
        } catch (Exception ex) { LOG.log(Level.WARNING, "Cannot write security audit event " + action, ex); }
    }

    public static void denied(HttpServletRequest request, User actor) {
        try {
            String path = request.getRequestURI().substring(request.getContextPath().length());
            WRITER.insertEvent(actor == null ? null : actor.getUserId(), actor == null ? null : actor.getRoleName(),
                    "ACCESS_DENIED", "HTTP_REQUEST", clean(path, 180), clean(request.getMethod(), 10),
                    ip(request), clean(request.getHeader("User-Agent"), 512), "DENIED", null);
        } catch (Exception ex) { LOG.log(Level.WARNING, "Cannot write access-denied audit event", ex); }
    }

    private static String ip(HttpServletRequest request) { return clean(request.getRemoteAddr(), 45); }
    private static String clean(String value, int max) {
        if (value == null) return null;
        String cleaned = value.replace('\r', ' ').replace('\n', ' ').trim();
        return cleaned.length() <= max ? cleaned : cleaned.substring(0, max);
    }

    public List<Map<String, Object>> loginHistory(String q, String status, LocalDate from, LocalDate to, int limit, int offset)
            throws SQLException, ClassNotFoundException { return dao.loginHistory(q, status, from, to, limit, offset); }
    public int countLoginHistory(String q, String status, LocalDate from, LocalDate to)
            throws SQLException, ClassNotFoundException { return dao.countLoginHistory(q, status, from, to); }
    public List<Map<String, Object>> auditHistory(String q, String action, String status, LocalDate from, LocalDate to, int limit, int offset)
            throws SQLException, ClassNotFoundException { return dao.auditHistory(q, action, status, from, to, limit, offset); }
    public int countAuditHistory(String q, String action, String status, LocalDate from, LocalDate to)
            throws SQLException, ClassNotFoundException { return dao.countAuditHistory(q, action, status, from, to); }
}
