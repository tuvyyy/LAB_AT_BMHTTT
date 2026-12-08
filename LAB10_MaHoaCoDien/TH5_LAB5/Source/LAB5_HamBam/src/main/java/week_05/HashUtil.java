package week_05;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

/**
 * Hàm băm dùng chung: băm chuỗi UTF-8 hoặc băm tệp (đọc từng khối 8 KB nên tệp lớn vẫn chạy được).
 */
public final class HashUtil {

    private static final int BUFFER_SIZE = 8192;

    private HashUtil() {
    }

    /**
     * algorithm: "MD5", "SHA-1", "SHA-256", "SHA-512". Trả về chuỗi HEX chữ thường.
     * Không trim đầu vào vì khoảng trắng và ký tự xuống dòng cũng là dữ liệu cần băm.
     */
    public static String hashText(String text, String algorithm) throws Exception {
        if (text == null) {
            throw new IllegalArgumentException("Dữ liệu đầu vào không được null.");
        }
        MessageDigest md = MessageDigest.getInstance(algorithm);
        return toHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * Băm nội dung byte của tệp theo từng khối 8192 byte, không nạp toàn bộ tệp vào RAM.
     */
    public static String hashFile(Path file, String algorithm) throws Exception {
        if (file == null || !Files.exists(file)) {
            throw new IllegalArgumentException("Tệp không tồn tại: " + file);
        }
        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Đường dẫn không phải là tệp tin hợp lệ: " + file);
        }
        MessageDigest md = MessageDigest.getInstance(algorithm);
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int n;
            while ((n = in.read(buffer)) > 0) {
                md.update(buffer, 0, n);
            }
        }
        return toHex(md.digest());
    }

    public static String toHex(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) {
            sb.append(String.format("%02x", b & 0xFF));
        }
        return sb.toString();
    }
}
