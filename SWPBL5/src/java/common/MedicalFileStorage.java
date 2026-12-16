package common;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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
        Files.createDirectories(UPLOAD_DIR);
        Path docPath = UPLOAD_DIR.resolve("req_" + requestId + ".docx");
        Path metaPath = UPLOAD_DIR.resolve("req_" + requestId + ".meta");
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, docPath, StandardCopyOption.REPLACE_EXISTING);
        }
        Files.writeString(metaPath, extractSafeFilename(part.getSubmittedFileName()), StandardCharsets.UTF_8);
    }

    public static boolean hasDocx(int requestId) {
        return Files.isRegularFile(UPLOAD_DIR.resolve("req_" + requestId + ".docx"));
    }

    public static Path findDocx(int requestId) {
        Path p = UPLOAD_DIR.resolve("req_" + requestId + ".docx");
        return Files.isRegularFile(p) ? p : null;
    }






    public static String getOriginalFilename(int requestId) {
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

    private static String extractSafeFilename(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "ho-so.docx";
        }
        String name = Paths.get(raw.trim()).getFileName().toString();
        return name.replaceAll("[\\r\\n\"\\\\/]+", "_");
    }
}
