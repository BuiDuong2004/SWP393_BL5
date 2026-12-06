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
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Locale;
import service.AuthService;
import service.EmailService;

@WebServlet(name = "ForgotPasswordController", urlPatterns = {"/forgot-password"})
public class ForgotPasswordController extends HttpServlet {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String RESET_EMAIL = "passwordResetEmail";
    private static final String RESET_CODE_HASH = "passwordResetCodeHash";
    private static final String RESET_EXPIRES_AT = "passwordResetExpiresAt";
    private static final String RESET_ATTEMPTS = "passwordResetAttempts";
    private static final String LAST_SENT_AT = "passwordResetLastSentAt";
    private final AuthService authService = new AuthService();
    private final EmailService emailService = new EmailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            request.setAttribute("error", "Vui lòng nhập địa chỉ email hợp lệ.");
            request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
            return;
        }
        email = email.trim().toLowerCase(Locale.ROOT);

        HttpSession session = request.getSession();
        Long lastSent = (Long) session.getAttribute(LAST_SENT_AT);
        if (lastSent != null && System.currentTimeMillis() - lastSent < 60000) {
            request.setAttribute("error", "Vui lòng chờ một phút trước khi yêu cầu mã mới.");
            request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
            return;
        }

        session.removeAttribute(RESET_EMAIL);
        session.removeAttribute(RESET_CODE_HASH);
        session.removeAttribute(RESET_EXPIRES_AT);
        session.removeAttribute(RESET_ATTEMPTS);

        boolean accountExists;
        try {
            accountExists = authService.emailExists(email);
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Password reset account lookup failed", e);
            request.setAttribute("error", "Không thể kiểm tra email trong cơ sở dữ liệu. Hãy kiểm tra kết nối MySQL.");
            request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
            return;
        }

        if (!accountExists) {
            // Không tiết lộ email có tồn tại hay không.
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/reset-password?sent=1"));
            return;
        }

        String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        try {
            emailService.sendPasswordResetCode(email, code);
            session.setAttribute(RESET_EMAIL, email);
            session.setAttribute(RESET_CODE_HASH, sha256(code));
            session.setAttribute(RESET_EXPIRES_AT, System.currentTimeMillis() + 10 * 60 * 1000L);
            session.setAttribute(LAST_SENT_AT, System.currentTimeMillis());
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/reset-password?sent=1"));
        } catch (IllegalStateException e) {
            request.setAttribute("error", "Chức năng gửi mã chưa được cấu hình. Quản trị viên cần thiết lập email SMTP.");
            request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
        } catch (IOException e) {
            getServletContext().log("Gmail SMTP delivery failed", e);
            request.setAttribute("error", "Gmail từ chối gửi mã. Hãy kiểm tra App Password, tài khoản Gmail gửi và kết nối mạng.");
            request.getRequestDispatcher("/views/admin/forgot-password.jsp").forward(request, response);
        }
    }

    static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format(Locale.ROOT, "%02x", b & 0xff));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable.", e);
        }
    }
}
