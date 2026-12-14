package controller.admin;

import common.UserDocumentStorage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import model.User;
import model.UserDocument;
import service.AuthService;

@WebServlet(name = "ProfileController", urlPatterns = {"/profile"})
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 3 * 1024 * 1024, maxRequestSize = 5 * 1024 * 1024)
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
        if ("1".equals(request.getParameter("passwordChanged"))) request.setAttribute("success", "Mật khẩu đã được cập nhật.");
        HttpSession session = request.getSession();
        String csrfToken = (String) session.getAttribute("profileCsrfToken");
        if (csrfToken == null) {
            csrfToken = UUID.randomUUID().toString();
            session.setAttribute("profileCsrfToken", csrfToken);
        }
        request.setAttribute("csrfToken", csrfToken);
        loadDocuments(request, user);
        request.getRequestDispatcher("/views/common/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = currentUser(request, response);
        if (user == null) return;
        boolean passwordAction = false;
        UserDocument pendingAvatar = null;
        boolean avatarCommitted = false;
        try {
            passwordAction = "password".equals(request.getParameter("action"));
            HttpSession session = request.getSession(false);
            String expected = session == null ? null : (String) session.getAttribute("profileCsrfToken");
            String supplied = request.getParameter("csrfToken");
            if (expected == null || supplied == null || !expected.equals(supplied)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Hãy tải lại trang.");
                return;
            }

            if (passwordAction) {
                String newPassword = request.getParameter("newPassword");
                if (newPassword == null || !newPassword.equals(request.getParameter("confirmPassword"))) {
                    throw new IllegalArgumentException("Mật khẩu mới và phần xác nhận không khớp.");
                }
                if (!authService.changePassword(user.getUserId(), request.getParameter("currentPassword"), newPassword)) {
                    throw new IllegalArgumentException("Không thể cập nhật mật khẩu. Hãy thử lại.");
                }
                response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/profile?passwordChanged=1"));
                return;
            }
            String name = request.getParameter("fullName");
            String phone = request.getParameter("phone");
            if (!authService.updateProfile(user.getUserId(), name, phone)) {
                request.setAttribute("error", "Họ tên hoặc số điện thoại không hợp lệ.");
                request.setAttribute("csrfToken", expected);
                loadDocuments(request, user);
                request.getRequestDispatcher("/views/common/profile.jsp").forward(request, response);
                return;
            }
            user.setFullName(name.trim());
            user.setPhone(phone == null || phone.trim().isEmpty() ? null : phone.trim());
            Part avatarPart = request.getPart("avatar");
            if (avatarPart != null && avatarPart.getSize() > 0) {
                pendingAvatar = UserDocumentStorage.save(avatarPart, "AVATAR");
                List<String> oldKeys = authService.replaceUserAvatar(user.getUserId(), pendingAvatar);
                avatarCommitted = true;
                for (String oldKey : oldKeys) UserDocumentStorage.delete(oldKey);
            }
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/profile?saved=1"));
        } catch (Exception ex) {
            if (pendingAvatar != null && !avatarCommitted) UserDocumentStorage.delete(pendingAvatar.getStorageKey());
            getServletContext().log("Profile update failed", ex);
            request.setAttribute("error", ex instanceof IllegalArgumentException ? ex.getMessage() : "Không thể cập nhật thông tin lúc này.");
            request.setAttribute("showPasswordModal", passwordAction);
            HttpSession session = request.getSession(false);
            request.setAttribute("csrfToken", session == null ? "" : session.getAttribute("profileCsrfToken"));
            loadDocuments(request, user);
            request.getRequestDispatcher("/views/common/profile.jsp").forward(request, response);
        }
    }

    private void loadDocuments(HttpServletRequest request, User user) {
        try {
            List<UserDocument> docs = authService.getUserDocuments(user.getUserId());
            request.setAttribute("profileDocuments", docs);
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Profile documents load failed", ex);
            request.setAttribute("profileDocuments", Collections.emptyList());
        }
    }
}
