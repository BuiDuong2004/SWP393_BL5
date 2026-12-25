package controller.admin;

import common.SessionRegistry;
import dao.UserDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import model.User;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Refreshes account status for any authenticated request, including direct-controller routes. */
@WebFilter("/*")
public class AccountStatusFilter implements Filter {
    private static final Logger LOG = Logger.getLogger(AccountStatusFilter.class.getName());
    private final UserDAO users = new UserDAO();

    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User user = null;
        try { if (session != null) { Object value = session.getAttribute("currentUser"); if (value instanceof User) user = (User) value; } }
        catch (IllegalStateException ignored) { session = null; }
        if (user == null || isStaticResource(req.getRequestURI())) { chain.doFilter(request, response); return; }
        try {
            String status = users.findStatusByUserId(user.getUserId());
            if (!"ACTIVE".equalsIgnoreCase(status)) {
                SessionRegistry.unregister(user.getUserId(), session);
                try { session.invalidate(); } catch (IllegalStateException ignored) { }
                res.sendRedirect(res.encodeRedirectURL(req.getContextPath() + "/login?locked=1"));
                return;
            }
            SessionRegistry.register(user.getUserId(), session);
            SessionRegistry.cleanup();
        } catch (SQLException | ClassNotFoundException ex) {
            LOG.log(Level.SEVERE, "Cannot verify account status for authenticated request", ex);
            res.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Account status could not be verified.");
            return;
        }
        chain.doFilter(request, response);
    }

    private static boolean isStaticResource(String uri) {
        String path = uri.toLowerCase(java.util.Locale.ROOT);
        return path.matches(".*\\.(css|js|png|jpg|jpeg|gif|svg|ico|woff2?|ttf|map)$");
    }
}
