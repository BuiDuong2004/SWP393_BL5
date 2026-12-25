import common.DBContext;
import dao.FacilityDAO;
import service.FacilityService;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

/** Runs against a unique, temporary schema; never inserts fixtures into dementia_care. */
public class FacilityIntegrationTest {
    private static final FacilityDAO dao = new FacilityDAO();
    private static String schema;
    private static int checks;
    private static FacilityService service;

    @FunctionalInterface private interface Action { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        schema = "swpbl5_facility_test_" + UUID.randomUUID().toString().replace("-", "");
        try (Connection admin = DBContext.getConnection()) {
            String source = admin.getCatalog();
            if (!schema.matches("swpbl5_facility_test_[a-f0-9]{32}") || schema.equals(source)) throw new AssertionError("Unsafe test schema");
            dao.update(admin, "CREATE DATABASE `" + schema + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            try {
                for (String table : new String[]{"roles", "users", "staff", "patient", "room", "bed", "patient_assignment",
                        "family_request", "bed_reservation"}) {
                    String ddl;
                    admin.setCatalog(source);
                    try (Statement s = admin.createStatement(); ResultSet rs = s.executeQuery("SHOW CREATE TABLE `" + table + "`")) {
                        rs.next(); ddl = rs.getString(2);
                    }
                    admin.setCatalog(schema);
                    dao.update(admin, ddl);
                }
                service = new FacilityService(FacilityIntegrationTest::connect);
                fixtures();
                businessRules();
                concurrency();
                System.out.println("PASS: " + checks + " integration checks, including concurrent assignments and capacity limits.");
            } finally {
                admin.setCatalog(source);
                dao.update(admin, "DROP DATABASE `" + schema + "`");
            }
        }
    }

    private static Connection connect() throws SQLException, ClassNotFoundException {
        Connection c = DBContext.getConnection();
        c.setCatalog(schema);
        return c;
    }

    private static void fixtures() throws Exception {
        try (Connection c = connect()) {
            dao.update(c, "INSERT INTO roles(role_id, role_name) VALUES(1,'ADMIN'),(2,'MANAGER'),(6,'FAMILY')");
            dao.update(c, "INSERT INTO users(user_id,username,password,full_name,email,role_id,status) VALUES "
                    + "(1,'manager','test','Test Manager','manager@test.invalid',2,'ACTIVE'),"
                    + "(2,'family','test','Test Family','family@test.invalid',6,'ACTIVE'),"
                    + "(3,'no-staff','test','No Staff','no-staff@test.invalid',2,'ACTIVE')");
            dao.update(c, "INSERT INTO staff(id,user_id,staff_code) VALUES(1,1,'TEST-MANAGER')");
            for (int i = 1; i <= 12; i++) {
                dao.update(c, "INSERT INTO patient(id,patient_code,full_name,date_of_birth,gender,cognitive_level,admission_status) "
                        + "VALUES(?,?,?,'1950-01-01','M','MILD',?)", i, "TEST-P" + i, "Test Patient " + i, i == 3 ? "DISCHARGED" : "ADMITTED");
            }
        }
    }

