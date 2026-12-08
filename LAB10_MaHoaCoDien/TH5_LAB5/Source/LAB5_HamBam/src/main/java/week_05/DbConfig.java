package week_05;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * Lưu thông tin kết nối SQL Server trong bộ nhớ khi chương trình chạy.
 * Mật khẩu KHÔNG ghi vào mã nguồn, tệp cấu hình hay log.
 * Lưu ý: trustServerCertificate=true chỉ dùng cho SQL Server local phục vụ LAB.
 */
public final class DbConfig {

    private static String server;
    private static int port;
    private static String database;
    private static String user;
    private static char[] password;

    private DbConfig() {
    }

    /** Ghi nhớ thông tin kết nối (gọi khi bấm nút Test Connection). */
    public static synchronized void set(String newServer, int newPort, String newDatabase,
            String newUser, char[] newPassword) {
        if (newServer == null || newServer.isBlank()
                || newDatabase == null || newDatabase.isBlank()
                || newUser == null || newUser.isBlank()) {
            throw new IllegalArgumentException("Server, Database và User không được để trống.");
        }
        if (newPort < 1 || newPort > 65535) {
            throw new IllegalArgumentException("Port phải nằm trong khoảng 1 - 65535.");
        }
        if (newPassword == null) {
            throw new IllegalArgumentException("Mật khẩu SQL Server không được null.");
        }
        wipePassword();
        server = newServer.trim();
        port = newPort;
        database = newDatabase.trim();
        user = newUser.trim();
        password = newPassword.clone();
    }

    /** Xóa cấu hình và xóa sạch mảng mật khẩu trong bộ nhớ (dùng khi kết nối thất bại). */
    public static synchronized void clear() {
        server = null;
        port = 0;
        database = null;
        user = null;
        wipePassword();
    }

    private static void wipePassword() {
        if (password != null) {
            Arrays.fill(password, '\0');
            password = null;
        }
    }

    /** true nếu đã nhập cấu hình và kết nối thử thành công. */
    public static synchronized boolean isReady() {
        return server != null && database != null && user != null && password != null;
    }

    /** Mở một kết nối JDBC mới; luôn đóng bằng try-with-resources. */
    public static synchronized Connection open() throws SQLException {
        if (!isReady()) {
            throw new SQLException("Chưa cấu hình SQL Server. Hãy mở form Kết nối SQL Server và bấm Test Connection.");
        }
        String url = "jdbc:sqlserver://" + server + ":" + port
                + ";databaseName=" + database
                + ";encrypt=true;trustServerCertificate=true;loginTimeout=5";
        return DriverManager.getConnection(url, user, new String(password));
    }

    /** Kết nối thử; trả về chuỗi mô tả để hiển thị lên form. */
    public static String test() throws SQLException {
        try (Connection con = open()) {
            DatabaseMetaData md = con.getMetaData();
            return "Kết nối thành công: " + md.getDatabaseProductName() + " "
                    + md.getDatabaseProductVersion() + " - database " + con.getCatalog();
        }
    }
}
