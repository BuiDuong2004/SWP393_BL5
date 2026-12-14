package controller.admission;

import common.AuthGuard;
import dao.ExamFormDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import model.User;
import service.AdmissionFamilyService;
import java.util.Map;

/**
 * B4 (Đánh giá & quyết định tiếp nhận - phần Manager):
 * Xem sức chứa (v_admission_capacity), đánh giá của Doctor, xếp giường/nhân sự và Chấp nhận / Từ chối.
 */
@WebServlet(name = "AdmissionDecisionController", urlPatterns = {"/manager/admission"})
public class AdmissionDecisionController extends HttpServlet {

    private final AdmissionFamilyService service = new AdmissionFamilyService();
    private final ExamFormDAO examDAO = new ExamFormDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "MANAGER");
        if (currentUser == null) {
            return;
        }

        String filterStatus = request.getParameter("filterStatus");
        request.setAttribute("filterStatus", filterStatus);
        try {
            request.setAttribute("admissionRequests", service.getAdmissionRequests(filterStatus));
            request.setAttribute("capacity", service.getAdmissionCapacity());
            request.setAttribute("availableBeds", service.getAvailableBeds());
            request.setAttribute("doctors", service.getDoctorOptions());
            request.setAttribute("caregivers", service.getCaregiverOptions());
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Load admission decision screen failed", e);
            request.setAttribute("error", "Không thể tải danh sách tiếp nhận bệnh nhân.");
        }

        request.getRequestDispatcher("/views/admission/manager-admission.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "MANAGER");
        if (currentUser == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");

        try {
            int requestId = Integer.parseInt(request.getParameter("requestId"));
            String action = request.getParameter("action");

            if ("approve".equals(action)) {
                int newPatientId = service.approveAdmission(
                        requestId,
                        currentUser.getUserId(),
                        request.getParameter("cognitiveLevel"),
                        request.getParameter("mmseScore"),
                        request.getParameter("mobilityLevel"),
                        request.getParameter("selfCareLevel"),
                        request.getParameter("wanderingRisk"),
                        request.getParameter("fallRisk"),
                        request.getParameter("relationship"),
                        parseOptionalInt(request.getParameter("bedId")),
                        parseOptionalInt(request.getParameter("doctorStaffId")),
                        parseOptionalInt(request.getParameter("caregiverStaffId")),
                        request.getParameter("capacityNote"),
                        request.getParameter("responseMessage")
                );
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + "/manager/admission?msg=approved&patientId=" + newPatientId));
            } else if ("outpatient".equals(action)) {
                service.completeOutpatientConsultation(
                        requestId,
                        currentUser.getUserId(),
                        request.getParameter("responseMessage")
                );
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + "/manager/admission?msg=outpatient"));
            } else if ("reject".equals(action)) {
                service.rejectAdmissionOrRequest(
                        requestId,
                        currentUser.getUserId(),
                        request.getParameter("capacityNote"),
                        request.getParameter("responseMessage")
                );
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + "/manager/admission?msg=rejected"));
            } else {
                response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/manager/admission"));
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/manager/admission?err=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8")));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Process admission decision failed", e);
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/manager/admission?msg=dberr"));
        }
    }

    private static Integer parseOptionalInt(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
