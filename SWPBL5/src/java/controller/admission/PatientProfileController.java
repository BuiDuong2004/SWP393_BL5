package controller.admission;

import common.AuthGuard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import model.Patient;
import model.User;
import service.AdmissionFamilyService;

/**
 * B5 (Danh sách & hồ sơ bệnh nhân) cho Manager và Doctor.
 */
@WebServlet(name = "PatientProfileController", urlPatterns = {"/manager/patients", "/doctor/patients"})
public class PatientProfileController extends HttpServlet {

    private final AdmissionFamilyService service = new AdmissionFamilyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "MANAGER", "DOCTOR");
        if (currentUser == null) {
            return;
        }

        String basePath = "/doctor/patients".equals(request.getServletPath()) ? "/doctor/patients" : "/manager/patients";
        request.setAttribute("basePath", basePath);
        request.setAttribute("activeMenu", "DOCTOR".equalsIgnoreCase(currentUser.getRoleName()) ? "doctor-patients" : "manager-patients");

        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.trim().isEmpty()) {
            try {
                int patientId = Integer.parseInt(idParam.trim());
                Patient patient = service.getPatientById(patientId);
                if (patient == null) {
                    response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + basePath + "?msg=notfound"));
                    return;
                }
                request.setAttribute("patient", patient);
                request.setAttribute("todayDate", LocalDate.now().toString());
                request.setAttribute("familyLinks", service.getPatientFamilies(patientId));
                request.setAttribute("familyUsers", service.getActiveFamilyUsers());
                request.setAttribute("recentHealth", service.getRecentHealthRecords(patientId, 5));
                request.setAttribute("recentTasks", service.getRecentCareTasks(patientId, 5));
                request.setAttribute("recentIncidents", service.getRecentIncidents(patientId, 5));
                request.getRequestDispatcher("/views/admission/patient-detail.jsp").forward(request, response);
                return;
            } catch (NumberFormatException e) {
                response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + basePath));
                return;
            } catch (SQLException | ClassNotFoundException e) {
                getServletContext().log("Load patient detail failed", e);
                request.setAttribute("error", "Không thể tải chi tiết hồ sơ bệnh nhân.");
            }
        }

        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        try {
            request.setAttribute("patients", service.searchPatients(keyword, status));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Search patients failed", e);
            request.setAttribute("error", "Không thể tải danh sách bệnh nhân.");
        }
        request.getRequestDispatcher("/views/admission/patient-list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "MANAGER", "DOCTOR");
        if (currentUser == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");

        String basePath = "/doctor/patients".equals(request.getServletPath()) ? "/doctor/patients" : "/manager/patients";
        String action = request.getParameter("action");
        int patientId;
        try {
            patientId = Integer.parseInt(request.getParameter("patientId"));
        } catch (NumberFormatException e) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + basePath));
            return;
        }

        try {
            if ("updateProfile".equals(action)) {
                service.updatePatientProfile(
                        patientId,
                        request.getParameter("fullName"),
                        request.getParameter("dateOfBirth"),
                        request.getParameter("gender"),
                        request.getParameter("idCardNo"),
                        request.getParameter("address"),
                        request.getParameter("admissionStatus"),
                        request.getParameter("cognitiveLevel"),
                        request.getParameter("mmseScore"),
                        request.getParameter("medicalHistory"),
                        request.getParameter("allergies"),
                        request.getParameter("mobilityLevel"),
                        request.getParameter("selfCareLevel"),
                        request.getParameter("dietHabits"),
                        request.getParameter("hobbies"),
                        request.getParameter("wanderingRisk"),
                        request.getParameter("fallRisk")
                );
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + basePath + "?id=" + patientId + "&msg=saved"));
            } else if ("linkFamily".equals(action)) {
                int familyUserId = Integer.parseInt(request.getParameter("familyUserId"));
                boolean isPrimary = "1".equals(request.getParameter("isPrimary")) || "on".equals(request.getParameter("isPrimary"));
                service.linkFamily(
                        patientId,
                        familyUserId,
                        request.getParameter("relationship"),
                        isPrimary,
                        request.getParameter("notifyLevel")
                );
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + basePath + "?id=" + patientId + "&msg=linked"));
            } else if ("unlinkFamily".equals(action)) {
                int linkId = Integer.parseInt(request.getParameter("linkId"));
                service.unlinkFamily(linkId, patientId);
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + basePath + "?id=" + patientId + "&msg=unlinked"));
            } else {
                response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + basePath + "?id=" + patientId));
            }
        } catch (IllegalArgumentException e) {
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + basePath + "?id=" + patientId + "&err="
                    + java.net.URLEncoder.encode(e.getMessage(), "UTF-8")));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Update patient profile failed", e);
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + basePath + "?id=" + patientId + "&msg=dberr"));
        }
    }
}
