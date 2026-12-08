package week_05;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/**
 * Bài 5.3 - Kiểm tra toàn vẹn tệp bằng SHA-256.
 * Tệp băm "ten_tep.sha256" nằm cạnh tệp gốc, nội dung: "<64 ký tự hex>  ten_tep" (giống lệnh sha256sum).
 */
public final class FileHashUtil {

    private static final Pattern SHA256_HEX = Pattern.compile("^[0-9a-fA-F]{64}$");

    /** Kết quả lưu sidecar gồm đường dẫn tệp .sha256 và giá trị SHA-256 vừa tính. */
    public record SaveResult(Path sidecarPath, String sha256) {
    }

    /** Kết quả đối chiếu gồm giá trị SHA-256 vừa tính và trạng thái khớp (MATCH/MISMATCH). */
    public record VerifyResult(String actualSha256, boolean matched) {
    }

    private FileHashUtil() {
    }

    public static String sha256(Path file) throws Exception {
        return HashUtil.hashFile(file, "SHA-256");
    }

    /** Đường dẫn tệp .sha256 tương ứng. */
    public static Path sidecar(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Đường dẫn tệp không được null.");
        }
        return file.resolveSibling(file.getFileName() + ".sha256");
    }

    /** Tính SHA-256 đúng một lần và lưu tệp sidecar .sha256. */
    public static SaveResult saveHashWithDigest(Path file) throws Exception {
        String digest = sha256(file);
        Path side = sidecar(file);
        Files.writeString(side, digest + "  " + file.getFileName() + System.lineSeparator(), StandardCharsets.UTF_8);
        return new SaveResult(side, digest);
    }

    public static Path saveHash(Path file) throws Exception {
        return saveHashWithDigest(file).sidecarPath();
    }

    /**
     * Tính SHA-256 của tệp đúng một lần và đối chiếu với tệp sidecar .sha256.
     * Đảm bảo giá trị hash hiển thị trên giao diện chính là giá trị vừa dùng để kiểm tra.
     */
    public static VerifyResult verifyWithHash(Path file) throws Exception {
        if (file == null || !Files.exists(file)) {
            throw new IllegalArgumentException("Tệp không tồn tại: " + file);
        }
        Path side = sidecar(file);
        if (!Files.exists(side)) {
            throw new IllegalStateException("Chưa có tệp " + side.getFileName() + ". Hãy bấm Save Hash trước.");
        }
        String raw = Files.readString(side, StandardCharsets.UTF_8).trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Tệp sidecar " + side.getFileName() + " đang rỗng.");
        }
        String saved = raw.split("\\s+")[0];
        if (!SHA256_HEX.matcher(saved).matches()) {
            throw new IllegalArgumentException("Giá trị SHA-256 trong tệp " + side.getFileName()
                    + " không hợp lệ (cần đúng 64 ký tự HEX).");
        }
        String actual = sha256(file);
        return new VerifyResult(actual, saved.equalsIgnoreCase(actual));
    }

    /** true = MATCH (tệp chưa bị thay đổi), false = MISMATCH. */
    public static boolean verify(Path file) throws Exception {
        return verifyWithHash(file).matched();
    }
}
