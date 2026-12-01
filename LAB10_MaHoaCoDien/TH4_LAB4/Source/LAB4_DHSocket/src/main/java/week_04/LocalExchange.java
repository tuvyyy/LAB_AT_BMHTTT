package week_04;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PublicKey;

/**
 * "Kênh trao đổi" giữa Alice và Bob bằng tệp trong thư mục data_lab4 (nằm trong thư mục project):
 *   A.pub, B.pub : khóa công khai (Base64)
 *   A.txt, B.txt : khóa DES 8 byte (HEX) mỗi bên tự tính.
 * Khóa RIÊNG không bao giờ ghi ra tệp - chỉ nằm trong bộ nhớ của form.
 */
public final class LocalExchange {

    public static final Path DIR = Path.of("data_lab4");

    private LocalExchange() {
    }

    /** Đường dẫn tương đối gọn gàng của một tệp trong data_lab4 (để hiện lên form). */
    public static String path(String name) {
        return DIR.resolve(name).toString().replace('\\', '/');
    }

    public static void savePublicKey(String name, PublicKey key) throws Exception {
        savePublicKey(DIR, name, key);
    }

    public static PublicKey loadPublicKey(String name) throws Exception {
        return loadPublicKey(DIR, name);
    }

    public static void saveText(String name, String text) throws Exception {
        saveText(DIR, name, text);
    }

    public static String loadText(String name) throws Exception {
        return loadText(DIR, name);
    }

    /** Xóa tệp khóa dẫn xuất cũ nếu tồn tại; ném IOException nếu không xóa được để tránh dùng khóa lỗi thời. */
    public static void deleteIfExists(String name) throws IOException {
        deleteIfExists(DIR, name);
    }

    static void savePublicKey(Path dir, String name, PublicKey key) throws Exception {
        Files.createDirectories(dir);
        Files.writeString(dir.resolve(name), CryptoUtil.toBase64(key.getEncoded()), StandardCharsets.UTF_8);
    }

    static PublicKey loadPublicKey(Path dir, String name) throws Exception {
        Path p = dir.resolve(name);
        if (!Files.exists(p)) {
            String display = DIR.equals(dir) ? path(name) : name;
            throw new IllegalStateException(
                    "Chưa có tệp " + display + ". Bên kia phải bấm nút Generate trước.");
        }
        return CryptoUtil.importPublicKey(CryptoUtil.fromBase64(Files.readString(p, StandardCharsets.UTF_8)));
    }

    static void saveText(Path dir, String name, String text) throws Exception {
        Files.createDirectories(dir);
        Files.writeString(dir.resolve(name), text, StandardCharsets.UTF_8);
    }

    static String loadText(Path dir, String name) throws Exception {
        Path p = dir.resolve(name);
        if (!Files.exists(p)) {
            String display = DIR.equals(dir) ? path(name) : name;
            throw new IllegalStateException(
                    "Chưa có tệp " + display + ". Hãy bấm Encrypt Secret Key ở form tương ứng.");
        }
        return Files.readString(p, StandardCharsets.UTF_8).trim();
    }

    static void deleteIfExists(Path dir, String name) throws IOException {
        Path p = dir.resolve(name);
        try {
            Files.deleteIfExists(p);
        } catch (IOException ex) {
            String display = DIR.equals(dir) ? path(name) : name;
            throw new IOException("Không thể xóa tệp khóa DES cũ " + display
                    + ". Hãy đóng tệp đang mở để tránh dùng nhầm khóa lỗi thời: " + ex.getMessage(), ex);
        }
    }
}
