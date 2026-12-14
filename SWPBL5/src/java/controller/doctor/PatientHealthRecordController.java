package controller.doctor;

import common.AuthGuard;
import common.ExamFields;
import common.MedicalFileStorage;
import dao.ExamFormDAO;
import dao.FamilyRequestDAO;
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

@WebServlet(urlPatterns = {"/doctor/patient-health", "/doctor/patient-health/file"})
public class PatientHealthRecordController extends HttpServlet {

    private final FamilyRequestDAO requestDAO = new FamilyRequestDAO();
    private final ExamFormDAO examDAO = new ExamFormDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthGuard.requireRole(request, response, "DOCTOR") == null) {
            return;
        }
        int id;
        try {
            id = Integer.parseInt(request.getParameter("requestId"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            FamilyRequest fr = requestDAO.findById(id);
            if (fr == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (request.getServletPath().endsWith("/file")) {
                Path p = MedicalFileStorage.findDocx(id);
                if (p == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                String name = URLEncoder.encode(MedicalFileStorage.getOriginalFilename(id), StandardCharsets.UTF_8.name())
                        .replace("+", "%20");
                response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
                response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + name);
                Files.copy(p, response.getOutputStream());
                return;
            }
            request.setAttribute("req", fr);
            request.setAttribute("exam", examDAO.findByRequestId(id));
            request.setAttribute("fields", ExamFields.ALL);
            request.getRequestDispatcher("/views/doctor/patient-health-record.jsp").forward(request, response);
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Load patient health record failed", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}