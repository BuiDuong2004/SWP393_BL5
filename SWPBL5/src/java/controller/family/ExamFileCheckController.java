package controller.family;

import common.AuthGuard;
import common.MedicalFileStorage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/care/check-exam-file")
@MultipartConfig(maxFileSize = 15 * 1024 * 1024, maxRequestSize = 16 * 1024 * 1024)
public class ExamFileCheckController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthGuard.requireRole(request, response, "FAMILY") == null) {
            return;
        }
        response.setContentType("application/json;charset=UTF-8");
        String json;
        try {
            MedicalFileStorage.validateDocxPart(request.getPart("medicalFile"));
            json = "{\"ok\":true}";
        } catch (IllegalArgumentException e) {
            json = "{\"ok\":false,\"message\":\"" + e.getMessage().replace("\\", "\\\\").replace("\"", "\\\"") + "\"}";
        } catch (Exception e) {
            json = "{\"ok\":false,\"message\":\"Không đọc được file\"}";
        }
        response.getWriter().write(json);
    }
}