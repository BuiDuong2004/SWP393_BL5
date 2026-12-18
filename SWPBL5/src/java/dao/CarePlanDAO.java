package dao;

import common.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.CarePlan;

public class CarePlanDAO {
    public List<Map<String, Object>> findRoomsForDoctor(int staffId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT DISTINCT r.id, r.room_code AS roomCode, r.name AS roomName, r.floor_no AS floorNo "
                + "FROM patient_assignment doctor_pa JOIN patient p ON p.id=doctor_pa.patient_id "
                + "JOIN patient_assignment bed_pa ON bed_pa.patient_id=p.id AND bed_pa.assign_type='BED' AND bed_pa.to_date IS NULL "
                + "JOIN bed b ON b.id=bed_pa.bed_id JOIN room r ON r.id=b.room_id "
                + "WHERE doctor_pa.staff_id=? AND doctor_pa.assign_type='DOCTOR' AND doctor_pa.from_date<=CURRENT_DATE "
                + "AND (doctor_pa.to_date IS NULL OR doctor_pa.to_date>=CURRENT_DATE) AND p.admission_status='ADMITTED' "
                + "ORDER BY r.floor_no, r.room_code";
        return queryMaps(sql, staffId);
    }

    public List<Map<String, Object>> findPatientsForDoctor(int staffId, int roomId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT DISTINCT p.id, p.patient_code AS patientCode, p.full_name AS patientName, "
                + "p.date_of_birth AS dateOfBirth, p.gender, p.cognitive_level AS cognitiveLevel, p.fall_risk AS fallRisk, "
                + "p.wandering_risk AS wanderingRisk, r.id AS roomId, r.room_code AS roomCode, r.name AS roomName, b.bed_number AS bedNumber "
                + "FROM patient_assignment doctor_pa JOIN patient p ON p.id=doctor_pa.patient_id "
                + "JOIN patient_assignment bed_pa ON bed_pa.patient_id=p.id AND bed_pa.assign_type='BED' AND bed_pa.to_date IS NULL "
                + "JOIN bed b ON b.id=bed_pa.bed_id JOIN room r ON r.id=b.room_id "
                + "WHERE doctor_pa.staff_id=? AND doctor_pa.assign_type='DOCTOR' AND doctor_pa.from_date<=CURRENT_DATE "
                + "AND (doctor_pa.to_date IS NULL OR doctor_pa.to_date>=CURRENT_DATE) AND p.admission_status='ADMITTED' "
                + "AND (?=0 OR r.id=?) ORDER BY r.room_code, b.bed_number, p.full_name";
        return queryMaps(sql, staffId, roomId, roomId);
    }

    public List<CarePlan> findPlans(int patientId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT cp.*, u.full_name AS doctor_name FROM care_plan cp "
                + "JOIN staff s ON s.id=cp.doctor_staff_id JOIN users u ON u.user_id=s.user_id "
                + "WHERE cp.patient_id=? ORDER BY cp.created_at DESC, cp.id DESC";
        List<CarePlan> plans = new ArrayList<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CarePlan p = new CarePlan();
                    p.setId(rs.getInt("id")); p.setPatientId(patientId); p.setDoctorId(rs.getInt("doctor_staff_id"));
                    p.setDoctorName(rs.getString("doctor_name")); p.setDescription(rs.getString("description"));
                    p.setCreatedAt(rs.getTimestamp("created_at")); plans.add(p);
                }
            }
        }
        return plans;
    }

    public boolean isAssignedDoctor(Connection c, int staffId, int patientId) throws SQLException {
        String sql = "SELECT 1 FROM patient_assignment pa JOIN patient p ON p.id=pa.patient_id "
                + "WHERE pa.staff_id=? AND pa.patient_id=? AND pa.assign_type='DOCTOR' AND pa.from_date<=CURRENT_DATE "
                + "AND (pa.to_date IS NULL OR pa.to_date>=CURRENT_DATE) AND p.admission_status='ADMITTED' LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, staffId); ps.setInt(2, patientId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public void insert(Connection c, int patientId, int staffId, String description) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO care_plan(patient_id, doctor_staff_id, description) VALUES (?, ?, ?)")) {
            ps.setInt(1, patientId); ps.setInt(2, staffId); ps.setString(3, description); ps.executeUpdate();
        }
    }

    private List<Map<String, Object>> queryMaps(String sql, Object... values) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
                    rows.add(row);
                }
            }
        }
        return rows;
    }
}
