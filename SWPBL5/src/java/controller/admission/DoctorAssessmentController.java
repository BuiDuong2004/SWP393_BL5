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
 * B4 (phần Doctor): Ghi đánh giá chuyên môn cho hồ sơ xin tiếp nhận & phản hồi tư vấn yêu cầu gia đình.
 */
@WebServlet(name = "DoctorAssessmentController", urlPatterns = {"/doctor/care-requests"})
public class DoctorAssessmentController extends HttpServlet {

    private static final String CSRF_TOKEN_ATTR = "doctorRequestAssessToken";
    private final AdmissionFamilyService service = new AdmissionFamilyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "DOCTOR");
        if (currentUser == null) {
            return;
        }
        AuthGuard.ensureCsrfToken(request, CSRF_TOKEN_ATTR);

        String filterType = request.getParameter("filterType");
        String filterStatus = request.getParameter("filterStatus");
        request.setAttribute("filterType", filterType);
        request.setAttribute("filterStatus", filterStatus);

        try {
            request.setAttribute("doctorRequests", service.getDoctorRequests(currentUser.getUserId(), filterType, filterStatus));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Load doctor care requests failed", e);
            request.setAttribute("error", "Không thể tải danh sách yêu cầu cần bác sĩ đánh giá.");
        }

        request.getRequestDispatcher("/views/admission/doctor-requests.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "DOCTOR");
        if (currentUser == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        if (!AuthGuard.verifyCsrfToken(request, response, CSRF_TOKEN_ATTR)) {
            return;
        }

        try {
            int requestId = Integer.parseInt(request.getParameter("requestId"));
            service.saveDoctorAssessment(
                    requestId,
                    currentUser.getUserId(),
                    request.getParameter("assessmentNote")
            );
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/doctor/care-requests?msg=saved"));
        } catch (IllegalArgumentException | IllegalStateException e) {
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/doctor/care-requests?err=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8")));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Save doctor assessment failed", e);
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/doctor/care-requests?msg=dberr"));
        }
    }
}
