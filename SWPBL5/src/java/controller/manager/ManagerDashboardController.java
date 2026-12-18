package controller.manager;

import common.AuthGuard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Collections;
import service.ManagerDashboardService;

@WebServlet(name = "ManagerDashboardController", urlPatterns = {"/manager/dashboard"})
public class ManagerDashboardController extends HttpServlet {

    private final ManagerDashboardService dashboardService = new ManagerDashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthGuard.requireRole(request, response, "MANAGER") == null) {
            return;
        }
        request.setAttribute("activeMenu", "manager-dashboard");
        try {
            Map<String, Object> data = dashboardService.dashboard(request.getParameter("month"));
            for (Map.Entry<String, Object> item : data.entrySet()) request.setAttribute(item.getKey(), item.getValue());
        } catch (IllegalArgumentException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("dashboardError", ex.getMessage());
            request.setAttribute("accountStats", Collections.emptyMap());
            request.setAttribute("roomStats", Collections.emptyMap());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load manager dashboard failed", ex);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("dashboardError", "Không thể tải thống kê. Vui lòng kiểm tra kết nối cơ sở dữ liệu.");
            request.setAttribute("accountStats", Collections.emptyMap());
            request.setAttribute("roomStats", Collections.emptyMap());
        }
        request.getRequestDispatcher("/WEB-INF/views/manager/dashboard.jsp").forward(request, response);
    }

}
