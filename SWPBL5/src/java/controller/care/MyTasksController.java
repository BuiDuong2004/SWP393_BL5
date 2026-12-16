package controller.care;

import common.AuthGuard;
import dao.StaffDAO;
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
import model.User;

@WebServlet("/care/my-tasks")
public class MyTasksController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "NURSE", "CAREGIVER");
        if (user == null) {
            return;
        }
        LocalDate date = LocalDate.now();
        try {
            String d = request.getParameter("date");
            if (d != null && !d.isEmpty()) {
                date = LocalDate.parse(d);
            }
        } catch (Exception ignored) {
            // ngày sai định dạng thì dùng hôm nay
        }
        request.setAttribute("date", date.toString());
        try {
            Integer staffId = StaffDAO.staffIdOfUser(user.getUserId());
            if (staffId == null) {
                request.setAttribute("error", "Tài khoản của bạn chưa có hồ sơ nhân viên.");
            } else {
                List<Map<String, Object>> tasks = TaskDAO.listTasks(staffId,
                        Timestamp.valueOf(date.atStartOfDay()), Timestamp.valueOf(date.plusDays(1).atStartOfDay()));
                int pending = 0, inProgress = 0, done = 0, problem = 0;
                for (Map<String, Object> t : tasks) {
                    String s = (String) t.get("status");
                    if ("PENDING".equals(s)) pending++;
                    else if ("IN_PROGRESS".equals(s)) inProgress++;
                    else if ("DONE".equals(s)) done++;
                    else if ("MISSED".equals(s) || "REFUSED".equals(s)) problem++;
                }
                request.setAttribute("tasks", tasks);
                request.setAttribute("total", tasks.size());
                request.setAttribute("pending", pending);
                request.setAttribute("inProgress", inProgress);
                request.setAttribute("done", done);
                request.setAttribute("problem", problem);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/views/care/my-tasks.jsp").forward(request, response);
    }
}