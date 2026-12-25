package controller.doctor;

import common.*;
import dao.ExamFormDAO;
import dao.FamilyRequestDAO;
import dao.StaffDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import jakarta.servlet.http.HttpSession;
import model.FamilyRequest;
import model.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {"/doctor/patients", "/doctor/patient-health",
        "/doctor/patient-health/file", "/doctor/patient-health/update"})public class PatientHealthRecordController extends HttpServlet {

    private final FamilyRequestDAO requestDAO = new FamilyRequestDAO();
    private final ExamFormDAO examDAO = new ExamFormDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "DOCTOR");
        if (user == null) {
            return;
        }
        Integer id = parseId(request.getParameter("requestId"));
        try {
            if (request.getServletPath().endsWith("/file")) {
                sendFile(id, response);
                return;
            }
            String q = request.getParameter("q");
            LocalDate from = Filters.date(request.getParameter("from"));
            LocalDate to = Filters.date(request.getParameter("to"));
            Integer staffId = StaffDAO.staffIdOfUser(user.getUserId());
            List<FamilyRequest> list = new ArrayList<>();
            for (FamilyRequest r : requestDAO.findForDoctor(staffId, "ADMISSION", null)) {
                if (Filters.matches(q, r.getPatientName(), r.getPatientCode(), r.getFamilyName(), r.getTitle())
                        && Filters.inRange(r.getCreatedAt(), from, to)) {
                    list.add(r);
                }
            }
            request.setAttribute("requestList", list);
            if (id != null) {
                FamilyRequest fr = requestDAO.findById(id);
                if (fr == null) {
                    request.setAttribute("error", "Không tìm thấy hồ sơ.");
                } else {
                    request.setAttribute("req", fr);
                    request.setAttribute("exam", examDAO.findByRequestId(id));
                    request.setAttribute("fields", ExamFields.ALL);
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Load patient health record failed", e);
            request.setAttribute("error", "Không thể tải hồ sơ.");
        }
        request.getRequestDispatcher("/views/doctor/patient-health-record.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = AuthGuard.requireRole(request, response, "DOCTOR");
        if (user == null) {
            return;
        }
        String reqId = request.getParameter("requestId");
        String key = request.getParameter("key");
        String value = request.getParameter("value");
        HttpSession session = request.getSession();
        try {
            int id = Integer.parseInt(reqId);
            String clean = ExamFormParser.validateField(key, value); // cùng quy tắc với file docx
            int n = new ExamFormDAO().updateField(id, key, clean);
            if (n == 0) {
                session.setAttribute("flashErr", "Không tìm thấy hồ sơ bệnh án để sửa.");
            } else {
                session.setAttribute("flashOk", "Đã cập nhật.");
            }
        } catch (ExamFormParser.ExamFormException e) {
            session.setAttribute("flashErr", e.getMessage());
        } catch (NumberFormatException e) {
            session.setAttribute("flashErr", "Yêu cầu không hợp lệ.");
        } catch (Exception e) {
            session.setAttribute("flashErr", "Lỗi hệ thống, vui lòng thử lại.");
        }
        response.sendRedirect(request.getContextPath() + "/doctor/patients?requestId=" + reqId);
    }

    private void sendFile(Integer id, HttpServletResponse response) throws IOException {
        if (id == null || !MedicalFileStorage.hasDocx(id)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String name = URLEncoder.encode(MedicalFileStorage.getOriginalFilename(id), StandardCharsets.UTF_8.name())
                .replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + name);
        MedicalFileStorage.copyDocxTo(id, response.getOutputStream());
    }

    private static Integer parseId(String raw) {
        try {
            return raw == null || raw.isEmpty() ? null : Integer.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