    private static void businessRules() throws Exception {
        service.saveRoom(0,"A","Phòng A","PATIENT_ROOM",1,2,"ACTIVE");
        service.saveRoom(0,"B","Phòng B","PATIENT_ROOM",2,2,"ACTIVE");
        service.saveRoom(0,"C","Phòng đóng","PATIENT_ROOM",null,2,"CLOSED");
        service.saveRoom(0,"D","Phòng bảo trì","PATIENT_ROOM",null,2,"MAINTENANCE");
        service.saveRoom(0,"OTHER","Phòng ăn","DINING",null,2,"ACTIVE");
        int a = room("A"), b = room("B"), closed = room("C"), maintenance = room("D");
        rejects(() -> service.saveRoom(0,"BAD"," ","PATIENT_ROOM",1,2,"ACTIVE"), "Blank room name");
        rejects(() -> service.saveRoom(0,"BAD","Bad","PATIENT_ROOM",1,0,"ACTIVE"), "Invalid capacity");
        rejects(() -> service.saveRoom(0,"A","Duplicate","PATIENT_ROOM",1,2,"ACTIVE"), "Duplicate room code");
        service.saveBed(0,a,"A1","AVAILABLE");
        service.saveBed(0,a,"A2","AVAILABLE");
        service.saveBed(0,b,"B1","AVAILABLE");
        service.saveBed(0,b,"B2","MAINTENANCE");
        service.saveBed(0,closed,"C1","AVAILABLE");
        service.saveBed(0,maintenance,"D1","AVAILABLE");
        int a1 = bed("A1"), a2 = bed("A2"), b1 = bed("B1"), b2 = bed("B2");
        rejects(() -> service.saveBed(0,a,"A3","AVAILABLE"), "Room capacity exceeded");
        rejects(() -> service.saveBed(0,room("OTHER"),"X","AVAILABLE"), "Beds in non-patient room");
        rejects(() -> service.saveBed(0,b,"B3","OCCUPIED"), "Manual occupied state");
        rejects(() -> service.saveRoom(a,"A","Phòng A","PATIENT_ROOM",1,1,"ACTIVE"), "Capacity below existing beds");
        rejects(() -> service.saveRoom(a,"A","Phòng A","DINING",1,2,"ACTIVE"), "Changing type with beds");
        rejects(() -> service.assign(3,a1,1,""), "Discharged patient");
        rejects(() -> service.assign(1,bed("C1"),1,""), "Closed room assignment");
        rejects(() -> service.assign(1,bed("D1"),1,""), "Maintenance room assignment");
        rejects(() -> service.assign(1,b2,1,""), "Maintenance bed assignment");
        rejects(() -> service.assign(1,a1,3,""), "Manager missing staff profile");
        rejects(() -> service.assign(1,a1,2,""), "Non-manager assignment");
        check(scalar("SELECT COUNT(*) AS n FROM patient_assignment") == 0, "Rejected operations rolled back");
        String originalNote = String.join("", Collections.nCopies(255, "a"));
        service.assign(1,a1,1,originalNote);
        int first = active(1);
        check("OCCUPIED".equals(value("SELECT status AS v FROM bed WHERE id = ?", a1)), "Assigned bed occupied");
        rejects(() -> service.assign(2,a1,1,""), "Two patients on same bed");
        rejects(() -> service.assign(1,a2,1,""), "Two beds for one patient");
        rejects(() -> service.saveBed(a1,a,"A1","MAINTENANCE"), "Occupied bed maintenance");
        rejects(() -> service.saveBed(a1,a,"A1","AVAILABLE"), "Manual release of occupied bed");
        rejects(() -> service.saveRoom(a,"A","Phòng A","PATIENT_ROOM",1,2,"CLOSED"), "Close occupied room");
        rejects(() -> service.saveRoom(a,"A","Phòng A","PATIENT_ROOM",1,2,"MAINTENANCE"), "Maintain occupied room");
        rejects(() -> service.transfer(first,a1,1,""), "Transfer to same bed");
        rejects(() -> service.transfer(first,b2,1,""), "Transfer to unavailable bed");
        check(active(1) == first && scalar("SELECT COUNT(*) AS n FROM patient_assignment") == 1, "Failed transfer retained current assignment");
        FacilityService brokenInsert = new FacilityService(() -> {
            Connection c = connect();
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        if ("prepareStatement".equals(method.getName()) && args[0].toString().startsWith("INSERT INTO patient_assignment")) {
                            throw new SQLException("Simulated failure after closing old stay");
                        }
                        try { return method.invoke(c, args); }
                        catch (java.lang.reflect.InvocationTargetException ex) { throw ex.getCause(); }
                    });
        });
        try { brokenInsert.transfer(first,b1,1,""); throw new AssertionError("Expected injected insert failure"); }
        catch (SQLException expected) { checks++; }
        check(active(1) == first && "OCCUPIED".equals(value("SELECT status AS v FROM bed WHERE id = ?",a1))
                && "AVAILABLE".equals(value("SELECT status AS v FROM bed WHERE id = ?",b1)), "Mid-transfer database failure rolls back old stay and both bed states");
        service.saveBed(a1,a,"A1-new","OCCUPIED");
        service.transfer(first,b1,1,"Theo yêu cầu chăm sóc");
        int second = active(1);
        check(first != second, "Transfer creates new assignment");
        check("AVAILABLE".equals(value("SELECT status AS v FROM bed WHERE id = ?", a1)), "Transfer freed old bed");
        check("OCCUPIED".equals(value("SELECT status AS v FROM bed WHERE id = ?", b1)), "Transfer occupied target bed");
        check(originalNote.equals(value("SELECT note AS v FROM patient_assignment WHERE id = ?", first)), "Transfer preserved complete original note");
        check(value("SELECT to_date AS v FROM patient_assignment WHERE id = ?", first) != null, "Old history retained and closed");
        rejects(() -> service.release(first,1), "Stale release after transfer");
        rejects(() -> service.transfer(first,a2,1,""), "Stale transfer");
        service.release(second,1);
        check(scalar("SELECT COUNT(*) AS n FROM patient_assignment WHERE patient_id = 1") == 2, "Release keeps both history rows");
        check(scalar("SELECT COUNT(*) AS n FROM patient_assignment WHERE patient_id = 1 AND to_date IS NULL") == 0, "Release ends current stay");
        check("AVAILABLE".equals(value("SELECT status AS v FROM bed WHERE id = ?", b1)), "Release freed bed");
        service.saveRoom(a,"A","Phòng A","PATIENT_ROOM",1,2,"MAINTENANCE");
        service.saveRoom(a,"A","Phòng A","PATIENT_ROOM",1,2,"ACTIVE");
        rejects(() -> service.release(second,1), "Repeated release");
        Map<String,Object> overview = service.overview(a,"AVAILABLE","Test Patient 1",1);
        check(((List<?>) overview.get("beds")).size() == 2, "Room and bed filters");
        check(((List<?>) overview.get("history")).size() == 1, "History patient and room filters");
        check(((Number) overview.get("availableCount")).intValue() == 3, "Overview excludes inactive rooms and maintenance beds");
        for (int i = 0; i < 51; i++) { service.assign(4,a2,1,""); service.release(active(4),1); }
        overview = service.overview(0,"","TEST-P4",1);
        check(((List<?>) overview.get("history")).size() == 50 && Boolean.TRUE.equals(overview.get("hasNext")), "History pagination first page");
        overview = service.overview(0,"","TEST-P4",2);
        check(((List<?>) overview.get("history")).size() == 1 && Boolean.FALSE.equals(overview.get("hasNext")), "History pagination second page");
    }

    private static void concurrency() throws Exception {
        int a = room("A"), b = room("B"), a2 = bed("A2"), b1 = bed("B1");
        check(race(() -> service.assign(5,a2,1,""), () -> service.assign(6,a2,1,"")) == 1, "Concurrent patients on same bed: one succeeds");
        check(scalar("SELECT COUNT(*) AS n FROM patient_assignment WHERE bed_id = ? AND to_date IS NULL",a2) == 1, "One active bed assignment after race");
        service.release(scalar("SELECT id AS n FROM patient_assignment WHERE bed_id = ? AND to_date IS NULL",a2),1);
        check(race(() -> service.assign(7,a2,1,""), () -> service.assign(7,b1,1,"")) == 1, "Concurrent beds for same patient: one succeeds");
        service.release(active(7),1);
        service.saveRoom(0,"RACE","Capacity race","PATIENT_ROOM",1,1,"ACTIVE");
        int raceRoom = room("RACE");
        check(race(() -> service.saveBed(0,raceRoom,"R1","AVAILABLE"), () -> service.saveBed(0,raceRoom,"R2","AVAILABLE")) == 1, "Concurrent bed creation respects capacity");
        check(scalar("SELECT COUNT(*) AS n FROM bed WHERE room_id = ?",raceRoom) == 1, "Capacity race leaves one bed");
        service.assign(8,a2,1,"");
        int assignment = active(8);
        check(race(() -> service.transfer(assignment,b1,1,""), () -> service.release(assignment,1)) == 1, "Transfer versus release: one succeeds");
        check(scalar("SELECT COUNT(*) AS n FROM patient_assignment WHERE patient_id = 8 AND to_date IS NULL") <= 1, "No duplicate current stays after transfer/release race");
        check(scalar("SELECT COUNT(*) AS n FROM bed b LEFT JOIN patient_assignment pa ON pa.bed_id = b.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL WHERE (b.status = 'OCCUPIED') <> (pa.id IS NOT NULL)") == 0, "All occupied states match active assignments");
    }

    private static int race(Action first, Action second) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Boolean>> results = new ArrayList<>();
            for (Action action : new Action[]{first, second}) results.add(pool.submit(() -> {
                start.await();
                try { action.run(); return true; } catch (IllegalArgumentException expected) { return false; }
            }));
            start.countDown();
            int successes = 0;
            for (Future<Boolean> result : results) if (result.get(20,TimeUnit.SECONDS)) successes++;
            return successes;
        } finally { pool.shutdownNow(); }
    }
    private static int room(String code) throws Exception { return scalar("SELECT id AS n FROM room WHERE room_code = ?",code); }
    private static int bed(String number) throws Exception { return scalar("SELECT id AS n FROM bed WHERE bed_number = ?",number); }
    private static int active(int patient) throws Exception { return scalar("SELECT id AS n FROM patient_assignment WHERE patient_id = ? AND to_date IS NULL",patient); }
    private static int scalar(String sql, Object... args) throws Exception {
        try (Connection c = connect()) { return ((Number)dao.query(c,sql,args).get(0).get("n")).intValue(); }
    }
    private static Object value(String sql, Object... args) throws Exception {
        try (Connection c = connect()) { return dao.query(c,sql,args).get(0).get("v"); }
    }
    private static void rejects(Action action, String message) throws Exception {
        try { action.run(); throw new AssertionError("Expected rejection: " + message); }
        catch (IllegalArgumentException expected) { checks++; }
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
}
