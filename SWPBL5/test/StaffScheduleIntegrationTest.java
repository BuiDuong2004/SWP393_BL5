import common.DBContext;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import service.StaffScheduleService;

/** Run after upgrade_facility_staff_schedule.sql. Only table definitions are copied. */
public class StaffScheduleIntegrationTest {
    private static final String SCHEMA = "swpbl5_schedule_test_" + UUID.randomUUID().toString().replace("-", "");
    private static final LocalDate WEEK = StaffScheduleService.mondayOf(null).plusWeeks(2);
    private static final StaffScheduleService service = new StaffScheduleService(StaffScheduleIntegrationTest::connect);

    private static Connection connect() throws SQLException, ClassNotFoundException {
        Connection c = DBContext.getConnection();
        c.setCatalog(SCHEMA);
        return c;
    }

    public static void main(String[] args) throws Exception {
        try (Connection admin = DBContext.getConnection(); Statement source = admin.createStatement()) {
            if (SCHEMA.equals(admin.getCatalog())) throw new AssertionError("Unsafe test schema");
            source.execute("CREATE DATABASE " + SCHEMA + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            try (Connection test = connect(); Statement sql = test.createStatement()) {
                for (String table : List.of("roles", "users", "staff", "room", "work_shift", "notification",
                        "room_staff", "shift_week_schedule", "shift_leave_preference", "shift_swap_request")) {
                    try (ResultSet rs = source.executeQuery("SHOW CREATE TABLE " + table)) {
                        rs.next();
                        sql.execute(rs.getString(2));
                    }
                }
                sql.execute("INSERT INTO roles(role_id,role_name) VALUES (2,'MANAGER'),(3,'DOCTOR'),(4,'NURSE')");
                for (int id = 1; id <= 5; id++) {
                    int role = id == 1 ? 2 : id <= 3 ? 3 : 4;
                    sql.execute("INSERT INTO users(user_id,username,password,full_name,email,role_id,status) VALUES ("
                            + id + ",'test" + id + "','unused','Test " + id + "','test" + id + "@example.test'," + role + ",'ACTIVE')");
                    sql.execute("INSERT INTO staff(id,user_id,staff_code) VALUES (" + (id + 10) + "," + id + ",'TEST-" + id + "')");
                }
                service.addShift(12, WEEK.plusDays(5), "AFTERNOON", 1, "");
                service.addShift(13, WEEK.plusDays(6), "NIGHT", 1, "");
                service.addShift(14, WEEK.plusDays(5), "NIGHT", 1, "");
                service.addShift(15, WEEK.plusDays(4), "NIGHT", 1, "");
                int doctorShift = onlyId(2, "myShifts");
                int nurseShift = onlyId(4, "myShifts");
                expectInvalid(() -> service.requestSwap(2, doctorShift, nurseShift, "Different roles"));
                verifySwap(2, 3);
                verifySwap(4, 5);
                for (String table : List.of("bed", "patient_assignment")) {
                    sql.execute("CREATE TABLE " + table + " LIKE `" + admin.getCatalog() + "`." + table);
                }
                verifyOfficeHours(sql);
                verifyRestrictedSwaps(sql);
                verifyWeekendRest();
                System.out.println("PASS: night and weekend swaps, blocked combinations, office hours and post-night rest");
            } finally {
                source.execute("DROP DATABASE " + SCHEMA);
            }
        }
    }

    private static void verifyWeekendRest() throws Exception {
        // The approved Saturday afternoon / Sunday night swap must transfer Monday rest.
        LocalDate monday = WEEK.plusWeeks(1);
        check("REST".equals(rows(2, monday, "officeDays").get(0).get("officeStatus")), "Sunday night lost Monday rest");
        check("ON_DUTY".equals(rows(3, monday, "officeDays").get(0).get("officeStatus")), "Day shift granted rest");
        check(morningStaff((List<?>) service.managerDashboard(monday).get("weekGrid"), 0).equals(List.of(13, 14, 15)),
                "Manager roster did not follow the approved Sunday night swap");

        LocalDate saturday = monday.plusDays(5);
        LocalDate sunday = saturday.plusDays(1);
        service.addShift(12, saturday, "NIGHT", 1, "");
        service.addShift(13, sunday, "MORNING", 1, "");
        service.addShift(13, sunday, "AFTERNOON", 1, "");
        int night = ((Number) rows(2, monday, "myShifts").get(0).get("id")).intValue();
        List<Map<String, Object>> shifts = rows(3, monday, "myShifts");
        int morning = ((Number) shifts.get(0).get("id")).intValue();
        int afternoon = ((Number) shifts.get(1).get("id")).intValue();
        List<Map<String, Object>> options = rows(2, monday, "peerShifts");
        check(options.size() == 1 && options.get(0).get("id").equals(morning), "Unsafe Sunday swap offered");
        expectInvalid(() -> service.requestSwap(2, night, afternoon, "Would work Sunday morning"));
        expectInvalid(() -> service.directSwap(afternoon, night, 1));
        service.requestSwap(2, night, morning, "Trade night for next morning");
        int swap = ((Number) rows(3, monday, "swaps").get(0).get("id")).intValue();
        service.respondPeerSwap(3, swap, true);
        check(rows(3, monday, "restMornings").isEmpty(), "Rest transferred before approval");
        service.reviewSwap(swap, true, 1);
        List<Map<String, Object>> previousOwnerRest = rows(2, monday, "restMornings");
        check(previousOwnerRest.size() == 1 && monday.toString().equals(previousOwnerRest.get(0).get("restDate").toString()),
                "Former night owner should retain only the preceding Sunday night's Monday rest");
        List<Map<String, Object>> rest = rows(3, monday, "restMornings");
        check(rest.size() == 1 && sunday.toString().equals(rest.get(0).get("restDate").toString()),
                "New night owner missing Sunday rest");
        check(morningStaff((List<?>) service.managerDashboard(monday).get("weekGrid"), 6).equals(List.of(12)),
                "Sunday morning should be covered by the former night owner");
        expectInvalid(() -> service.addShift(13, sunday, "MORNING", 1, ""));
    }

    private static void verifyOfficeHours(Statement sql) throws Exception {
        sql.execute("INSERT INTO room(id,room_code,name,room_type) VALUES "
                + "(1,'P101','Room 1','PATIENT_ROOM'),(2,'P102','Room 2','PATIENT_ROOM')");
        sql.execute("INSERT INTO room_staff(room_id,staff_id,staff_role,from_date) VALUES "
                + "(1,12,'DOCTOR','" + WEEK + "'),(2,12,'DOCTOR','" + WEEK + "')");
        service.addShift(12, WEEK.minusDays(1), "NIGHT", 1, "");
        service.addShift(14, WEEK.plusDays(2), "NIGHT", 1, "");
        service.addShift(14, WEEK.plusDays(1), "AFTERNOON", 1, "");
        sql.execute("UPDATE work_shift SET status='DONE' WHERE staff_id=12 AND shift_date='" + WEEK.minusDays(1) + "'");
        sql.execute("INSERT INTO shift_leave_preference(staff_id,leave_date,shift_type,reason,status) "
                + "VALUES (13,'" + WEEK + "','MORNING','Test','APPROVED')");

        List<Map<String, Object>> doctor = rows(2, "officeDays");
        check(doctor.size() == 5, "One office entry per weekday, even with multiple rooms");
        check("REST".equals(doctor.get(0).get("officeStatus")), "Sunday night grants Monday rest");
        check("ON_DUTY".equals(doctor.get(1).get("officeStatus")), "Rest lasted more than one morning");
        check("P101, P102".equals(doctor.get(1).get("roomCodes")), "Missing assigned rooms");
        check("LEAVE".equals(rows(3, "officeDays").get(0).get("officeStatus")), "Approved leave ignored");
        check("REST".equals(rows(4, "officeDays").get(3).get("officeStatus")), "Wednesday night grants Thursday rest");
        check("ON_DUTY".equals(rows(4, "officeDays").get(2).get("officeStatus")), "Afternoon mistaken for night");

        List<?> grid = (List<?>) service.managerDashboard(WEEK).get("weekGrid");
        check(morningStaff(grid, 0).equals(List.of(14, 15)), "Rest or leave shown on Monday");
        check(morningStaff(grid, 1).equals(List.of(12, 13, 14, 15)), "Incorrect Tuesday roster");
        check(morningStaff(grid, 3).equals(List.of(12, 13, 15)), "Resting nurse shown on Thursday");
        check(morningStaff(grid, 5).isEmpty() && morningStaff(grid, 6).isEmpty(), "Office roster on weekend");

        Map<String, Object> night = rows(4, "myShifts").stream()
                .filter(s -> "NIGHT".equals(s.get("shiftType"))).findFirst().orElseThrow();
        service.directSwap(((Number) night.get("id")).intValue(), onlyId(5, "myShifts"), 1);
        check("ON_DUTY".equals(rows(4, "officeDays").get(3).get("officeStatus")), "Previous owner still resting");
        check("REST".equals(rows(5, "officeDays").get(3).get("officeStatus")), "Rest did not transfer with night shift");
    }

    private static void verifyRestrictedSwaps(Statement sql) throws Exception {
        service.addShift(12, WEEK, "AFTERNOON", 1, "");
        service.addShift(13, WEEK.plusDays(1), "AFTERNOON", 1, "");
        service.addShift(12, WEEK.plusDays(2), "NIGHT", 1, "");
        int monday = shiftId(2, 0);
        int tuesday = shiftId(3, 1);
        int wednesdayNight = shiftId(2, 2);
        int saturday = shiftId(3, 5);
        expectInvalid(() -> service.requestSwap(2, monday, tuesday, "Weekday afternoons"));
        expectInvalid(() -> service.requestSwap(2, wednesdayNight, saturday, "Night and weekend daytime"));
        expectInvalid(() -> service.directSwap(saturday, wednesdayNight, 1));
        expectInvalid(() -> service.directSwap(monday, saturday, 1));
        check(onlyId(2, "mySwappableShifts") == shiftId(2, 6), "Incompatible first shift offered");
        check(onlyId(2, "peerShifts") == saturday, "Weekday afternoon offered as target");

        service.addShift(13, WEEK.plusDays(3), "NIGHT", 1, "");
        int thursdayNight = shiftId(3, 3);
        Map<String, Object> night = rows(2, "mySwappableShifts").stream()
                .filter(s -> s.get("id").equals(wednesdayNight)).findFirst().orElseThrow();
        check(String.valueOf(thursdayNight).equals(night.get("swapTargetIds")), "Mixed weekday night and weekend day");
        sql.execute("INSERT INTO shift_swap_request(id, requester_shift_id, target_shift_id, requester_staff_id, "
                + "target_staff_id, reason, status) VALUES (101," + monday + "," + tuesday + ",12,13,'Old request','PENDING_PEER')");
        expectInvalid(() -> service.respondPeerSwap(3, 101, true));
        sql.execute("UPDATE shift_swap_request SET status='PENDING_MANAGER' WHERE id=101");
        expectInvalid(() -> service.reviewSwap(101, true, 1));
        service.reviewSwap(101, false, 1);
    }

    private static int shiftId(int user, int day) throws Exception {
        return rows(user, "myShifts").stream()
                .filter(s -> WEEK.plusDays(day).toString().equals(s.get("shiftDate").toString()))
                .mapToInt(s -> ((Number) s.get("id")).intValue()).findFirst().orElseThrow();
    }

    private static List<Integer> morningStaff(List<?> grid, int day) {
        Map<?, ?> shifts = (Map<?, ?>) ((Map<?, ?>) grid.get(day)).get("shifts");
        Map<?, ?> morning = (Map<?, ?>) shifts.get("MORNING");
        List<Integer> staff = new java.util.ArrayList<>();
        for (Object item : (List<?>) morning.get("items")) {
            staff.add(((Number) ((Map<?, ?>) item).get("staffId")).intValue());
        }
        return staff;
    }

    private static void verifySwap(int requester, int peer) throws Exception {
        int mine = onlyId(requester, "mySwappableShifts");
        int theirs = onlyId(requester, "peerShifts");
        check(theirs == onlyId(peer, "myShifts"), "Incorrect peer");
        service.requestSwap(requester, mine, theirs, "Family appointment");
        int swap = onlyId(peer, "swaps");
        check(rows(requester, "mySwappableShifts").isEmpty(), "Pending shift offered twice");
        check(rows(requester, "peerShifts").isEmpty(), "Pending peer shift still available");
        expectInvalid(() -> service.requestSwap(requester, mine, theirs, "Duplicate"));
        expectInvalid(() -> service.respondPeerSwap(requester, swap, true));
        expectInvalid(() -> service.reviewSwap(swap, true, 1));
        service.respondPeerSwap(peer, swap, true);
        check(onlyId(requester, "myShifts") == mine, "Shift changed before approval");
        service.reviewSwap(swap, true, 1);
        check(onlyId(requester, "myShifts") == theirs && onlyId(peer, "myShifts") == mine, "Owners did not swap");
        expectInvalid(() -> service.reviewSwap(swap, true, 1));
    }

    private static List<Map<String, Object>> rows(int user, String key) throws Exception {
        return rows(user, WEEK, key);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> rows(int user, LocalDate week, String key) throws Exception {
        return (List<Map<String, Object>>) service.staffPortal(user, week).get(key);
    }

    private static int onlyId(int user, String key) throws Exception {
        List<Map<String, Object>> rows = rows(user, key);
        check(rows.size() == 1, "Expected one row for " + key);
        return ((Number) rows.get(0).get("id")).intValue();
    }

    private interface Action { void run() throws Exception; }

    private static void expectInvalid(Action action) throws Exception {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected invalid swap to be rejected");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
