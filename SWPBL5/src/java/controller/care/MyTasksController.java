package controller.care;

import common.AuthGuard;
import common.Filters;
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
import java.util.ArrayList;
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
        LocalDate from = Filters.date(request.getParameter("from"));
        LocalDate to = Filters.date(request.getParameter("to"));
        if (from == null) from = LocalDate.now();
        if (to == null) to = from.isAfter(LocalDate.now()) ? from : LocalDate.now();
        if (to.isBefore(from)) to = from;
        request.setAttribute("from", from.toString());
        request.setAttribute("to", to.toString());
        String q = request.getParameter("q");
        try {
            Integer staffId = StaffDAO.staffIdOfUser(user.getUserId());
            if (staffId == null) {
                request.setAttribute("error", "Tài khoản của bạn chưa có hồ sơ nhân viên.");
            } else {
                List<Map<String, Object>> tasks = new ArrayList<>();
                TaskDAO.generateForDate(java.time.LocalDate.now());
                for (Map<String, Object> t : TaskDAO.listTasks(staffId,
                        Timestamp.valueOf(from.atStartOfDay()), Timestamp.valueOf(to.plusDays(1).atStartOfDay()))) {
                    if (Filters.matches(q, t.get("patient_name"), t.get("patient_code"), t.get("title"))) {
                        tasks.add(t);
                    }
                }
                int pending = 0, inProgress = 0, done = 0, problem = 0;
                for (Map<String, Object> t : tasks) {
                    String s = (String) t.get("status");
                    if ("PENDING".equals(s)) pending++;
                    else if ("IN_PROGRESS".equals(s)) inProgress++;
                    else if ("DONE".equals(s)) done++;
                    else if ("MISSED".equals(s) || "REFUSED".equals(s)) problem++;
                }
                request.setAttribute("tasks", tasks);
                request.setAttribute("total", tasks.size());   // Tổng
                request.setAttribute("pending", pending);      // Chờ làm
                request.setAttribute("inProgress", inProgress);// Đang làm
                request.setAttribute("done", done);            // Hoàn thành
                request.setAttribute("problem", problem);      // Bỏ lỡ / từ chối
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/views/care/my-tasks.jsp").forward(request, response);
    }
}