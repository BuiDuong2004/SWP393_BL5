package controller.staff;

import common.AuthGuard;
import common.NewsImageStorage;
import common.NewsImageStorage.StoredImage;
import dao.NewsDAO;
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
import java.util.UUID;
import model.User;

@WebServlet(name = "StaffNewsController", urlPatterns = {"/staff/news"})
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class StaffNewsController extends HttpServlet {
    private final NewsDAO newsDAO = new NewsDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = AuthGuard.requireRole(request, response, "NURSE", "CAREGIVER");
        if (user == null) return;
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) { response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("staffNewsToken") == null) session.setAttribute("staffNewsToken", UUID.randomUUID().toString());
        }
        request.setAttribute("activeMenu", "staff-news");
        request.setAttribute("success", "1".equals(request.getParameter("submitted")));
        request.setAttribute("updated", "1".equals(request.getParameter("updated")));
        request.setAttribute("error", request.getParameter("error"));
        try {
            request.setAttribute("myPosts", newsDAO.findForAuthor(user.getUserId()));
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
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) { response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        HttpSession session = request.getSession(false);
        String token = session == null ? null : (String) session.getAttribute("staffNewsToken");
        if (token == null || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Tải lại trang rồi thử lại."); return;
        }
        String title = trim(request.getParameter("title"));
        String summary = trim(request.getParameter("summary"));
        String content = trim(request.getParameter("content"));
        if (title.isEmpty() || title.length() > 180 || summary.isEmpty() || summary.length() > 500
                || content.isEmpty() || content.length() > 12000) {
            redirectError(request, response, "fields"); return;
        }

        String action = trim(request.getParameter("action"));
        StoredImage newImage = null;
        String oldImageKey = null;
        try {
            Part part = request.getPart("coverImage");
            if (part != null && part.getSize() > 0) newImage = NewsImageStorage.save(part);
            if ("resubmit".equals(action)) {
                int postId = Integer.parseInt(request.getParameter("postId"));
                oldImageKey = newsDAO.imageKeyForAuthor(postId, user.getUserId());
                if (oldImageKey == null) {
                    if (newImage != null) NewsImageStorage.delete(newImage.getKey());
                    response.sendError(HttpServletResponse.SC_NOT_FOUND); return;
                }
                boolean updated = newsDAO.resubmitRejected(postId, user.getUserId(), title, summary, content,
                        newImage == null ? null : newImage.getKey(),
                        newImage == null ? null : newImage.getContentType(),
                        newImage == null ? null : newImage.getOriginalFilename());
                if (!updated) {
                    if (newImage != null) NewsImageStorage.delete(newImage.getKey());
                    redirectError(request, response, "stale"); return;
                }
                if (newImage != null) NewsImageStorage.delete(oldImageKey);
                response.sendRedirect(request.getContextPath() + "/staff/news?updated=1");
                return;
            }
            if (!"create".equals(action) || newImage == null) {
                if (newImage != null) NewsImageStorage.delete(newImage.getKey());
                redirectError(request, response, "image"); return;
            }
            int id = newsDAO.create(user.getUserId(), title, summary, content,
                    newImage.getKey(), newImage.getContentType(), newImage.getOriginalFilename());
            if (id < 1) throw new SQLException("News insert did not return an id");
            response.sendRedirect(request.getContextPath() + "/staff/news?submitted=1");
        } catch (NumberFormatException ex) {
            if (newImage != null) NewsImageStorage.delete(newImage.getKey());
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            if (newImage != null) NewsImageStorage.delete(newImage.getKey());
            redirectError(request, response, "image");
        } catch (SQLException | ClassNotFoundException ex) {
            if (newImage != null) NewsImageStorage.delete(newImage.getKey());
            getServletContext().log("Submit staff news failed", ex);
            redirectError(request, response, "db");
        }
    }

    private static void redirectError(HttpServletRequest request, HttpServletResponse response, String error) throws IOException {
        response.sendRedirect(request.getContextPath() + "/staff/news?error=" + error);
    }

    private static String trim(String value) { return value == null ? "" : value.trim(); }
}
