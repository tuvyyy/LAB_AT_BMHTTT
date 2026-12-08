package week_05;

import java.security.cert.X509Certificate;
import java.util.UUID;
import javax.swing.table.DefaultTableModel;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test kết nối Microsoft SQL Server thật (LAB5_HamBam).
 * Đọc cấu hình từ biến môi trường LAB5_SQL_* (bắt buộc LAB5_SQL_PASSWORD để chạy).
 */
class Lab5SqlIntegrationIT {

    @BeforeAll
    static void setupSqlConfig() {
        String password = System.getenv("LAB5_SQL_PASSWORD");
        Assumptions.assumeTrue(password != null && !password.isBlank(),
                "Bỏ qua SQL Integration Test vì chưa thiết lập biến môi trường LAB5_SQL_PASSWORD.");

        String server = envOrDefault("LAB5_SQL_SERVER", "127.0.0.1");
        int port = Integer.parseInt(envOrDefault("LAB5_SQL_PORT", "14333"));
        String db = envOrDefault("LAB5_SQL_DB", "LAB5_HamBam");
        String user = envOrDefault("LAB5_SQL_USER", "lab5_user");

        DbConfig.set(server, port, db, user, password.toCharArray());
    }

    @AfterAll
    static void tearDownSqlConfig() {
        DbConfig.clear();
    }

    private static String envOrDefault(String key, String def) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? def : v.trim();
    }

    @Test
    void testSqlConnectionSucceeds() throws Exception {
        String info = DbConfig.test();
        assertTrue(info.contains("Kết nối thành công"));
        assertTrue(info.contains("LAB5_HamBam"));
    }

    @Test
    void testInsertAndLoadHashHistory() throws Exception {
        String md5 = MD5Util.md5("abc");
        String status = HistoryDao.tryInsertDigest("MD5", "TEXT", null, md5);
        assertTrue(status.contains("Đã lưu lịch sử SQL Server"));

        String multi = HistoryDao.tryInsertMultipleDigests(new String[][]{
            {"SHA-1", "TEXT", null, SHAUtil.sha1("abc")},
            {"SHA-256", "TEXT", null, SHAUtil.sha256("abc")},
            {"SHA-512", "TEXT", null, SHAUtil.sha512("abc")}
        });
        assertTrue(multi.contains("3/3"));

        DefaultTableModel model = HistoryDao.loadLatest(10);
        assertTrue(model.getRowCount() >= 4);
        // Kiểm tra CHAR(128) đã được trim gọn
        String latestHash = (String) model.getValueAt(0, 5);
        assertFalse(latestHash.endsWith(" "));
    }

    @Test
    void testInsertCertificateHistory() throws Exception {
        X509Certificate cert = SSLUtil.generate("it-test.local", "Truong Dai hoc", "Khoa CNTT", "Ho Chi Minh", "Ho Chi Minh", "VN");
        String status = HistoryDao.tryInsertCertificate(cert);
        assertTrue(status.contains("Đã lưu thông tin chứng chỉ vào SQL Server"));
    }

    @Test
    void testRegisterLoginDuplicateAndSqlInjectionSafety() throws Exception {
        String uniqueUser = "it_user_" + UUID.randomUUID().toString().substring(0, 8);
        String pass = "MatKhau@123";

        UserDao.register(uniqueUser, pass);
        assertTrue(UserDao.login(uniqueUser, pass));
        assertFalse(UserDao.login(uniqueUser, "MatKhau@124"));
        assertFalse(UserDao.login("nonexistent_" + uniqueUser, pass));

        // Trùng Username bị từ chối
        assertThrows(IllegalArgumentException.class, () -> UserDao.register(uniqueUser, pass));

        // Chuỗi có dạng SQL Injection không làm thay đổi cấu trúc truy vấn hoặc bypass đăng nhập
        assertFalse(UserDao.login("' OR '1'='1", "anything123"));
        assertFalse(UserDao.login(uniqueUser + "' OR '1'='1", "wrongpass"));
        assertFalse(UserDao.login("admin'; DROP TABLE dbo.PasswordUsers;--", "anything123"));

        // Kiểm tra lại tài khoản hợp lệ vẫn đăng nhập bình thường (bảng không bị ảnh hưởng)
        assertTrue(UserDao.login(uniqueUser, pass));
    }
}
