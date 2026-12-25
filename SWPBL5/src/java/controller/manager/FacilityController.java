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
import service.SecurityAuditService;

/**
 * Controller xử lý toàn bộ luồng Quản lý phòng & giường cho vai trò MANAGER (/manager/facility).
 * Áp dụng mô hình PRG (Post-Redirect-Get) để tránh gửi lại form khi tải lại trang.
 */
@WebServlet(name = "FacilityController", urlPatterns = {"/manager/facility"})
public class FacilityController extends HttpServlet {
    private final FacilityService service = new FacilityService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        // 1. Kiểm tra đăng nhập, đúng vai trò MANAGER và trạng thái ACTIVE
        if (manager(request, response) == null) return;

        // 2. Khởi tạo CSRF token theo session và lấy thông báo/dữ liệu form tạm (nếu vừa redirect từ POST) rồi xóa khỏi session
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("facilityToken") == null) session.setAttribute("facilityToken", UUID.randomUUID().toString());
        }
        for (String key : new String[]{"facilitySuccess", "facilityError", "facilityForm", "facilityModal"}) {
            request.setAttribute(key, session.getAttribute(key));
            session.removeAttribute(key);
        }
        try {
            // 3. Đọc và kiểm tra tham số điều hướng màn hình (rooms: tổng quan, room: chi tiết phòng, history: lịch sử)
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

            // 4. Gọi Service lấy dữ liệu thống kê (chỉ lấy phòng chăm sóc PATIENT_ROOM cho Manager)
            Map<String, Object> data = service.overview(roomId, status, search, page, true);
            for (Map.Entry<String, Object> item : data.entrySet()) request.setAttribute(item.getKey(), item.getValue());
            for (Object row : (Iterable<?>) data.get("rooms")) {
                Map<?, ?> room = (Map<?, ?>) row;
                if (((Number) room.get("id")).intValue() == roomId) request.setAttribute("selectedRoom", room);
            }

            // 5. Gắn trạng thái màn hình hiện tại để JSP chọn đúng view con (.jspf) theo quyền MANAGER
            request.setAttribute("facilityMode", "MANAGER");
            request.setAttribute("facilityBasePath", "/manager/facility");
            request.setAttribute("facilityView", view);
            request.setAttribute("selectedRoomId", roomId);
            request.setAttribute("selectedBedStatus", status);
            request.setAttribute("patientSearch", search);
            request.setAttribute("historyPage", page);
            request.setAttribute("facilityLoaded", true);
        } catch (IllegalArgumentException ex) {
            // Lỗi tham số đầu vào không hợp lệ -> trả HTTP 400
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("facilityError", ex.getMessage());
        } catch (SQLException | ClassNotFoundException ex) {
            // Lỗi truy cập cơ sở dữ liệu -> ghi log server và trả HTTP 503
            getServletContext().log("Cannot load room and bed overview", ex);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("facilityError", "Không thể tải dữ liệu phòng và giường. Vui lòng thử lại.");
        }
        // 6. Forward nội bộ sang trang JSP chính trong WEB-INF
        request.getRequestDispatcher("/WEB-INF/views/manager/facility.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        // 1. Kiểm tra quyền MANAGER đang hoạt động
        User user = manager(request, response);
        if (user == null) return;

        // 2. Xác thực CSRF token nhằm chặn request giả mạo từ bên ngoài hoặc form hết hạn
        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("facilityToken");
        if (token == null || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Hãy tải lại trang.");
            return;
        }
        try {
            // 3. Phân luồng xử lý nghiệp vụ: Manager chỉ được bố trí, đổi phòng/giường và giải phóng (không sửa/thêm phòng giường)
            String action = text(request, "action");
            if ("saveRoom".equals(action) || "saveBed".equals(action)) {
                SecurityAuditService.denied(request, user);
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ Admin mới có quyền thêm hoặc chỉnh sửa phòng, giường.");
                return;
            }
            String success;
            switch (action) {
                case "assign": // Bố trí bệnh nhân nội trú vào giường trống
                    int bedId = integer(request, "bedId", 0);
                    service.assign(integer(request, "patientId", 0), bedId, user.getUserId(), text(request, "note"));
                    SecurityAuditService.event(request, user, "ASSIGN_BED", "BED", String.valueOf(bedId), null);
                    success = "Đã bố trí bệnh nhân vào giường.";
                    break;
                case "transfer": // Đổi phòng / giường cho bệnh nhân theo yêu cầu trong cùng transaction
                    int assignmentId = integer(request, "assignmentId", 0);
                    int targetBedId = integer(request, "targetBedId", 0);
                    service.transfer(assignmentId, targetBedId, user.getUserId(), text(request, "note"));
                    SecurityAuditService.event(request, user, "ASSIGN_BED", "BED_ASSIGNMENT", String.valueOf(assignmentId), "target_bed_id=" + targetBedId);
                    success = "Đã đổi phòng / giường và lưu lịch sử phân công.";
                    break;
                case "release": // Giải phóng giường đang sử dụng và đóng phân công hiện tại
                    int releasedAssignmentId = integer(request, "assignmentId", 0);
                    service.release(releasedAssignmentId, user.getUserId());
                    SecurityAuditService.event(request, user, "RELEASE_BED", "BED_ASSIGNMENT", String.valueOf(releasedAssignmentId), null);
                    success = "Đã giải phóng giường và lưu lịch sử phân công.";
                    break;
                default:
                    throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
            // Lưu thông báo thành công vào session để hiển thị sau khi redirect
            session.setAttribute("facilitySuccess", success);
        } catch (IllegalArgumentException ex) {
            // Lỗi nghiệp vụ/validation: giữ lại lỗi và dữ liệu form để JS tự mở lại đúng modal
            session.setAttribute("facilityError", ex.getMessage());
            rememberForm(request, session);
        } catch (SQLException | ClassNotFoundException ex) {
            // Lỗi DB: ghi log và giữ lại form để người dùng sửa/thử lại
            getServletContext().log("Room and bed operation failed", ex);
            session.setAttribute("facilityError", "Không thể lưu thay đổi. Vui lòng thử lại hoặc kiểm tra kết nối cơ sở dữ liệu.");
            rememberForm(request, session);
        }
        // 4. Redirect về đúng màn hình trước đó (kết thúc chu trình PRG)
        response.sendRedirect(response.encodeRedirectURL(returnLocation(request)));
    }

    /** Lưu tạm tên modal và các giá trị form vào session khi POST bị lỗi để khôi phục trên giao diện. */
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

    /** Xác định URL quay về đúng màn hình người dùng đang thao tác (rooms, room, hoặc history). */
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

    /** Kiểm tra xác thực và phân quyền MANAGER đang ACTIVE; tắt cache trình duyệt cho trang quản trị. */
    private User manager(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login"));
            return null;
        }
        if (!"MANAGER".equalsIgnoreCase(user.getRoleName()) || !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            SecurityAuditService.denied(request, user);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ Manager đang hoạt động được quản lý phòng và giường.");
            return null;
        }
        response.setHeader("Cache-Control", "no-store");
        return user;
    }

    // Các hàm tiện ích đọc và chuẩn hóa tham số từ request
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
