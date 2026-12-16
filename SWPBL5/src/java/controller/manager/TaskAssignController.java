package controller.manager;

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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import model.User;

@WebServlet("/manager/task-assign")
public class TaskAssignController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthGuard.requireRole(request, response, "MANAGER") == null) {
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
        try {
            List<Map<String, Object>> tasks = TaskDAO.tasksOfDay(
                    Timestamp.valueOf(date.atStartOfDay()), Timestamp.valueOf(date.plusDays(1).atStartOfDay()));
            int done = 0;
            for (Map<String, Object> t : tasks) {
                if ("DONE".equals(t.get("status"))) {
                    done++;
                }
            }
            request.setAttribute("date", date.toString());
            request.setAttribute("defaultAt", date + "T08:00");
            request.setAttribute("tasks", tasks);
            request.setAttribute("total", tasks.size());
            request.setAttribute("done", done);
            request.setAttribute("percent", tasks.isEmpty() ? 0 : done * 100 / tasks.size());
            request.setAttribute("staff", TaskDAO.careStaff());
            request.setAttribute("patients", TaskDAO.patients());
            request.getRequestDispatcher("/views/manager/task-assign.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "MANAGER");
        if (user == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        String back = request.getContextPath() + "/manager/task-assign?date=" + request.getParameter("date") + "&r=";
        try {
            Integer managerId = StaffDAO.staffIdOfUser(user.getUserId());
            if (managerId == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            int staffId = Integer.parseInt(request.getParameter("staffId"));
            if ("create".equals(request.getParameter("action"))) {
                String title = request.getParameter("title") == null ? "" : request.getParameter("title").trim();
                if (title.isEmpty() || title.length() > 200) {
                    response.sendRedirect(back + "invalid");
                    return;
                }
                TaskDAO.create(Integer.parseInt(request.getParameter("patientId")), title,
                        Timestamp.valueOf(LocalDateTime.parse(request.getParameter("scheduledAt"))), staffId, managerId);
                response.sendRedirect(back + "created");
            } else {
                int n = TaskDAO.reassign(Integer.parseInt(request.getParameter("taskId")), staffId, managerId);
                response.sendRedirect(back + (n > 0 ? "reassigned" : "locked"));
            }
        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            response.sendRedirect(back + "invalid");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}