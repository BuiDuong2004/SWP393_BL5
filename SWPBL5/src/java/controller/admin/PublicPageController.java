package controller.admin;

import dao.NewsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "PublicPageController", urlPatterns = {"/public-home", "/about"})
public class PublicPageController extends HttpServlet {
    private final NewsDAO newsDAO = new NewsDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if ("/about".equals(request.getServletPath())) {
            request.setAttribute("publicPageTitle", "Giới thiệu");
            request.getRequestDispatcher("/views/common/about.jsp").forward(request, response);
            return;
        }
        request.setAttribute("publicPageTitle", "Trang chủ");
        try {
            request.setAttribute("latestNews", newsDAO.latestPublished(3));
        } catch (SQLException | ClassNotFoundException ex) {
            getServletContext().log("Load public home news failed", ex);
            request.setAttribute("latestNews", java.util.Collections.emptyList());
            request.setAttribute("newsUnavailable", true);
        }
        request.getRequestDispatcher("/views/common/home.jsp").forward(request, response);
    }
}
