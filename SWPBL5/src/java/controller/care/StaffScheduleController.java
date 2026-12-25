package controller.care;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import model.User;
import service.StaffScheduleService;
import service.SecurityAuditService;

/**
 * Controller lịch trực cá nhân, gửi nguyện vọng nghỉ và đổi ca cho Bác sĩ / Y tá / Chăm sóc viên (/staff/schedule).
 */
@WebServlet(name = "StaffScheduleController", urlPatterns = {"/staff/schedule"})
public class StaffScheduleController extends HttpServlet {
    private final StaffScheduleService service = new StaffScheduleService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = medicalStaff(request, response);
        if (user == null) return;

        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("scheduleToken") == null) session.setAttribute("scheduleToken", UUID.randomUUID().toString());
        }
        for (String key : new String[]{"scheduleSuccess", "scheduleError"}) {
            request.setAttribute(key, session.getAttribute(key));
            session.removeAttribute(key);
        }

        try {
            LocalDate weekDate = parseDate(text(request, "week"), StaffScheduleService.mondayOf(null));
            Map<String, Object> data = service.staffPortal(user.getUserId(), weekDate);
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                request.setAttribute(entry.getKey(), entry.getValue());
            }
            request.setAttribute("scheduleLoaded", true);
        } catch (IllegalArgumentException ex) {
            request.setAttribute("scheduleError", ex.getMessage());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Cannot load staff schedule portal", ex);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("scheduleError", "Không thể tải lịch trực cá nhân.");
        }
        request.getRequestDispatcher("/WEB-INF/views/care/staff-schedule.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = medicalStaff(request, response);
        if (user == null) return;

        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("scheduleToken");
        if (token == null || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Hãy tải lại trang.");
            return;
        }

        String weekParam = text(request, "week");
        try {
            String action = text(request, "action");
            String success;
            switch (action) {
                case "submitLeave":
                    service.submitLeave(user.getUserId(), parseDate(text(request, "leaveDate"), null),
                            text(request, "shiftType"), text(request, "reason"));
                    success = "Đã gửi nguyện vọng nghỉ phép tới Quản lý khoa.";
                    break;
                case "requestSwap":
                    service.requestSwap(user.getUserId(), integer(request, "myShiftId", 0),
                            integer(request, "targetShiftId", 0), text(request, "reason"));
                    success = "Đã gửi đề nghị đổi ca tới đồng nghiệp.";
                    break;
                case "respondSwap":
                    boolean accept = "accept".equals(text(request, "decision"));
                    service.respondPeerSwap(user.getUserId(), integer(request, "swapId", 0), accept);
                    success = accept ? "Đã đồng ý đổi ca; đang chờ Quản lý khoa phê duyệt." : "Đã từ chối đề nghị đổi ca.";
                    break;
                default:
                    throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
            session.setAttribute("scheduleSuccess", success);
        } catch (IllegalArgumentException ex) {
            session.setAttribute("scheduleError", ex.getMessage());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Staff schedule action failed", ex);
            session.setAttribute("scheduleError", "Không thể xử lý yêu cầu lúc này.");
        }

        String dest = request.getContextPath() + "/staff/schedule" + (weekParam.isEmpty() ? "" : "?week=" + weekParam);
        response.sendRedirect(response.encodeRedirectURL(dest));
    }

    private User medicalStaff(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login"));
            return null;
        }
        String role = user.getRoleName() == null ? "" : user.getRoleName().toUpperCase();
        if (!Arrays.asList("DOCTOR", "NURSE", "CAREGIVER").contains(role) || !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            SecurityAuditService.denied(request, user);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ nhân viên y tế đang hoạt động được truy cập lịch trực.");
            return null;
        }
        response.setHeader("Cache-Control", "no-store");
        return user;
    }

    private static String text(HttpServletRequest r, String key) {
        String value = r.getParameter(key);
        return value == null ? "" : value.trim();
    }
    private static int integer(HttpServletRequest r, String key, int fallback) {
        String value = text(r, key);
        if (value.isEmpty()) return fallback;
        try { return Integer.parseInt(value); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Giá trị số không hợp lệ."); }
    }
    private static LocalDate parseDate(String value, LocalDate fallback) {
        if (value == null || value.isEmpty()) {
            if (fallback != null) return fallback;
            throw new IllegalArgumentException("Ngày không hợp lệ.");
        }
        try { return LocalDate.parse(value); }
        catch (DateTimeParseException ex) { throw new IllegalArgumentException("Định dạng ngày không hợp lệ."); }
    }
}
