/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.admin;

/**
 *
 * @author ADMIN
 */
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import common.UserDocumentStorage;
import common.PasswordUtil;
import model.User;
import model.UserDocument;
import service.AuthService;

@WebServlet(name = "AdminUserController", urlPatterns = {"/admin/users", "/admin/users/add"})
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 10 * 1024 * 1024, maxRequestSize = 36 * 1024 * 1024)
public class AdminUserController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Kiểm tra quyền Admin
        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;
        String path = request.getServletPath();
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if ("/admin/users/add".equals(path)) {
            String token = (String) session.getAttribute("adminAddUserToken");
            if (token == null) {
                token = UUID.randomUUID().toString();
                session.setAttribute("adminAddUserToken", token);
            }
            request.setAttribute("csrfToken", token);
            request.setAttribute("staffCreateAction", request.getContextPath() + path);
            Object credentials = session.getAttribute("newStaffCredentials");
            if (credentials instanceof String[]) {
                String[] values = (String[]) session.getAttribute("newStaffCredentials");
                session.removeAttribute("newStaffCredentials");
                request.setAttribute("generatedEmail", values[0]);
                request.setAttribute("generatedPassword", values[1]);
            }
            request.getRequestDispatcher("/WEB-INF/views/admin/user-add.jsp").forward(request, response);
            return;
        }

        int pageSize = 10;
        int totalUsers = authService.countUsers();
        int totalPages = Math.max(1, (totalUsers + pageSize - 1) / pageSize);
        int page = 1;
        try { page = Integer.parseInt(request.getParameter("page")); } catch (Exception ignored) { }
        page = Math.max(1, Math.min(page, totalPages));
        request.setAttribute("totalCount", totalUsers);
        request.setAttribute("userStats", authService.countUsersByStatus());
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("pageSize", pageSize);
        List<User> pageUsers = authService.getUsersPage(pageSize, (page - 1) * pageSize);
        request.setAttribute("userList", pageUsers);
        Map<Integer, List<UserDocument>> documentsByUser = new HashMap<>();
        for (User listedUser : pageUsers) {
            try { documentsByUser.put(listedUser.getUserId(), authService.getUserDocuments(listedUser.getUserId())); }
            catch (SQLException | ClassNotFoundException ex) { getServletContext().log("Load account documents failed", ex); }
        }
        request.setAttribute("documentsByUser", documentsByUser);
        request.getRequestDispatcher("/WEB-INF/views/admin/admin-dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        User currentUser = session == null ? null : (User) session.getAttribute("currentUser");
        String path = request.getServletPath();
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if ("/admin/users/add".equals(path)) {
            createStaffAccount(request, response, session);
            return;
        }

        boolean updated = false;
        try {
            int userId = Integer.parseInt(request.getParameter("userId"));
            String action = request.getParameter("action");
            if ("activate".equals(action)) {
                updated = authService.updateAccountStatus(userId, "ACTIVE");
            } else if ("lock".equals(action)) {
                updated = authService.updateAccountStatus(userId, "LOCKED");
            } else if ("role".equals(action)) {
                int roleId = Integer.parseInt(request.getParameter("roleId"));
                updated = authService.updateAccountRole(userId, roleId);
            }
        } catch (NumberFormatException ignored) {
            // Dữ liệu biểu mẫu không hợp lệ: không cập nhật và hiển thị thông báo chung.
        }

        String message = updated ? "updated" : "unchanged";
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/admin/users?msg=" + message));
    }

    private void createStaffAccount(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws ServletException, IOException {
        String expected = (String) session.getAttribute("adminAddUserToken");
        String supplied = request.getParameter("csrfToken");
        if (expected == null || supplied == null || !expected.equals(supplied)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Hãy tải lại trang.");
            return;
        }

        List<UserDocument> documents = new ArrayList<>();
        try {
            String password = PasswordUtil.generateTemporaryPassword();
            User newUser = new User();
            newUser.setFullName(request.getParameter("fullName"));
            newUser.setEmail(request.getParameter("email"));
            newUser.setPhone(request.getParameter("phone"));
            newUser.setPassword(password);
            try { newUser.setRoleId(Integer.parseInt(request.getParameter("roleId"))); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Vai trò nhân sự không hợp lệ."); }
            documents.add(UserDocumentStorage.save(request.getPart("avatar"), "AVATAR"));
            int certificates = 0;
            for (Part part : request.getParts()) {
                if ("certificates".equals(part.getName()) && part.getSize() > 0) {
                    if (++certificates > 3) throw new IllegalArgumentException("Tối đa 3 chứng chỉ/bằng cấp mỗi tài khoản.");
                    documents.add(UserDocumentStorage.save(part, "CERTIFICATE"));
                }
            }
            authService.createStaffAccount(newUser, documents);
            session.setAttribute("newStaffCredentials", new String[]{newUser.getEmail(), password});
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/admin/users/add?created=1"));
        } catch (Exception ex) {
            for (UserDocument document : documents) UserDocumentStorage.delete(document.getStorageKey());
            getServletContext().log("Admin staff account creation failed", ex);
            request.setAttribute("csrfToken", expected);
            request.setAttribute("staffCreateAction", request.getContextPath() + "/admin/users/add");
            request.setAttribute("error", ex.getMessage() == null ? "Không thể tạo tài khoản nhân sự." : ex.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/user-add.jsp").forward(request, response);
        }
    }
}
