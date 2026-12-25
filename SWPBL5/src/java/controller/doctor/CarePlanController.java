package controller.doctor;

import dao.StaffDAO;
import dao.PatientDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;
import model.User;
import model.Patient;
import service.CarePlanService;
import common.AuthGuard;
import service.SecurityAuditService;

@WebServlet("/doctor/care-plans")
public class CarePlanController extends HttpServlet {
    private final CarePlanService service = new CarePlanService();
    private final PatientDAO patientDAO = new PatientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "DOCTOR");
        if (user == null) return;
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("doctorCarePlanToken") == null) session.setAttribute("doctorCarePlanToken", UUID.randomUUID().toString());
        }
        request.setAttribute("csrfToken", session.getAttribute("doctorCarePlanToken"));
        request.setAttribute("success", session.getAttribute("doctorCarePlanSuccess"));
        request.setAttribute("error", session.getAttribute("doctorCarePlanError"));
        session.removeAttribute("doctorCarePlanSuccess"); session.removeAttribute("doctorCarePlanError");
        int roomId = positiveOrZero(request.getParameter("roomId"));
        int patientId = positiveOrZero(request.getParameter("patientId"));
        try {
            Integer staffId = StaffDAO.staffIdOfUser(user.getUserId());
            if (staffId == null) throw new IllegalArgumentException("Tài khoản bác sĩ chưa được liên kết hồ sơ nhân viên.");
            request.setAttribute("rooms", service.rooms(staffId));
            request.setAttribute("patients", service.patients(staffId, roomId));
            request.setAttribute("selectedRoomId", roomId);
            request.setAttribute("selectedPatientId", patientId);
            if (patientId > 0) {
                boolean visible = service.patients(staffId, roomId).stream().anyMatch(p -> ((Number) p.get("id")).intValue() == patientId);
                if (!visible) throw new IllegalArgumentException("Bệnh nhân không thuộc danh sách được phân công trong phòng này.");
                request.setAttribute("plans", service.plans(patientId));
                Patient patient = patientDAO.findById(patientId);
                request.setAttribute("patientRecord", patient);
                request.setAttribute("healthRecords", patientDAO.findRecentHealthRecords(patientId, 20));
            }
        } catch (IllegalArgumentException ex) {
            request.setAttribute("error", ex.getMessage());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load doctor care plans failed", ex);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("error", "Không thể tải danh sách phòng và kế hoạch chăm sóc.");
        }
        request.getRequestDispatcher("/views/doctor/care-plans.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "DOCTOR");
        if (user == null) return;
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        String token = session == null ? null : (String) session.getAttribute("doctorCarePlanToken");
        if (token == null || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Hãy tải lại trang."); return;
        }
        int patientId = positiveOrZero(request.getParameter("patientId"));
        try {
            Integer staffId = StaffDAO.staffIdOfUser(user.getUserId());
            service.create(staffId == null ? 0 : staffId, patientId, request.getParameter("description"));
            SecurityAuditService.event(request, user, "CREATE_CARE_PLAN", "PATIENT", String.valueOf(patientId), null);
            session.setAttribute("doctorCarePlanSuccess", "Đã lưu kế hoạch chăm sóc.");
        } catch (IllegalArgumentException ex) {
            session.setAttribute("doctorCarePlanError", ex.getMessage());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Save doctor care plan failed", ex);
            session.setAttribute("doctorCarePlanError", "Không thể lưu kế hoạch chăm sóc. Vui lòng thử lại.");
        }
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/doctor/care-plans?patientId=" + patientId));
    }

    private static int positiveOrZero(String value) {
        if (value == null || value.trim().isEmpty()) return 0;
        try { int id = Integer.parseInt(value.trim()); return id > 0 ? id : 0; }
        catch (NumberFormatException ex) { return 0; }
    }
}
