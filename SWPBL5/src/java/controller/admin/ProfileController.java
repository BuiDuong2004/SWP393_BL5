package controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.User;
import service.AuthService;

@WebServlet(name = "ProfileController", urlPatterns = {"/profile"})
public class ProfileController extends HttpServlet {
    private final AuthService authService = new AuthService();

    private User currentUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (user == null) response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login"));
        return user;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = currentUser(request, response);
        if (user == null) return;
        if ("1".equals(request.getParameter("saved"))) request.setAttribute("success", "Thông tin cá nhân đã được cập nhật.");
        request.getRequestDispatcher("/views/common/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = currentUser(request, response);
        if (user == null) return;
        try {
            String name = request.getParameter("fullName");
            String phone = request.getParameter("phone");
            if (!authService.updateProfile(user.getUserId(), name, phone)) {
                request.setAttribute("error", "Họ tên hoặc số điện thoại không hợp lệ.");
                request.getRequestDispatcher("/views/common/profile.jsp").forward(request, response);
                return;
            }
            user.setFullName(name.trim());
            user.setPhone(phone == null || phone.trim().isEmpty() ? null : phone.trim());
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/profile?saved=1"));
        } catch (Exception ex) {
            getServletContext().log("Profile update failed", ex);
            request.setAttribute("error", "Không thể cập nhật thông tin lúc này.");
            request.getRequestDispatcher("/views/common/profile.jsp").forward(request, response);
        }
    }
}
