package controller.manager;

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
 * Controller cho Manager quản lý:
 * 1) Phân công Bác sĩ / Y tá / Điều dưỡng theo phòng (P1-P5...)
 * 2) Lập & chốt lịch trực 3 ca 8 tiếng (work_shift)
 * 3) Duyệt nguyện vọng nghỉ phép & đổi ca cho nhân viên
 */
@WebServlet(name = "ManagerStaffController", urlPatterns = {"/manager/staff"})
public class ManagerStaffController extends HttpServlet {
    private final StaffScheduleService service = new StaffScheduleService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (manager(request, response) == null) return;

        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("staffToken") == null) session.setAttribute("staffToken", UUID.randomUUID().toString());
        }
        for (String key : new String[]{"staffSuccess", "staffError"}) {
            request.setAttribute(key, session.getAttribute(key));
            session.removeAttribute(key);
        }

        String tab = text(request, "tab");
        if (!Arrays.asList("rooms", "schedule", "requests", "staff").contains(tab)) tab = "rooms";
        request.setAttribute("activeTab", tab);

        try {
            LocalDate weekDate = parseDate(text(request, "week"), StaffScheduleService.mondayOf(null));
            Map<String, Object> data = service.managerDashboard(weekDate);
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                request.setAttribute(entry.getKey(), entry.getValue());
            }
            request.setAttribute("staffLoaded", true);
        } catch (IllegalArgumentException ex) {
            request.setAttribute("staffError", ex.getMessage());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Cannot load manager staff schedule dashboard", ex);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("staffError", "Không thể tải dữ liệu nhân sự và ca trực. Vui lòng kiểm tra kết nối DB.");
        }
        request.getRequestDispatcher("/WEB-INF/views/manager/staff-schedule.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = manager(request, response);
        if (user == null) return;

        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("staffToken");
        if (token == null || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Hãy tải lại trang.");
            return;
        }

        String weekParam = text(request, "week");
        String tab = text(request, "tab");
        if (!Arrays.asList("rooms", "schedule", "requests", "staff").contains(tab)) tab = "rooms";

        try {
            String action = text(request, "action");
            String success;
            switch (action) {
                case "assignRoomStaff":
                    String[] rawIds = request.getParameterValues("roomIds");
                    int[] roomIds = rawIds == null ? new int[0] : Arrays.stream(rawIds).mapToInt(ManagerStaffController::parse).toArray();
                    boolean sync = "1".equals(text(request, "syncPatients")) || "on".equals(text(request, "syncPatients"));
                    service.assignRoomStaff(roomIds, integer(request, "staffId", 0), text(request, "staffRole"),
                            sync, user.getUserId(), text(request, "note"));
                    success = "Đã cập nhật nhân viên phụ trách cho " + roomIds.length + " phòng.";
                    break;
                case "updateStaffConfig":
                    String maxRaw = text(request, "maxPatients");
                    Integer maxPatients = maxRaw.isEmpty() ? null : parse(maxRaw);
                    service.updateStaffConfig(integer(request, "staffId", 0), maxPatients, text(request, "employmentStatus"), user.getUserId());
                    success = "Đã cập nhật định mức và trạng thái nhân viên.";
                    break;
                case "updateQuota":
                    service.updateWeekQuota(parseDate(weekParam, null),
                            integer(request, "minDoctor", 1), integer(request, "minNurse", 1), integer(request, "minCaregiver", 1),
                            user.getUserId());
                    success = "Đã cập nhật định mức nhân sự tối thiểu cho mỗi ca trong tuần.";
                    break;
                case "addShift":
                    service.addShift(integer(request, "staffId", 0), parseDate(text(request, "shiftDate"), null),
                            text(request, "shiftType"), user.getUserId(), text(request, "note"));
                    success = "Đã thêm ca trực vào lịch tuần.";
                    break;
                case "removeShift":
                    service.removeShift(integer(request, "shiftId", 0), user.getUserId());
                    success = "Đã xóa ca trực khỏi lịch nháp.";
                    break;
                case "autoSchedule":
                    success = service.autoScheduleWeek(parseDate(weekParam, null), user.getUserId());
                    break;
                case "lockWeek":
                    service.lockWeek(parseDate(weekParam, null), user.getUserId());
                    success = "Đã chốt lịch tuần (LOCKED) và gửi thông báo cho nhân viên.";
                    break;
                case "unlockWeek":
                    service.unlockWeek(parseDate(weekParam, null), user.getUserId());
                    success = "Đã mở khóa lịch tuần về trạng thái Nháp (DRAFT).";
                    break;
                case "reviewLeave":
                    boolean approveLeave = "approve".equals(text(request, "decision"));
                    service.reviewLeave(integer(request, "leaveId", 0), approveLeave, user.getUserId());
                    success = approveLeave ? "Đã duyệt nguyện vọng nghỉ phép." : "Đã từ chối nguyện vọng nghỉ phép.";
                    break;
                case "reviewSwap":
                    boolean approveSwap = "approve".equals(text(request, "decision"));
                    service.reviewSwap(integer(request, "swapId", 0), approveSwap, user.getUserId());
                    success = approveSwap ? "Đã duyệt và hoán đổi 2 ca trực thành công." : "Đã từ chối yêu cầu đổi ca.";
                    break;
                case "directSwap":
                    service.directSwap(integer(request, "shift1Id", 0), integer(request, "shift2Id", 0), user.getUserId());
                    success = "Đã hoán đổi 2 ca trực cùng vai trò thành công.";
                    break;
                default:
                    throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
            session.setAttribute("staffSuccess", success);
        } catch (IllegalArgumentException ex) {
            session.setAttribute("staffError", ex.getMessage());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Staff schedule operation failed", ex);
            session.setAttribute("staffError", "Thao tác không thành công do lỗi cơ sở dữ liệu.");
        }

        StringBuilder dest = new StringBuilder(request.getContextPath()).append("/manager/staff?tab=").append(tab);
        if (!weekParam.isEmpty()) dest.append("&week=").append(weekParam);
        response.sendRedirect(response.encodeRedirectURL(dest.toString()));
    }

    private User manager(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login"));
            return null;
        }
        if (!"MANAGER".equalsIgnoreCase(user.getRoleName()) || !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            SecurityAuditService.denied(request, user);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ Manager đang hoạt động được quản lý nhân sự và ca trực.");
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
        return value.isEmpty() ? fallback : parse(value);
    }
    private static int parse(String value) {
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
