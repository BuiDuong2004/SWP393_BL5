package service;

import common.DBContext;
import dao.StaffScheduleDAO;
import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * Nghiệp vụ quản lý phân công nhân viên y tế theo phòng (room_staff),
 * lập & chốt lịch trực 3 ca 8 tiếng (work_shift), nguyện vọng nghỉ phép và đổi ca.
 */
public class StaffScheduleService {
    @FunctionalInterface
    public interface ConnectionProvider {
        Connection open() throws SQLException, ClassNotFoundException;
    }

    @FunctionalInterface
    private interface Work<T> { T run(Connection c) throws SQLException; }

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final List<String> SHIFT_TYPES = Arrays.asList("MORNING", "AFTERNOON", "NIGHT");
    private static final List<String> MEDICAL_ROLES = Arrays.asList("DOCTOR", "NURSE", "CAREGIVER");
    private static final String[] DAY_LABELS = {"Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ nhật"};

    private final ConnectionProvider connections;
    private final StaffScheduleDAO dao = new StaffScheduleDAO();

    public StaffScheduleService() { this(DBContext::getConnection); }
    public StaffScheduleService(ConnectionProvider connections) { this.connections = connections; }

    public static LocalDate mondayOf(LocalDate date) {
        return (date == null ? LocalDate.now(VN_ZONE) : date).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** Trực ca chỉ áp dụng ngoài giờ hành chính: T2-T6 trực Chiều/Đêm; T7-CN trực cả 3 ca. */
    public static boolean isDutySlot(LocalDate date, String shiftType) {
        return isWeekend(date) || !"MORNING".equals(shiftType);
    }

    private static boolean isWeekend(LocalDate date) {
        return date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    private static boolean allowedSwapPair(LocalDate firstDate, String firstType, LocalDate secondDate, String secondType) {
        if (firstDate.equals(secondDate) && firstType.equals(secondType)) return false;
        return ("NIGHT".equals(firstType) && "NIGHT".equals(secondType))
                || (isWeekend(firstDate) && isWeekend(secondDate));
    }

    /** Tải toàn bộ dữ liệu trang Nhân sự, Phân công phòng & Lịch trực cho Manager. */
    public Map<String, Object> managerDashboard(LocalDate weekDate) throws SQLException, ClassNotFoundException {
        LocalDate weekStart = mondayOf(weekDate);
        LocalDate weekEnd = weekStart.plusDays(6);
        try (Connection c = connections.open()) {
            c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            c.setAutoCommit(false);
            if (!dao.hasRequiredTables(c)) {
                throw new IllegalArgumentException("Chưa có bảng phân công phòng và lịch trực mới. Hãy chạy file sql/upgrade_facility_staff_schedule.sql trong MySQL.");
            }
            Map<String, Object> data = new LinkedHashMap<>();
            List<Map<String, Object>> staffList = dao.medicalStaff(c);
            List<Map<String, Object>> careRooms = dao.careRoomsWithStaff(c);
            List<Map<String, Object>> roomHistory = dao.roomStaffHistory(c);
            Map<String, Object> weekConfig = loadOrDefaultWeekConfig(c, weekStart);
            List<Map<String, Object>> shifts = dao.shiftsBetween(c, java.sql.Date.valueOf(weekStart), java.sql.Date.valueOf(weekEnd));
            List<Map<String, Object>> swappableShifts = new ArrayList<>();
            for (Map<String, Object> shift : shifts) {
                if (isSwappableShift(shift)) swappableShifts.add(shift);
            }
            filterSwapOptions(swappableShifts, swappableShifts, shifts);
            List<Map<String, Object>> restMornings = dao.nightRestMornings(c,
                    java.sql.Date.valueOf(weekStart.minusDays(1)),
                    java.sql.Date.valueOf(weekEnd.minusDays(1)), null);
            List<Map<String, Object>> leaves = dao.leavePreferences(c, null);
            List<Map<String, Object>> swaps = swapRequests(c, null);

            data.put("weekStart", weekStart.toString());
            data.put("weekEnd", weekEnd.toString());
            data.put("prevWeek", weekStart.minusDays(7).toString());
            data.put("nextWeek", weekStart.plusDays(7).toString());
            data.put("weekConfig", weekConfig);
            data.put("staffList", staffList);
            data.put("careRooms", careRooms);
            data.put("roomHistory", roomHistory);
            data.put("shifts", shifts);
            data.put("swappableShifts", swappableShifts);
            data.put("restMornings", restMornings);
            data.put("leaves", leaves);
            data.put("swaps", swaps);
            data.put("weekGrid", buildWeekGrid(weekStart, weekConfig, shifts,
                    officeDays(c, weekStart, null, restMornings)));
            data.put("fairnessList", buildFairnessStats(staffList, shifts, leaves, weekStart, weekEnd));
            c.commit();
            return data;
        }
    }

    /** Tải lịch trực cá nhân, nguyện vọng nghỉ và yêu cầu đổi ca cho Doctor / Nurse / Caregiver. */
    public Map<String, Object> staffPortal(int userId, LocalDate weekDate) throws SQLException, ClassNotFoundException {
        LocalDate weekStart = mondayOf(weekDate);
        LocalDate weekEnd = weekStart.plusDays(6);
        try (Connection c = connections.open()) {
            c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            c.setAutoCommit(false);
            if (!dao.hasRequiredTables(c)) {
                throw new IllegalArgumentException("Chưa chạy script sql/upgrade_facility_staff_schedule.sql trong cơ sở dữ liệu.");
            }
            Map<String, Object> me = requireMedicalStaffByUser(c, userId);
            int myStaffId = number(me, "id");
            String myRole = String.valueOf(me.get("roleName"));

            Map<String, Object> weekConfig = loadOrDefaultWeekConfig(c, weekStart);
            List<Map<String, Object>> allWeekShifts = dao.shiftsBetween(c, java.sql.Date.valueOf(weekStart), java.sql.Date.valueOf(weekEnd));
            List<Map<String, Object>> restMornings = dao.nightRestMornings(c,
                    java.sql.Date.valueOf(weekStart.minusDays(1)),
                    java.sql.Date.valueOf(weekEnd.minusDays(1)), myStaffId);
            List<Map<String, Object>> myShifts = new ArrayList<>();
            List<Map<String, Object>> mySwappableShifts = new ArrayList<>();
            List<Map<String, Object>> peerShifts = new ArrayList<>();
            for (Map<String, Object> s : allWeekShifts) {
                if (!isDutySlot(s)) continue;
                if (number(s, "staffId") == myStaffId) {
                    myShifts.add(s);
                    if (isSwappableShift(s)) mySwappableShifts.add(s);
                } else if (myRole.equals(s.get("roleName")) && isSwappableShift(s)) peerShifts.add(s);
            }
            filterSwapOptions(mySwappableShifts, peerShifts, allWeekShifts);
            // Hiển thị các phòng đang được phân công phụ trách cho nhân viên này
            List<Map<String, Object>> myRooms = dao.query(c,
                    "SELECT r.room_code AS roomCode, r.name, rs.staff_role AS staffRole, rs.from_date AS fromDate "
                    + "FROM room_staff rs JOIN room r ON r.id = rs.room_id "
                    + "WHERE rs.staff_id = ? AND rs.to_date IS NULL ORDER BY r.floor_no, r.room_code", myStaffId);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("me", me);
            data.put("myRooms", myRooms);
            data.put("officeDays", officeDays(c, weekStart, myStaffId, restMornings));
            data.put("weekStart", weekStart.toString());
            data.put("weekEnd", weekEnd.toString());
            data.put("prevWeek", weekStart.minusDays(7).toString());
            data.put("nextWeek", weekStart.plusDays(7).toString());
            data.put("weekConfig", weekConfig);
            data.put("myShifts", myShifts);
            data.put("mySwappableShifts", mySwappableShifts);
            data.put("peerShifts", peerShifts);
            data.put("restMornings", groupRestMornings(restMornings));
            data.put("leaves", dao.leavePreferences(c, myStaffId));
            data.put("swaps", swapRequests(c, myStaffId));
            c.commit();
            return data;
        }
    }

    /** Phân công Bác sĩ / Y tá / Điều dưỡng cho 1 hoặc nhiều phòng chăm sóc (ví dụ P1-P5). */
    public void assignRoomStaff(int[] roomIds, int staffId, String staffRole, boolean syncPatients, int managerUserId, String note)
            throws SQLException, ClassNotFoundException {
        if (roomIds == null || roomIds.length == 0) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất một phòng chăm sóc.");
        }
        choice(staffRole, "Vai trò phụ trách", "DOCTOR", "NURSE", "CAREGIVER");
        if (staffId <= 0) throw new IllegalArgumentException("Vui lòng chọn nhân viên phụ trách.");
        String savedNote = optional(note, 255);

        transaction(c -> {
            int managerStaffId = requireManagerStaffId(c, managerUserId);
            Map<String, Object> staff = lockMedicalStaff(c, staffId);
            if (!staffRole.equals(staff.get("roleName"))) {
                throw new IllegalArgumentException("Nhân viên được chọn không thuộc vai trò " + staffRole + ".");
            }
            java.sql.Date today = today();
            TreeSet<Integer> sortedRooms = new TreeSet<>();
            for (int rId : roomIds) {
                if (rId > 0) sortedRooms.add(rId);
            }
            if (sortedRooms.isEmpty()) throw new IllegalArgumentException("Danh sách phòng không hợp lệ.");

            for (int roomId : sortedRooms) {
                Map<String, Object> room = one(c, "SELECT * FROM room WHERE id = ? FOR UPDATE", roomId);
                if (!"PATIENT_ROOM".equals(room.get("room_type"))) {
                    throw new IllegalArgumentException("Chỉ phân công nhân viên cho phòng chăm sóc (PATIENT_ROOM).");
                }
                List<Map<String, Object>> currentList = dao.query(c,
                        "SELECT * FROM room_staff WHERE room_id = ? AND staff_role = ? AND to_date IS NULL FOR UPDATE",
                        roomId, staffRole);
                if (!currentList.isEmpty()) {
                    Map<String, Object> current = currentList.get(0);
                    if (number(current, "staff_id") == staffId) {
                        dao.update(c, "UPDATE room_staff SET note = ? WHERE id = ?", savedNote, current.get("id"));
                    } else {
                        java.sql.Date from = (java.sql.Date) current.get("from_date");
                        if (from.after(today)) throw new IllegalArgumentException("Phân công phòng hiện tại có ngày bắt đầu ở tương lai.");
                        dao.update(c, "UPDATE room_staff SET to_date = ? WHERE id = ? AND to_date IS NULL", today, current.get("id"));
                        dao.update(c, "INSERT INTO room_staff(room_id, staff_id, staff_role, from_date, assigned_by, note) VALUES (?, ?, ?, ?, ?, ?)",
                                roomId, staffId, staffRole, today, managerStaffId, savedNote);
                    }
                } else {
                    dao.update(c, "INSERT INTO room_staff(room_id, staff_id, staff_role, from_date, assigned_by, note) VALUES (?, ?, ?, ?, ?, ?)",
                            roomId, staffId, staffRole, today, managerStaffId, savedNote);
                }

                if (syncPatients) {
                    syncRoomPatientsToStaff(c, roomId, staffId, staffRole, staff, managerStaffId, today,
                            "Đồng bộ từ phân công phòng " + room.get("room_code"));
                }
            }
            notifyUser(c, number(staff, "user_id"), "TASK_ASSIGNED",
                    "Cập nhật phân công phòng phụ trách",
                    "Bạn được phân công phụ trách " + sortedRooms.size() + " phòng chăm sóc với vai trò " + staffRole + ".",
                    "room_staff", sortedRooms.first());
            return null;
        });
    }

    /** Cập nhật định mức bệnh nhân tối đa và trạng thái làm việc của nhân viên y tế. */
    public void updateStaffConfig(int staffId, Integer maxPatients, String employmentStatus, int managerUserId)
            throws SQLException, ClassNotFoundException {
        if (staffId <= 0) throw new IllegalArgumentException("Nhân viên không hợp lệ.");
        choice(employmentStatus, "Trạng thái làm việc", "WORKING", "ON_LEAVE", "RESIGNED");
        if (maxPatients != null && (maxPatients < 0 || maxPatients > 50)) {
            throw new IllegalArgumentException("Định mức bệnh nhân tối đa phải từ 0 đến 50.");
        }
        transaction(c -> {
            requireManagerStaffId(c, managerUserId);
            Map<String, Object> staff = one(c,
                    "SELECT s.*, r.role_name AS roleName FROM staff s JOIN users u ON u.user_id = s.user_id "
                    + "JOIN roles r ON r.role_id = u.role_id WHERE s.id = ? FOR UPDATE", staffId);
            if (!MEDICAL_ROLES.contains(String.valueOf(staff.get("roleName")))) {
                throw new IllegalArgumentException("Chỉ cấu hình định mức cho Bác sĩ, Y tá hoặc Nhân viên chăm sóc.");
            }
            if (!"WORKING".equals(employmentStatus)) {
                boolean hasPatient = !dao.query(c,
                        "SELECT id FROM patient_assignment WHERE staff_id = ? AND to_date IS NULL LIMIT 1", staffId).isEmpty();
                boolean hasRoom = !dao.query(c,
                        "SELECT id FROM room_staff WHERE staff_id = ? AND to_date IS NULL LIMIT 1", staffId).isEmpty();
                if (hasPatient || hasRoom) {
                    throw new IllegalArgumentException("Nhân viên đang phụ trách phòng hoặc bệnh nhân. Hãy bàn giao trước khi đổi trạng thái.");
                }
            }
            dao.update(c, "UPDATE staff SET max_patients = ?, employment_status = ? WHERE id = ?",
                    maxPatients, employmentStatus, staffId);
            return null;
        });
    }

    /** Cập nhật định mức tối thiểu từng vai trò trên mỗi ca của tuần (chỉ khi tuần đang DRAFT). */
    public void updateWeekQuota(LocalDate weekDate, int minDoctor, int minNurse, int minCaregiver, int managerUserId)
            throws SQLException, ClassNotFoundException {
        LocalDate weekStart = mondayOf(weekDate);
        if (minDoctor < 0 || minDoctor > 20 || minNurse < 0 || minNurse > 20 || minCaregiver < 0 || minCaregiver > 20) {
            throw new IllegalArgumentException("Định mức mỗi vai trò phải từ 0 đến 20.");
        }
        if (minDoctor + minNurse + minCaregiver == 0) {
            throw new IllegalArgumentException("Mỗi ca trực phải có ít nhất 1 nhân sự.");
        }
        transaction(c -> {
            requireManagerStaffId(c, managerUserId);
            Map<String, Object> cfg = ensureWeekDraftForUpdate(c, weekStart);
            dao.update(c, "UPDATE shift_week_schedule SET min_doctor = ?, min_nurse = ?, min_caregiver = ? WHERE id = ?",
                    minDoctor, minNurse, minCaregiver, cfg.get("id"));
            return null;
        });
    }

    /** Thêm một ca trực cố định 8 tiếng (ngoài giờ hành chính: Chiều/Đêm T2-T6, cả 3 ca T7-CN) vào lịch nháp của tuần. */
    public void addShift(int staffId, LocalDate shiftDate, String shiftType, int managerUserId, String note)
            throws SQLException, ClassNotFoundException {
        if (staffId <= 0 || shiftDate == null) throw new IllegalArgumentException("Vui lòng chọn nhân viên và ngày trực.");
        choice(shiftType, "Ca trực", "MORNING", "AFTERNOON", "NIGHT");
        if (!isDutySlot(shiftDate, shiftType)) {
            throw new IllegalArgumentException("Ca Sáng Thứ 2–Thứ 6 thuộc giờ hành chính (làm theo phân công phòng); trực ca chỉ áp dụng ngoài giờ hành chính.");
        }
        String savedNote = optional(note, 255);
        LocalDate weekStart = mondayOf(shiftDate);

        transaction(c -> {
            requireManagerStaffId(c, managerUserId);
            ensureWeekDraftForUpdate(c, weekStart);
            Map<String, Object> staff = lockMedicalStaff(c, staffId);
            validateStaffShiftEligibility(c, staffId, shiftDate, shiftType, null);
            insertWorkShift(c, staffId, shiftDate, shiftType, savedNote);
            return null;
        });
    }

    /** Xóa một ca trực khi tuần đang ở trạng thái DRAFT. */
    public void removeShift(int shiftId, int managerUserId) throws SQLException, ClassNotFoundException {
        if (shiftId <= 0) throw new IllegalArgumentException("Ca trực không hợp lệ.");
        transaction(c -> {
            requireManagerStaffId(c, managerUserId);
            Map<String, Object> shift = one(c, "SELECT * FROM work_shift WHERE id = ? FOR UPDATE", shiftId);
            LocalDate shiftDate = ((java.sql.Date) shift.get("shift_date")).toLocalDate();
            ensureWeekDraftForUpdate(c, mondayOf(shiftDate));
            dao.update(c, "DELETE FROM shift_swap_request WHERE requester_shift_id = ? OR target_shift_id = ?", shiftId, shiftId);
            dao.update(c, "DELETE FROM work_shift WHERE id = ?", shiftId);
            return null;
        });
    }

    /**
     * Tự động điền các vị trí còn thiếu trong tuần (theo định mức vai trò ở từng ca),
     * đảm bảo công bằng số ca đêm/cuối tuần, tôn trọng nguyện vọng nghỉ đã duyệt và nghỉ bù sau ca Đêm.
     */
    public String autoScheduleWeek(LocalDate weekDate, int managerUserId) throws SQLException, ClassNotFoundException {
        LocalDate weekStart = mondayOf(weekDate);
        return transaction(c -> {
            requireManagerStaffId(c, managerUserId);
            Map<String, Object> cfg = ensureWeekDraftForUpdate(c, weekStart);
            int[] quotas = {number(cfg, "min_doctor"), number(cfg, "min_nurse"), number(cfg, "min_caregiver")};

            List<Map<String, Object>> allStaff = dao.medicalStaff(c);
            Map<String, List<Map<String, Object>>> staffByRole = new LinkedHashMap<>();
            for (String role : MEDICAL_ROLES) staffByRole.put(role, new ArrayList<>());
            Map<Integer, Integer> totalCount = new HashMap<>();
            Map<Integer, Integer> nightCount = new HashMap<>();
            Map<Integer, Integer> weekendCount = new HashMap<>();
            for (Map<String, Object> st : allStaff) {
                if ("ACTIVE".equals(st.get("userStatus")) && "WORKING".equals(st.get("employmentStatus"))) {
                    int id = number(st, "id");
                    staffByRole.get(String.valueOf(st.get("roleName"))).add(st);
                    totalCount.put(id, 0);
                    nightCount.put(id, 0);
                    weekendCount.put(id, 0);
                }
            }

            LocalDate rangeStart = weekStart.minusDays(1);
            LocalDate rangeEnd = weekStart.plusDays(7);
            List<Map<String, Object>> existingShifts = dao.shiftsBetween(c, java.sql.Date.valueOf(rangeStart), java.sql.Date.valueOf(rangeEnd));
            Map<String, Set<Integer>> assignedInSlot = new HashMap<>();
            Map<String, Integer> dayShiftCountByStaff = new HashMap<>();
            for (Map<String, Object> sh : existingShifts) {
                if (!isActiveShift(sh)) continue;
                LocalDate d = ((java.sql.Date) sh.get("shiftDate")).toLocalDate();
                String t = String.valueOf(sh.get("shiftType"));
                int sId = number(sh, "staffId");
                assignedInSlot.computeIfAbsent(d + "|" + t, k -> new HashSet<>()).add(sId);
                String dsKey = sId + "|" + d;
                dayShiftCountByStaff.put(dsKey, dayShiftCountByStaff.getOrDefault(dsKey, 0) + 1);
                if (!d.isBefore(weekStart) && !d.isAfter(weekStart.plusDays(6))) {
                    totalCount.put(sId, totalCount.getOrDefault(sId, 0) + 1);
                    if ("NIGHT".equals(t)) nightCount.put(sId, nightCount.getOrDefault(sId, 0) + 1);
                    if (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) {
                        weekendCount.put(sId, weekendCount.getOrDefault(sId, 0) + 1);
                    }
                }
            }

            Set<String> approvedLeaves = new HashSet<>();
            for (Map<String, Object> lv : dao.query(c,
                    "SELECT staff_id, leave_date, shift_type FROM shift_leave_preference WHERE status = 'APPROVED' AND leave_date BETWEEN ? AND ?",
                    java.sql.Date.valueOf(weekStart), java.sql.Date.valueOf(weekStart.plusDays(6)))) {
                approvedLeaves.add(lv.get("staff_id") + "|" + lv.get("leave_date") + "|" + lv.get("shift_type"));
            }

            int created = 0;
            int unmetSlots = 0;
            for (int dayOffset = 0; dayOffset < 7; dayOffset++) {
                LocalDate day = weekStart.plusDays(dayOffset);
                boolean isWeekend = day.getDayOfWeek() == DayOfWeek.SATURDAY || day.getDayOfWeek() == DayOfWeek.SUNDAY;
                for (String shiftType : SHIFT_TYPES) {
                    if (!isDutySlot(day, shiftType)) continue; // Bỏ qua giờ hành chính (Ca Sáng T2-T6)
                    String slotKey = day + "|" + shiftType;
                    Set<Integer> currentStaff = assignedInSlot.computeIfAbsent(slotKey, k -> new HashSet<>());
                    for (int rIdx = 0; rIdx < MEDICAL_ROLES.size(); rIdx++) {
                        String role = MEDICAL_ROLES.get(rIdx);
                        int quota = quotas[rIdx];
                        int existingRoleCount = 0;
                        for (Map<String, Object> cand : staffByRole.get(role)) {
                            if (currentStaff.contains(number(cand, "id"))) existingRoleCount++;
                        }
                        int need = Math.max(0, quota - existingRoleCount);
                        for (int k = 0; k < need; k++) {
                            List<Map<String, Object>> candidates = new ArrayList<>();
                            for (Map<String, Object> cand : staffByRole.get(role)) {
                                int sId = number(cand, "id");
                                if (currentStaff.contains(sId)) continue;
                                if (hasApprovedLeave(approvedLeaves, sId, day, shiftType)) continue;
                                if (violatesNightRest(assignedInSlot, sId, day, shiftType, null)) continue;
                                candidates.add(cand);
                            }
                            if (candidates.isEmpty()) {
                                unmetSlots++;
                                continue;
                            }
                            candidates.sort(Comparator
                                    .comparingInt((Map<String, Object> st) -> dayShiftCountByStaff.getOrDefault(number(st, "id") + "|" + day, 0))
                                    .thenComparingInt(st -> "NIGHT".equals(shiftType) ? nightCount.getOrDefault(number(st, "id"), 0) : 0)
                                    .thenComparingInt(st -> isWeekend ? weekendCount.getOrDefault(number(st, "id"), 0) : 0)
                                    .thenComparingInt(st -> totalCount.getOrDefault(number(st, "id"), 0))
                                    .thenComparingInt(st -> number(st, "id")));
                            int chosenId = number(candidates.get(0), "id");
                            insertWorkShift(c, chosenId, day, shiftType, "Phân ca tự động công bằng");
                            currentStaff.add(chosenId);
                            String dsKey = chosenId + "|" + day;
                            dayShiftCountByStaff.put(dsKey, dayShiftCountByStaff.getOrDefault(dsKey, 0) + 1);
                            totalCount.put(chosenId, totalCount.getOrDefault(chosenId, 0) + 1);
                            if ("NIGHT".equals(shiftType)) nightCount.put(chosenId, nightCount.getOrDefault(chosenId, 0) + 1);
                            if (isWeekend) weekendCount.put(chosenId, weekendCount.getOrDefault(chosenId, 0) + 1);
                            created++;
                        }
                    }
                }
            }
            return unmetSlots == 0
                    ? "Đã phân ca tự động thêm " + created + " ca trực công bằng và đạt đủ định mức."
                    : "Đã phân ca tự động thêm " + created + " ca trực; còn " + unmetSlots + " vị trí thiếu nhân sự khả dụng do nghỉ phép hoặc nghỉ bù.";
        });
    }

    /** Chốt lịch tuần (LOCKED): bắt buộc toàn bộ 21 ca trong tuần đều đạt đủ định mức vai trò. */
    public void lockWeek(LocalDate weekDate, int managerUserId) throws SQLException, ClassNotFoundException {
        LocalDate weekStart = mondayOf(weekDate);
        LocalDate weekEnd = weekStart.plusDays(6);
        transaction(c -> {
            int managerStaffId = requireManagerStaffId(c, managerUserId);
            Map<String, Object> cfg = ensureWeekDraftForUpdate(c, weekStart);
            List<Map<String, Object>> shifts = dao.shiftsBetween(c, java.sql.Date.valueOf(weekStart), java.sql.Date.valueOf(weekEnd));
            for (Map<String, Object> shift : shifts) {
                if (isActiveShift(shift)) {
                    validateStaffShiftEligibility(c, number(shift, "staffId"),
                            ((java.sql.Date) shift.get("shiftDate")).toLocalDate(),
                            String.valueOf(shift.get("shiftType")), number(shift, "id"));
                }
            }
            List<Map<String, Object>> grid = buildWeekGrid(weekStart, cfg, shifts, Collections.emptyList());
            List<String> shortages = new ArrayList<>();
            for (Map<String, Object> day : grid) {
                @SuppressWarnings("unchecked")
                Map<String, Map<String, Object>> byType = (Map<String, Map<String, Object>>) day.get("shifts");
                for (String type : SHIFT_TYPES) {
                    Map<String, Object> cell = byType.get(type);
                    if (Boolean.FALSE.equals(cell.get("quotaMet"))) {
                        shortages.add(day.get("dayLabel") + " (" + shiftLabel(type) + ")");
                    }
                }
            }
            if (!shortages.isEmpty()) {
                String preview = String.join(", ", shortages.subList(0, Math.min(4, shortages.size())));
                throw new IllegalArgumentException("Chưa đủ định mức nhân sự để chốt lịch tại: " + preview
                        + (shortages.size() > 4 ? " và " + (shortages.size() - 4) + " ca khác." : "."));
            }
            dao.update(c, "UPDATE shift_week_schedule SET status = 'LOCKED', locked_by = ?, locked_at = NOW() WHERE id = ?",
                    managerStaffId, cfg.get("id"));
            // Gửi thông báo cho nhân viên có ca trong tuần đã chốt
            Set<Integer> notifiedUsers = new HashSet<>();
            for (Map<String, Object> uRow : dao.query(c,
                    "SELECT DISTINCT s.user_id FROM work_shift ws JOIN staff s ON s.id = ws.staff_id "
                    + "WHERE ws.shift_date BETWEEN ? AND ?", java.sql.Date.valueOf(weekStart), java.sql.Date.valueOf(weekEnd))) {
                int uId = number(uRow, "user_id");
                if (notifiedUsers.add(uId)) {
                    notifyUser(c, uId, "SYSTEM", "Lịch trực tuần đã được chốt",
                            "Lịch trực tuần từ " + weekStart + " đến " + weekEnd + " đã được Quản lý khoa chốt chính thức.",
                            "shift_week_schedule", number(cfg, "id"));
                }
            }
            return null;
        });
    }

    /** Mở khóa lịch tuần về DRAFT để chỉnh sửa khẩn cấp. */
    public void unlockWeek(LocalDate weekDate, int managerUserId) throws SQLException, ClassNotFoundException {
        LocalDate weekStart = mondayOf(weekDate);
        transaction(c -> {
            requireManagerStaffId(c, managerUserId);
            Map<String, Object> cfg = one(c, "SELECT * FROM shift_week_schedule WHERE week_start_date = ? FOR UPDATE",
                    java.sql.Date.valueOf(weekStart));
            dao.update(c, "UPDATE shift_week_schedule SET status = 'DRAFT', locked_by = NULL, locked_at = NULL WHERE id = ?",
                    cfg.get("id"));
            return null;
        });
    }

    /** Nhân viên gửi nguyện vọng nghỉ phép cho một ngày / ca cụ thể. */
    public void submitLeave(int userId, LocalDate leaveDate, String shiftType, String reason)
            throws SQLException, ClassNotFoundException {
        if (leaveDate == null) throw new IllegalArgumentException("Vui lòng chọn ngày xin nghỉ.");
        choice(shiftType, "Ca xin nghỉ", "MORNING", "AFTERNOON", "NIGHT", "ALL_DAY");
        String cleanReason = required(reason, 255, "Lý do xin nghỉ");
        transaction(c -> {
            Map<String, Object> me = requireMedicalStaffByUser(c, userId);
            int staffId = number(me, "id");
            dao.update(c, "INSERT INTO shift_leave_preference(staff_id, leave_date, shift_type, reason, status) VALUES (?, ?, ?, ?, 'PENDING')",
                    staffId, java.sql.Date.valueOf(leaveDate), shiftType, cleanReason);
            return null;
        });
    }

    /** Manager duyệt hoặc từ chối nguyện vọng nghỉ phép của nhân viên. */
    public void reviewLeave(int leaveId, boolean approve, int managerUserId) throws SQLException, ClassNotFoundException {
        if (leaveId <= 0) throw new IllegalArgumentException("Yêu cầu nghỉ phép không hợp lệ.");
        transaction(c -> {
            int managerStaffId = requireManagerStaffId(c, managerUserId);
            Map<String, Object> leave = one(c, "SELECT * FROM shift_leave_preference WHERE id = ? FOR UPDATE", leaveId);
            if (!"PENDING".equals(leave.get("status"))) {
                throw new IllegalArgumentException("Nguyện vọng nghỉ phép này đã được xử lý trước đó.");
            }
            String nextStatus = approve ? "APPROVED" : "REJECTED";
            dao.update(c, "UPDATE shift_leave_preference SET status = ?, reviewed_by = ?, reviewed_at = NOW() WHERE id = ?",
                    nextStatus, managerStaffId, leaveId);
            if (approve) {
                // Nếu tuần đang nháp và đã xếp nhầm ca vào ngày nghỉ được duyệt thì chuyển sang LEAVE
                String lvShift = String.valueOf(leave.get("shift_type"));
                if ("ALL_DAY".equals(lvShift)) {
                    dao.update(c, "UPDATE work_shift SET status = 'LEAVE' WHERE staff_id = ? AND shift_date = ? AND status = 'SCHEDULED'",
                            leave.get("staff_id"), leave.get("leave_date"));
                } else {
                    dao.update(c, "UPDATE work_shift SET status = 'LEAVE' WHERE staff_id = ? AND shift_date = ? AND shift_type = ? AND status = 'SCHEDULED'",
                            leave.get("staff_id"), leave.get("leave_date"), lvShift);
                }
            }
            Map<String, Object> st = one(c, "SELECT user_id FROM staff WHERE id = ?", leave.get("staff_id"));
            notifyUser(c, number(st, "user_id"), "REQUEST_UPDATE",
                    approve ? "Nguyện vọng nghỉ phép đã được duyệt" : "Nguyện vọng nghỉ phép bị từ chối",
                    "Yêu cầu nghỉ ngày " + leave.get("leave_date") + " (" + leave.get("shift_type") + ") đã " + (approve ? "được duyệt." : "bị từ chối."),
                    "shift_leave_preference", leaveId);
            return null;
        });
    }

    /** Nhân viên gửi yêu cầu đổi ca với đồng nghiệp cùng vai trò. */
    public void requestSwap(int userId, int myShiftId, int targetShiftId, String reason)
            throws SQLException, ClassNotFoundException {
        if (myShiftId <= 0 || targetShiftId <= 0 || myShiftId == targetShiftId) {
            throw new IllegalArgumentException("Vui lòng chọn hai ca trực khác nhau để đổi.");
        }
        String cleanReason = required(reason, 255, "Lý do đổi ca");
        transaction(c -> {
            Map<String, Object> me = requireMedicalStaffByUser(c, userId);
            int myStaffId = number(me, "id");
            Map<String, Object> s1 = one(c, "SELECT * FROM work_shift WHERE id = ? FOR UPDATE", myShiftId);
            Map<String, Object> s2 = one(c, "SELECT * FROM work_shift WHERE id = ? FOR UPDATE", targetShiftId);
            if (number(s1, "staff_id") != myStaffId) {
                throw new IllegalArgumentException("Bạn chỉ có thể đề xuất đổi ca trực của chính mình.");
            }
            int targetStaffId = number(s2, "staff_id");
            if (targetStaffId == myStaffId) throw new IllegalArgumentException("Không thể đổi ca với chính mình.");
            ensureNoPendingSwap(c, myShiftId, targetShiftId);
            validateSwapConstraints(c, s1, s2);
            dao.update(c, "INSERT INTO shift_swap_request(requester_shift_id, target_shift_id, requester_staff_id, target_staff_id, reason, status) "
                    + "VALUES (?, ?, ?, ?, ?, 'PENDING_PEER')", myShiftId, targetShiftId, myStaffId, targetStaffId, cleanReason);
            Map<String, Object> targetStaff = one(c, "SELECT user_id FROM staff WHERE id = ?", targetStaffId);
            notifyUser(c, number(targetStaff, "user_id"), "REQUEST_UPDATE",
                    "Có đề nghị đổi ca từ đồng nghiệp",
                    me.get("fullName") + " muốn đổi ca ngày " + s1.get("shift_date") + " lấy ca ngày " + s2.get("shift_date") + " của bạn.",
                    "shift_swap_request", myShiftId);
            return null;
        });
    }

    /** Đồng nghiệp nhận lời hoặc từ chối yêu cầu đổi ca (PENDING_PEER -> PENDING_MANAGER / REJECTED). */
    public void respondPeerSwap(int userId, int swapId, boolean accept) throws SQLException, ClassNotFoundException {
        if (swapId <= 0) throw new IllegalArgumentException("Yêu cầu đổi ca không hợp lệ.");
        transaction(c -> {
            Map<String, Object> me = requireMedicalStaffByUser(c, userId);
            int myStaffId = number(me, "id");
            Map<String, Object> swap = one(c, "SELECT * FROM shift_swap_request WHERE id = ? FOR UPDATE", swapId);
            if (number(swap, "target_staff_id") != myStaffId) {
                throw new IllegalArgumentException("Bạn không phải người được đề nghị đổi ca này.");
            }
            if (!"PENDING_PEER".equals(swap.get("status"))) {
                throw new IllegalArgumentException("Yêu cầu đổi ca này không còn ở trạng thái chờ bạn xác nhận.");
            }
            if (!accept) {
                dao.update(c, "UPDATE shift_swap_request SET status = 'REJECTED' WHERE id = ?", swapId);
                return null;
            }
            Map<String, Object> s1 = one(c, "SELECT * FROM work_shift WHERE id = ? FOR UPDATE", swap.get("requester_shift_id"));
            Map<String, Object> s2 = one(c, "SELECT * FROM work_shift WHERE id = ? FOR UPDATE", swap.get("target_shift_id"));
            validateSwapConstraints(c, s1, s2);
            dao.update(c, "UPDATE shift_swap_request SET status = 'PENDING_MANAGER' WHERE id = ?", swapId);
            return null;
        });
    }

    /** Manager duyệt hoặc từ chối yêu cầu đổi ca; nếu duyệt sẽ hoán đổi 2 ca trong cùng transaction. */
    public void reviewSwap(int swapId, boolean approve, int managerUserId) throws SQLException, ClassNotFoundException {
        if (swapId <= 0) throw new IllegalArgumentException("Yêu cầu đổi ca không hợp lệ.");
        transaction(c -> {
            int managerStaffId = requireManagerStaffId(c, managerUserId);
            Map<String, Object> swap = one(c, "SELECT * FROM shift_swap_request WHERE id = ? FOR UPDATE", swapId);
            String st = String.valueOf(swap.get("status"));
            if (!"PENDING_MANAGER".equals(st) && !"PENDING_PEER".equals(st)) {
                throw new IllegalArgumentException("Yêu cầu đổi ca đã được xử lý trước đó.");
            }
            if (!approve) {
                dao.update(c, "UPDATE shift_swap_request SET status = 'REJECTED', reviewed_by = ?, reviewed_at = NOW() WHERE id = ?",
                        managerStaffId, swapId);
                return null;
            }
            if (!"PENDING_MANAGER".equals(st)) {
                throw new IllegalArgumentException("Đồng nghiệp cần đồng ý đổi ca trước khi Quản lý duyệt.");
            }
            int shift1Id = number(swap, "requester_shift_id");
            int shift2Id = number(swap, "target_shift_id");
            swapTwoShiftsLocked(c, shift1Id, shift2Id,
                    number(swap, "requester_staff_id"), number(swap, "target_staff_id"));
            dao.update(c, "UPDATE shift_swap_request SET status = 'APPROVED', reviewed_by = ?, reviewed_at = NOW() WHERE id = ?",
                    managerStaffId, swapId);
            notifySwapParticipants(c, swap, "Yêu cầu đổi ca đã được Quản lý duyệt", "Yêu cầu đổi ca #" + swapId + " đã được chấp thuận.");
            return null;
        });
    }

    /** Manager chủ động hoán đổi trực tiếp 2 ca cùng vai trò trên lịch trực. */
    public void directSwap(int shift1Id, int shift2Id, int managerUserId) throws SQLException, ClassNotFoundException {
        if (shift1Id <= 0 || shift2Id <= 0 || shift1Id == shift2Id) {
            throw new IllegalArgumentException("Vui lòng chọn hai ca trực khác nhau.");
        }
        transaction(c -> {
            requireManagerStaffId(c, managerUserId);
            swapTwoShiftsLocked(c, shift1Id, shift2Id, null, null);
            return null;
        });
    }

    // ==================== CÁC HÀM NGHIỆP VỤ NỘI BỘ ====================

    private void ensureNoPendingSwap(Connection c, int shift1Id, int shift2Id) throws SQLException {
        if (!dao.query(c, "SELECT id FROM shift_swap_request "
                + "WHERE status IN ('PENDING_PEER','PENDING_MANAGER') "
                + "AND (requester_shift_id IN (?, ?) OR target_shift_id IN (?, ?)) LIMIT 1",
                shift1Id, shift2Id, shift1Id, shift2Id).isEmpty()) {
            throw new IllegalArgumentException("Một trong hai ca đang có yêu cầu đổi ca chờ xử lý.");
        }
    }

    private void swapTwoShiftsLocked(Connection c, int shift1Id, int shift2Id,
            Integer expectedStaff1, Integer expectedStaff2) throws SQLException {
        int firstId = Math.min(shift1Id, shift2Id);
        int secondId = Math.max(shift1Id, shift2Id);
        Map<String, Object> first = one(c, "SELECT * FROM work_shift WHERE id = ? FOR UPDATE", firstId);
        Map<String, Object> second = one(c, "SELECT * FROM work_shift WHERE id = ? FOR UPDATE", secondId);
        Map<String, Object> s1 = shift1Id == firstId ? first : second;
        Map<String, Object> s2 = shift2Id == secondId ? second : first;
        if ((expectedStaff1 != null && number(s1, "staff_id") != expectedStaff1)
                || (expectedStaff2 != null && number(s2, "staff_id") != expectedStaff2)) {
            throw new IllegalArgumentException("Ca trực đã đổi người phụ trách. Yêu cầu đổi ca này không còn hợp lệ.");
        }
        if (expectedStaff1 == null) ensureNoPendingSwap(c, shift1Id, shift2Id);
        validateSwapConstraints(c, s1, s2);

        int staff1 = number(s1, "staff_id");
        int staff2 = number(s2, "staff_id");
        dao.update(c, "UPDATE work_shift SET staff_id = ? WHERE id = ?", staff2, shift1Id);
        dao.update(c, "UPDATE work_shift SET staff_id = ? WHERE id = ?", staff1, shift2Id);
    }

    private void validateSwapConstraints(Connection c, Map<String, Object> s1, Map<String, Object> s2) throws SQLException {
        int staff1Id = number(s1, "staff_id");
        int staff2Id = number(s2, "staff_id");
        if (staff1Id == staff2Id) throw new IllegalArgumentException("Hai ca đang thuộc cùng một nhân viên.");

        Map<String, Object> st1 = lockMedicalStaff(c, staff1Id);
        Map<String, Object> st2 = lockMedicalStaff(c, staff2Id);
        if (!Objects.equals(st1.get("roleName"), st2.get("roleName"))) {
            throw new IllegalArgumentException("Chỉ được đổi ca giữa hai nhân viên cùng vai trò để giữ đúng định mức ca trực.");
        }
        LocalDate d1 = ((java.sql.Date) s1.get("shift_date")).toLocalDate();
        LocalDate d2 = ((java.sql.Date) s2.get("shift_date")).toLocalDate();
        String t1 = String.valueOf(s1.get("shift_type"));
        String t2 = String.valueOf(s2.get("shift_type"));
        if (!isUpcomingShift(s1, "shift_date", "start_time") || !isUpcomingShift(s2, "shift_date", "start_time")) {
            throw new IllegalArgumentException("Chỉ được đổi ca đã xếp lịch và chưa đến giờ bắt đầu.");
        }
        if (!allowedSwapPair(d1, t1, d2, t2)) {
            throw new IllegalArgumentException("Chỉ được đổi hai ca đêm hoặc hai ca cuối tuần có thời gian khác nhau.");
        }
        int id1 = number(s1, "id");
        int id2 = number(s2, "id");
        validateStaffShiftEligibility(c, staff1Id, d2, t2, id1);
        validateStaffShiftEligibility(c, staff2Id, d1, t1, id2);
    }

    private void validateStaffShiftEligibility(Connection c, int staffId, LocalDate shiftDate, String shiftType, Integer ignoreShiftId)
            throws SQLException {
        if (!isDutySlot(shiftDate, shiftType)) {
            throw new IllegalArgumentException("Ca Sáng Thứ 2–Thứ 6 là giờ hành chính, không nằm trong lịch trực ngoài giờ.");
        }
        // 1. Tránh xếp trùng đúng ca đó
        if (!dao.query(c, "SELECT id FROM work_shift WHERE staff_id = ? AND shift_date = ? AND shift_type = ? "
                + "AND status IN ('SCHEDULED','WORKING','DONE','COMPLETED') AND (? IS NULL OR id <> ?)",
                staffId, java.sql.Date.valueOf(shiftDate), shiftType, ignoreShiftId, ignoreShiftId).isEmpty()) {
            throw new IllegalArgumentException("Nhân viên đã được xếp trong ca trực này.");
        }
        // 2. Tôn trọng nguyện vọng nghỉ phép đã duyệt
        if (!dao.query(c, "SELECT id FROM shift_leave_preference WHERE staff_id = ? AND leave_date = ? AND status = 'APPROVED' "
                + "AND (shift_type = 'ALL_DAY' OR shift_type = ?)",
                staffId, java.sql.Date.valueOf(shiftDate), shiftType).isEmpty()) {
            throw new IllegalArgumentException("Nhân viên có đơn nghỉ phép đã duyệt vào ngày/ca này.");
        }
        // 3. Quy tắc nghỉ bù sau trực đêm: Đêm ngày D không được xếp Sáng ngày D+1
        if ("MORNING".equals(shiftType)) {
            if (!dao.query(c, "SELECT id FROM work_shift WHERE staff_id = ? AND shift_date = ? AND shift_type = 'NIGHT' "
                    + "AND status IN ('SCHEDULED','WORKING','DONE','COMPLETED') AND (? IS NULL OR id <> ?)",
                    staffId, java.sql.Date.valueOf(shiftDate.minusDays(1)), ignoreShiftId, ignoreShiftId).isEmpty()) {
                throw new IllegalArgumentException("Vi phạm nghỉ bù sau trực đêm: nhân viên trực ca Đêm hôm trước không thể xếp ca Sáng hôm sau.");
            }
        } else if ("NIGHT".equals(shiftType)) {
            if (!dao.query(c, "SELECT id FROM work_shift WHERE staff_id = ? AND shift_date = ? AND shift_type = 'MORNING' "
                    + "AND status IN ('SCHEDULED','WORKING','DONE','COMPLETED') AND (? IS NULL OR id <> ?)",
                    staffId, java.sql.Date.valueOf(shiftDate.plusDays(1)), ignoreShiftId, ignoreShiftId).isEmpty()) {
                throw new IllegalArgumentException("Vi phạm nghỉ bù sau trực đêm: nhân viên đã có ca Sáng ngày hôm sau nên không thể trực ca Đêm.");
            }
        }
    }

    private void syncRoomPatientsToStaff(Connection c, int roomId, int staffId, String staffRole,
            Map<String, Object> staff, int managerStaffId, java.sql.Date today, String note) throws SQLException {
        List<Map<String, Object>> activePatients = dao.query(c,
                "SELECT pa.patient_id FROM patient_assignment pa JOIN bed b ON b.id = pa.bed_id "
                + "WHERE b.room_id = ? AND pa.assign_type = 'BED' AND pa.to_date IS NULL", roomId);
        if (activePatients.isEmpty()) return;

        if (("NURSE".equals(staffRole) || "CAREGIVER".equals(staffRole)) && staff.get("max_patients") != null) {
            int max = number(staff, "max_patients");
            int currentCount = number(one(c,
                    "SELECT COUNT(*) AS n FROM patient_assignment WHERE staff_id = ? AND assign_type = ? AND to_date IS NULL",
                    staffId, staffRole), "n");
            int needNew = 0;
            for (Map<String, Object> row : activePatients) {
                int pId = number(row, "patient_id");
                if (dao.query(c, "SELECT id FROM patient_assignment WHERE patient_id = ? AND assign_type = ? AND staff_id = ? AND to_date IS NULL",
                        pId, staffRole, staffId).isEmpty()) {
                    needNew++;
                }
            }
            if (currentCount + needNew > max) {
                throw new IllegalArgumentException("Đồng bộ thất bại: nhân viên " + staff.get("fullName") + " chỉ còn trống "
                        + Math.max(0, max - currentCount) + "/" + max + " bệnh nhân tối đa.");
            }
        }
        for (Map<String, Object> row : activePatients) {
            int patientId = number(row, "patient_id");
            List<Map<String, Object>> oldAssign = dao.query(c,
                    "SELECT * FROM patient_assignment WHERE patient_id = ? AND assign_type = ? AND to_date IS NULL FOR UPDATE",
                    patientId, staffRole);
            if (!oldAssign.isEmpty() && number(oldAssign.get(0), "staff_id") == staffId) continue;
            if (!oldAssign.isEmpty()) {
                dao.update(c, "UPDATE patient_assignment SET to_date = ? WHERE id = ? AND to_date IS NULL",
                        today, oldAssign.get(0).get("id"));
            }
            dao.update(c, "INSERT INTO patient_assignment(patient_id, assign_type, staff_id, from_date, assigned_by, note) "
                    + "VALUES (?, ?, ?, ?, ?, ?)", patientId, staffRole, staffId, today, managerStaffId, note);
        }
    }

    private void insertWorkShift(Connection c, int staffId, LocalDate shiftDate, String shiftType, String note) throws SQLException {
        String startTime;
        String endTime;
        switch (shiftType) {
            case "MORNING":
                startTime = "06:00:00";
                endTime = "14:00:00";
                break;
            case "AFTERNOON":
                startTime = "14:00:00";
                endTime = "22:00:00";
                break;
            default:
                startTime = "22:00:00";
                endTime = "06:00:00";
                break;
        }
        dao.update(c, "INSERT INTO work_shift(staff_id, shift_date, shift_type, start_time, end_time, status, note) "
                + "VALUES (?, ?, ?, ?, ?, 'SCHEDULED', ?)",
                staffId, java.sql.Date.valueOf(shiftDate), shiftType, startTime, endTime, note.isEmpty() ? null : note);
    }

    private Map<String, Object> loadOrDefaultWeekConfig(Connection c, LocalDate weekStart) throws SQLException {
        List<Map<String, Object>> rows = dao.query(c,
                "SELECT sws.*, u.full_name AS lockedByName FROM shift_week_schedule sws "
                + "LEFT JOIN staff s ON s.id = sws.locked_by LEFT JOIN users u ON u.user_id = s.user_id "
                + "WHERE sws.week_start_date = ?", java.sql.Date.valueOf(weekStart));
        if (!rows.isEmpty()) return rows.get(0);
        Map<String, Object> fallback = new LinkedHashMap<>();
        fallback.put("id", 0);
        fallback.put("week_start_date", java.sql.Date.valueOf(weekStart));
        fallback.put("status", "DRAFT");
        fallback.put("min_doctor", 1);
        fallback.put("min_nurse", 1);
        fallback.put("min_caregiver", 1);
        return fallback;
    }

    private Map<String, Object> ensureWeekDraftForUpdate(Connection c, LocalDate weekStart) throws SQLException {
        dao.update(c, "INSERT IGNORE INTO shift_week_schedule(week_start_date, status, min_doctor, min_nurse, min_caregiver) VALUES (?, 'DRAFT', 1, 1, 1)",
                java.sql.Date.valueOf(weekStart));
        Map<String, Object> cfg = one(c, "SELECT * FROM shift_week_schedule WHERE week_start_date = ? FOR UPDATE",
                java.sql.Date.valueOf(weekStart));
        if ("LOCKED".equals(cfg.get("status"))) {
            throw new IllegalArgumentException("Lịch tuần này đã được chốt (LOCKED). Hãy mở khóa hoặc dùng luồng Đổi ca.");
        }
        return cfg;
    }

    private List<Map<String, Object>> officeDays(Connection c, LocalDate weekStart, Integer staffId,
            List<Map<String, Object>> restMornings) throws SQLException {
        // Một ca đêm có thể có nhiều dòng nghỉ bù khi nhân viên phụ trách nhiều phòng.
        Map<java.sql.Date, Set<Integer>> restingByDate = new HashMap<>();
        for (Map<String, Object> rest : restMornings) {
            java.sql.Date date = (java.sql.Date) rest.get("restDate");
            restingByDate.computeIfAbsent(date, key -> new HashSet<>()).add(number(rest, "staffId"));
        }
        List<Map<String, Object>> days = dao.officeDays(c, java.sql.Date.valueOf(weekStart), staffId);
        for (Map<String, Object> day : days) {
            java.sql.Date date = (java.sql.Date) day.get("workDate");
            boolean resting = restingByDate.getOrDefault(date, Collections.emptySet()).contains(number(day, "staffId"));
            day.put("dayLabel", DAY_LABELS[date.toLocalDate().getDayOfWeek().getValue() - 1]);
            day.put("officeStatus", resting ? "REST" : number(day, "onLeave") == 1 ? "LEAVE" : "ON_DUTY");
        }
        return days;
    }

    private List<Map<String, Object>> buildWeekGrid(LocalDate weekStart, Map<String, Object> cfg,
            List<Map<String, Object>> shifts, List<Map<String, Object>> officeDays) {
        int minDoc = number(cfg, "min_doctor");
        int minNur = number(cfg, "min_nurse");
        int minCg = number(cfg, "min_caregiver");

        Map<String, List<Map<String, Object>>> grouped = new HashMap<>();
        for (Map<String, Object> day : officeDays) {
            if ("ON_DUTY".equals(day.get("officeStatus"))) {
                grouped.computeIfAbsent(day.get("workDate") + "|MORNING", k -> new ArrayList<>()).add(day);
            }
        }
        for (Map<String, Object> s : shifts) {
            if (!isActiveShift(s) || !isDutySlot(s)) continue;
            String key = s.get("shiftDate") + "|" + s.get("shiftType");
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
        }

        List<Map<String, Object>> grid = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = weekStart.plusDays(i);
            Map<String, Object> dayObj = new LinkedHashMap<>();
            dayObj.put("date", d.toString());
            dayObj.put("dayLabel", DAY_LABELS[i]);
            dayObj.put("isWeekend", i >= 5);

            Map<String, Map<String, Object>> shiftMap = new LinkedHashMap<>();
            for (String type : SHIFT_TYPES) {
                boolean dutySlot = isDutySlot(d, type);
                List<Map<String, Object>> items = grouped.getOrDefault(d + "|" + type, Collections.emptyList());
                int doc = 0, nur = 0, cg = 0;
                for (Map<String, Object> item : items) {
                    String r = String.valueOf(item.get("roleName"));
                    if ("DOCTOR".equals(r)) doc++;
                    else if ("NURSE".equals(r)) nur++;
                    else if ("CAREGIVER".equals(r)) cg++;
                }
                List<String> missing = new ArrayList<>();
                if (dutySlot) {
                    if (doc < minDoc) missing.add("Thiếu " + (minDoc - doc) + " BS");
                    if (nur < minNur) missing.add("Thiếu " + (minNur - nur) + " YT");
                    if (cg < minCg) missing.add("Thiếu " + (minCg - cg) + " CS");
                }

                Map<String, Object> cell = new LinkedHashMap<>();
                cell.put("items", items);
                cell.put("isOfficeHours", !dutySlot);
                cell.put("doctorCount", doc);
                cell.put("nurseCount", nur);
                cell.put("caregiverCount", cg);
                cell.put("quotaMet", !dutySlot || missing.isEmpty());
                cell.put("missingText", String.join(", ", missing));
                shiftMap.put(type, cell);
            }
            dayObj.put("shifts", shiftMap);
            grid.add(dayObj);
        }
        return grid;
    }

