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

/**
 * B3 (Hàng đợi yêu cầu): Manager tiếp nhận, phân loại và chuyển cho Doctor hoặc nhân viên xử lý.
 */
@WebServlet(name = "ManagerRequestQueueController", urlPatterns = {"/manager/care-requests"})
public class ManagerRequestQueueController extends HttpServlet {

    private final AdmissionFamilyService service = new AdmissionFamilyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "MANAGER");
        if (currentUser == null) {
            return;
        }

        String filterType = request.getParameter("filterType");
        if ("ADMISSION".equals(filterType)) {
            filterType = null;
        }
        String filterStatus = request.getParameter("filterStatus");
        String keyword = request.getParameter("keyword");
        request.setAttribute("filterType", filterType);
        request.setAttribute("filterStatus", filterStatus);
        request.setAttribute("keyword", keyword);

        try {
            request.setAttribute("requests", service.getManagerQueue(filterType, filterStatus, keyword));
            int[] summary = service.getCareRequestSummaryCounts();
            request.setAttribute("submittedCount", summary[0]);
            request.setAttribute("inProgressCount", summary[1]);
            request.setAttribute("resolvedCount", summary[2]);
            request.setAttribute("doctors", service.getDoctorOptions());
            request.setAttribute("clinicalStaff", service.getAllClinicalStaffOptions());
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Load manager request queue failed", e);
            request.setAttribute("error", "Không thể tải hàng đợi yêu cầu gia đình.");
        }

        request.getRequestDispatcher("/views/admission/request-queue.jsp").forward(request, response);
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

            if ("reject".equals(action)) {
                service.rejectAdmissionOrRequest(
                        requestId,
                        currentUser.getUserId(),
                        request.getParameter("capacityNote"),
                        request.getParameter("responseText")
                );
                response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/manager/care-requests?msg=rejected"));
            } else {
                Integer doctorId = parseOptionalInt(request.getParameter("doctorId"));
                Integer staffId = parseOptionalInt(request.getParameter("assignedStaffId"));
                String nextStatus = request.getParameter("nextStatus");
                service.managerReceiveAndAssign(
                        requestId,
                        currentUser.getUserId(),
                        doctorId,
                        staffId,
                        nextStatus,
                        request.getParameter("capacityNote"),
                        request.getParameter("responseText")
                );
                response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/manager/care-requests?msg=updated"));
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/manager/care-requests?err=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8")));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Update manager request queue failed", e);
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/manager/care-requests?msg=dberr"));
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
