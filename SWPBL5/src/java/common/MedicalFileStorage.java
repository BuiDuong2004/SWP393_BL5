package common;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;

/**
 * Lưu trữ an toàn file bệnh án PDF (< 10MB) gắn với family_request theo requestId.
 */
public final class MedicalFileStorage {

    public static final long MAX_PDF_BYTES = 10L * 1024L * 1024L;
    private static final Path UPLOAD_DIR = resolveUploadDir();

    /** Ưu tiên cấu hình -Ddscc.upload.dir=... hoặc biến môi trường DSCC_UPLOAD_DIR; mặc định lưu trong thư mục của người dùng. */
    private static Path resolveUploadDir() {
        String cfg = System.getProperty("dscc.upload.dir");
        if (cfg == null || cfg.trim().isEmpty()) {
            cfg = System.getenv("DSCC_UPLOAD_DIR");
        }
        if (cfg != null && !cfg.trim().isEmpty()) {
            return Paths.get(cfg.trim(), "medical-records");
        }
        return Paths.get(System.getProperty("user.home"), "dscc-uploads", "medical-records");
    }

    private MedicalFileStorage() {
    }
    /** Trả về null nếu không có file. File lỗi thì ném IllegalArgumentException với message hiện cho người dùng. */
    public static Map<String, String> validateDocxPart(Part part) throws IOException {
        if (part == null || part.getSize() <= 0) {
            return null;
        }
        if (part.getSize() > MAX_PDF_BYTES) {
            throw new IllegalArgumentException("File bệnh án không được vượt quá 10MB.");
        }
        String name = extractSafeFilename(part.getSubmittedFileName());
        if (!name.toLowerCase(Locale.ROOT).endsWith(".docx")) {
            throw new ExamFormParser.ExamFormException(ExamFormParser.MSG_UNREADABLE);
        }
        try (InputStream in = part.getInputStream()) {
            return ExamFormParser.parse(in);
        }
    }

    public static void saveDocx(int requestId, Part part) throws IOException {
        if (part == null || part.getSize() <= 0) {
            return;
        }
        byte[] data;
        try (InputStream in = part.getInputStream()) { data = in.readNBytes((int) MAX_PDF_BYTES + 1); }
        if (data.length < 1 || data.length > MAX_PDF_BYTES) throw new IllegalArgumentException("File bệnh án không được vượt quá 10MB.");
        GoogleDriveSyncStorage.put(objectKey(requestId), data,
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                extractSafeFilename(part.getSubmittedFileName()));
    }

    public static boolean hasDocx(int requestId) {
        try {
            if (GoogleDriveSyncStorage.exists(objectKey(requestId))) return true;
            Path legacy = legacyPath(requestId);
            if (!Files.isRegularFile(legacy)) return false;
            GoogleDriveSyncStorage.put(objectKey(requestId), Files.readAllBytes(legacy),
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document", getLegacyFilename(requestId));
            Files.deleteIfExists(legacy);
            Files.deleteIfExists(UPLOAD_DIR.resolve("req_" + requestId + ".meta"));
            return true;
        } catch (IOException ex) { return false; }
    }

    public static void copyDocxTo(int requestId, OutputStream output) throws IOException {
        byte[] data = GoogleDriveSyncStorage.get(objectKey(requestId));
        if (data == null) {
            Path legacy = legacyPath(requestId);
            if (!Files.isRegularFile(legacy)) throw new IOException("Không tìm thấy hồ sơ trên cloud.");
            data = Files.readAllBytes(legacy);
            GoogleDriveSyncStorage.put(objectKey(requestId), data,
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document", getLegacyFilename(requestId));
            Files.deleteIfExists(legacy);
            Files.deleteIfExists(UPLOAD_DIR.resolve("req_" + requestId + ".meta"));
        }
        output.write(data);
    }






    public static String getOriginalFilename(int requestId) {
        try {
            String remote = GoogleDriveSyncStorage.originalFilename(objectKey(requestId));
            if (remote != null && !remote.isEmpty()) return remote;
        } catch (IOException ignored) { }
        return getLegacyFilename(requestId);
    }

    private static String getLegacyFilename(int requestId) {
        Path metaPath = UPLOAD_DIR.resolve("req_" + requestId + ".meta");
        if (Files.isRegularFile(metaPath)) {
            try {
                String name = Files.readString(metaPath, StandardCharsets.UTF_8).trim();
                if (!name.isEmpty()) {
                    return name;
                }
            } catch (IOException ignored) {
                // fallback below
            }
        }
        return "ho-so-benh-an-" + requestId + ".docx";
    }

    private static Path legacyPath(int requestId) { return UPLOAD_DIR.resolve("req_" + requestId + ".docx"); }
    private static String objectKey(int requestId) { return "medical-records/req_" + requestId + ".docx"; }

    private static String extractSafeFilename(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "ho-so.docx";
        }
        String name = Paths.get(raw.trim()).getFileName().toString();
        return name.replaceAll("[\\r\\n\"\\\\/]+", "_");
    }
}
