package controller.doctor;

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
import java.util.Collections;
import java.util.List;
import java.util.Map;
import model.User;

@WebServlet("/doctor/care-history")
public class CareHistoryController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "DOCTOR", "MANAGER");
        if (user == null) {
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
        boolean isDoctor = "DOCTOR".equals(user.getRoleName());
        request.setAttribute("canNote", isDoctor); // chỉ bác sĩ được ghi chú, JSP dùng để ẩn form với quản lý
        try {
            List<Map<String, Object>> patients = patientsOf(user, isDoctor);
            request.setAttribute("patients", patients);
            if (notEmpty(request.getParameter("patientId"))) {
                int patientId = Integer.parseInt(request.getParameter("patientId"));
                if (!contains(patients, patientId)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                List<Map<String, Object>> tasks = TaskDAO.historyOf(patientId,
                        Timestamp.valueOf(from.atStartOfDay()), Timestamp.valueOf(to.plusDays(1).atStartOfDay()), status);
                int done = 0, problem = 0, danger = 0;
                for (Map<String, Object> t : tasks) {
                    String s = (String) t.get("status");
                    if ("DONE".equals(s)) done++;
                    else if ("MISSED".equals(s) || "REFUSED".equals(s)) problem++;
                    Object d = t.get("is_danger");
                    if (d instanceof Number && ((Number) d).intValue() == 1) danger++;
                }
                request.setAttribute("patient", TaskDAO.findPatient(patientId));
                request.setAttribute("tasks", tasks);
                request.setAttribute("total", tasks.size());
                request.setAttribute("done", done);
                request.setAttribute("problem", problem);
                request.setAttribute("danger", danger);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/views/doctor/care-history.jsp").forward(request, response);
    }

    /** Bác sĩ lưu ghi chú gửi y tá, điều dưỡng cho một bệnh nhân. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "DOCTOR");
        if (user == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        String pid = request.getParameter("patientId");
        String note = request.getParameter("doctorNote");
        note = note == null ? "" : note.trim();
        String back = request.getContextPath() + "/doctor/care-history?patientId=" + pid
                + "&from=" + nz(request.getParameter("from")) + "&to=" + nz(request.getParameter("to")) + "&r=";
        try {
            Integer staffId = StaffDAO.staffIdOfUser(user.getUserId());
            if (staffId == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            int patientId = Integer.parseInt(pid);
            if (!contains(TaskDAO.patientsForDoctor(staffId), patientId)) { // chỉ ghi chú cho bệnh nhân của mình
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            if (note.length() > 500) {
                response.sendRedirect(back + "note-invalid");
                return;
            }
            TaskDAO.saveDoctorNote(patientId, note.isEmpty() ? null : note, staffId);
            response.sendRedirect(back + "note-saved");
        } catch (NumberFormatException e) {
            response.sendRedirect(back + "note-invalid");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static List<Map<String, Object>> patientsOf(User user, boolean isDoctor) throws Exception {
        if (isDoctor) {
            Integer staffId = StaffDAO.staffIdOfUser(user.getUserId());
            return staffId == null ? Collections.<Map<String, Object>>emptyList() : TaskDAO.patientsForDoctor(staffId);
        }
        return TaskDAO.patients();
    }

    private static boolean contains(List<Map<String, Object>> patients, int patientId) {
        for (Map<String, Object> p : patients) {
            if (((Number) p.get("id")).intValue() == patientId) {
                return true;
            }
        }
        return false;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}