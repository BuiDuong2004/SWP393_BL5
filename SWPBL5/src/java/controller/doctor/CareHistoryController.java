package controller.doctor;

import common.AuthGuard;
import dao.TaskDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@WebServlet("/doctor/care-history")
public class CareHistoryController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthGuard.requireRole(request, response, "DOCTOR", "MANAGER") == null) {
            return;
        }
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);
        try {
            if (notEmpty(request.getParameter("from"))) from = LocalDate.parse(request.getParameter("from"));
            if (notEmpty(request.getParameter("to"))) to = LocalDate.parse(request.getParameter("to"));
        } catch (Exception ignored) {
            // ngày sai định dạng thì dùng 30 ngày gần nhất
        }
        String status = request.getParameter("status");
        request.setAttribute("from", from.toString());
        request.setAttribute("to", to.toString());
        request.setAttribute("status", status == null ? "" : status);
        try {
            request.setAttribute("patients", TaskDAO.patients());
            if (notEmpty(request.getParameter("patientId"))) {
                int patientId = Integer.parseInt(request.getParameter("patientId"));
                List<Map<String, Object>> tasks = TaskDAO.historyOf(patientId,
                        Timestamp.valueOf(from.atStartOfDay()), Timestamp.valueOf(to.plusDays(1).atStartOfDay()), status);
                int done = 0, problem = 0;
                for (Map<String, Object> t : tasks) {
                    String s = (String) t.get("status");
                    if ("DONE".equals(s)) done++;
                    else if ("MISSED".equals(s) || "REFUSED".equals(s)) problem++;
                }
                request.setAttribute("tasks", tasks);
                request.setAttribute("total", tasks.size());
                request.setAttribute("done", done);
                request.setAttribute("problem", problem);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/views/doctor/care-history.jsp").forward(request, response);
    }

    private static boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}