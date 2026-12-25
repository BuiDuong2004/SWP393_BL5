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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import model.User;
import service.SecurityAuditService;

@WebServlet(name = "NewsReviewController", urlPatterns = {"/manager/news"})
public class NewsReviewController extends HttpServlet {
    private static final int PAGE_SIZE = 10;
    private final NewsDAO newsDAO = new NewsDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User manager = AuthGuard.requireRole(request, response, "MANAGER");
        if (manager == null) return;
        if (!"ACTIVE".equalsIgnoreCase(manager.getStatus())) { SecurityAuditService.denied(request, manager); response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("newsReviewToken") == null) session.setAttribute("newsReviewToken", UUID.randomUUID().toString());
        }
        request.setAttribute("activeMenu", "manager-news");
        request.setAttribute("success", "1".equals(request.getParameter("reviewed")));
        request.setAttribute("error", request.getParameter("error"));

        String status = request.getParameter("status");
        if (status == null || status.trim().isEmpty()) status = "ALL";
        status = status.trim().toUpperCase(java.util.Locale.ROOT);
        if (!"ALL".equals(status) && !"PENDING".equals(status) && !"PUBLISHED".equals(status) && !"REJECTED".equals(status)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST); return;
        }
        String keyword = request.getParameter("keyword");
        keyword = keyword == null ? "" : keyword.trim();
        if (keyword.length() > 100) { response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Từ khóa tìm kiếm tối đa 100 ký tự."); return; }
        int page;
        try { page = parsePage(request.getParameter("page")); }
        catch (NumberFormatException ex) { response.sendError(HttpServletResponse.SC_BAD_REQUEST); return; }

        request.setAttribute("filterStatus", status);
        request.setAttribute("keyword", keyword);
        try {
            Map<String, Integer> counts = newsDAO.statusCounts();
            int total = newsDAO.countForManager(status, keyword);
            int pageCount = Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
            page = Math.min(page, pageCount);
            int start = Math.max(1, page - 2);
            int end = Math.min(pageCount, page + 2);
            List<Integer> pageNumbers = new ArrayList<>();
            for (int value = start; value <= end; value++) pageNumbers.add(value);
            request.setAttribute("pendingCount", counts.get("PENDING"));
            request.setAttribute("publishedCount", counts.get("PUBLISHED"));
            request.setAttribute("rejectedCount", counts.get("REJECTED"));
            request.setAttribute("totalCount", counts.get("PENDING") + counts.get("PUBLISHED") + counts.get("REJECTED"));
            request.setAttribute("filteredCount", total);
            request.setAttribute("page", page);
            request.setAttribute("pageCount", pageCount);
            request.setAttribute("pageNumbers", pageNumbers);
            request.setAttribute("hasPrevious", page > 1);
            request.setAttribute("hasNext", page < pageCount);
            request.setAttribute("previousPage", page - 1);
            request.setAttribute("nextPage", page + 1);
            request.setAttribute("posts", newsDAO.findForManager(status, keyword, PAGE_SIZE, (page - 1) * PAGE_SIZE));
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load news management failed", ex);
            request.setAttribute("loadError", "Không tải được danh sách bài viết. Kiểm tra kết nối database và migration Tin tức.");
            request.setAttribute("posts", Collections.emptyList());
        }
        request.getRequestDispatcher("/WEB-INF/views/manager/news-review.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User manager = AuthGuard.requireRole(request, response, "MANAGER");
        if (manager == null) return;
        if (!"ACTIVE".equalsIgnoreCase(manager.getStatus())) { SecurityAuditService.denied(request, manager); response.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        HttpSession session = request.getSession(false);
        String token = session == null ? null : (String) session.getAttribute("newsReviewToken");
        if (token == null || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu đã hết hạn. Tải lại trang rồi thử lại."); return;
        }
        String decision = request.getParameter("decision");
        if (!"PUBLISHED".equals(decision) && !"REJECTED".equals(decision) && !"UNPUBLISH".equals(decision)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST); return;
        }
        String note = request.getParameter("reviewNote");
        note = note == null ? "" : note.trim();
        if (note.length() > 500 || (("REJECTED".equals(decision) || "UNPUBLISH".equals(decision)) && note.isEmpty())) {
            response.sendRedirect(request.getContextPath() + "/manager/news?error=note"); return;
        }
        try {
            int postId = Integer.parseInt(request.getParameter("postId"));
            boolean changed = "UNPUBLISH".equals(decision)
                    ? newsDAO.unpublish(postId, manager.getUserId(), note)
                    : newsDAO.review(postId, manager.getUserId(), decision, note);
            if (!changed) {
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

    private static int parsePage(String raw) {
        if (raw == null || raw.trim().isEmpty()) return 1;
        int page = Integer.parseInt(raw.trim());
        if (page < 1) throw new NumberFormatException("page must be positive");
        return page;
    }
}
