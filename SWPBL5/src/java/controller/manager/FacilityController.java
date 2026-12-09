package controller.manager;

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

@WebServlet(name = "FacilityController", urlPatterns = {"/manager/facility"})
public class FacilityController extends HttpServlet {
    private final FacilityService service = new FacilityService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (manager(request, response) == null) return;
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
            if (!Arrays.asList("rooms", "room", "history").contains(view) || ("room".equals(view) && roomId == 0)) {
                throw new IllegalArgumentException("Màn hình hoặc phòng được chọn không hợp lệ.");
            }
            if ("rooms".equals(view)) roomId = 0;
            int page = integer(request, "historyPage", 1);
            String status = text(request, "bedStatus");
            String search = text(request, "patientSearch");
            if (search.length() > 100) throw new IllegalArgumentException("Tìm kiếm tối đa 100 ký tự.");
            Map<String, Object> data = service.overview(roomId, status, search, page);
            for (Map.Entry<String, Object> item : data.entrySet()) request.setAttribute(item.getKey(), item.getValue());
            for (Object row : (Iterable<?>) data.get("rooms")) {
                Map<?, ?> room = (Map<?, ?>) row;
                if (((Number) room.get("id")).intValue() == roomId) request.setAttribute("selectedRoom", room);
            }
            request.setAttribute("facilityView", view);
            request.setAttribute("selectedRoomId", roomId);
            request.setAttribute("selectedBedStatus", status);
            request.setAttribute("patientSearch", search);
            request.setAttribute("historyPage", page);
            request.setAttribute("facilityLoaded", true);
        } catch (IllegalArgumentException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("facilityError", ex.getMessage());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Cannot load room and bed overview", ex);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("facilityError", "Không thể tải dữ liệu phòng và giường. Vui lòng thử lại.");
        }
        request.getRequestDispatcher("/WEB-INF/views/manager/facility.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = manager(request, response);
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
                    String floor = text(request, "floorNo");
                    service.saveRoom(integer(request, "id", 0), text(request, "roomCode"), text(request, "name"),
                            text(request, "roomType"), floor.isEmpty() ? null : parse(floor),
                            integer(request, "capacity", 0), text(request, "status"));
                    success = "Đã lưu thông tin phòng.";
                    break;
                case "saveBed":
                    service.saveBed(integer(request, "id", 0), integer(request, "roomId", 0),
                            text(request, "bedNumber"), text(request, "status"));
                    success = "Đã lưu thông tin giường.";
                    break;
                case "assign":
                    service.assign(integer(request, "patientId", 0), integer(request, "bedId", 0), user.getUserId(), text(request, "note"));
                    success = "Đã bố trí bệnh nhân vào giường.";
                    break;
                case "transfer":
                    service.transfer(integer(request, "assignmentId", 0), integer(request, "targetBedId", 0), user.getUserId(), text(request, "note"));
                    success = "Đã chuyển giường và lưu lịch sử phân công.";
                    break;
                case "release":
                    service.release(integer(request, "assignmentId", 0), user.getUserId());
                    success = "Đã giải phóng giường và lưu lịch sử phân công.";
                    break;
                default:
                    throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
            session.setAttribute("facilitySuccess", success);
        } catch (IllegalArgumentException ex) {
            session.setAttribute("facilityError", ex.getMessage());
            rememberForm(request, session);
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Room and bed operation failed", ex);
            session.setAttribute("facilityError", "Không thể lưu thay đổi. Vui lòng thử lại hoặc kiểm tra kết nối cơ sở dữ liệu.");
            rememberForm(request, session);
        }
        response.sendRedirect(response.encodeRedirectURL(returnLocation(request)));
    }

    private static void rememberForm(HttpServletRequest request, HttpSession session) {
        String modal;
        switch (text(request, "action")) {
            case "saveRoom": modal = "roomModal"; break;
            case "saveBed": modal = "bedModal"; break;
            case "assign": modal = "assignModal"; break;
            case "transfer": modal = "transferModal"; break;
            case "release": modal = "releaseModal"; break;
            default: return;
        }
        Map<String, String> fields = new LinkedHashMap<>();
        for (String name : new String[]{"id", "roomCode", "name", "roomType", "floorNo", "capacity", "status",
                "roomId", "bedNumber", "patientId", "bedId", "assignmentId", "targetBedId", "note",
                "assignRoomId", "transferRoomId", "contextLabel"}) {
            String value = text(request, name);
            if (value.length() <= 1000) fields.put(name, value);
        }
        session.setAttribute("facilityForm", fields);
        session.setAttribute("facilityModal", modal);
    }

    private static String returnLocation(HttpServletRequest request) {
        String base = request.getContextPath() + "/manager/facility";
        String view = text(request, "returnView");
        int roomId;
        try { roomId = integer(request, "returnRoomId", 0); }
        catch (IllegalArgumentException ex) { roomId = 0; }
        if (roomId < 0) roomId = 0;
        if ("room".equals(view) && roomId > 0) return base + "?view=room&roomId=" + roomId;
        if ("history".equals(view)) return base + "?view=history&roomId=" + roomId;
        return base;
    }

    private User manager(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login"));
            return null;
        }
        if (!"MANAGER".equalsIgnoreCase(user.getRoleName()) || !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ Manager đang hoạt động được quản lý phòng và giường.");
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
