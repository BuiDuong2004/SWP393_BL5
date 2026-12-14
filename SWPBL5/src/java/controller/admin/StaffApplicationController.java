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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import model.User;
import model.UserDocument;
import service.AuthService;

@WebServlet(name = "StaffApplicationController", urlPatterns = {"/staff-application"})
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 10 * 1024 * 1024, maxRequestSize = 36 * 1024 * 1024)
public class StaffApplicationController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("staffApplicationToken");
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute("staffApplicationToken", token);
        }
        request.setAttribute("csrfToken", token);
        request.setAttribute("submitted", "1".equals(request.getParameter("submitted")));
        request.getRequestDispatcher("/views/admin/staff-application.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute("staffApplicationToken");
        String supplied = request.getParameter("csrfToken");
        if (expected == null || supplied == null || !expected.equals(supplied)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Hãy tải lại trang.");
            return;
        }

        List<UserDocument> documents = new ArrayList<>();
        try {
            String password = request.getParameter("password");
            if (password == null || !password.equals(request.getParameter("confirmPassword"))) {
                throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
            }
            User user = new User();
            user.setFullName(request.getParameter("fullName"));
            user.setEmail(request.getParameter("email"));
            user.setPhone(request.getParameter("phone"));
            user.setPassword(password);
            try { user.setRoleId(Integer.parseInt(request.getParameter("roleId"))); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Vui lòng chọn vai trò chuyên môn hợp lệ."); }

            Part avatar = request.getPart("avatar");
            documents.add(UserDocumentStorage.save(avatar, "AVATAR"));
            int certificateCount = 0;
            for (Part part : request.getParts()) {
                if ("certificates".equals(part.getName()) && part.getSize() > 0) {
                    if (++certificateCount > 3) throw new IllegalArgumentException("Mỗi hồ sơ nhận tối đa 3 chứng chỉ/bằng cấp.");
                    documents.add(UserDocumentStorage.save(part, "CERTIFICATE"));
                }
            }
            authService.submitSpecialistApplication(user, documents);
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/staff-application?submitted=1"));
        } catch (Exception ex) {
            for (UserDocument document : documents) UserDocumentStorage.delete(document.getStorageKey());
            getServletContext().log("Staff application submission failed", ex);
            request.setAttribute("error", ex.getMessage() == null ? "Không thể gửi hồ sơ lúc này." : ex.getMessage());
            request.setAttribute("csrfToken", expected);
            request.setAttribute("submitted", false);
            request.getRequestDispatcher("/views/admin/staff-application.jsp").forward(request, response);
        }
    }
}
