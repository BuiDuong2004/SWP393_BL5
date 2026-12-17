package common;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

/** Stores uploads in a local Google Drive for desktop sync folder. */
public final class GoogleDriveSyncStorage {
    private static final long MAX_DOWNLOAD_BYTES = 12L * 1024L * 1024L;

    private GoogleDriveSyncStorage() { }

    public static void put(String key, byte[] data, String contentType, String originalFilename) throws IOException {
        if (data == null || data.length == 0) throw new IOException("Không có dữ liệu tệp để lưu.");
        Path target = resolvePath(key);
        Files.createDirectories(target.getParent());
        Files.write(target, data, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);

        Properties metadata = new Properties();
        if (contentType != null) metadata.setProperty("contentType", contentType);
        if (originalFilename != null) metadata.setProperty("originalFilename", originalFilename);
        try (OutputStream out = Files.newOutputStream(metadataPath(target), StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            metadata.store(out, "DSCC file metadata");
        }
    }

    /** Returns null when the object does not exist in the synced folder. */
    public static byte[] get(String key) throws IOException {
        Path target = resolvePath(key);
        if (!Files.isRegularFile(target)) return null;
        long size = Files.size(target);
        if (size < 1 || size > MAX_DOWNLOAD_BYTES) throw new IOException("Tệp vượt giới hạn đọc.");
        return Files.readAllBytes(target);
    }

    public static boolean exists(String key) throws IOException {
        return Files.isRegularFile(resolvePath(key));
    }

    public static String originalFilename(String key) throws IOException {
        Path target = resolvePath(key);
        Path metadataPath = metadataPath(target);
        if (!Files.isRegularFile(metadataPath)) return null;
        Properties metadata = new Properties();
        try (java.io.InputStream in = Files.newInputStream(metadataPath)) { metadata.load(in); }
        return metadata.getProperty("originalFilename");
    }

    public static void delete(String key) throws IOException {
        Path target = resolvePath(key);
        Files.deleteIfExists(target);
        Files.deleteIfExists(metadataPath(target));
    }

    private static Path resolvePath(String key) throws IOException {
        if (key == null || !key.matches("[a-z0-9][a-z0-9/_-]{0,240}(\\.[a-z0-9]{1,8})?")) {
            throw new IOException("Google Drive storage key không hợp lệ.");
        }
        Path base = root();
        Path target = base.resolve(key.replace('/', java.io.File.separatorChar)).normalize();
        if (!target.startsWith(base)) throw new IOException("Đường dẫn tệp không hợp lệ.");
        return target;
    }

    private static Path root() throws IOException {
        String configured = System.getenv("DSCC_GOOGLE_DRIVE_DIR");
        if (configured == null || configured.trim().isEmpty()) {
            throw new IOException("Chưa cấu hình DSCC_GOOGLE_DRIVE_DIR trỏ tới thư mục Google Drive for desktop đang đồng bộ.");
        }
        return Paths.get(configured.trim()).toAbsolutePath().normalize();
    }

    private static Path metadataPath(Path file) { return file.resolveSibling(file.getFileName().toString() + ".dscc-meta"); }
}
