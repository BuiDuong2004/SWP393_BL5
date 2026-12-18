import controller.admin.RoleAccessFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import model.User;

/** Regression checks for facility route permissions; no database required. */
public class RoleAccessFilterTest {
    private static int checks;

    public static void main(String[] args) throws Exception {
        for (String method : new String[]{"GET", "POST"}) {
            check("ADMIN", "/admin/facility", method, true, 0);
            for (String role : new String[]{"MANAGER", "DOCTOR", "NURSE", "CAREGIVER", "FAMILY"}) {
                check(role, "/admin/facility", method, false, 403);
            }
            check(null, "/admin/facility", method, false, 302);
            check("MANAGER", "/manager/facility", method, true, 0);
            check("ADMIN", "/manager/facility", method, false, 403);
            check("ADMIN", "/admin/unknown", method, false, 403);
            check("ADMIN", "/admin/users", method, true, 0);
        }
        System.out.println("PASS: " + checks + " role access checks.");
    }

    private static void check(String role, String path, String method,
            boolean expectedAllowed, int expectedStatus) throws Exception {
        User user = new User();
        user.setRoleName(role);
        user.setStatus("ACTIVE");
        HttpSession session = (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(), new Class<?>[]{HttpSession.class},
                (proxy, called, args) -> {
                    if ("getAttribute".equals(called.getName()) && "currentUser".equals(args[0])) return user;
                    throw new AssertionError("Unexpected session call: " + called.getName());
                });
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(), new Class<?>[]{HttpServletRequest.class},
                (proxy, called, args) -> {
                    switch (called.getName()) {
                        case "getRequestURI": return "/dementia-care" + path;
                        case "getContextPath": return "/dementia-care";
                        case "getMethod": return method;
                        case "getSession": return role == null ? null : session;
                        default: throw new AssertionError("Unexpected request call: " + called.getName());
                    }
                });
        int[] status = {0};
        String[] redirect = {null};
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(), new Class<?>[]{HttpServletResponse.class},
                (proxy, called, args) -> {
                    switch (called.getName()) {
                        case "sendError": status[0] = (Integer) args[0]; return null;
                        case "encodeRedirectURL": return args[0];
                        case "sendRedirect": status[0] = 302; redirect[0] = (String) args[0]; return null;
                        default: throw new AssertionError("Unexpected response call: " + called.getName());
                    }
                });
        boolean[] allowed = {false};
        new RoleAccessFilter().doFilter(request, response, (req, res) -> allowed[0] = true);
        if (allowed[0] != expectedAllowed || status[0] != expectedStatus
                || (expectedStatus == 302 && !"/dementia-care/login".equals(redirect[0]))) {
            throw new AssertionError(method + " " + path + " role=" + role
                    + ": allowed=" + allowed[0] + ", status=" + status[0]);
        }
        checks++;
    }
}
