package controller.admission;

import common.AuthGuard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import model.User;
import service.AdmissionFamilyService;
import service.SecurityAuditService;

import static common.AuthGuard.parseOptionalInt;

/**
 * B4 (Đánh giá & quyết định tiếp nhận - phần Manager):
 * Xem sức chứa (v_admission_capacity), xếp giường/nhân sự và Chấp nhận / Từ chối.
 */
@WebServlet(name = "AdmissionDecisionController", urlPatterns = {"/manager/admission"})
public class AdmissionDecisionController extends HttpServlet {

    private static final String CSRF_TOKEN_ATTR = "admissionDecisionToken";
    private final AdmissionFamilyService service = new AdmissionFamilyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "MANAGER");
        if (currentUser == null) {
            return;
        }
        AuthGuard.ensureCsrfToken(request, CSRF_TOKEN_ATTR);

        String filterStatus = request.getParameter("filterStatus");
        request.setAttribute("filterStatus", filterStatus);
        try {
            request.setAttribute("admissionRequests", service.getAdmissionRequests(filterStatus));
            request.setAttribute("capacity", service.getAdmissionCapacity());
            request.setAttribute("availableBeds", service.getAvailableBeds());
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
        if (!AuthGuard.verifyCsrfToken(request, response, CSRF_TOKEN_ATTR)) {
            return;
        }

        try {
            int requestId = Integer.parseInt(request.getParameter("requestId"));
            String action = request.getParameter("action");

            if ("approve".equals(action)) {
                int newPatientId = service.approveAdmission(
                        requestId,
                        currentUser.getUserId(),
                        request.getParameter("relationship"),
                        parseOptionalInt(request.getParameter("bedId")),
                        request.getParameter("capacityNote"),
                        request.getParameter("responseMessage")
                );
                SecurityAuditService.event(request, currentUser, "APPROVE_ADMISSION", "ADMISSION_REQUEST",
                        String.valueOf(requestId), "created_patient_id=" + newPatientId);
                Integer assignedBed = parseOptionalInt(request.getParameter("bedId"));
                if (assignedBed != null) SecurityAuditService.event(request, currentUser, "ASSIGN_BED", "BED", String.valueOf(assignedBed),
                        "admission_request_id=" + requestId);
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + "/manager/admission?msg=approved&patientId=" + newPatientId));
            } else if ("reject".equals(action)) {
                service.rejectAdmissionOrRequest(
                        requestId,
                        currentUser.getUserId(),
                        request.getParameter("capacityNote"),
                        request.getParameter("responseMessage")
                );
                SecurityAuditService.event(request, currentUser, "REJECT_ADMISSION", "ADMISSION_REQUEST", String.valueOf(requestId), null);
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
}
