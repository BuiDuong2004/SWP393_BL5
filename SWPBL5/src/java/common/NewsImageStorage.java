package common;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

/** Stores staff-uploaded news photos outside the public web root. */
public final class NewsImageStorage {
    public static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L;
    private static final String KEY_PATTERN = "^news/[a-f0-9-]{36}\\.(jpg|jpeg|png|webp)$";

    private NewsImageStorage() { }

    public static StoredImage save(Part part) throws IOException {
        if (part == null || part.getSize() < 1) throw new IllegalArgumentException("Vui lòng chọn ảnh bài viết.");
        if (part.getSize() > MAX_IMAGE_BYTES) throw new IllegalArgumentException("Ảnh bài viết tối đa 5 MB.");
        String original = safeName(part.getSubmittedFileName());
        int dot = original.lastIndexOf('.');
        if (dot < 1 || dot == original.length() - 1) throw new IllegalArgumentException("Ảnh phải là JPG, PNG hoặc WEBP.");
        String ext = original.substring(dot + 1).toLowerCase(Locale.ROOT);
        String contentType = detect(part, ext);
        String key = "news/" + UUID.randomUUID().toString() + "." + ext;
        Path base = root();
        Path target = base.resolve(key).normalize();
        if (!target.startsWith(base)) throw new IllegalArgumentException("Đường dẫn ảnh không hợp lệ.");
        Files.createDirectories(target.getParent());
        try (InputStream in = part.getInputStream()) { Files.copy(in, target); }
        if (Files.size(target) < 1 || Files.size(target) > MAX_IMAGE_BYTES) {
            Files.deleteIfExists(target);
            throw new IllegalArgumentException("Kích thước ảnh không hợp lệ.");
        }
        return new StoredImage(key, contentType, original);
    }

    public static Path resolve(String key) throws IOException {
        if (key == null || !key.matches(KEY_PATTERN)) throw new IOException("Invalid news image key");
        Path base = root();
        Path file = base.resolve(key).normalize();
        return file.startsWith(base) && Files.isRegularFile(file) ? file : null;
    }

    public static void delete(String key) {
        try { Path file = resolve(key); if (file != null) Files.deleteIfExists(file); }
        catch (IOException ignored) { }
    }

    private static Path root() {
        String configured = System.getenv("DSCC_UPLOAD_DIR");
        Path base = configured == null || configured.trim().isEmpty()
                ? Paths.get(System.getProperty("user.home"), "dscc-private-uploads")
                : Paths.get(configured.trim());
        return base.toAbsolutePath().normalize();
    }

    private static String safeName(String raw) {
        String name = raw == null ? "" : raw.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("[\\r\\n\"\\\\/<>:]", "_").trim();
        if (name.isEmpty() || name.length() > 180) throw new IllegalArgumentException("Tên ảnh không hợp lệ.");
        return name;
    }

    private static String detect(Part part, String ext) throws IOException {
        byte[] h = new byte[12];
        int n;
        try (InputStream in = part.getInputStream()) { n = in.read(h); }
        boolean jpg = n >= 3 && (h[0] & 255) == 0xff && (h[1] & 255) == 0xd8 && (h[2] & 255) == 0xff;
        boolean png = n >= 8 && (h[0] & 255) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G'
                && h[4] == 13 && h[5] == 10 && h[6] == 26 && h[7] == 10;
        boolean webp = n >= 12 && ascii(h, 0, "RIFF") && ascii(h, 8, "WEBP");
        if (("jpg".equals(ext) || "jpeg".equals(ext)) && jpg) return "image/jpeg";
        if ("png".equals(ext) && png) return "image/png";
        if ("webp".equals(ext) && webp) return "image/webp";
        throw new IllegalArgumentException("Ảnh phải là tệp JPG, PNG hoặc WEBP hợp lệ.");
    }

    private static boolean ascii(byte[] bytes, int offset, String text) {
        for (int i = 0; i < text.length(); i++) if (bytes[offset + i] != (byte) text.charAt(i)) return false;
        return true;
    }

    public static final class StoredImage {
        private final String key;
        private final String contentType;
        private final String originalFilename;
        StoredImage(String key, String contentType, String originalFilename) {
            this.key = key; this.contentType = contentType; this.originalFilename = originalFilename;
        }
        public String getKey() { return key; }
        public String getContentType() { return contentType; }
        public String getOriginalFilename() { return originalFilename; }
    }
}
