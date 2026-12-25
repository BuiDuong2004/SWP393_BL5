package controller.family;

import common.AuthGuard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import model.Patient;
import model.User;
import service.AdmissionFamilyService;

/**
 * B6 (Cổng Family): Xem tình trạng người thân đã liên kết và thông báo từ trung tâm.
 */
@WebServlet(name = "FamilyPortalController", urlPatterns = {"/care/family-portal"})
public class FamilyPortalController extends HttpServlet {

    private static final String CSRF_TOKEN_ATTR = "familyPortalToken";
    private final AdmissionFamilyService service = new AdmissionFamilyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "FAMILY");
        if (currentUser == null) {
            return;
        }
        AuthGuard.ensureCsrfToken(request, CSRF_TOKEN_ATTR);

        try {
            List<Patient> linkedPatients = service.getLinkedPatientsForFamily(currentUser.getUserId());
            request.setAttribute("linkedPatients", linkedPatients);

            Patient selectedPatient = pickSelectedPatient(linkedPatients, request.getParameter("patientId"));
            request.setAttribute("selectedPatient", selectedPatient);
            if (selectedPatient != null) {
                request.setAttribute("recentHealth", service.getRecentHealthRecords(selectedPatient.getId(), 5));
                request.setAttribute("recentTasks", service.getRecentCareTasks(selectedPatient.getId(), 6));
                request.setAttribute("recentIncidents", service.getRecentIncidents(selectedPatient.getId(), 5));
            }

            request.setAttribute("notifications", service.getNotifications(currentUser.getUserId(), 30));
            request.setAttribute("unreadCount", service.countUnreadNotifications(currentUser.getUserId()));
            request.setAttribute("recentRequests", service.getFamilyRequests(currentUser.getUserId(), null, null));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Load family portal failed", e);
            request.setAttribute("error", "Không thể tải dữ liệu Cổng Family từ cơ sở dữ liệu.");
        }

        request.getRequestDispatcher("/views/family/portal.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "FAMILY");
        if (currentUser == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        if (!AuthGuard.verifyCsrfToken(request, response, CSRF_TOKEN_ATTR)) {
            return;
        }
        String action = request.getParameter("action");
        String patientIdParam = request.getParameter("patientId");

        try {
            if ("readOne".equals(action)) {
                int notifId = Integer.parseInt(request.getParameter("notifId"));
                service.markNotificationRead(notifId, currentUser.getUserId());
            } else if ("readAll".equals(action)) {
                service.markAllNotificationsRead(currentUser.getUserId());
            }
        } catch (Exception e) {
            getServletContext().log("Update notification read failed", e);
        }

        String redirect = request.getContextPath() + "/care/family-portal";
        if (patientIdParam != null && !patientIdParam.trim().isEmpty()) {
            redirect += "?patientId=" + patientIdParam.trim();
        }
        response.sendRedirect(response.encodeRedirectURL(redirect));
    }

    private Patient pickSelectedPatient(List<Patient> list, String patientIdRaw) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        if (patientIdRaw != null && !patientIdRaw.trim().isEmpty()) {
            try {
                int target = Integer.parseInt(patientIdRaw.trim());
                for (Patient p : list) {
                    if (p.getId() == target) {
                        return p;
                    }
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return list.get(0);
    }
}
