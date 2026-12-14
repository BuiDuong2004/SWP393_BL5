package controller.family;

import common.AuthGuard;
import common.MedicalFileStorage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import model.FamilyRequest;
import model.User;
import service.AdmissionFamilyService;

/**
 * Phục vụ xem/tải file bệnh án PDF (< 10MB) đã đính kèm trong family_request.
 */
@WebServlet(name = "MedicalAttachmentController", urlPatterns = {"/care/medical-file"})
public class MedicalAttachmentController extends HttpServlet {

    private final AdmissionFamilyService service = new AdmissionFamilyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "FAMILY", "MANAGER", "DOCTOR");
        if (currentUser == null) {
            return;
        }

        int requestId;
        try {
            requestId = Integer.parseInt(request.getParameter("requestId"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            FamilyRequest fr = service.getRequestById(requestId);
            if (fr == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if ("FAMILY".equalsIgnoreCase(currentUser.getRoleName())
                    && fr.getFamilyUserId() != currentUser.getUserId()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            Path pdfPath = MedicalFileStorage.findDocx(requestId);
            if (pdfPath == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String filename = MedicalFileStorage.getOriginalFilename(requestId);
            String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8.name()).replace("+", "%20");
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename*=UTF-8''" + encoded);
            response.setContentLengthLong(Files.size(pdfPath));
            Files.copy(pdfPath, response.getOutputStream());
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Serve medical PDF failed", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
