package service;

import common.DBContext;
import dao.CarePlanDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import model.CarePlan;

public class CarePlanService {
    private final CarePlanDAO dao = new CarePlanDAO();

    public List<Map<String, Object>> rooms(int staffId) throws SQLException, ClassNotFoundException {
        requirePositive(staffId, "Tài khoản bác sĩ chưa được liên kết hồ sơ nhân viên.");
        return dao.findRoomsForDoctor(staffId);
    }

    public List<Map<String, Object>> patients(int staffId, int roomId) throws SQLException, ClassNotFoundException {
        requirePositive(staffId, "Tài khoản bác sĩ chưa được liên kết hồ sơ nhân viên.");
        if (roomId < 0) throw new IllegalArgumentException("Phòng không hợp lệ.");
        return dao.findPatientsForDoctor(staffId, roomId);
    }

    public List<CarePlan> plans(int patientId) throws SQLException, ClassNotFoundException {
        requirePositive(patientId, "Bệnh nhân không hợp lệ.");
        return dao.findPlans(patientId);
    }

    public void create(int staffId, int patientId, String description) throws SQLException, ClassNotFoundException {
        requirePositive(staffId, "Tài khoản bác sĩ chưa được liên kết hồ sơ nhân viên.");
        requirePositive(patientId, "Vui lòng chọn bệnh nhân.");
        String text = description == null ? "" : description.trim();
        if (text.isEmpty() || text.length() > 4000) throw new IllegalArgumentException("Mô tả kế hoạch phải có từ 1 đến 4000 ký tự.");
        try (Connection c = DBContext.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (!dao.isAssignedDoctor(c, staffId, patientId)) throw new IllegalArgumentException("Bạn không được phân công phụ trách bệnh nhân này.");
                dao.insert(c, patientId, staffId, text);
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                throw ex;
            }
        }
    }

    private static void requirePositive(int value, String message) {
        if (value <= 0) throw new IllegalArgumentException(message);
    }
}