    private List<Map<String, Object>> buildFairnessStats(List<Map<String, Object>> staffList, List<Map<String, Object>> shifts,
            List<Map<String, Object>> leaves, LocalDate weekStart, LocalDate weekEnd) {
        Map<Integer, int[]> counts = new HashMap<>();
        for (Map<String, Object> s : shifts) {
            if (!isActiveShift(s)) continue;
            int sId = number(s, "staffId");
            int[] arr = counts.computeIfAbsent(sId, k -> new int[3]); // [total, night, weekend]
            arr[0]++;
            if ("NIGHT".equals(s.get("shiftType"))) arr[1]++;
            LocalDate d = ((java.sql.Date) s.get("shiftDate")).toLocalDate();
            if (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) arr[2]++;
        }
        Map<Integer, Integer> approvedLeaveCount = new HashMap<>();
        for (Map<String, Object> lv : leaves) {
            if (!"APPROVED".equals(lv.get("status"))) continue;
            LocalDate ld = ((java.sql.Date) lv.get("leaveDate")).toLocalDate();
            if (!ld.isBefore(weekStart) && !ld.isAfter(weekEnd)) {
                int sId = number(lv, "staffId");
                approvedLeaveCount.put(sId, approvedLeaveCount.getOrDefault(sId, 0) + 1);
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> st : staffList) {
            int sId = number(st, "id");
            int[] arr = counts.getOrDefault(sId, new int[3]);
            Map<String, Object> row = new LinkedHashMap<>(st);
            row.put("totalShifts", arr[0]);
            row.put("nightShifts", arr[1]);
            row.put("weekendShifts", arr[2]);
            row.put("approvedLeaves", approvedLeaveCount.getOrDefault(sId, 0));
            result.add(row);
        }
        return result;
    }

    private static boolean hasApprovedLeave(Set<String> approvedLeaves, int staffId, LocalDate day, String shiftType) {
        return approvedLeaves.contains(staffId + "|" + day + "|ALL_DAY")
                || approvedLeaves.contains(staffId + "|" + day + "|" + shiftType);
    }

    private static boolean violatesNightRest(Map<String, Set<Integer>> assignedInSlot, int staffId,
            LocalDate day, String shiftType, String outgoingSlot) {
        String conflict;
        if ("MORNING".equals(shiftType)) {
            conflict = day.minusDays(1) + "|NIGHT";
        } else if ("NIGHT".equals(shiftType)) {
            conflict = day.plusDays(1) + "|MORNING";
        } else {
            return false;
        }
        // Ca bàn giao cho đồng nghiệp không còn nằm trong lịch của người nhận ca mới.
        return !conflict.equals(outgoingSlot)
                && assignedInSlot.getOrDefault(conflict, Collections.emptySet()).contains(staffId);
    }

    private static String shiftLabel(String type) {
        switch (type) {
            case "MORNING": return "Sáng";
            case "AFTERNOON": return "Chiều";
            case "NIGHT": return "Đêm";
            default: return type;
        }
    }

    private int requireManagerStaffId(Connection c, int userId) throws SQLException {
        List<Map<String, Object>> rows = dao.query(c,
                "SELECT s.id FROM staff s JOIN users u ON u.user_id = s.user_id JOIN roles r ON r.role_id = u.role_id "
                + "WHERE u.user_id = ? AND u.status = 'ACTIVE' AND r.role_name = 'MANAGER' AND s.employment_status = 'WORKING'",
                userId);
        if (rows.isEmpty()) throw new IllegalArgumentException("Manager cần có hồ sơ staff đang WORKING để thực hiện phân công/lập lịch.");
        return number(rows.get(0), "id");
    }

    private Map<String, Object> requireMedicalStaffByUser(Connection c, int userId) throws SQLException {
        List<Map<String, Object>> rows = dao.query(c,
                "SELECT s.id, s.user_id AS userId, s.staff_code AS staffCode, s.employment_status AS employmentStatus, "
                + "u.full_name AS fullName, u.status AS userStatus, r.role_name AS roleName "
                + "FROM staff s JOIN users u ON u.user_id = s.user_id JOIN roles r ON r.role_id = u.role_id "
                + "WHERE u.user_id = ? AND u.status = 'ACTIVE' AND r.role_name IN ('DOCTOR','NURSE','CAREGIVER') AND s.employment_status = 'WORKING'",
                userId);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Tài khoản chưa có hồ sơ nhân viên y tế đang WORKING.");
        }
        return rows.get(0);
    }

