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
                    if (id != 1) service.addShift(id + 10, WEEK.plusDays(id % 2), "AFTERNOON", 1, "");
                }
                int doctorShift = onlyId(2, "myShifts");
                int nurseShift = onlyId(4, "myShifts");
                expectInvalid(() -> service.requestSwap(2, doctorShift, nurseShift, "Different roles"));
                verifySwap(2, 3);
                verifySwap(4, 5);
                System.out.println("PASS: doctor and nurse schedules, same-role swaps and approval rules");
            } finally {
                source.execute("DROP DATABASE " + SCHEMA);
            }
        }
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

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> rows(int user, String key) throws Exception {
        return (List<Map<String, Object>>) service.staffPortal(user, WEEK).get(key);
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
