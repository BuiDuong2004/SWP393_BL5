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
import java.util.Map;

@WebServlet("/care/check-exam-file")
@MultipartConfig(maxFileSize = 15 * 1024 * 1024, maxRequestSize = 16 * 1024 * 1024)
public class ExamFileCheckController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthGuard.requireRole(request, response, "FAMILY") == null) {
            return;
        }
        if (!AuthGuard.verifyCsrfToken(request, response, FamilyRequestController.CSRF_TOKEN_ATTR)) {
            return;
        }
        response.setContentType("application/json;charset=UTF-8");
        String json;
        try {
            Map<String, String> parsed = MedicalFileStorage.validateDocxPart(request.getPart("medicalFile"));
            json = buildSuccessJson(parsed);
        } catch (IllegalArgumentException e) {
            json = "{\"ok\":false,\"message\":\"" + escapeJson(e.getMessage()) + "\"}";
        } catch (Exception e) {
            json = "{\"ok\":false,\"message\":\"Không đọc được file\"}";
        }
        response.getWriter().write(json);
    }

    private static String buildSuccessJson(Map<String, String> parsed) {
        StringBuilder sb = new StringBuilder("{\"ok\":true,\"fields\":{");
        if (parsed != null) {
            boolean first = true;
            for (Map.Entry<String, String> entry : parsed.entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append('"').append(escapeJson(entry.getKey())).append("\":\"")
                  .append(escapeJson(entry.getValue())).append('"');
            }
        }
        sb.append("}}");
        return sb.toString();
    }

    private static String escapeJson(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(raw.length() + 8);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '\\':
                    out.append("\\\\");
                    break;
                case '"':
                    out.append("\\\"");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        return out.toString();
    }
}