    private Map<String, Object> lockMedicalStaff(Connection c, int staffId) throws SQLException {
        Map<String, Object> row = one(c,
                "SELECT s.*, u.full_name AS fullName, u.status AS userStatus, r.role_name AS roleName "
                + "FROM staff s JOIN users u ON u.user_id = s.user_id JOIN roles r ON r.role_id = u.role_id "
                + "WHERE s.id = ? FOR UPDATE", staffId);
        if (!MEDICAL_ROLES.contains(String.valueOf(row.get("roleName")))
                || !"ACTIVE".equals(row.get("userStatus"))
                || !"WORKING".equals(row.get("employment_status"))) {
            throw new IllegalArgumentException("Nhân viên được chọn phải đang ACTIVE và WORKING.");
        }
        return row;
    }

    private void notifySwapParticipants(Connection c, Map<String, Object> swap, String title, String content) throws SQLException {
        for (String key : new String[]{"requester_staff_id", "target_staff_id"}) {
            Map<String, Object> st = one(c, "SELECT user_id FROM staff WHERE id = ?", swap.get(key));
            notifyUser(c, number(st, "user_id"), "REQUEST_UPDATE", title, content, "shift_swap_request", number(swap, "id"));
        }
    }

    private void notifyUser(Connection c, int recipientUserId, String type, String title, String content, String refType, int refId)
            throws SQLException {
        dao.update(c, "INSERT INTO notification(recipient_user_id, notif_type, title, content, ref_type, ref_id) VALUES (?, ?, ?, ?, ?, ?)",
                recipientUserId, type, title, content, refType, refId);
    }

