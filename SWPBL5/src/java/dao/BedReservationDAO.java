package dao;

import common.DBContext;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.FamilyRequest;

/** Holds one real bed for each pending admission request. */
public class BedReservationDAO {

    @FunctionalInterface
    public interface TransactionPostAction {
        void run(Connection conn) throws SQLException, ClassNotFoundException, IOException;
    }

    public int createWithReservation(FamilyRequest request, FamilyRequestDAO requestDAO)
            throws SQLException, ClassNotFoundException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conn.setAutoCommit(false);
            try {
                Integer bedId = chooseAvailableBed(conn, request);
                if (bedId == null) throw noMatchingBed(request);
                if ("ADMISSION".equals(request.getRequestType())) {
                    PatientDAO.ensureIdCardAvailable(conn, request.getIdCardNo(), null, null);
                }
                int requestId = requestDAO.insert(conn, request);
                if (requestId <= 0) throw new SQLException("Không tạo được yêu cầu tiếp nhận.");
                hold(conn, requestId, bedId);
                conn.commit();
                return requestId;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public void updateWithReservation(FamilyRequest request, FamilyRequestDAO requestDAO)
            throws SQLException, ClassNotFoundException {
        try {
            updateWithReservation(request, requestDAO, null);
        } catch (IOException ex) {
            throw new IllegalStateException("Lỗi xử lý tệp đính kèm.", ex);
        }
    }

    public void updateWithReservation(FamilyRequest request, FamilyRequestDAO requestDAO,
            TransactionPostAction beforeCommit)
            throws SQLException, ClassNotFoundException, IOException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT family_user_id, status, request_type FROM family_request WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, request.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || rs.getInt("family_user_id") != request.getFamilyUserId()
                                || !"SUBMITTED".equals(rs.getString("status"))
                                || !"ADMISSION".equals(rs.getString("request_type"))) {
                            throw new IllegalStateException("Chỉ có thể sửa đăng ký tiếp nhận đang chờ xử lý.");
                        }
                    }
                }
                Integer currentBedId = findReservedBedId(conn, request.getId());
                if (currentBedId != null) {
                    if (!reservedBedMatches(conn, currentBedId, request)) {
                        Integer nextBedId = chooseAvailableBed(conn, request);
                        if (nextBedId == null) throw noMatchingBed(request);
                        try (PreparedStatement ps = conn.prepareStatement(
                                "UPDATE bed_reservation SET bed_id = ? WHERE family_request_id = ?")) {
                            ps.setInt(1, nextBedId);
                            ps.setInt(2, request.getId());
                            ps.executeUpdate();
                        }
                        setBedStatus(conn, nextBedId, "OCCUPIED");
                        setBedStatus(conn, currentBedId, "AVAILABLE");
                    }
                } else {
                    Integer bedId = chooseAvailableBed(conn, request);
                    if (bedId == null) throw noMatchingBed(request);
                    hold(conn, request.getId(), bedId);
                }
                if ("ADMISSION".equals(request.getRequestType())) {
                    PatientDAO.ensureIdCardAvailable(conn, request.getIdCardNo(), null, request.getId());
                }
                if (!requestDAO.updateByFamily(conn, request)) {
                    throw new IllegalStateException("Không thể cập nhật yêu cầu ở trạng thái hiện tại.");
                }
                if (beforeCommit != null) {
                    beforeCommit.run(conn);
                }
                conn.commit();
            } catch (SQLException | IOException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    /** Caller owns the transaction and has already locked the family request. */
    public static Integer findReservedBedId(Connection conn, int requestId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT bed_id FROM bed_reservation WHERE family_request_id = ? FOR UPDATE")) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    /** Releases an unadmitted request's hold within the caller's transaction. */
    public static void release(Connection conn, int requestId) throws SQLException {
        Integer bedId = findReservedBedId(conn, requestId);
        if (bedId == null) return;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id FROM patient_assignment WHERE bed_id = ? AND assign_type = 'BED' AND to_date IS NULL")) {
            ps.setInt(1, bedId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) throw new IllegalStateException("Giường giữ chỗ đã có bệnh nhân; cần kiểm tra dữ liệu.");
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM bed_reservation WHERE family_request_id = ?")) {
            ps.setInt(1, requestId);
            ps.executeUpdate();
        }
        setBedStatus(conn, bedId, "AVAILABLE");
    }

    /** Removes only the hold after it has become an admitted patient's bed. */
    public static void complete(Connection conn, int requestId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM bed_reservation WHERE family_request_id = ?")) {
            ps.setInt(1, requestId);
            ps.executeUpdate();
        }
    }

    /** Selects a bed under row locks; a selected room type is a strict match. */
    public static Integer chooseAvailableBed(Connection conn, FamilyRequest request) throws SQLException {
        String sql = "SELECT b.id, r.capacity FROM bed b JOIN room r ON r.id = b.room_id "
                + "WHERE b.status = 'AVAILABLE' AND r.status = 'ACTIVE' "
                + "AND r.room_type = 'PATIENT_ROOM' "
                + "AND NOT EXISTS (SELECT 1 FROM patient_assignment pa "
                + " WHERE pa.bed_id = b.id AND pa.assign_type = 'BED' AND pa.to_date IS NULL) "
                + "ORDER BY r.floor_no, r.room_code, b.bed_number, b.id FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (request.getRoomPreference() == null
                        || request.matchesRoomPreference(rs.getInt("capacity"))) {
                    return rs.getInt("id");
                }
            }
        }
        return null;
    }

    private static boolean reservedBedMatches(Connection conn, int bedId, FamilyRequest request)
            throws SQLException {
        if (request.getRoomPreference() == null) return true;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT r.capacity FROM bed b JOIN room r ON r.id = b.room_id WHERE b.id = ? FOR UPDATE")) {
            ps.setInt(1, bedId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && request.matchesRoomPreference(rs.getInt(1));
            }
        }
    }

    private static IllegalStateException noMatchingBed(FamilyRequest request) {
        return new IllegalStateException(request.getRoomPreference() == null
                ? "Hiện không còn giường trống để giữ chỗ."
                : "Hiện không còn giường trống đúng nhu cầu phòng đã chọn. Vui lòng chọn loại phòng khác.");
    }

    private static void hold(Connection conn, int requestId, int bedId) throws SQLException {
        setBedStatus(conn, bedId, "OCCUPIED");
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO bed_reservation(family_request_id, bed_id) VALUES (?, ?)")) {
            ps.setInt(1, requestId);
            ps.setInt(2, bedId);
            ps.executeUpdate();
        }
    }

    private static void setBedStatus(Connection conn, int bedId, String status) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE bed SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, bedId);
            if (ps.executeUpdate() != 1) throw new SQLException("Không cập nhật được trạng thái giường.");
        }
    }
}
