package controller.activity;

import service.ActivityManagementService;
import common.ActivityAttachmentUtil;
import common.DBContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.User;
import java.io.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import static service.ActivityManagementService.*;

@WebServlet(name = "ActivityManagementController", urlPatterns = {"/manager/activities", "/care/activities", "/doctor/activities", "/care/family-activities", "/activities/notifications", "/activities/file"})
@MultipartConfig(maxFileSize = 5242880, maxRequestSize = 6291456, fileSizeThreshold = 262144)
public final class ActivityManagementController extends HttpServlet {

    private static String str(HttpServletRequest r, String key) {
        return Objects.toString(r.getParameter(key), "").trim();
    }

    private static int n(HttpServletRequest r, String key) {
        String v = str(r, key);
        return v.isEmpty() ? 0 : Integer.parseInt(v);
    }

    private static LocalDate month(HttpServletRequest r) {
        String v = str(r, "month");
        return v.isEmpty() ? LocalDate.now(ZONE).withDayOfMonth(1) : YearMonth.parse(v).atDay(1);
    }

    private static String monthText(LocalDate d) {
        return YearMonth.from(d).toString();
    }

    private static boolean routeAllowed(String path, ActivityManagementService s) {
        switch (path) {
        case "/manager/activities":
            return s.is("MANAGER");

        case "/care/activities":
            return s.is("CAREGIVER");

        case "/doctor/activities":
            return s.is("DOCTOR");

        case "/care/family-activities":
            return s.is("FAMILY");

        case "/activities/file":
            return s.is("MANAGER", "CAREGIVER", "FAMILY");

        case "/activities/notifications":
            return s.is("MANAGER", "CAREGIVER", "DOCTOR", "FAMILY");

        default:
            return false;

        }
    }

