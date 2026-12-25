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
import java.util.Map;
import model.User;
import common.Filters;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import service.SecurityAuditService;

@WebServlet("/care/task-result")
public class TaskResultController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "NURSE", "CAREGIVER");
        if (user == null) {
            return;
        }
        String q = request.getParameter("q");
        LocalDate from = Filters.date(request.getParameter("from"));
        LocalDate to = Filters.date(request.getParameter("to"));
        try {
            Integer staffId = StaffDAO.staffIdOfUser(user.getUserId());
            if (staffId == null) {
                request.setAttribute("error", "Tài khoản của bạn chưa có hồ sơ nhân viên.");
            } else {
                List<Map<String, Object>> tasks = new ArrayList<>();
                for (Map<String, Object> t : TaskDAO.openTasksOf(staffId)) {
                    if (Filters.matches(q, t.get("patient_name"), t.get("patient_code"), t.get("title"))
                            && Filters.inRange(t.get("scheduled_at"), from, to)) {
                        tasks.add(t);
                    }
                }
                request.setAttribute("tasks", tasks);
                String id = request.getParameter("taskId");
                if (id != null && !id.isEmpty()) {
                    Map<String, Object> task = TaskDAO.findTask(Integer.parseInt(id));
                    boolean mine = task != null && ((Number) task.get("assigned_staff_id")).intValue() == staffId;
                    if (mine) {
                        request.setAttribute("task", task);
                    } else {
                        request.setAttribute("error", "Không tìm thấy nhiệm vụ của bạn.");
                    }
                }
            }
            request.getRequestDispatcher("/views/care/task-result.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "NURSE", "CAREGIVER");
        if (user == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        String ctx = request.getContextPath() + "/care/task-result";
        String status = request.getParameter("status");
        String condition = request.getParameter("patient_condition");
        String note = request.getParameter("result_note");
        note = note == null ? "" : note.trim();
        try {
            int taskId = Integer.parseInt(request.getParameter("taskId"));
            boolean validStatus = "DONE".equals(status) || "REFUSED".equals(status)
                    || "MISSED".equals(status) || "DANGER".equals(status);
            if (!validStatus || (!"DONE".equals(status) && note.isEmpty())) {
                response.sendRedirect(ctx + "?taskId=" + taskId + "&r=invalid"); // chưa chọn kết quả, hoặc thiếu lý do
                return;
            }
            boolean danger = "DANGER".equals(status);
            String dbStatus = danger ? "DONE" : status;  // nguy hiểm vẫn là đã làm xong việc
            Integer staffId = StaffDAO.staffIdOfUser(user.getUserId());
            int n = staffId == null ? 0 : TaskDAO.recordResult(taskId, staffId, dbStatus, danger,
                    condition == null || condition.trim().isEmpty() ? null : condition.trim(),
                    note.isEmpty() ? null : note);
            response.sendRedirect(ctx + "?r=" + (n > 0 ? "saved" : "locked"));
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
