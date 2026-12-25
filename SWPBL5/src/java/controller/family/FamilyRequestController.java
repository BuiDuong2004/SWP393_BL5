package controller.family;

import common.AuthGuard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import model.User;
import service.AdmissionFamilyService;
import service.SecurityAuditService;

/**
 * B1 (Đăng ký bệnh nhân mới / đặt lịch khám: /care/admission-request, Gửi Care Request: /care/care-request)
 * & B2 (Yêu cầu của tôi: /care/care-requests) cho vai trò FAMILY.
 */
@WebServlet(name = "FamilyRequestController", urlPatterns = {"/care/admission-request", "/care/care-request", "/care/care-requests"})
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 15 * 1024 * 1024, maxRequestSize = 16 * 1024 * 1024)
public class FamilyRequestController extends HttpServlet {

    public static final String CSRF_TOKEN_ATTR = "familyRequestToken";
    private final AdmissionFamilyService service = new AdmissionFamilyService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "FAMILY");
        if (currentUser == null) {
            return;
        }
        AuthGuard.ensureCsrfToken(request, CSRF_TOKEN_ATTR);
        String servletPath = request.getServletPath();
        if ("/care/care-requests".equals(servletPath)) {
            loadMyRequests(request, currentUser.getUserId());
            request.getRequestDispatcher("/views/family/my-requests.jsp").forward(request, response);
            return;
        }

        String requestedType = request.getParameter("type");
        boolean isCareRoute = "/care/care-request".equals(servletPath)
                || "CARE_REQUEST".equals(requestedType)
                || "QUESTION".equals(requestedType)
                || "BEHAVIOR_CHANGE".equals(requestedType);
        if (isCareRoute) {
            String defaultType = (requestedType != null && !"ADMISSION".equals(requestedType))
                    ? requestedType.trim() : "CARE_REQUEST";
            prepareCareRequestForm(request, currentUser.getUserId(), defaultType);
            request.getRequestDispatcher("/views/family/care-request-create.jsp").forward(request, response);
        } else {
            prepareAdmissionForm(request);
            request.getRequestDispatcher("/views/family/admission-request.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthGuard.requireRole(request, response, "FAMILY");
        if (currentUser == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        if (!AuthGuard.verifyCsrfToken(request, response, CSRF_TOKEN_ATTR)) {
            return;
        }
        String servletPath = request.getServletPath();
        if ("/care/care-requests".equals(servletPath)) {
            handleMyRequestAction(request, response, currentUser);
            return;
        }

        String requestType = request.getParameter("requestType");
        boolean isAdmission = "/care/admission-request".equals(servletPath) || "ADMISSION".equals(requestType);
        Integer patientId = AuthGuard.parseOptionalInt(request.getParameter("patientId"));
        String patientName = request.getParameter("patientName");
        String patientDob = request.getParameter("patientDob");
        String patientGender = request.getParameter("patientGender");
        String idCardNo = request.getParameter("idCardNo");
        String address = request.getParameter("address");
        String desiredAdmitDate = request.getParameter("desiredAdmitDate");
        String stayType = request.getParameter("stayType");
        String expectedDepartureDate = request.getParameter("expectedDepartureDate");
        String roomPreference = request.getParameter("roomPreference");
        String title = request.getParameter("title");
        String content = request.getParameter("content");

        try {
            Part pdfPart = safeGetPart(request, "medicalFile");
            int createdId = service.submitFamilyRequest(
                    currentUser.getUserId(), requestType, patientId,
                    patientName, patientDob, patientGender, idCardNo, address,
                    desiredAdmitDate, stayType, expectedDepartureDate,
                    roomPreference, title, content, pdfPart
            );
            SecurityAuditService.event(request, currentUser,
                    isAdmission ? "SUBMIT_ADMISSION_REQUEST" : "CREATE_CARE_REQUEST",
                    "FAMILY_REQUEST", String.valueOf(createdId), null);
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/care/care-requests?msg=submitted&reqId=" + createdId));
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("error", e.getMessage());
            forwardOnError(request, response, currentUser.getUserId(), requestType, isAdmission);
        } catch (SQLException | ClassNotFoundException | IOException e) {
            getServletContext().log("Submit family request failed", e);
            request.setAttribute("error", "Không thể gửi yêu cầu hoặc lưu file bệnh án lúc này. Vui lòng thử lại.");
            forwardOnError(request, response, currentUser.getUserId(), requestType, isAdmission);
        }
    }

    private void handleMyRequestAction(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            int requestId = Integer.parseInt(request.getParameter("requestId"));
            if ("cancel".equals(action)) {
                service.cancelFamilyRequest(requestId, currentUser.getUserId());
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + "/care/care-requests?msg=cancelled"));
                return;
            }
            if ("edit".equals(action)) {
                Part pdfPart = safeGetPart(request, "medicalFile");
                service.editFamilyRequest(
                        requestId,
                        currentUser.getUserId(),
                        request.getParameter("requestType"),
                        AuthGuard.parseOptionalInt(request.getParameter("patientId")),
                        request.getParameter("patientName"),
                        request.getParameter("patientDob"),
                        request.getParameter("patientGender"),
                        request.getParameter("idCardNo"),
                        request.getParameter("address"),
                        request.getParameter("desiredAdmitDate"),
                        request.getParameter("stayType"),
                        request.getParameter("expectedDepartureDate"),
                        request.getParameter("roomPreference"),
                        request.getParameter("title"),
                        request.getParameter("content"),
                        pdfPart
                );
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + "/care/care-requests?msg=edited"));
                return;
            }
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/care/care-requests"));
        } catch (IllegalArgumentException | IllegalStateException e) {
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/care/care-requests?err="
                    + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8.name())));
        } catch (SQLException | ClassNotFoundException | IOException e) {
            getServletContext().log("Manage family request failed", e);
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/care/care-requests?msg=dberr"));
        }
    }

    private static Part safeGetPart(HttpServletRequest request, String name) throws IOException, ServletException {
        String ct = request.getContentType();
        if (ct == null || !ct.toLowerCase(java.util.Locale.ROOT).startsWith("multipart/")) {
            return null;
        }
        try {
            return request.getPart(name);
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException("File bệnh án (.docx) quá lớn (tối đa 10MB).");
        }
    }

    private void forwardOnError(HttpServletRequest request, HttpServletResponse response,
            int familyUserId, String requestType, boolean isAdmission) throws ServletException, IOException {
        AuthGuard.ensureCsrfToken(request, CSRF_TOKEN_ATTR);
        if (isAdmission) {
            prepareAdmissionForm(request);
            request.getRequestDispatcher("/views/family/admission-request.jsp").forward(request, response);
        } else {
            prepareCareRequestForm(request, familyUserId, requestType);
            request.getRequestDispatcher("/views/family/care-request-create.jsp").forward(request, response);
        }
    }

    private void prepareAdmissionForm(HttpServletRequest request) {
        LocalDate now = LocalDate.now();
        request.setAttribute("todayDate", now.toString());
        request.setAttribute("maxBirthDate", now.minusYears(18).toString());
        request.setAttribute("roomPreferenceOptions", service.getRoomPreferenceOptions());
    }

    private void prepareCareRequestForm(HttpServletRequest request, int familyUserId, String defaultType) {
        String effectiveType = (defaultType == null || defaultType.trim().isEmpty())
                ? "CARE_REQUEST" : defaultType.trim();
        request.setAttribute("defaultRequestType", effectiveType);
        try {
            request.setAttribute("linkedPatients", service.getActiveLinkedPatientsForFamily(familyUserId));
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Load linked patients failed", e);
            request.setAttribute("error", "Không thể tải danh sách hồ sơ liên kết.");
        }
    }

    private void loadMyRequests(HttpServletRequest request, int familyUserId) {
        String typeFilter = request.getParameter("filterType");
        String statusFilter = request.getParameter("filterStatus");
        String fromDate = request.getParameter("fromDate");
        String toDate = request.getParameter("toDate");
        request.setAttribute("filterType", typeFilter);
        request.setAttribute("filterStatus", statusFilter);
        request.setAttribute("fromDate", fromDate != null ? fromDate.trim() : "");
        request.setAttribute("toDate", toDate != null ? toDate.trim() : "");
        LocalDate now = LocalDate.now();
        request.setAttribute("todayDate", now.toString());
        request.setAttribute("maxBirthDate", now.minusYears(18).toString());
        try {
            request.setAttribute("myRequests", service.getFamilyRequests(familyUserId, typeFilter, statusFilter, fromDate, toDate));
            request.setAttribute("linkedPatients", service.getActiveLinkedPatientsForFamily(familyUserId));
            request.setAttribute("roomPreferenceOptions", service.getRoomPreferenceOptions());
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            try {
                request.setAttribute("myRequests", service.getFamilyRequests(familyUserId, typeFilter, statusFilter));
                request.setAttribute("linkedPatients", service.getActiveLinkedPatientsForFamily(familyUserId));
                request.setAttribute("roomPreferenceOptions", service.getRoomPreferenceOptions());
            } catch (SQLException | ClassNotFoundException ex) {
                getServletContext().log("Load family requests fallback failed", ex);
            }
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("Load family requests failed", e);
            request.setAttribute("error", "Không thể tải danh sách yêu cầu từ cơ sở dữ liệu.");
        }
    }
}