    private User sessionUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession ses = req.getSession(false);
        User u = ses == null ? null : (User)ses.getAttribute("currentUser");
        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return u;
    }

    private void common(HttpServletRequest req, ActivityManagementService s, LocalDate m) {
        HttpSession ses = req.getSession();
        synchronized (ses) {
            if (ses.getAttribute("bp06Csrf") == null) ses.setAttribute("bp06Csrf", UUID.randomUUID().toString());
        }
        req.setAttribute("csrf", ses.getAttribute("bp06Csrf"));
        req.setAttribute("flash", ses.getAttribute("bp06Flash"));
        ses.removeAttribute("bp06Flash");
        req.setAttribute("role", s.role);
        req.setAttribute("staffId", s.staff);
        req.setAttribute("month", monthText(m));
        req.setAttribute("now", LocalDateTime.now(ZONE).withSecond(0).withNano(0).toString());
        req.setAttribute("today", LocalDate.now(ZONE).toString());
        req.setAttribute("base", req.getContextPath() + req.getServletPath());
        req.setAttribute("types", TYPES);
        req.setAttribute("statusLabels", Map.ofEntries(Map.entry("DRAFT", "Bản nháp"), Map.entry("SUBMITTED", "Chờ duyệt"), Map.entry("APPROVED", "Đã duyệt"), Map.entry("REJECTED", "Từ chối"), Map.entry("CLOSED", "Đã đóng"), Map.entry("PLANNED", "Sắp diễn ra"), Map.entry("ONGOING", "Đang thực hiện"), Map.entry("DONE", "Hoàn thành"), Map.entry("CANCELLED", "Đã hủy"), Map.entry("PENDING", "Chờ duyệt"), Map.entry("REVOKED", "Đã thu hồi"), Map.entry("PRIVATE", "Nội bộ")));
        req.setAttribute("typeLabels", Map.of("MUSIC", "Âm nhạc", "ART", "Mỹ thuật", "MEMORY_GAME", "Trò chơi trí nhớ", "READING", "Đọc sách", "GARDENING", "Làm vườn", "EXERCISE", "Vận động", "GROUP", "Sinh hoạt nhóm", "OTHER", "Khác"));
        req.setAttribute("typeIcons", Map.of("MUSIC", "music-note-beamed", "ART", "palette", "MEMORY_GAME", "puzzle", "READING", "book", "GARDENING", "flower1", "EXERCISE", "heart-pulse", "GROUP", "people", "OTHER", "stars"));
        req.setAttribute("categoryLabels", Map.of("MATERIAL", "Vật liệu", "FOOD", "Ăn uống", "SERVICE", "Dịch vụ", "TRANSPORT", "Đi lại", "OTHER", "Khác"));
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, String view, String title, String menu) throws ServletException, IOException {
        req.setAttribute("pageTitle", title);
        req.setAttribute("activeMenu", menu);
        req.getRequestDispatcher("/WEB-INF/views/activity/" + view + ".jsp").forward(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        User u = sessionUser(req, resp);
        if (u == null) return;
        try (Connection c = DBContext.getConnection()) {
            ActivityManagementService s = new ActivityManagementService(c, u);
            String path = req.getServletPath();
            if (!routeAllowed(path, s)) {
                resp.sendError(403);
                return;
            }
            if (path.equals("/activities/file")) {
                int id = n(req, "id");
                boolean invoice = "invoice".equals(str(req, "kind"));
                Map<String, Object> f = invoice ? s.invoiceFile(id) : s.getPhoto(id);
                byte[] data = (byte[])f.get(invoice ? "file_data" : "image_data");
                String ct = invoice ? ActivityManagementService.s(f, "content_type") : "image/jpeg";
                resp.setContentType(ct);
                resp.setHeader("X-Content-Type-Options", "nosniff");
                resp.setHeader("Content-Disposition", invoice ? "attachment; filename=invoice-" + id + (ct.equals("application/pdf") ? ".pdf" : ".jpg") : "inline; filename=photo-" + id + ".jpg");
                resp.setContentLength(data.length);
                resp.getOutputStream().write(data);
                return;
            }
            LocalDate m = month(req);
            common(req, s, m);
            if (path.equals("/activities/notifications")) {
                req.setAttribute("notifications", s.notifications());
                render(req, resp, "notifications", "Thông báo", "bp06-notifications");
                return;
            }
            if (path.equals("/doctor/activities")) {
                req.setAttribute("notes", s.doctorNotes(m));
                render(req, resp, "doctor", "Theo dõi kết quả hoạt động", "doctor-activities");
                return;
            }
            if (path.equals("/care/family-activities")) {
                req.setAttribute("photos", s.familyPhotos(m));
                render(req, resp, "family", "Album hoạt động người thân", "family-activities");
                return;
            }
            int pid = n(req, "plan");
            int aid = n(req, "activity");
            String mode = str(req, "mode");
            String menu = s.is("MANAGER") ? "manager-activities" : "caregiver-activities";
            if (pid == 0 && aid == 0) {
                String listMode = mode.isEmpty() ? "all" : mode;
                if (s.is("MANAGER")) choice(listMode, "all", "review", "finance", "report"); else choice(listMode, "all", "assigned");
                List<Map<String, Object>> plans = new ArrayList<>(s.plans(m));
                String title = "Kế hoạch hoạt động theo tháng";
                if (listMode.equals("review")) {
                    plans.removeIf((p)->!"SUBMITTED".equals(p.get("status")));
                    title = "Kế hoạch chờ duyệt";
                    menu = "manager-f5-review";
                }
                if (listMode.equals("finance")) {
                    title = "Ngân sách và hóa đơn theo tháng";
                    menu = "manager-f5-finance";
                }
                if (listMode.equals("report")) {
                    title = "Báo cáo hoạt động theo tháng";
                    menu = "manager-f5-report";
                }
                if (listMode.equals("assigned")) {
                    plans.removeIf((p)->!Arrays.asList("APPROVED", "CLOSED").contains(p.get("status")) || id(p, "coordinator_id") != s.staff);
                    title = "Hoạt động được giao";
                    menu = "caregiver-f5-assigned";
                }
                req.setAttribute("roomsAvailable", !s.rooms().isEmpty());
                req.setAttribute("listMode", listMode);
                req.setAttribute("plans", plans);
                List<Map<String, Object>> monthActivities = new ArrayList<>();
                for (Map<String, Object> plan : plans) {
                    for (Map<String, Object> activity : s.activities(id(plan, "id"))) {
                        activity.put("plan_id", plan.get("id"));
                        activity.put("plan_status", plan.get("status"));
                        activity.put("coordinator_name", plan.get("coordinator_name"));
                        monthActivities.add(activity);
                    }
                }
                monthActivities.sort(Comparator.comparing((a)->Objects.toString(a.get("start_time"), "")));
                req.setAttribute("monthActivities", monthActivities);
                req.setAttribute("canCreatePlan", !m.isBefore(LocalDate.now(ZONE).withDayOfMonth(1)));
                if (s.is("CAREGIVER")) {
                    req.setAttribute("previousMonth", monthText(m.minusMonths(1)));
                    req.setAttribute("nextMonth", monthText(m.plusMonths(1)));
                    req.setAttribute("currentMonth", monthText(LocalDate.now(ZONE)));
                    req.setAttribute("futureOrCurrent", !m.isBefore(LocalDate.now(ZONE).withDayOfMonth(1)));
                    if (listMode.equals("all")) {
                        req.setAttribute("canCreatePlan", s.canProposeMonth(m));
                        req.setAttribute("hasActiveManager", s.hasActiveManager());
                    }
                    render(req, resp, "caregiver-plans", listMode.equals("assigned") ? "Hoạt động được giao" : "Đề xuất hoạt động", menu);
                    return;
                }
                if (s.is("MANAGER") && listMode.equals("all")) req.setAttribute("legacy", s.legacy(m));
                render(req, resp, "plans", title, menu);
                return;
            }
            if (aid > 0) {
                Map<String, Object> a = s.activityDetail(aid);
                pid = id(a, "month_plan_id");
                req.setAttribute("activity", a);
                req.setAttribute("startInput", a.get("start_time").toString().replace(' ', 'T').substring(0, 16));
                req.setAttribute("endInput", a.get("end_time").toString().replace(' ', 'T').substring(0, 16));
            }
            Map<String, Object> p = s.detail(pid);
            req.setAttribute("plan", p);
            for (Map<String, Object> summary : s.plans(LocalDate.parse(p.get("plan_month").toString()))) {
                if (id(summary, "id") == pid) {
                    req.setAttribute("detailCoordinator", summary.get("coordinator_name"));
                    break;
                }
            }
            req.setAttribute("month", p.get("plan_month").toString().substring(0, 7));
            req.setAttribute("owner", s.is("MANAGER") && id(p, "manager_id") == s.staff);
            req.setAttribute("planner", s.is("CAREGIVER") && id(p, "created_by_staff_id") == s.staff);
            req.setAttribute("executor", s.is("CAREGIVER") && id(p, "coordinator_id") == s.staff);
            if (aid > 0) {
                req.setAttribute("media", s.media(aid));
                if (s.is("MANAGER", "CAREGIVER")) req.setAttribute("participants", s.participants(aid));
                if (s.is("MANAGER")) req.setAttribute("patients", s.availablePatients(aid));
                req.setAttribute("rooms", s.rooms());
                render(req, resp, "activity", "Chi tiết buổi hoạt động", menu);
                return;
            }
            req.setAttribute("detailMode", Arrays.asList("review", "finance", "assigned", "report").contains(mode) ? mode : "all");
            List<Map<String, Object>> all = s.activities(pid);
            req.setAttribute("allActivities", all);
            String q = optional(str(req, "q"), 200);
            String kind = str(req, "type");
            String state = str(req, "state");
            if (!kind.isEmpty()) choice(kind, TYPES);
            if (!state.isEmpty()) choice(state, "PLANNED", "ONGOING", "DONE", "CANCELLED");
            List<Map<String, Object>> filtered = new ArrayList<>();
            for (Map<String, Object> a : all) if (s(a, "title").toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT)) && (kind.isEmpty() || kind.equals(s(a, "activity_type"))) && (state.isEmpty() || state.equals(s(a, "status")))) filtered.add(a);
            int pageCount = Math.max(1, (filtered.size() + 9) / 10);
            int page = Math.min(pageCount, Math.max(1, n(req, "page")));
            req.setAttribute("activities", filtered.subList((page - 1) * 10, Math.min(page * 10, filtered.size())));
            req.setAttribute("q", q);
            req.setAttribute("filterType", kind);
            req.setAttribute("filterState", state);
            req.setAttribute("pageNo", page);
            req.setAttribute("pageCount", pageCount);
            req.setAttribute("filteredCount", filtered.size());
            req.setAttribute("allCount", all.size());
            req.setAttribute("budget", s.budget(pid));
            req.setAttribute("invoices", s.invoices(pid));
            req.setAttribute("history", s.history(pid));
            req.setAttribute("report", s.report(pid));
            req.setAttribute("reviewEvents", s.reviewEvents(pid));
            req.setAttribute("rooms", s.rooms());
            if (s.is("MANAGER")) req.setAttribute("caregivers", s.caregivers());
            if (s.is("CAREGIVER") && id(p, "created_by_staff_id") == s.staff && "DRAFT".equals(p.get("status"))) {
                List<Map<String, Object>> checklist = s.proposalChecklist(pid);
                req.setAttribute("proposalChecklist", checklist);
                long ready = checklist.stream().filter((a)->Boolean.TRUE.equals(a.get("has_image")) && Boolean.TRUE.equals(a.get("has_budget"))).count();
                req.setAttribute("proposalReady", ready);
                req.setAttribute("proposalTotal", checklist.size());
                req.setAttribute("canSubmitProposal", !checklist.isEmpty() && ready == checklist.size());
            }
            if (mode.equals("report")) {
                if (s.is("MANAGER")) {
                    menu = "manager-f5-report";
                }
                render(req, resp, "report", "Báo cáo hoạt động tháng", menu);
                return;
            }
            if (s.is("MANAGER") && mode.equals("finance")) menu = "manager-f5-finance";
            if (s.is("MANAGER") && mode.equals("review")) menu = "manager-f5-review";
            if (s.is("CAREGIVER") && mode.equals("assigned")) menu = "caregiver-f5-assigned";
            render(req, resp, "plan", "Chi tiết kế hoạch tháng", menu);
        } catch (SecurityException e) {
            resp.sendError(403, "Không có quyền truy cập.");
        } catch (IllegalArgumentException | java.time.DateTimeException e) {
            resp.sendError(400, e.getMessage());
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("BP06 GET failed", e);
            resp.sendError(500, "Không truy cập được dữ liệu Hoạt động nhận thức. Kiểm tra MySQL và migration.");
        }
    }

    private void flash(HttpServletRequest r, String msg) {
        r.getSession().setAttribute("bp06Flash", msg);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        User u = sessionUser(req, resp);
        if (u == null) return;
        Object csrf = req.getSession().getAttribute("bp06Csrf");
        try {
            if (csrf == null || !csrf.equals(req.getParameter("csrf"))) {
                resp.sendError(403, "Biểu mẫu hết hạn.");
                return;
            }
        } catch (IllegalStateException e) {
            resp.sendError(413, "Tệp hoặc biểu mẫu quá lớn.");
            return;
        }
        String path = req.getServletPath();
        String redirect = req.getContextPath() + path;
        int pid = 0;
        int aid = 0;
        try (Connection c = DBContext.getConnection()) {
            ActivityManagementService s = new ActivityManagementService(c, u);
            if (!routeAllowed(path, s) || path.equals("/activities/file")) {
                resp.sendError(403);
                return;
            }
            String action = str(req, "action");
            if (path.equals("/activities/notifications") != action.equals("readNotification")) {
                resp.sendError(400, "Thao tác không hợp lệ.");
                return;
            }
            pid = n(req, "plan");
            aid = n(req, "activity");
            String m = monthText(month(req));
            redirect += "?month=" + m + (pid > 0 ? "&plan=" + pid : "") + (aid > 0 ? "&activity=" + aid : "");
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                switch (action) {
                case "createPlan":
                    pid = s.createPlan(month(req), str(req, "title"), str(req, "objectives"), money(str(req, "budgetLimit")));
                    redirect = req.getContextPath() + path + "?plan=" + pid;
                    break;

                case "editPlan":
                    s.editPlan(pid, str(req, "title"), str(req, "objectives"), money(str(req, "budgetLimit")));
                    break;

                case "submitPlan":
                    s.submit(pid);
                    break;

                case "reviewPlan":
                    s.reviewPlan(pid, str(req, "decision"), str(req, "note"), n(req, "assignee"));
                    break;

                case "reopenPlan":
                    s.reopen(pid);
                    break;

                case "closePlan":
                    s.closePlan(pid);
                    break;

                case "saveActivity":
                    aid = s.saveActivity(pid, aid, str(req, "title"), str(req, "type"), str(req, "description"), str(req, "objective"), str(req, "materials"), str(req, "steps"), str(req, "safety"), str(req, "target"), n(req, "room"), n(req, "capacity"), LocalDateTime.parse(str(req, "start")), LocalDateTime.parse(str(req, "end")));
                    redirect = req.getContextPath() + path + "?plan=" + pid + "&activity=" + aid;
                    break;

                case "budget":
                    s.addBudget(pid, aid, str(req, "category"), str(req, "item"), n(req, "quantity"), money(str(req, "unitPrice")));
                    redirect = req.getContextPath() + path + "?plan=" + pid;
                    break;

                case "removeBudget":
                    s.removeBudget(pid, n(req, "line"));
                    break;

                case "settleNoExpense":
                    s.settleNoExpense(pid, n(req, "line"), str(req, "note"));
                    break;

                case "enroll":

                case "unenroll":
                    s.enroll(aid, n(req, "patient"), action.equals("unenroll"));
                    break;

                case "cancel":

                case "start":

                case "finish":

                case "evaluate":
                    s.changeActivity(aid, action, str(req, "note"));
                    break;

                case "record":
                    s.record(n(req, "participation"), str(req, "attendance"), str(req, "level"), str(req, "reaction"), str(req, "note"), str(req, "memory"));
                    break;

                case "doctorGuidance":
                    s.doctorGuidance(n(req, "participation"), str(req, "note"));
                    break;

                case "doctorReview":
                    s.doctorReview(n(req, "participation"), str(req, "note"));
                    break;

                case "uploadPhoto":
                    s.uploadPhoto(aid, n(req, "participation"), str(req, "caption"), ActivityAttachmentUtil.jpeg(ActivityAttachmentUtil.bytes(req.getPart("file"))), "yes".equals(str(req, "consent")));
                    break;

                case "removeIllustration":
                    s.removeIllustration(n(req, "media"));
                    break;

                case "reviewPhoto":
                    s.reviewPhoto(n(req, "media"), str(req, "decision"), str(req, "note"));
                    break;

                case "addInvoice":
                    byte[] file = ActivityAttachmentUtil.bytes(req.getPart("file"));
                    boolean pdf = ActivityAttachmentUtil.pdf(file);
                    s.addInvoice(pid, n(req, "line"), str(req, "vendor"), str(req, "invoiceNo"), LocalDate.parse(str(req, "invoiceDate")), money(str(req, "amount")), pdf ? "application/pdf" : "image/jpeg", pdf ? file : ActivityAttachmentUtil.jpeg(file));
                    break;

                case "reviewInvoice":
                    s.reviewInvoice(n(req, "invoice"), str(req, "decision"), str(req, "note"));
                    break;

                case "readNotification":
                    s.readNotification(n(req, "notification"));
                    break;

                default:
                    throw new IllegalArgumentException("Thao tác không hợp lệ.");

                }
                c.commit();
                if (action.equals("reviewPlan") || action.equals("submitPlan")) redirect = req.getContextPath() + path + "?month=" + m;
                flash(req, "Đã lưu thành công.");
            } catch (Exception e) {
                c.rollback();
                if (e instanceof SecurityException) {
                    resp.sendError(403, "Không có quyền thực hiện thao tác.");
                    return;
                }
                if (e instanceof IllegalArgumentException || e instanceof java.time.DateTimeException) flash(req, "Không lưu: " + e.getMessage()); else if (e instanceof SQLException && ((SQLException)e).getErrorCode() == 1062) flash(req, "Không lưu: dữ liệu trùng (tháng, hóa đơn hoặc đăng ký)."); else {
                    getServletContext().log("BP06 mutation failed", e);
                    flash(req, "Không lưu được. Kiểm tra dữ liệu, tệp và migration.");
                }
            }
        } catch (SecurityException e) {
            resp.sendError(403, "Không có quyền truy cập.");
            return;
        } catch (IllegalArgumentException | java.time.DateTimeException e) {
            flash(req, "Không lưu: " + e.getMessage());
        } catch (SQLException | ClassNotFoundException e) {
            getServletContext().log("BP06 POST failed", e);
            resp.sendError(500, "Không kết nối được database.");
            return;
        }
        String completedAction = str(req, "action");
        if (path.endsWith("/activities") && (path.startsWith("/care/") || path.startsWith("/manager/"))) {
            if (Arrays.asList("editPlan", "reopenPlan", "closePlan").contains(completedAction)) redirect += "#am-overview"; else if (Arrays.asList("budget", "removeBudget", "settleNoExpense", "addInvoice", "reviewInvoice").contains(completedAction)) redirect += "#f5-finance"; else if (Arrays.asList("enroll", "unenroll", "record").contains(completedAction)) redirect += "#am-participants"; else if (Arrays.asList("uploadPhoto", "removeIllustration", "reviewPhoto").contains(completedAction)) redirect += "#am-media";
        }
        resp.sendRedirect(resp.encodeRedirectURL(redirect));
    }
}
