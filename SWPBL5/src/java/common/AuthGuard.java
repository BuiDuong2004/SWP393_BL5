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

    public static User requireRole(HttpServletRequest request, HttpServletResponse response, String... allowedRoles)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (user == null) {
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
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("deniedPath", request.getRequestURI().substring(request.getContextPath().length()));
            request.setAttribute("deniedRole", role);
            request.getRequestDispatcher("/views/common/access-denied.jsp").forward(request, response);
            return null;
        }
        return user;
    }
}
