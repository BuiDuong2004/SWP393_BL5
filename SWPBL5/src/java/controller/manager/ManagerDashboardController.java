package controller.manager;

import common.AuthGuard;
import dao.ManagerDashboardDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@WebServlet(name = "ManagerDashboardController", urlPatterns = {"/manager/dashboard"})
public class ManagerDashboardController extends HttpServlet {

    private final ManagerDashboardDAO dashboardDAO = new ManagerDashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthGuard.requireRole(request, response, "MANAGER") == null) {
            return;
        }
        request.setAttribute("activeMenu", "manager-dashboard");
        try {
            Map<String, Object> accounts = dashboardDAO.accountSummary();
            Map<String, Object> rooms = dashboardDAO.roomSummary();
            int totalAccounts = number(accounts.get("total"));
            List<Map<String, Object>> roles = (List<Map<String, Object>>) accounts.get("roles");
            for (Map<String, Object> role : roles) {
                role.put("percent", percentage(number(role.get("count")), totalAccounts));
            }
            rooms.put("occupancyPercent", percentage(number(rooms.get("occupiedBeds")), number(rooms.get("totalBeds"))));
            rooms.put("fullRoomPercent", percentage(number(rooms.get("fullRooms")), number(rooms.get("roomsWithBeds"))));
            accounts.put("activePercent", percentage(number(accounts.get("active")), totalAccounts));
            request.setAttribute("accountStats", accounts);
            request.setAttribute("roomStats", rooms);
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load manager dashboard failed", ex);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("dashboardError", "Không thể tải thống kê. Vui lòng kiểm tra kết nối cơ sở dữ liệu.");
            request.setAttribute("accountStats", Collections.emptyMap());
            request.setAttribute("roomStats", Collections.emptyMap());
        }
        request.getRequestDispatcher("/WEB-INF/views/manager/dashboard.jsp").forward(request, response);
    }

    private static int number(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private static double percentage(int part, int total) {
        return total <= 0 ? 0.0 : Math.round(part * 1000.0 / total) / 10.0;
    }
}
