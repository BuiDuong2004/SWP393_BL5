package controller.manager;

import common.AuthGuard;
import dao.NewsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;
import model.User;

@WebServlet(name = "NewsReviewController", urlPatterns = {"/manager/news"})
public class NewsReviewController extends HttpServlet {
    private final NewsDAO newsDAO = new NewsDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (AuthGuard.requireRole(request, response, "MANAGER") == null) return;
        User currentUser = (User) request.getSession(false).getAttribute("currentUser");
        if (!"ACTIVE".equalsIgnoreCase(currentUser.getStatus())) { response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("newsReviewToken") == null) session.setAttribute("newsReviewToken", UUID.randomUUID().toString());
        }
        request.setAttribute("activeMenu", "manager-news");
        request.setAttribute("success", "1".equals(request.getParameter("reviewed")));
        request.setAttribute("error", request.getParameter("error"));
        try {
            request.setAttribute("pendingPosts", newsDAO.pending());
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load pending news failed", ex);
            request.setAttribute("loadError", "Không tải được danh sách bài cần duyệt. Kiểm tra database và migration Tin tức.");
        }
        request.getRequestDispatcher("/WEB-INF/views/manager/news-review.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        User manager = AuthGuard.requireRole(request, response, "MANAGER");
        if (manager == null) return;
        if (!"ACTIVE".equalsIgnoreCase(manager.getStatus())) { response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        HttpSession session = request.getSession(false);
        String token = session == null ? null : (String) session.getAttribute("newsReviewToken");
        if (token == null || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Tải lại trang rồi thử lại."); return;
        }
        String decision = request.getParameter("decision");
        if (!"PUBLISHED".equals(decision) && !"REJECTED".equals(decision)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST); return;
        }
        String note = request.getParameter("reviewNote");
        note = note == null ? "" : note.trim();
        if (note.length() > 500 || ("REJECTED".equals(decision) && note.isEmpty())) {
            response.sendRedirect(request.getContextPath() + "/manager/news?error=note"); return;
        }
        try {
            int postId = Integer.parseInt(request.getParameter("postId"));
            if (!newsDAO.review(postId, manager.getUserId(), decision, note)) {
                response.sendRedirect(request.getContextPath() + "/manager/news?error=stale"); return;
            }
            response.sendRedirect(request.getContextPath() + "/manager/news?reviewed=1");
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Review news failed", ex);
            response.sendRedirect(request.getContextPath() + "/manager/news?error=db");
        }
    }
}