    private static java.sql.Date today() { return java.sql.Date.valueOf(LocalDate.now(VN_ZONE)); }
    private Map<String, Object> one(Connection c, String sql, Object... values) throws SQLException {
        List<Map<String, Object>> rows = dao.query(c, sql, values);
        if (rows.isEmpty()) throw new IllegalArgumentException("Dữ liệu không tồn tại hoặc đã bị thay đổi.");
        return rows.get(0);
    }
    private static int number(Map<String, Object> row, String key) { return ((Number) row.get(key)).intValue(); }
    private static boolean isActiveShift(Map<String, Object> shift) {
        return "SCHEDULED".equals(shift.get("status")) || "WORKING".equals(shift.get("status"))
                || "DONE".equals(shift.get("status")) || "COMPLETED".equals(shift.get("status"));
    }
    private static boolean isDutySlot(Map<String, Object> shift) {
        return isDutySlot(((java.sql.Date) shift.get("shiftDate")).toLocalDate(), String.valueOf(shift.get("shiftType")));
    }
    private static boolean isSwappableShift(Map<String, Object> shift) {
        LocalDate date = ((java.sql.Date) shift.get("shiftDate")).toLocalDate();
        return ("NIGHT".equals(shift.get("shiftType")) || isWeekend(date))
                && "ACTIVE".equals(shift.get("userStatus")) && "WORKING".equals(shift.get("employmentStatus"))
                && number(shift, "swapPending") == 0 && isUpcomingShift(shift, "shiftDate", "startTime");
    }

