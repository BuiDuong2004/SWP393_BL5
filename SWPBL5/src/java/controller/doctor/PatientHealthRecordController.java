package controller.doctor;

import common.AuthGuard;
import common.ExamFields;
import common.MedicalFileStorage;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import model.FamilyRequest;
import model.User;
import common.Filters;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {"/doctor/patients", "/doctor/patient-health", "/doctor/patient-health/file"})
public class PatientHealthRecordController extends HttpServlet {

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

    private void sendFile(Integer id, HttpServletResponse response) throws IOException {
        Path p = id == null ? null : MedicalFileStorage.findDocx(id);
        if (p == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String name = URLEncoder.encode(MedicalFileStorage.getOriginalFilename(id), StandardCharsets.UTF_8.name())
                .replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + name);
        Files.copy(p, response.getOutputStream());
    }

    private static Integer parseId(String raw) {
        try {
            return raw == null || raw.isEmpty() ? null : Integer.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}