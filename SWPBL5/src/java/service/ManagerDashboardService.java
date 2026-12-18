package service;

import dao.ManagerDashboardDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.UserDocument;

/** Validates dashboard filters and combines operational aggregates for the manager view. */
public class ManagerDashboardService {
    private final ManagerDashboardDAO dao;

    public ManagerDashboardService() { this(new ManagerDashboardDAO()); }
    public ManagerDashboardService(ManagerDashboardDAO dao) { this.dao = dao; }

    public Map<String, Object> dashboard(String monthValue) throws SQLException, ClassNotFoundException {
        YearMonth selected = parseMonth(monthValue);
        LocalDate from = selected.atDay(1);
        LocalDate to = selected.plusMonths(1).atDay(1);
        Map<String, Object> data = new LinkedHashMap<>();
        Map<String, Object> accounts = dao.accountSummary();
        Map<String, Object> rooms = dao.roomSummary();
        int totalAccounts = number(accounts.get("total"));
        for (Map<String, Object> role : rows(accounts.get("roles"))) {
            role.put("percent", percentage(number(role.get("count")), totalAccounts));
        }
        accounts.put("activePercent", percentage(number(accounts.get("active")), totalAccounts));
        rooms.put("occupancyPercent", percentage(number(rooms.get("occupiedBeds")), number(rooms.get("totalBeds"))));
        rooms.put("fullRoomPercent", percentage(number(rooms.get("fullRooms")), number(rooms.get("roomsWithBeds"))));
        data.put("accountStats", accounts);
        data.put("roomStats", rooms);

        Map<String, Object> care = dao.careTaskSummary(from, to);
        Map<String, Object> health = dao.healthRecordSummary(from, to);
        data.put("careStats", care);
        data.put("healthStats", health);
        List<Map<String, Object>> workload = dao.workload(from, to);
        for (Map<String, Object> row : workload) {
            row.put("completionPercent", percentage(number(row.get("done")), number(row.get("assigned"))));
        }
        data.put("workload", workload);
        data.put("trend", buildTrend(selected));
        data.put("staffProfiles", buildStaffProfiles(dao.staffProfiles()));
        data.put("selectedMonth", selected.toString());
        data.put("medicationTrackingAvailable", false);
        return data;
    }

    public UserDocument staffDocument(int documentId) throws SQLException, ClassNotFoundException {
        if (documentId <= 0) throw new IllegalArgumentException("Tài liệu không hợp lệ.");
        return dao.staffDocument(documentId);
    }

    private List<Map<String, Object>> buildTrend(YearMonth selected) throws SQLException, ClassNotFoundException {
        YearMonth first = selected.minusMonths(5);
        LocalDate from = first.atDay(1), to = selected.plusMonths(1).atDay(1);
        Map<String, Map<String, Object>> byMonth = new LinkedHashMap<>();
        for (int i = 0; i < 6; i++) {
            YearMonth ym = first.plusMonths(i);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("monthKey", ym.toString()); row.put("totalTasks", 0); row.put("doneTasks", 0);
            row.put("healthRecords", 0); row.put("abnormalRecords", 0);
            byMonth.put(ym.toString(), row);
        }
        for (Map<String, Object> row : dao.taskTrend(from, to)) {
            Map<String, Object> month = byMonth.get(row.get("monthKey"));
            if (month != null) { month.put("totalTasks", number(row.get("total"))); month.put("doneTasks", number(row.get("done"))); }
        }
        for (Map<String, Object> row : dao.healthTrend(from, to)) {
            Map<String, Object> month = byMonth.get(row.get("monthKey"));
            if (month != null) { month.put("healthRecords", number(row.get("total"))); month.put("abnormalRecords", number(row.get("abnormal"))); }
        }
        List<Map<String, Object>> trend = new ArrayList<>(byMonth.values());
        for (Map<String, Object> row : trend) row.put("completionPercent", percentage(number(row.get("doneTasks")), number(row.get("totalTasks"))));
        return trend;
    }

    private List<Map<String, Object>> buildStaffProfiles(List<Map<String, Object>> rows) {
        Map<Integer, Map<String, Object>> profiles = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            int userId = number(row.get("userId"));
            Map<String, Object> profile = profiles.get(userId);
            if (profile == null) {
                profile = new LinkedHashMap<>();
                profile.put("userId", userId); profile.put("staffId", row.get("staffId"));
                profile.put("fullName", row.get("fullName")); profile.put("email", row.get("email"));
                profile.put("phone", row.get("phone")); profile.put("accountStatus", row.get("accountStatus"));
                profile.put("roleName", row.get("roleName")); profile.put("employmentStatus", row.get("employmentStatus"));
                profile.put("documents", new ArrayList<Map<String, Object>>());
                profiles.put(userId, profile);
            }
            if (row.get("documentId") instanceof Number) {
                Map<String, Object> document = new LinkedHashMap<>();
                document.put("id", row.get("documentId")); document.put("type", row.get("documentType"));
                document.put("filename", row.get("originalFilename"));
                ((List<Map<String, Object>>) profile.get("documents")).add(document);
            }
        }
        return new ArrayList<>(profiles.values());
    }

    private static YearMonth parseMonth(String value) {
        if (value == null || value.trim().isEmpty()) return YearMonth.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        try {
            YearMonth month = YearMonth.parse(value.trim());
            if (month.getYear() < 2000 || month.isAfter(YearMonth.now(ZoneId.of("Asia/Ho_Chi_Minh")).plusMonths(1))) {
                throw new IllegalArgumentException("Tháng báo cáo nằm ngoài phạm vi cho phép.");
            }
            return month;
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Tháng báo cáo không hợp lệ.");
        }
    }

    private static List<Map<String, Object>> rows(Object value) {
        return value instanceof List ? (List<Map<String, Object>>) value : new ArrayList<>();
    }
    private static int number(Object value) { return value instanceof Number ? ((Number) value).intValue() : 0; }
    private static double percentage(int part, int total) { return total <= 0 ? 0.0 : Math.round(part * 1000.0 / total) / 10.0; }
}
