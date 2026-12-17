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
        return query(BASE_SELECT + "WHERE n.author_user_id = ? ORDER BY n.created_at DESC, n.post_id DESC", authorId);
    }

    public Map<String, Integer> statusCountsForAuthor(int authorId) throws SQLException, ClassNotFoundException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("PENDING", 0);
        counts.put("PUBLISHED", 0);
        counts.put("REJECTED", 0);
        try (Connection c = DBContext.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT status, COUNT(*) AS total FROM news_posts WHERE author_user_id = ? GROUP BY status")) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) counts.put(rs.getString("status"), rs.getInt("total"));
            }
        }
        return counts;
    }

    public List<Map<String, Object>> findForManager(String status, String keyword, int limit, int offset)
            throws SQLException, ClassNotFoundException {
        String sql = BASE_SELECT + "WHERE (? = 'ALL' OR n.status = ?) "
                + "AND (? = '' OR n.title LIKE ? OR n.summary LIKE ? OR n.content LIKE ? OR u.full_name LIKE ?) "
                + "ORDER BY CASE n.status WHEN 'PENDING' THEN 0 ELSE 1 END, n.created_at DESC, n.post_id DESC LIMIT ? OFFSET ?";
        String term = keyword == null || keyword.isEmpty() ? "" : "%" + keyword + "%";
        return query(sql, status, status, keyword == null ? "" : keyword, term, term, term, term, limit, offset);
    }

    public int countForManager(String status, String keyword) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) AS total FROM news_posts n JOIN users u ON u.user_id = n.author_user_id "
                + "WHERE (? = 'ALL' OR n.status = ?) "
                + "AND (? = '' OR n.title LIKE ? OR n.summary LIKE ? OR n.content LIKE ? OR u.full_name LIKE ?)";
        String term = keyword == null || keyword.isEmpty() ? "" : "%" + keyword + "%";
        List<Map<String, Object>> rows = query(sql, status, status, keyword == null ? "" : keyword, term, term, term, term);
        return rows.isEmpty() ? 0 : ((Number) rows.get(0).get("total")).intValue();
    }

    public Map<String, Integer> statusCounts() throws SQLException, ClassNotFoundException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("PENDING", 0); counts.put("PUBLISHED", 0); counts.put("REJECTED", 0);
        try (Connection c = DBContext.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT status, COUNT(*) AS total FROM news_posts GROUP BY status");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) counts.put(rs.getString("status"), rs.getInt("total"));
        }
        return counts;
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

    /** Gỡ một bài đã xuất bản khỏi trang công khai; lưu lý do để tác giả biết cách chỉnh sửa. */
    public boolean unpublish(int postId, int reviewerId, String note)
            throws SQLException, ClassNotFoundException {
        String sql = "UPDATE news_posts SET status = 'REJECTED', reviewer_user_id = ?, review_note = ?, "
                + "reviewed_at = NOW(), published_at = NULL WHERE post_id = ? AND status = 'PUBLISHED'";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, reviewerId);
            ps.setString(2, note);
            ps.setInt(3, postId);
            return ps.executeUpdate() == 1;
        }
    }

    public String imageKeyForAuthor(int postId, int authorId) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> rows = query("SELECT image_storage_key AS imageKey FROM news_posts "
                + "WHERE post_id = ? AND author_user_id = ? AND status = 'REJECTED' LIMIT 1", postId, authorId);
        return rows.isEmpty() ? null : String.valueOf(rows.get(0).get("imageKey"));
    }

    public boolean resubmitRejected(int postId, int authorId, String title, String summary, String content,
            String imageKey, String imageType, String imageName) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE news_posts SET title = ?, summary = ?, content = ?, "
                + "image_storage_key = COALESCE(?, image_storage_key), "
                + "image_content_type = COALESCE(?, image_content_type), "
                + "image_original_filename = COALESCE(?, image_original_filename), created_at = NOW(), "
                + "status = 'PENDING', reviewer_user_id = NULL, review_note = NULL, reviewed_at = NULL, published_at = NULL "
                + "WHERE post_id = ? AND author_user_id = ? AND status = 'REJECTED'";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, title); ps.setString(2, summary); ps.setString(3, content);
            ps.setString(4, imageKey); ps.setString(5, imageType); ps.setString(6, imageName);
            ps.setInt(7, postId); ps.setInt(8, authorId);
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
