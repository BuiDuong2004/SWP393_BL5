package controller.care;

import common.AuthGuard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import model.User;
import service.AdmissionFamilyService;

/**
 * Màn xử lý & phản hồi yêu cầu gia đình được Manager điều phối cho Điều dưỡng / Caregiver.
 */
@WebServlet(name = "StaffFamilyRequestController", urlPatterns = {"/care/family-requests"})
public class StaffFamilyRequestController extends HttpServlet {

    private static final String CSRF_TOKEN_ATTR = "staffFamilyRequestToken";
    private final AdmissionFamilyService service = new AdmissionFamilyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "NURSE", "CAREGIVER");
        if (currentUser == null) {
            return;
        }
        AuthGuard.ensureCsrfToken(request, CSRF_TOKEN_ATTR);

        String filterType = request.getParameter("filterType");
        String filterStatus = request.getParameter("filterStatus");
        request.setAttribute("filterType", filterType);
        request.setAttribute("filterStatus", filterStatus);

        try {
            request.setAttribute("staffRequests",
                    service.getStaffAssignedRequests(currentUser.getUserId(), filterType, filterStatus));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Load staff family requests failed", e);
            request.setAttribute("error", "Không thể tải danh sách yêu cầu gia đình được giao.");
        }

        request.getRequestDispatcher("/views/admission/staff-requests.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "NURSE", "CAREGIVER");
        if (currentUser == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        if (!AuthGuard.verifyCsrfToken(request, response, CSRF_TOKEN_ATTR)) {
            return;
        }

        try {
            int requestId = Integer.parseInt(request.getParameter("requestId"));
            service.saveStaffRequestReply(requestId, currentUser.getUserId(), request.getParameter("staffNote"));
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/care/family-requests?msg=saved"));
        } catch (IllegalArgumentException | IllegalStateException e) {
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/care/family-requests?err="
                    + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8.name())));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Save staff family request reply failed", e);
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/care/family-requests?msg=dberr"));
        }
    }
}
