package common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import model.User;
import service.SecurityAuditService;

/** Shared authentication, role-guard, and local MySQL date/time reader helpers. */
public final class AuthGuard {

    private static final DateTimeFormatter DISPLAY_DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private AuthGuard() {
    }

    /**
     * Reads MySQL DATETIME as wall-clock LocalDateTime so serverTimezone=UTC on DBContext
     * does not shift local Vietnam timestamps by +7 hours.
     */
    public static Timestamp readTimestamp(ResultSet rs, String column) throws SQLException {
        LocalDateTime ldt = rs.getObject(column, LocalDateTime.class);
        return ldt == null ? null : Timestamp.valueOf(ldt);
    }

    public static Date readDate(ResultSet rs, String column) throws SQLException {
        LocalDate ld = rs.getObject(column, LocalDate.class);
        return ld == null ? null : Date.valueOf(ld);
    }

    public static String formatDateTime(ResultSet rs, String column) throws SQLException {
        LocalDateTime ldt = rs.getObject(column, LocalDateTime.class);
        return ldt == null ? "" : ldt.format(DISPLAY_DT_FMT);
    }

    public static Integer parseOptionalInt(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static User requireRole(HttpServletRequest request, HttpServletResponse response, String... allowedRoles)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (user == null) {
            SecurityAuditService.denied(request, null);
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login"));
            return null;
        }
        if (allowedRoles != null && allowedRoles.length > 0) {
            String role = user.getRoleName();
            for (String allowed : allowedRoles) {
                if (allowed.equalsIgnoreCase(role)) {
                    return user;
                }
            }
            SecurityAuditService.denied(request, user);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("deniedPath", request.getRequestURI().substring(request.getContextPath().length()));
            request.setAttribute("deniedRole", role);
            request.getRequestDispatcher("/views/common/access-denied.jsp").forward(request, response);
            return null;
        }
        return user;
    }

    /** Đảm bảo session có sẵn CSRF token và gắn vào attribute csrfToken cho JSP. */
    public static String ensureCsrfToken(HttpServletRequest request, String sessionAttribute) {
        HttpSession session = request.getSession();
        String token;
        synchronized (session) {
            token = (String) session.getAttribute(sessionAttribute);
            if (token == null) {
                token = java.util.UUID.randomUUID().toString();
                session.setAttribute(sessionAttribute, token);
            }
        }
        request.setAttribute("csrfToken", token);
        return token;
    }

    /** Kiểm tra CSRF token từ form parameter hoặc header X-CSRF-Token; trả false nếu đã ghi lỗi 403/400. */
    public static boolean verifyCsrfToken(HttpServletRequest request, HttpServletResponse response,
            String sessionAttribute) throws IOException {
        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(sessionAttribute);
        String supplied = request.getHeader("X-CSRF-Token");
        if (supplied == null) {
            try {
                supplied = request.getParameter("csrfToken");
            } catch (IllegalStateException ex) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Dữ liệu gửi lên vượt quá dung lượng cho phép.");
                return false;
            }
        }
        if (expected == null || !expected.equals(supplied)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Hãy tải lại trang.");
            return false;
        }
        return true;
    }
}