    /** Mỗi ca chỉ hiển thị các lựa chọn phù hợp. Quản lý dùng chung một danh sách cho cả hai ô. */
    private static void filterSwapOptions(List<Map<String, Object>> sources, List<Map<String, Object>> targets,
            List<Map<String, Object>> weekShifts) {
        Map<String, Set<Integer>> assignedInSlot = new HashMap<>();
        for (Map<String, Object> shift : weekShifts) {
            if (!isActiveShift(shift)) continue;
            String slot = shift.get("shiftDate") + "|" + shift.get("shiftType");
            assignedInSlot.computeIfAbsent(slot, key -> new HashSet<>()).add(number(shift, "staffId"));
        }
        Set<Integer> matchedTargets = new HashSet<>();
        for (Map<String, Object> source : sources) {
            StringJoiner ids = new StringJoiner(",");
            LocalDate date = ((java.sql.Date) source.get("shiftDate")).toLocalDate();
            String type = String.valueOf(source.get("shiftType"));
            for (Map<String, Object> target : targets) {
                if (number(source, "staffId") == number(target, "staffId")
                        || !Objects.equals(source.get("roleName"), target.get("roleName"))) continue;
                LocalDate targetDate = ((java.sql.Date) target.get("shiftDate")).toLocalDate();
                String targetType = String.valueOf(target.get("shiftType"));
                if (!allowedSwapPair(date, type, targetDate, targetType)) continue;
                if (violatesNightRest(assignedInSlot, number(source, "staffId"), targetDate, targetType, date + "|" + type)
                        || violatesNightRest(assignedInSlot, number(target, "staffId"), date, type, targetDate + "|" + targetType)) continue;
                int id = number(target, "id");
                ids.add(Integer.toString(id));
                matchedTargets.add(id);
            }
            source.put("swapTargetIds", ids.toString());
        }
        sources.removeIf(source -> "".equals(source.get("swapTargetIds")));
        if (sources != targets) targets.removeIf(target -> !matchedTargets.contains(number(target, "id")));
    }

