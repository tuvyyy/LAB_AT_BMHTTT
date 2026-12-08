package week_05;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Bài 5.5 - Băm mật khẩu bằng BCrypt (thư viện jBCrypt 0.4).
 * Mỗi lần băm sinh SALT NGẪU NHIÊN mới, nên cùng một mật khẩu cho ra các chuỗi băm khác nhau;
 * cost = 12 (2^12 vòng lặp, chậm có chủ ý).
 * Chuỗi băm dạng $2a$12$<22 ký tự salt><31 ký tự hash> - dài 60 ký tự.
 */
public final class BCryptUtil {

    public static final int COST = 12;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_BYTES = 72;
    public static final int MIN_SUPPORTED_COST = 4;
    public static final int MAX_SUPPORTED_COST = 30;

    // jBCrypt 0.4 chỉ hỗ trợ phiên bản $2a$ (và $2$) với cost từ 04 đến 30, tổng 60 ký tự đối với $2a$.
    private static final Pattern BCRYPT_2A_PATTERN = Pattern.compile("^\\$2a\\$(\\d{2})\\$[./A-Za-z0-9]{53}$");

    private BCryptUtil() {
    }

    /**
     * Băm mật khẩu bằng BCrypt cost = 12.
     * Không trim mật khẩu. Kiểm tra độ dài tối thiểu 8 ký tự và giới hạn 72 byte UTF-8 của BCrypt
     * để tránh việc mật khẩu bị cắt ngầm.
     */
    public static String hash(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự.");
        }
        int utf8Bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (utf8Bytes > MAX_PASSWORD_BYTES) {
            throw new IllegalArgumentException(
                    "Mật khẩu vượt quá giới hạn " + MAX_PASSWORD_BYTES + " byte UTF-8 của BCrypt (hiện tại "
                            + utf8Bytes + " byte). Vui lòng dùng mật khẩu ngắn hơn để tránh bị cắt ngầm.");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(COST));
    }

    /**
     * Xác thực mật khẩu với chuỗi BCrypt hash đúng định dạng mà jBCrypt 0.4 hỗ trợ ($2a$, cost 04..30, 60 ký tự).
     */
    public static boolean verify(String password, String hash) {
        if (password == null) {
            throw new IllegalArgumentException("Mật khẩu không được null.");
        }
        if (hash == null || hash.isBlank()) {
            throw new IllegalArgumentException("Chuỗi BCrypt không được để trống.");
        }
        Matcher matcher = BCRYPT_2A_PATTERN.matcher(hash);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Chuỗi BCrypt không hợp lệ hoặc không được jBCrypt 0.4 hỗ trợ (cần định dạng $2a$CC$... dài 60 ký tự).");
        }
        int parsedCost = Integer.parseInt(matcher.group(1));
        if (parsedCost < MIN_SUPPORTED_COST || parsedCost > MAX_SUPPORTED_COST) {
            throw new IllegalArgumentException(
                    "Hệ số cost BCrypt không được jBCrypt 0.4 hỗ trợ (chỉ hỗ trợ từ "
                            + MIN_SUPPORTED_COST + " đến " + MAX_SUPPORTED_COST + ").");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hash);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Chuỗi BCrypt không đúng cấu trúc hợp lệ.", ex);
        }
    }
}
