package controller.admin;

import common.AuthGuard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import model.User;
import service.SecurityAuditService;

@WebServlet(name = "AdminSecurityController", urlPatterns = {"/admin/security-audit"})
public class AdminSecurityController extends HttpServlet {
    private static final int PAGE_SIZE = 20;
    private final SecurityAuditService service = new SecurityAuditService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User admin = AuthGuard.requireRole(request, response, "ADMIN");
        if (admin == null) return;
        request.setCharacterEncoding("UTF-8");

        String q = limit(request.getParameter("q"), 100);
        String loginStatus = oneOf(request.getParameter("loginStatus"), "SUCCESS", "FAILED");
        String auditStatus = oneOf(request.getParameter("auditStatus"), "SUCCESS", "FAILED", "DENIED");
        String action = oneOf(request.getParameter("action"), "CREATE_USER", "LOCK_USER", "LOCK_ACCOUNT",
                "UNLOCK_USER", "UNLOCK_ACCOUNT", "FORCE_LOGOUT", "CHANGE_ROLE", "APPROVE_STAFF", "APPROVE_ADMISSION",
                "ACTIVATE_USER", "LOGOUT", "REJECT_ADMISSION", "ASSIGN_BED", "RELEASE_BED", "UPDATE_FACILITY", "CREATE_CARE_PLAN",
                "CREATE_CARE_REQUEST", "SUBMIT_ADMISSION_REQUEST", "RECORD_CARE_TASK_RESULT", "ACCESS_DENIED");
        LocalDate from = parseDate(request.getParameter("from"));
        LocalDate to = parseDate(request.getParameter("to"));
        boolean badDate = hasDate(request.getParameter("from")) && from == null || hasDate(request.getParameter("to")) && to == null;
        if (badDate) request.setAttribute("error", "Ngày lọc không hợp lệ.");
        if (from != null && to != null && from.isAfter(to)) {
            request.setAttribute("error", "Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
            from = null; to = null;
        }
        request.setAttribute("q", q);
        request.setAttribute("loginStatus", loginStatus);
        request.setAttribute("auditStatus", auditStatus);
        request.setAttribute("action", action);
        request.setAttribute("from", request.getParameter("from"));
        request.setAttribute("to", request.getParameter("to"));

        int loginPage = page(request.getParameter("loginPage"));
        int auditPage = page(request.getParameter("auditPage"));
        try {
            int loginCount = service.countLoginHistory(q, loginStatus, from, to);
            int failedCount = service.countLoginHistory(q, "FAILED", from, to);
            int auditCount = service.countAuditHistory(q, action, auditStatus, from, to);
            int deniedCount = service.countAuditHistory(q, "ACCESS_DENIED", "DENIED", from, to);
            loginPage = Math.min(loginPage, pages(loginCount));
            auditPage = Math.min(auditPage, pages(auditCount));
            request.setAttribute("loginHistory", service.loginHistory(q, loginStatus, from, to, PAGE_SIZE, (loginPage - 1) * PAGE_SIZE));
            request.setAttribute("failedLogins", service.loginHistory(q, "FAILED", from, to, PAGE_SIZE, (loginPage - 1) * PAGE_SIZE));
            request.setAttribute("auditHistory", service.auditHistory(q, action, auditStatus, from, to, PAGE_SIZE, (auditPage - 1) * PAGE_SIZE));
            request.setAttribute("deniedHistory", service.auditHistory(q, "ACCESS_DENIED", "DENIED", from, to, PAGE_SIZE, (auditPage - 1) * PAGE_SIZE));
            request.setAttribute("loginCount", loginCount); request.setAttribute("failedCount", failedCount);
            request.setAttribute("auditCount", auditCount); request.setAttribute("deniedCount", deniedCount);
            request.setAttribute("loginPage", loginPage); request.setAttribute("loginPages", pages(loginCount));
            request.setAttribute("auditPage", auditPage); request.setAttribute("auditPages", pages(auditCount));
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load security audit dashboard failed", ex);
            request.setAttribute("error", "Không thể tải dữ liệu audit. Kiểm tra migration và kết nối database.");
        }
        request.getRequestDispatcher("/views/admin/security-audit.jsp").forward(request, response);
    }

    private static int page(String value) {
        try { return Math.max(1, Integer.parseInt(value)); } catch (RuntimeException ex) { return 1; }
    }
    private static int pages(int count) { return Math.max(1, (count + PAGE_SIZE - 1) / PAGE_SIZE); }
    private static String limit(String value, int max) {
        if (value == null) return "";
        value = value.trim(); return value.length() <= max ? value : value.substring(0, max);
    }
    private static String oneOf(String value, String... options) {
        if (value == null || value.trim().isEmpty()) return "";
        for (String option : options) if (option.equals(value)) return value;
        return "";
    }
    private static LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try { return LocalDate.parse(value.trim()); } catch (DateTimeParseException ex) { return null; }
    }
    private static boolean hasDate(String value) { return value != null && !value.trim().isEmpty(); }
}
