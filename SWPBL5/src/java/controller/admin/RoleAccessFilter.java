package controller.admin;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import model.User;
import service.SecurityAuditService;

/** Server-side role guard for every role-specific URL namespace. */
@WebFilter(urlPatterns = {"/admin/*", "/manager/*", "/doctor/*", "/care/*", "/staff/*", "/activities/file", "/activities/notifications"})
public class RoleAccessFilter implements Filter {
    private final BiConsumer<HttpServletRequest, User> deniedRecorder;
    private static final Map<String, Set<String>> ACCESS = new HashMap<>();
    static {
        ACCESS.put("/admin/users", roles("ADMIN"));
        ACCESS.put("/admin/users/add", roles("ADMIN"));
        ACCESS.put("/admin/facility", roles("ADMIN"));
        ACCESS.put("/admin/security-audit", roles("ADMIN"));
        // Controller further restricts this route to Admin or the document's owner.
        ACCESS.put("/admin/user-document", roles("ADMIN", "MANAGER", "DOCTOR", "NURSE", "CAREGIVER", "FAMILY"));
        ACCESS.put("/manager/staff-document", roles("MANAGER"));
        ACCESS.put("/manager/dashboard", roles("MANAGER"));
        ACCESS.put("/manager/news", roles("MANAGER"));
        ACCESS.put("/staff/news", roles("NURSE", "CAREGIVER"));
        ACCESS.put("/staff/schedule", roles("DOCTOR", "NURSE", "CAREGIVER"));
        ACCESS.put("/manager/admission", roles("MANAGER"));
        ACCESS.put("/manager/patients", roles("MANAGER"));
        ACCESS.put("/manager/staff", roles("MANAGER"));
        ACCESS.put("/manager/facility", roles("MANAGER"));
        ACCESS.put("/manager/activities", roles("MANAGER"));
        ACCESS.put("/manager/incidents", roles("MANAGER"));
        ACCESS.put("/manager/care-requests", roles("MANAGER"));
        ACCESS.put("/doctor/care-history", roles("DOCTOR", "MANAGER"));
        ACCESS.put("/doctor/care-plans", roles("DOCTOR"));
        ACCESS.put("/doctor/activities", roles("DOCTOR"));
        ACCESS.put("/doctor/incidents", roles("DOCTOR"));
        ACCESS.put("/doctor/care-requests", roles("DOCTOR"));
        ACCESS.put("/doctor/patient-health", roles("DOCTOR"));
        ACCESS.put("/doctor/patient-health/file", roles("DOCTOR"));
        ACCESS.put("/doctor/patient-health/update", roles("DOCTOR"));
        ACCESS.put("/care/nurse-orders", roles("NURSE"));
        ACCESS.put("/care/care-plans", roles("NURSE", "CAREGIVER"));
        ACCESS.put("/care/incidents", roles("NURSE", "CAREGIVER", "FAMILY", "MANAGER", "DOCTOR"));
        ACCESS.put("/care/daily-care", roles("CAREGIVER"));
        ACCESS.put("/care/activities", roles("CAREGIVER"));
        ACCESS.put("/activities/file", roles("MANAGER", "CAREGIVER", "FAMILY"));
        ACCESS.put("/activities/notifications", roles("MANAGER", "CAREGIVER", "DOCTOR", "FAMILY"));
        ACCESS.put("/care/family-activities", roles("FAMILY"));
        ACCESS.put("/care/family-activities", roles("FAMILY"));
        ACCESS.put("/care/family-portal", roles("FAMILY"));
        ACCESS.put("/care/admission-request", roles("FAMILY"));
        ACCESS.put("/care/care-request", roles("FAMILY"));
        ACCESS.put("/care/care-requests", roles("FAMILY"));
        ACCESS.put("/care/medical-file", roles("FAMILY", "MANAGER", "DOCTOR"));
        ACCESS.put("/care/check-exam-file", roles("FAMILY"));
        ACCESS.put("/doctor/patients", roles("DOCTOR"));
        ACCESS.put("/care/my-tasks", roles("NURSE", "CAREGIVER"));
        ACCESS.put("/care/task-result", roles("NURSE", "CAREGIVER"));
        ACCESS.put("/care/family-requests", roles("NURSE", "CAREGIVER"));
        ACCESS.put("/manager/task-assign", roles("MANAGER","DOCTOR"));
    }

    private static Set<String> roles(String... roleNames) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(roleNames)));
    }

    public RoleAccessFilter() { this(SecurityAuditService::denied); }

    public RoleAccessFilter(BiConsumer<HttpServletRequest, User> deniedRecorder) {
        this.deniedRecorder = deniedRecorder == null ? SecurityAuditService::denied : deniedRecorder;
    }

    @Override public void init(FilterConfig config) { }
    @Override public void destroy() { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String uri = req.getRequestURI().substring(req.getContextPath().length());
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (user == null) {
            deniedRecorder.accept(req, null);
            res.sendRedirect(res.encodeRedirectURL(req.getContextPath() + "/login"));
            return;
        }
        Set<String> allowed = ACCESS.get(uri);
        if (allowed == null || !allowed.contains(user.getRoleName())) {
            deniedRecorder.accept(req, user);
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("deniedPath", uri);
            req.setAttribute("deniedRole", user.getRoleName());
            req.getRequestDispatcher("/views/common/access-denied.jsp").forward(req, res);
            return;
        }
        chain.doFilter(request, response);
    }
}
