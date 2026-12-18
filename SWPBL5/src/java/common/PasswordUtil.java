package common;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Băm và kiểm tra mật khẩu bằng PBKDF2-HMAC-SHA256.
 *
 * Giá trị lưu trong database có dạng:
 * pbkdf2_sha256$600000$<salt_Base64>$<hash_Base64>
 * Salt và số vòng được lưu cùng hash để lần đăng nhập sau có thể kiểm tra lại.
 */
public final class PasswordUtil {

    private static final String PREFIX = "pbkdf2_sha256";
    // Không phải SHA-256 thuần: PBKDF2 lặp hàm HMAC-SHA256 600.000 vòng.
    private static final int ITERATIONS = 600_000;
    // Đầu ra 256 bit = 32 byte. Base64 của nó dài 44 ký tự (có padding).
    private static final int KEY_BITS = 256;
    // Tạo salt ngẫu nhiên 16 byte cho mỗi mật khẩu.
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hash(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Mật khẩu không được để trống.");
        }

        // Salt khác nhau giúp cùng một mật khẩu vẫn tạo ra các hash khác nhau.
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);

        // Tính kết quả PBKDF2 từ mật khẩu, salt và số vòng đã chọn.
        byte[] passwordHash = derive(value.toCharArray(), salt, ITERATIONS, KEY_BITS);

        // Đóng gói thuật toán + thông số + salt + hash để lưu trong một cột DB.
        String saltText = Base64.getEncoder().encodeToString(salt);
        String hashText = Base64.getEncoder().encodeToString(passwordHash);
        return PREFIX + "$" + ITERATIONS + "$" + saltText + "$" + hashText;
    }

    /** Tạo mật khẩu dùng một lần, có chữ hoa, chữ thường, số và ký tự đặc biệt. */
    public static String generateTemporaryPassword() {
        final String upper = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        final String lower = "abcdefghijkmnopqrstuvwxyz";
        final String digits = "23456789";
        final String symbols = "!@#$%*-_";
        final String all = upper + lower + digits + symbols;
        char[] password = new char[20];
        password[0] = upper.charAt(RANDOM.nextInt(upper.length()));
        password[1] = lower.charAt(RANDOM.nextInt(lower.length()));
        password[2] = digits.charAt(RANDOM.nextInt(digits.length()));
        password[3] = symbols.charAt(RANDOM.nextInt(symbols.length()));
        for (int i = 4; i < password.length; i++) {
            password[i] = all.charAt(RANDOM.nextInt(all.length()));
        }
        for (int i = password.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char temp = password[i];
            password[i] = password[j];
            password[j] = temp;
        }
        return new String(password);
    }

    /** Kiểm tra mật khẩu; hỗ trợ nâng cấp bản ghi cũ đang lưu dạng chữ thường. */
    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }

        // Tương thích dữ liệu cũ: mật khẩu dạng chữ thường sẽ được nâng cấp
        // thành PBKDF2 sau lần đăng nhập thành công (AuthService xử lý bước ghi mới).
        if (!stored.startsWith(PREFIX + "$")) {
            return MessageDigest.isEqual(password.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    stored.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }

        try {
            // Tách chuỗi DB thành: thuật toán, số vòng, salt và hash đã lưu.
            String[] parts = stored.split("\\$", -1);
            if (parts.length != 4 || !PREFIX.equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 10000 || iterations > 2000000) {
                return false;
            }

            byte[] savedSalt = Base64.getDecoder().decode(parts[2]);
            byte[] savedHash = Base64.getDecoder().decode(parts[3]);

            // Băm mật khẩu người dùng vừa nhập với đúng salt/số vòng của bản lưu.
            byte[] enteredPasswordHash = derive(password.toCharArray(), savedSalt,
                    iterations, savedHash.length * 8);

            // So sánh hai kết quả; không giải ngược hash để lấy mật khẩu gốc.
            return MessageDigest.isEqual(savedHash, enteredPasswordHash);
        } catch (IllegalArgumentException ex) {
            // Chuỗi DB bị sai định dạng hoặc không phải Base64 hợp lệ.
            return false;
        }
    }

    public static boolean needsUpgrade(String stored) {
        if (stored == null || !stored.startsWith(PREFIX + "$")) {
            return true;
        }
        String[] parts = stored.split("\\$", -1);
        return parts.length != 4 || !String.valueOf(ITERATIONS).equals(parts[1]);
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations, int keyBits) {
        // PBEKeySpec nhận thông số của PBKDF2: mật khẩu, salt, số vòng, độ dài kết quả.
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyBits);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("PBKDF2 is unavailable", ex);
        } finally {
            // Xóa dữ liệu mật khẩu khỏi vùng nhớ tạm sau khi tính xong.
            spec.clearPassword();
            java.util.Arrays.fill(password, '\0');
        }
    }

}
