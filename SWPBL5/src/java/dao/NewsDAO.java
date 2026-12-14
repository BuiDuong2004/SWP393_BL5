package dao;

import common.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NewsDAO {
    private static final String BASE_SELECT = "SELECT n.post_id AS id, n.author_user_id AS authorId, "
            + "u.full_name AS authorName, n.title, n.summary, n.content, "
            + "n.image_storage_key AS imageKey, n.image_content_type AS imageContentType, "
            + "n.image_original_filename AS imageName, n.status, n.review_note AS reviewNote, "
            + "n.created_at AS createdAt, n.reviewed_at AS reviewedAt, n.published_at AS publishedAt "
            + "FROM news_posts n JOIN users u ON u.user_id = n.author_user_id ";

    public List<Map<String, Object>> latestPublished(int limit) throws SQLException, ClassNotFoundException {
        return query(BASE_SELECT + "WHERE n.status = 'PUBLISHED' ORDER BY n.published_at DESC, n.post_id DESC LIMIT ?", limit);
    }

    public Map<String, Object> publishedById(int id) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> rows = query(BASE_SELECT + "WHERE n.status = 'PUBLISHED' AND n.post_id = ? LIMIT 1", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<Map<String, Object>> findForAuthor(int authorId) throws SQLException, ClassNotFoundException {
        return query(BASE_SELECT + "WHERE n.author_user_id = ? ORDER BY n.created_at DESC LIMIT 100", authorId);
    }

    public List<Map<String, Object>> pending() throws SQLException, ClassNotFoundException {
        return query(BASE_SELECT + "WHERE n.status = 'PENDING' ORDER BY n.created_at ASC");
    }

    public Map<String, Object> findForImage(int id) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> rows = query("SELECT post_id AS id, author_user_id AS authorId, status, "
                + "image_storage_key AS imageKey, image_content_type AS imageContentType, "
                + "image_original_filename AS imageName FROM news_posts WHERE post_id = ? LIMIT 1", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public int pendingCount() throws SQLException, ClassNotFoundException {
        try (Connection c = DBContext.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM news_posts WHERE status = 'PENDING'");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int create(int authorId, String title, String summary, String content,
            String imageKey, String imageType, String imageName) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO news_posts (author_user_id, title, summary, content, image_storage_key, "
                + "image_content_type, image_original_filename) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBContext.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, authorId); ps.setString(2, title); ps.setString(3, summary); ps.setString(4, content);
            ps.setString(5, imageKey); ps.setString(6, imageType); ps.setString(7, imageName);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    public boolean review(int postId, int reviewerId, String decision, String note)
            throws SQLException, ClassNotFoundException {
        String next = "PUBLISHED".equals(decision) ? "PUBLISHED" : "REJECTED";
        String sql = "UPDATE news_posts SET status = ?, reviewer_user_id = ?, review_note = ?, reviewed_at = NOW(), "
                + "published_at = CASE WHEN ? = 'PUBLISHED' THEN NOW() ELSE NULL END "
                + "WHERE post_id = ? AND status = 'PENDING'";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, next); ps.setInt(2, reviewerId); ps.setString(3, note); ps.setString(4, next); ps.setInt(5, postId);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Map<String, Object>> query(String sql, Object... values) throws SQLException, ClassNotFoundException {
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = new ArrayList<>();
                int columns = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columns; i++) row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
                    rows.add(row);
                }
                return rows;
            }
        }
    }
}
