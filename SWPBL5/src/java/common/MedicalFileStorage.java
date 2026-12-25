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

    /** Dữ liệu file .docx đã đọc sẵn và kiểm tra hợp lệ theo Mẫu 03. */
    public static final class ValidatedDocx {
        private final byte[] bytes;
        private final String originalFilename;
        private final Map<String, String> parsedFields;

        private ValidatedDocx(byte[] bytes, String originalFilename, Map<String, String> parsedFields) {
            this.bytes = bytes;
            this.originalFilename = originalFilename;
            this.parsedFields = parsedFields;
        }

        public byte[] getBytes() {
            return bytes;
        }

        public String getOriginalFilename() {
            return originalFilename;
        }

        public Map<String, String> getParsedFields() {
            return parsedFields;
        }
    }

    /** Ảnh chụp bản .docx cũ trước khi ghi đè để có thể khôi phục nếu commit DB thất bại. */
    public static final class DocxBackup {
        private final byte[] bytes;
        private final String originalFilename;

        private DocxBackup(byte[] bytes, String originalFilename) {
            this.bytes = bytes;
            this.originalFilename = originalFilename;
        }

        public boolean hasFile() {
            return bytes != null && bytes.length > 0;
        }
    }

    /** Đọc một lần và kiểm tra hợp lệ file .docx; trả về null nếu không có file. */
    public static ValidatedDocx readAndValidateDocx(Part part) throws IOException {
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
        byte[] data;
        try (InputStream in = part.getInputStream()) {
            data = in.readNBytes((int) MAX_PDF_BYTES + 1);
        }
        if (data.length < 1 || data.length > MAX_PDF_BYTES) {
            throw new IllegalArgumentException("File bệnh án không được vượt quá 10MB.");
        }
        Map<String, String> parsed = ExamFormParser.parse(new java.io.ByteArrayInputStream(data));
        return new ValidatedDocx(data, name, parsed);
    }

    /** Trả về null nếu không có file. File lỗi thì ném IllegalArgumentException với message hiện cho người dùng. */
    public static Map<String, String> validateDocxPart(Part part) throws IOException {
        ValidatedDocx validated = readAndValidateDocx(part);
        return validated == null ? null : validated.getParsedFields();
    }

    public static void saveDocxBytes(int requestId, ValidatedDocx docx) throws IOException {
        if (docx == null) {
            return;
        }
        GoogleDriveSyncStorage.put(objectKey(requestId), docx.getBytes(),
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                docx.getOriginalFilename());
    }

    public static DocxBackup snapshotDocx(int requestId) throws IOException {
        byte[] existing = GoogleDriveSyncStorage.get(objectKey(requestId));
        if (existing == null) {
            return new DocxBackup(null, null);
        }
        return new DocxBackup(existing, GoogleDriveSyncStorage.originalFilename(objectKey(requestId)));
    }

    public static void restoreDocx(int requestId, DocxBackup backup) {
        try {
            if (backup != null && backup.hasFile()) {
                GoogleDriveSyncStorage.put(objectKey(requestId), backup.bytes,
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        backup.originalFilename);
            } else {
                GoogleDriveSyncStorage.delete(objectKey(requestId));
            }
        } catch (IOException ignored) {
            // best-effort cleanup on rollback
        }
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
