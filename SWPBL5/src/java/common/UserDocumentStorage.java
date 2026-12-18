package common;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;
import model.UserDocument;

/** Keeps uploaded identity documents outside the public web directory. */
public final class UserDocumentStorage {
    public static final long MAX_AVATAR_BYTES = 3L * 1024 * 1024;
    public static final long MAX_CERTIFICATE_BYTES = 10L * 1024 * 1024;
    private static final String KEY_PATTERN = "^(avatar|certificate)/[a-f0-9-]{36}\\.(jpg|jpeg|png|webp|pdf)$";

    private UserDocumentStorage() { }

    public static UserDocument save(Part part, String type) throws IOException {
        if (part == null || part.getSize() < 1) throw new IllegalArgumentException("Vui lòng chọn tệp tải lên.");
        boolean avatar = "AVATAR".equals(type);
        if (!avatar && !"CERTIFICATE".equals(type)) throw new IllegalArgumentException("Loại hồ sơ không hợp lệ.");
        long max = avatar ? MAX_AVATAR_BYTES : MAX_CERTIFICATE_BYTES;
        if (part.getSize() > max) throw new IllegalArgumentException(avatar
                ? "Ảnh đại diện tối đa 3 MB." : "Mỗi chứng chỉ tối đa 10 MB.");

        String original = safeName(part.getSubmittedFileName());
        String extension = extension(original);
        String contentType = detectType(part, extension, avatar);
        String folder = avatar ? "avatar" : "certificate";
        String key = folder + "/" + UUID.randomUUID().toString() + "." + extension;
        byte[] data;
        try (InputStream input = part.getInputStream()) { data = input.readNBytes((int) max + 1); }
        long actualSize = data.length;
        if (actualSize < 1 || actualSize > max) {
            throw new IllegalArgumentException("Kích thước tệp không hợp lệ.");
        }
        GoogleDriveSyncStorage.put(key, data, contentType, original);

        UserDocument document = new UserDocument();
        document.setDocumentType(type);
        document.setStorageKey(key);
        document.setOriginalFilename(original);
        document.setContentType(contentType);
        document.setFileSize(actualSize);
        return document;
    }

    public static void copyTo(String key, OutputStream output) throws IOException {
        if (key == null || !key.matches(KEY_PATTERN)) throw new IOException("Invalid private file key");
        byte[] data = GoogleDriveSyncStorage.get(key);
        if (data == null) {
            Path legacy = root().resolve(key).normalize();
            if (!legacy.startsWith(root()) || !Files.isRegularFile(legacy)) throw new IOException("Không tìm thấy tệp trên cloud.");
            data = Files.readAllBytes(legacy);
            GoogleDriveSyncStorage.put(key, data, Files.probeContentType(legacy), legacy.getFileName().toString());
            Files.deleteIfExists(legacy);
        }
        output.write(data);
    }

    public static void delete(String key) {
        if (key == null || !key.matches(KEY_PATTERN)) return;
        try { GoogleDriveSyncStorage.delete(key); } catch (IOException ignored) { }
        try { Files.deleteIfExists(root().resolve(key).normalize()); } catch (IOException ignored) { }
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
        if (name.isEmpty() || name.length() > 180) throw new IllegalArgumentException("Tên tệp không hợp lệ.");
        return name;
    }

    private static String extension(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) throw new IllegalArgumentException("Định dạng tệp không được hỗ trợ.");
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static String detectType(Part part, String extension, boolean avatar) throws IOException {
        byte[] header = new byte[12];
        int read;
        try (InputStream input = part.getInputStream()) { read = input.read(header); }
        boolean jpg = read >= 3 && (header[0] & 255) == 0xFF && (header[1] & 255) == 0xD8 && (header[2] & 255) == 0xFF;
        boolean png = read >= 8 && (header[0] & 255) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G'
                && header[4] == 13 && header[5] == 10 && header[6] == 26 && header[7] == 10;
        boolean webp = read >= 12 && ascii(header, 0, "RIFF") && ascii(header, 8, "WEBP");
        boolean pdf = read >= 5 && ascii(header, 0, "%PDF-");
        if (avatar) {
            if ("jpg".equals(extension) || "jpeg".equals(extension)) { if (jpg) return "image/jpeg"; }
            if ("png".equals(extension) && png) return "image/png";
            if ("webp".equals(extension) && webp) return "image/webp";
        } else {
            if ("pdf".equals(extension) && pdf) return "application/pdf";
            if (("jpg".equals(extension) || "jpeg".equals(extension)) && jpg) return "image/jpeg";
            if ("png".equals(extension) && png) return "image/png";
        }
        throw new IllegalArgumentException(avatar
                ? "Ảnh phải là JPG, PNG hoặc WEBP hợp lệ."
                : "Chứng chỉ phải là PDF, JPG hoặc PNG hợp lệ.");
    }

    private static boolean ascii(byte[] bytes, int offset, String text) {
        for (int i = 0; i < text.length(); i++) if (bytes[offset + i] != (byte) text.charAt(i)) return false;
        return true;
    }
}
