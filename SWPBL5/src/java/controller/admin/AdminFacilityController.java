package controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import model.User;
import service.FacilityService;
import service.SecurityAuditService;

/**
 * Controller cấu hình phòng và giường theo tiêu chuẩn y tế dành riêng cho ADMIN (/admin/facility).
 */
@WebServlet(name = "AdminFacilityController", urlPatterns = {"/admin/facility"})
public class AdminFacilityController extends HttpServlet {
    private final FacilityService service = new FacilityService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (admin(request, response) == null) return;

        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("facilityToken") == null) session.setAttribute("facilityToken", UUID.randomUUID().toString());
        }
        for (String key : new String[]{"facilitySuccess", "facilityError", "facilityForm", "facilityModal"}) {
            request.setAttribute(key, session.getAttribute(key));
            session.removeAttribute(key);
        }
        try {
            int roomId = integer(request, "roomId", 0);
            String view = text(request, "view");
            if (view.isEmpty()) view = roomId > 0 ? "room" : "rooms";
            if (!Arrays.asList("rooms", "room").contains(view) || ("room".equals(view) && roomId == 0)) {
                throw new IllegalArgumentException("Màn hình hoặc phòng được chọn không hợp lệ.");
            }
            if ("rooms".equals(view)) roomId = 0;
            String status = text(request, "bedStatus");

            // Admin tập trung cấu hình phòng chăm sóc (PATIENT_ROOM) và giường đạt chuẩn
            Map<String, Object> data = service.overview(roomId, status, "", 1, true);
            for (Map.Entry<String, Object> item : data.entrySet()) request.setAttribute(item.getKey(), item.getValue());
            for (Object row : (Iterable<?>) data.get("rooms")) {
                Map<?, ?> room = (Map<?, ?>) row;
                if (((Number) room.get("id")).intValue() == roomId) request.setAttribute("selectedRoom", room);
            }

            request.setAttribute("facilityMode", "ADMIN");
            request.setAttribute("facilityBasePath", "/admin/facility");
            request.setAttribute("facilityView", view);
            request.setAttribute("selectedRoomId", roomId);
            request.setAttribute("selectedBedStatus", status);
            request.setAttribute("facilityLoaded", true);
        } catch (IllegalArgumentException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("facilityError", ex.getMessage());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Cannot load admin facility configuration", ex);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("facilityError", "Không thể tải dữ liệu cấu hình phòng và giường.");
        }
        request.getRequestDispatcher("/WEB-INF/views/manager/facility.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = admin(request, response);
        if (user == null) return;

        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("facilityToken");
        if (token == null || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Hãy tải lại trang.");
            return;
        }
        try {
            String action = text(request, "action");
            String success;
            switch (action) {
                case "saveRoom":
                    int roomId = integer(request, "id", 0);
                    String floor = text(request, "floorNo");
                    String roomType = text(request, "roomType");
                    if (roomType.isEmpty()) roomType = "PATIENT_ROOM";
                    service.saveRoom(roomId, text(request, "roomCode"), text(request, "name"),
                            roomType, floor.isEmpty() ? null : parse(floor),
                            integer(request, "capacity", 0), text(request, "status"));
                    SecurityAuditService.event(request, user, "UPDATE_FACILITY", "ROOM", roomId > 0 ? String.valueOf(roomId) : "new", null);
                    success = "Đã lưu cấu hình phòng chăm sóc.";
                    break;
                case "saveBed":
                    int bedId = integer(request, "id", 0);
                    service.saveBed(bedId, integer(request, "roomId", 0),
                            text(request, "bedNumber"), text(request, "status"));
                    SecurityAuditService.event(request, user, "UPDATE_FACILITY", "BED", bedId > 0 ? String.valueOf(bedId) : "new", null);
                    success = "Đã lưu cấu hình giường.";
                    break;
                default:
                    SecurityAuditService.denied(request, user);
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin chỉ thực hiện cấu hình phòng và giường.");
                    return;
            }
            session.setAttribute("facilitySuccess", success);
        } catch (IllegalArgumentException ex) {
            session.setAttribute("facilityError", ex.getMessage());
            rememberForm(request, session);
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Admin facility configuration failed", ex);
            session.setAttribute("facilityError", "Không thể lưu cấu hình. Vui lòng thử lại.");
            rememberForm(request, session);
        }
        response.sendRedirect(response.encodeRedirectURL(returnLocation(request)));
    }

    private static void rememberForm(HttpServletRequest request, HttpSession session) {
        String modal = "saveRoom".equals(text(request, "action")) ? "roomModal"
                : "saveBed".equals(text(request, "action")) ? "bedModal" : null;
        if (modal == null) return;
        Map<String, String> fields = new LinkedHashMap<>();
        for (String name : new String[]{"id", "roomCode", "name", "roomType", "floorNo", "capacity", "status",
                "roomId", "bedNumber"}) {
            String value = text(request, name);
            if (value.length() <= 1000) fields.put(name, value);
        }
        session.setAttribute("facilityForm", fields);
        session.setAttribute("facilityModal", modal);
    }

    private static String returnLocation(HttpServletRequest request) {
        String base = request.getContextPath() + "/admin/facility";
        String view = text(request, "returnView");
        int roomId;
        try { roomId = integer(request, "returnRoomId", 0); }
        catch (IllegalArgumentException ex) { roomId = 0; }
        if ("room".equals(view) && roomId > 0) return base + "?view=room&roomId=" + roomId;
        return base;
    }

    private User admin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login"));
            return null;
        }
        if (!"ADMIN".equalsIgnoreCase(user.getRoleName()) || !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            SecurityAuditService.denied(request, user);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ Admin đang hoạt động mới được cấu hình phòng và giường.");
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
}
