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

/**
 * Lưu trữ an toàn file bệnh án PDF (< 10MB) gắn với family_request theo requestId.
 */
public final class MedicalFileStorage {

    public static final long MAX_PDF_BYTES = 10L * 1024L * 1024L;
    private static final Path UPLOAD_DIR = Paths.get("D:", "SWPBL5", "uploads", "medical-records");

    private MedicalFileStorage() {
    }

    public static void validatePdfPart(Part part) throws IOException {
        if (part == null || part.getSize() <= 0) {
            return;
        }
        if (part.getSize() > MAX_PDF_BYTES) {
            throw new IllegalArgumentException("File bệnh án PDF không được vượt quá 10MB.");
        }
        String submitted = extractSafeFilename(part.getSubmittedFileName());
        if (!submitted.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException("Chỉ chấp nhận tệp định dạng PDF (.pdf).");
        }
        byte[] header = new byte[5];
        try (InputStream in = part.getInputStream()) {
            int read = in.read(header);
            if (read < 4 || header[0] != '%' || header[1] != 'P' || header[2] != 'D' || header[3] != 'F') {
                throw new IllegalArgumentException("Tệp tải lên không phải định dạng PDF hợp lệ.");
            }
        }
    }

    public static void savePdf(int requestId, Part part) throws IOException {
        if (part == null || part.getSize() <= 0) {
            return;
        }
        validatePdfPart(part);
        Files.createDirectories(UPLOAD_DIR);

        String originalName = extractSafeFilename(part.getSubmittedFileName());
        Path pdfPath = UPLOAD_DIR.resolve("req_" + requestId + ".pdf");
        Path metaPath = UPLOAD_DIR.resolve("req_" + requestId + ".meta");

        try (InputStream in = part.getInputStream()) {
            Files.copy(in, pdfPath, StandardCopyOption.REPLACE_EXISTING);
        }
        Files.writeString(metaPath, originalName, StandardCharsets.UTF_8);
    }

    public static boolean hasPdf(int requestId) {
        return Files.isRegularFile(UPLOAD_DIR.resolve("req_" + requestId + ".pdf"));
    }

    public static Path findPdf(int requestId) {
        Path pdfPath = UPLOAD_DIR.resolve("req_" + requestId + ".pdf");
        return Files.isRegularFile(pdfPath) ? pdfPath : null;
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
        return "ho-so-benh-an-" + requestId + ".pdf";
    }

    private static String extractSafeFilename(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "ho-so.pdf";
        }
        String name = Paths.get(raw.trim()).getFileName().toString();
        return name.replaceAll("[\\r\\n\"\\\\/]+", "_");
    }
}
