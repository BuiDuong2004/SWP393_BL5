package service;

import common.NewsImageStorage;
import common.NewsImageStorage.StoredImage;
import dao.NewsDAO;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;

/** Nghiệp vụ tạo bài tin và gửi lại bài đã bị từ chối. */
public class NewsService {
    private final NewsDAO newsDAO;

    public NewsService() {
        this(new NewsDAO());
    }

    public NewsService(NewsDAO newsDAO) {
        this.newsDAO = newsDAO;
    }

    /** Lấy bài viết và số liệu để JSP hiển thị; tìm kiếm, lọc và phân trang chạy ở trình duyệt. */
    public Map<String, Object> authorDashboard(int authorId) throws SQLException, ClassNotFoundException {
        Map<String, Integer> counts = newsDAO.statusCountsForAuthor(authorId);
        List<Map<String, Object>> posts = newsDAO.findForAuthor(authorId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("myPosts", posts);
        result.put("totalPostCount", posts.size());
        result.put("pendingCount", counts.get("PENDING"));
        result.put("publishedCount", counts.get("PUBLISHED"));
        result.put("rejectedCount", counts.get("REJECTED"));
        return result;
    }

    public boolean submit(int authorId, String action, String rawPostId,
            String rawTitle, String rawSummary, String rawContent, Part image)
            throws SQLException, ClassNotFoundException {
        String title = clean(rawTitle);
        String summary = clean(rawSummary);
        String content = clean(rawContent);
        validateText(title, summary, content);
        action = action == null ? "" : action.trim().toLowerCase(Locale.ROOT);

        if (!"create".equals(action) && !"resubmit".equals(action)) {
            throw new IllegalArgumentException("Thao tác gửi bài không hợp lệ.");
        }
        int postId = 0;
        if ("resubmit".equals(action)) {
            try { postId = Integer.parseInt(rawPostId); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Không tìm thấy bài viết cần gửi lại."); }
            if (postId < 1) throw new IllegalArgumentException("Không tìm thấy bài viết cần gửi lại.");
        }

        StoredImage storedImage;
        try {
            storedImage = image == null || image.getSize() < 1 ? null : NewsImageStorage.save(image);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new IllegalArgumentException("Không lưu được ảnh. Kiểm tra kết nối Drive và thử lại.", ex);
        }

        if ("create".equals(action) && storedImage == null) {
            throw new IllegalArgumentException("Vui lòng chọn ảnh bìa bài viết.");
        }

        try {
            if ("create".equals(action)) {
                int createdId = newsDAO.create(authorId, title, summary, content,
                        storedImage.getKey(), storedImage.getContentType(), storedImage.getOriginalFilename());
                if (createdId < 1) throw new SQLException("News insert did not return an id");
                return true;
            }

            String oldImageKey = newsDAO.imageKeyForAuthor(postId, authorId);
            if (oldImageKey == null) {
                if (storedImage != null) NewsImageStorage.delete(storedImage.getKey());
                throw new IllegalArgumentException("Bài viết không còn ở trạng thái có thể gửi lại.");
            }
            boolean updated = newsDAO.resubmitRejected(postId, authorId, title, summary, content,
                    storedImage == null ? null : storedImage.getKey(),
                    storedImage == null ? null : storedImage.getContentType(),
                    storedImage == null ? null : storedImage.getOriginalFilename());
            if (!updated) {
                if (storedImage != null) NewsImageStorage.delete(storedImage.getKey());
                throw new IllegalArgumentException("Bài viết đã được xử lý trước đó.");
            }
            if (storedImage != null) NewsImageStorage.delete(oldImageKey);
            return false;
        } catch (SQLException | ClassNotFoundException ex) {
            if (storedImage != null) NewsImageStorage.delete(storedImage.getKey());
            throw ex;
        }
    }

    private static void validateText(String title, String summary, String content) {
        if (title.isEmpty()) throw new IllegalArgumentException("Vui lòng nhập tiêu đề bài viết.");
        if (title.length() > 180) throw new IllegalArgumentException("Tiêu đề không được vượt quá 180 ký tự.");
        if (summary.isEmpty()) throw new IllegalArgumentException("Vui lòng nhập phần tóm tắt.");
        if (summary.length() > 500) throw new IllegalArgumentException("Tóm tắt không được vượt quá 500 ký tự.");
        if (content.isEmpty()) throw new IllegalArgumentException("Vui lòng nhập nội dung bài viết.");
        if (content.length() > 12000) throw new IllegalArgumentException("Nội dung không được vượt quá 12.000 ký tự.");
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

}
