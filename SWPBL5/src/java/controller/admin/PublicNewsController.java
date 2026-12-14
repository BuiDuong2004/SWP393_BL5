package controller.admin;

import common.NewsImageStorage;
import dao.NewsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Map;
import model.User;

@WebServlet(name = "PublicNewsController", urlPatterns = {"/news", "/news/image"})
public class PublicNewsController extends HttpServlet {
    private final NewsDAO newsDAO = new NewsDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if ("/news/image".equals(request.getServletPath())) {
            sendImage(request, response);
            return;
        }
        request.setAttribute("publicPageTitle", "Tin tức");
        try {
            String rawId = request.getParameter("id");
            if (rawId != null && !rawId.trim().isEmpty()) {
                int id = Integer.parseInt(rawId);
                Map<String, Object> post = newsDAO.publishedById(id);
                if (post == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
                request.setAttribute("post", post);
            } else {
                request.setAttribute("newsList", newsDAO.latestPublished(30));
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST); return;
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load public news failed", ex);
            request.setAttribute("newsList", Collections.emptyList());
            request.setAttribute("newsError", "Hiện chưa thể tải tin tức. Vui lòng thử lại sau.");
        }
        request.getRequestDispatcher("/views/common/news.jsp").forward(request, response);
    }

    private void sendImage(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Map<String, Object> image = newsDAO.findForImage(id);
            if (image == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            boolean published = "PUBLISHED".equals(image.get("status"));
            HttpSession session = request.getSession(false);
            User user = session == null ? null : (User) session.getAttribute("currentUser");
            boolean owner = user != null && user.getUserId() == ((Number) image.get("authorId")).intValue();
            boolean manager = user != null && "MANAGER".equalsIgnoreCase(user.getRoleName());
            if (!published && !owner && !manager) { response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
            Path file = NewsImageStorage.resolve(String.valueOf(image.get("imageKey")));
            if (file == null) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            response.setContentType(String.valueOf(image.get("imageContentType")));
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setHeader("Content-Disposition", "inline");
            response.setHeader("Cache-Control", published ? "public, max-age=3600" : "private, no-store");
            response.setContentLengthLong(Files.size(file));
            Files.copy(file, response.getOutputStream());
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load news image failed", ex);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }
}