    private List<Map<String, Object>> swapRequests(Connection c, Integer staffId) throws SQLException {
        List<Map<String, Object>> swaps = dao.swapRequests(c, staffId);
        for (Map<String, Object> swap : swaps) {
            swap.put("allowedPair", allowedSwapPair(
                    ((java.sql.Date) swap.get("reqDate")).toLocalDate(), String.valueOf(swap.get("reqShiftType")),
                    ((java.sql.Date) swap.get("tgtDate")).toLocalDate(), String.valueOf(swap.get("tgtShiftType"))));
        }
        return swaps;
    }
    private static boolean isUpcomingShift(Map<String, Object> shift, String dateKey, String timeKey) {
        return "SCHEDULED".equals(shift.get("status"))
                && ((java.sql.Date) shift.get(dateKey)).toLocalDate()
                        .atTime(((Time) shift.get(timeKey)).toLocalTime()).isAfter(LocalDateTime.now(VN_ZONE));
    }
    private static List<Map<String, Object>> groupRestMornings(List<Map<String, Object>> rows) {
        Map<Integer, Map<String, Object>> grouped = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            int shiftId = number(row, "nightShiftId");
            Map<String, Object> item = grouped.computeIfAbsent(shiftId, id -> {
                Map<String, Object> copy = new LinkedHashMap<>(row);
                copy.put("roomCodes", "");
                return copy;
            });
            String roomCode = (String) row.get("roomCode");
            if (roomCode != null) {
                String current = (String) item.get("roomCodes");
                item.put("roomCodes", current.isEmpty() ? roomCode : current + ", " + roomCode);
            }
        }
        return new ArrayList<>(grouped.values());
    }
    private static void choice(String value, String label, String... choices) {
        if (!Arrays.asList(choices).contains(value)) throw new IllegalArgumentException(label + " không hợp lệ.");
    }
    private static String required(String value, int max, String label) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty() || text.length() > max) throw new IllegalArgumentException(label + " phải có từ 1 đến " + max + " ký tự.");
        return text;
    }
    private static String optional(String value, int max) {
        String text = value == null ? "" : value.trim();
        if (text.length() > max) throw new IllegalArgumentException("Ghi chú tối đa " + max + " ký tự.");
        return text;
    }

    private <T> T transaction(Work<T> work) throws SQLException, ClassNotFoundException {
        try (Connection c = connections.open()) {
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                if (ex instanceof SQLException) {
                    SQLException sql = (SQLException) ex;
                    if (sql.getErrorCode() == 1062) throw new IllegalArgumentException("Phân công hoặc ca trực đã tồn tại.", ex);
                    if (sql.getErrorCode() == 1213 || sql.getErrorCode() == 1205) throw new IllegalArgumentException("Có thao tác đồng thời. Hãy thử lại.", ex);
                }
                throw ex;
            }
        }
    }
}
