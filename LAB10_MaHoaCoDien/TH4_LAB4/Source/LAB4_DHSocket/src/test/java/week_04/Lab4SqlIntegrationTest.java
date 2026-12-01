package week_04;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import javax.swing.table.DefaultTableModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử tích hợp Microsoft SQL Server (chạy khi cung cấp biến môi trường LAB4_SQL_PASSWORD).
 * Không lưu cứng mật khẩu trong mã nguồn.
 */
class Lab4SqlIntegrationTest {

    @AfterEach
    void cleanup() {
        DbConfig.clear();
    }

    private void configureFromEnvOrSkip() {
        String pwd = System.getenv("LAB4_SQL_PASSWORD");
        Assumptions.assumeTrue(pwd != null && !pwd.isBlank(),
                "Bỏ qua test tích hợp SQL vì chưa thiết lập biến môi trường LAB4_SQL_PASSWORD.");
        String server = System.getenv().getOrDefault("LAB4_SQL_SERVER", "127.0.0.1");
        int port = Integer.parseInt(System.getenv().getOrDefault("LAB4_SQL_PORT", "14333"));
        String db = System.getenv().getOrDefault("LAB4_SQL_DB", "LAB4_DHSocket");
        String user = System.getenv().getOrDefault("LAB4_SQL_USER", "lab4_user");
        DbConfig.set(server, port, db, user, pwd.toCharArray());
    }

    @Test
    @DisplayName("23. SQL Server: kết nối thực tế, INSERT và SELECT lịch sử dbo.EventHistory")
    void test23SqlInsertAndSelectHistory() throws Exception {
        configureFromEnvOrSkip();
        assertTrue(DbConfig.isReady());

        String info = DbConfig.test();
        assertTrue(info.contains("Kết nối thành công"));
        assertTrue(info.contains("LAB4_DHSocket"));

        assertEquals("(Đã lưu lịch sử SQL Server)",
                HistoryDao.tryInsert("Alice", "GENERATE_KEY", "SUCCESS"));
        assertEquals("(Đã lưu lịch sử SQL Server)",
                HistoryDao.tryInsert("Bob", "GENERATE_KEY", "FAIL"));

        DefaultTableModel model = HistoryDao.loadLatest(50);
        assertTrue(model.getRowCount() >= 2);
        assertEquals("Bob", model.getValueAt(0, 2));
        assertEquals("GENERATE_KEY", model.getValueAt(0, 3));
        assertEquals("FAIL", model.getValueAt(0, 4));

        assertEquals("Alice", model.getValueAt(1, 2));
        assertEquals("GENERATE_KEY", model.getValueAt(1, 3));
        assertEquals("SUCCESS", model.getValueAt(1, 4));
    }

    @Test
    @DisplayName("24. Kiểm tra bảng dbo.EventHistory không có cột lưu thông điệp/khóa và phân quyền tối thiểu")
    void test24SchemaContainsNoSecretsAndLeastPrivilege() throws Exception {
        configureFromEnvOrSkip();

        Set<String> columns = new HashSet<>();
        String sqlCols = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = 'dbo' AND TABLE_NAME = 'EventHistory'";
        try (Connection con = DbConfig.open();
                PreparedStatement ps = con.prepareStatement(sqlCols);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                columns.add(rs.getString(1).toLowerCase());
            }
        }

        // Bảng chỉ gồm 5 cột sự kiện chuẩn, không có cột plaintext, ciphertext, key, secret, password
        assertEquals(Set.of("id", "event_time", "actor", "action_name", "result_status"), columns);

        // Kiểm tra phân quyền tối thiểu: không có quyền DELETE trên dbo.EventHistory
        assertThrows(SQLException.class, () -> {
            try (Connection con = DbConfig.open();
                    PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.EventHistory WHERE id = -1")) {
                ps.executeUpdate();
            }
        });
    }
}
