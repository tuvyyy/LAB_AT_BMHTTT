package week_05;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Đăng ký / đăng nhập với bảng dbo.PasswordUsers: chỉ lưu chuỗi BCrypt (60 ký tự), không lưu mật khẩu gốc.
 */
public final class UserDao {

    private UserDao() {
    }

    public static void register(String username, String password) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Hãy nhập Username.");
        }
        String cleanUser = username.trim();
        if (cleanUser.length() > 100) {
            throw new IllegalArgumentException("Username tối đa 100 ký tự.");
        }
        // Băm trước khi mở kết nối để kiểm tra hợp lệ mật khẩu sớm và không giữ kết nối lâu
        String bcryptHash = BCryptUtil.hash(password);
        String sql = "INSERT INTO dbo.PasswordUsers(Username, PasswordHash) VALUES (?, ?)";
        try (Connection con = DbConfig.open(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cleanUser);
            ps.setString(2, bcryptHash);
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                throw new IllegalArgumentException("Username đã tồn tại.");
            }
            throw ex;
        }
    }

    /** true nếu tài khoản tồn tại và đúng mật khẩu. */
    public static boolean login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null) {
            return false;
        }
        String sql = "SELECT PasswordHash FROM dbo.PasswordUsers WHERE Username = ?";
        try (Connection con = DbConfig.open(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String storedHash = rs.getString(1);
                return storedHash != null && BCryptUtil.verify(password, storedHash.trim());
            }
        }
    }
}
