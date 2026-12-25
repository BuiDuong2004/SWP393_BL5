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
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import model.User;
import service.SecurityAuditService;

@WebServlet("/manager/task-assign")
public class TaskAssignController extends HttpServlet {

    private static final List<String> TYPES = Arrays.asList("HYGIENE", "MEAL", "REST", "MOBILITY",
            "COGNITIVE", "MEDICATION", "INJECTION", "BLOOD_SAMPLE", "MONITORING", "OTHER");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthGuard.requireRole(request, response, "MANAGER", "DOCTOR") == null) {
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
            // Sinh nhiệm vụ lặp lại cho hôm nay đến 7 ngày tới (không sinh cho quá khứ)
            LocalDate today = LocalDate.now();
            if (!date.isBefore(today) && !date.isAfter(today.plusDays(7))) {
                TaskDAO.generateForDate(date);
            }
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
            request.setAttribute("templates", TaskDAO.templates());
            request.getRequestDispatcher("/views/manager/task-assign.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "MANAGER", "DOCTOR");
        if (user == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        String back = request.getContextPath() + "/manager/task-assign?date=" + request.getParameter("date") + "&r=";
        try {
            Integer creatorId = StaffDAO.staffIdOfUser(user.getUserId());
            if (creatorId == null) {
                SecurityAuditService.denied(request, user);
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            String action = request.getParameter("action");
            if ("stopTemplate".equals(action)) {
                TaskDAO.stopTemplate(Integer.parseInt(request.getParameter("templateId")));
                response.sendRedirect(back + "tpl-stopped");
                return;
            }
            if ("create".equals(action)) {
                int staffId = Integer.parseInt(request.getParameter("staffId"));
                String title = trim(request.getParameter("title"));
                if (title.isEmpty() || title.length() > 200) {
                    response.sendRedirect(back + "invalid");
                    return;
                }
                TaskDAO.create(Integer.parseInt(request.getParameter("patientId")), title,
                        Timestamp.valueOf(LocalDateTime.parse(request.getParameter("scheduledAt"))), staffId, creatorId);
                response.sendRedirect(back + "created");
            } else if ("createTemplate".equals(action)) {
                String title = trim(request.getParameter("title"));
                String type = request.getParameter("taskType");
                String[] dayParams = request.getParameterValues("days");
                TreeSet<Integer> days = new TreeSet<>();
                if (dayParams != null) {
                    for (String s : dayParams) {
                        int v = Integer.parseInt(s);
                        if (v >= 1 && v <= 7) {
                            days.add(v);
                        }
                    }
                }
                LocalDate start = LocalDate.parse(request.getParameter("startDate"));
                String endStr = trim(request.getParameter("endDate"));
                LocalDate end = endStr.isEmpty() ? null : LocalDate.parse(endStr);
                if (title.isEmpty() || title.length() > 200 || !TYPES.contains(type) || days.isEmpty()
                        || (end != null && end.isBefore(start))) {
                    response.sendRedirect(back + "invalid");
                    return;
                }
                // tự động chọn điều dưỡng (MOBILITY) hoặc y tá (MONITORING)
                String targetRole = "MOBILITY".equals(type) ? "CAREGIVER" : "NURSE";
                Integer staffId = null;
                for (Map<String, Object> s : TaskDAO.careStaff()) {
                    if (targetRole.equals(s.get("role_name"))) {
                        staffId = ((Number) s.get("id")).intValue();
                        break;
                    }
                }
                if (staffId == null) {
                    response.sendRedirect(back + "invalid");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                for (int d : days) {
                    sb.append(sb.length() == 0 ? "" : ",").append(d);
                }
                String pid = trim(request.getParameter("patientId"));
                Integer patientId = pid.isEmpty() ? null : Integer.valueOf(pid); // rỗng = tất cả bệnh nhân
                TaskDAO.createTemplate(null, type, title,   // null = tất cả bệnh nhân
                        java.sql.Time.valueOf(LocalTime.parse(request.getParameter("timeOfDay"))), sb.toString(),
                        java.sql.Date.valueOf(start), end == null ? null : java.sql.Date.valueOf(end), staffId, creatorId);
                TaskDAO.generateForDate(LocalDate.now()); // có hiệu lực ngay trong hôm nay nếu phù hợp
                response.sendRedirect(back + "tpl-created");
            } else {
                int staffId = Integer.parseInt(request.getParameter("staffId"));
                int n = TaskDAO.reassign(Integer.parseInt(request.getParameter("taskId")), staffId, creatorId);
                response.sendRedirect(back + (n > 0 ? "reassigned" : "locked"));
            }
        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            response.sendRedirect(back + "invalid");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
