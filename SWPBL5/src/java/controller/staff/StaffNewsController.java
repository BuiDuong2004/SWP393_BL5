package controller.staff;

import common.AuthGuard;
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
import java.util.Map;
import java.util.UUID;
import model.User;
import service.NewsService;
import service.SecurityAuditService;

@WebServlet(name = "StaffNewsController", urlPatterns = {"/staff/news"})
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class StaffNewsController extends HttpServlet {
    private final NewsService newsService = new NewsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "NURSE", "CAREGIVER");
        if (user == null) return;
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) { SecurityAuditService.denied(request, user); response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("staffNewsToken") == null) session.setAttribute("staffNewsToken", UUID.randomUUID().toString());
        }
        request.setAttribute("activeMenu", "staff-news");
        if ("1".equals(request.getParameter("create"))) {
            request.getRequestDispatcher("/WEB-INF/views/staff/news-create.jsp").forward(request, response);
            return;
        }
        request.setAttribute("success", "1".equals(request.getParameter("submitted")));
        request.setAttribute("updated", "1".equals(request.getParameter("updated")));
        request.setAttribute("error", request.getParameter("error"));
        try {
            Map<String, Object> dashboard = newsService.authorDashboard(user.getUserId());
            dashboard.forEach(request::setAttribute);
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load staff news failed", ex);
            request.setAttribute("loadError", "Không thể tải danh sách bài viết.");
        }
        request.getRequestDispatcher("/WEB-INF/views/staff/news-submit.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = AuthGuard.requireRole(request, response, "NURSE", "CAREGIVER");
        if (user == null) return;
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) { SecurityAuditService.denied(request, user); response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        HttpSession session = request.getSession(false);
        String token = session == null ? null : (String) session.getAttribute("staffNewsToken");
        if (token == null || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Tải lại trang rồi thử lại."); return;
        }
        String title = request.getParameter("title");
        String summary = request.getParameter("summary");
        String content = request.getParameter("content");
        String action = trim(request.getParameter("action"));
        try {
            Part image = request.getPart("coverImage");
            boolean created = newsService.submit(user.getUserId(), action, request.getParameter("postId"),
                    title, summary, content, image);
            String message = created ? "submitted" : "updated";
            response.sendRedirect(request.getContextPath() + "/staff/news?" + message + "=1");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            if ("create".equals(action)) showFormError(request, response, ex.getMessage(), title, summary, content);
            else response.sendRedirect(request.getContextPath() + "/staff/news?error=invalid");
        } catch (IOException ex) {
            getServletContext().log("Read staff news upload failed", ex);
            if ("create".equals(action)) showFormError(request, response, "Không đọc được ảnh đã chọn. Vui lòng chọn lại tệp.", title, summary, content);
            else response.sendRedirect(request.getContextPath() + "/staff/news?error=image");
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Submit staff news failed", ex);
            if ("create".equals(action)) showFormError(request, response, "Chưa lưu được bài viết do lỗi hệ thống. Vui lòng thử lại.", title, summary, content);
            else response.sendRedirect(request.getContextPath() + "/staff/news?error=db");
        }
    }

    private static String trim(String value) { return value == null ? "" : value.trim(); }

    private void showFormError(HttpServletRequest request, HttpServletResponse response,
            String message, String title, String summary, String content) throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.setAttribute("titleValue", title);
        request.setAttribute("summaryValue", summary);
        request.setAttribute("contentValue", content);
        request.setAttribute("activeMenu", "staff-news");
        request.getRequestDispatcher("/WEB-INF/views/staff/news-create.jsp").forward(request, response);
    }

}
