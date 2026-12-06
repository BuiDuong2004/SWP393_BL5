package controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import service.AuthService;

@WebServlet(name = "ResetPasswordController", urlPatterns = {"/reset-password"})
public class ResetPasswordController extends HttpServlet {
    private static final String RESET_EMAIL = "passwordResetEmail";
    private static final String RESET_CODE_HASH = "passwordResetCodeHash";
    private static final String RESET_EXPIRES_AT = "passwordResetExpiresAt";
    private static final String RESET_ATTEMPTS = "passwordResetAttempts";
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("sent", "1".equals(request.getParameter("sent")));
        request.getRequestDispatcher("/views/admin/reset-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(RESET_EMAIL) == null
                || session.getAttribute(RESET_CODE_HASH) == null) {
            request.setAttribute("error", "Yêu cầu mã đặt lại mật khẩu trước khi tiếp tục.");
            request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
            return;
        }

        Long expiresAt = (Long) session.getAttribute(RESET_EXPIRES_AT);
        if (expiresAt == null || System.currentTimeMillis() > expiresAt) {
            clearResetData(session);
            request.setAttribute("error", "Mã đã hết hạn. Hãy yêu cầu mã mới.");
            request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
            return;
        }

        int attempts = session.getAttribute(RESET_ATTEMPTS) == null
                ? 0 : (Integer) session.getAttribute(RESET_ATTEMPTS);
        if (attempts >= 5) {
            clearResetData(session);
            request.setAttribute("error", "Bạn đã nhập sai mã quá số lần cho phép. Hãy yêu cầu mã mới.");
            request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
            return;
        }

        String submittedCode = request.getParameter("code");
        String expectedHash = (String) session.getAttribute(RESET_CODE_HASH);
        String submittedHash = submittedCode == null ? "" : ForgotPasswordController.sha256(submittedCode.trim());
        if (!MessageDigest.isEqual(expectedHash.getBytes(StandardCharsets.US_ASCII), submittedHash.getBytes(StandardCharsets.US_ASCII))) {
            attempts++;
            if (attempts >= 5) {
                clearResetData(session);
                request.setAttribute("error", "Bạn đã nhập sai mã quá số lần cho phép. Hãy yêu cầu mã mới.");
                request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
                return;
            }
            session.setAttribute(RESET_ATTEMPTS, attempts);
            request.setAttribute("sent", true);
            request.setAttribute("error", "Mã xác nhận không đúng.");
            request.getRequestDispatcher("/views/admin/reset-password.jsp").forward(request, response);
            return;
        }

        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        if (password == null || password.isEmpty() || !password.equals(confirmPassword)) {
            request.setAttribute("sent", true);
            request.setAttribute("error", "Mật khẩu xác nhận không khớp.");
            request.getRequestDispatcher("/views/admin/reset-password.jsp").forward(request, response);
            return;
        }

        try {
            String email = (String) session.getAttribute(RESET_EMAIL);
            if (!authService.resetPassword(email, password)) {
                request.setAttribute("sent", true);
                request.setAttribute("error", "Không thể đặt lại mật khẩu lúc này. Vui lòng thử lại.");
                request.getRequestDispatcher("/views/admin/reset-password.jsp").forward(request, response);
                return;
            }
            clearResetData(session);
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login?reset=1"));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Password reset failed", e);
            request.setAttribute("sent", true);
            request.setAttribute("error", "Không thể kết nối cơ sở dữ liệu lúc này.");
            request.getRequestDispatcher("/views/admin/reset-password.jsp").forward(request, response);
        }
    }

    private void clearResetData(HttpSession session) {
        session.removeAttribute(RESET_EMAIL);
        session.removeAttribute(RESET_CODE_HASH);
        session.removeAttribute(RESET_EXPIRES_AT);
        session.removeAttribute(RESET_ATTEMPTS);
    }
}
