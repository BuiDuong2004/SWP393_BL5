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
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import model.User;
import service.SecurityAuditService;
import common.SessionRegistry;

@WebServlet(name = "LogoutController", urlPatterns = {"/logout"})
public class LogoutController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logout(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logout(request, response);
    }

    private void logout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object value = session.getAttribute("currentUser");
            if (value instanceof User) {
                User user = (User) value;
                SessionRegistry.unregister(user.getUserId(), session);
                SecurityAuditService.event(request, user, "LOGOUT", "SESSION", null, null);
            }
            session.invalidate(); // Xóa sạch session
        }
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login?logout=1"));
    }
}
