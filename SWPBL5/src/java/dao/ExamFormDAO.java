package dao;

import common.DBContext;
import common.ExamFields;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class ExamFormDAO {

    public void save(int requestId, String fileName, Map<String, String> values)
            throws SQLException, ClassNotFoundException {
        try (Connection c = DBContext.getConnection()) {
            c.setAutoCommit(false);
            try {
                save(c, requestId, fileName, values);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Lưu dữ liệu Mẫu 03 trong transaction hiện có của caller. */
    public void save(Connection c, int requestId, String fileName, Map<String, String> values)
            throws SQLException {
        StringBuilder cols = new StringBuilder("request_id, original_file_name");
        StringBuilder qs = new StringBuilder("?, ?");
        for (ExamFields.Field f : ExamFields.ALL) {
            cols.append(", ").append(f.getKey());
            qs.append(", ?");
        }
        try (PreparedStatement d = c.prepareStatement("DELETE FROM health_exam_form WHERE request_id = ?")) {
            d.setInt(1, requestId);
            d.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO health_exam_form (" + cols + ") VALUES (" + qs + ")")) {
            int i = 1;
            ps.setInt(i++, requestId);
            ps.setString(i++, fileName);
            for (ExamFields.Field f : ExamFields.ALL) {
                String v = values.get(f.getKey());
                if (f.isCheck()) {
                    ps.setInt(i++, "1".equals(v) ? 1 : 0);
                } else if (v == null || v.isEmpty()) {
                    ps.setNull(i++, Types.VARCHAR);
                } else {
                    ps.setString(i++, v);
                }
            }
            ps.executeUpdate();
        }
    }

    /** null nếu chưa có. Map gồm 28 key + original_file_name + uploaded_at. */
    public Map<String, String> findByRequestId(int requestId) throws SQLException, ClassNotFoundException {
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM health_exam_form WHERE request_id = ?")) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, String> m = new LinkedHashMap<>();
                for (ExamFields.Field f : ExamFields.ALL) {
                    m.put(f.getKey(), f.isCheck() ? String.valueOf(rs.getInt(f.getKey())) : rs.getString(f.getKey()));
                }
                m.put("original_file_name", rs.getString("original_file_name"));
                Timestamp t = rs.getTimestamp("uploaded_at");
                m.put("uploaded_at", t == null ? "" : t.toString().substring(0, 16));
                return m;
            }
        }
    }
    /** Sửa 1 trường. Trả về số dòng được cập nhật (0 nếu hồ sơ chưa có hoặc key không hợp lệ). */
    public int updateField(int requestId, String key, String value)
            throws SQLException, ClassNotFoundException {
        ExamFields.Field field = null;
        for (ExamFields.Field f : ExamFields.ALL) {
            if (f.getKey().equals(key)) {
                field = f;
            }
        }
        if (field == null) {
            return 0;
        }
        String sql = "UPDATE health_exam_form SET " + field.getKey() + " = ? WHERE request_id = ?";
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (field.isCheck()) {
                ps.setInt(1, "1".equals(value) ? 1 : 0);
            } else if (value == null || value.isEmpty()) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, value);
            }
            ps.setInt(2, requestId);
            return ps.executeUpdate();
        }
    }
}