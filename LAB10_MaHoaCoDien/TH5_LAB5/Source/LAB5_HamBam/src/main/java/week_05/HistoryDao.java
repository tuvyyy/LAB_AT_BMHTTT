package week_05;

import java.security.MessageDigest;
import java.security.cert.X509Certificate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

/**
 * Ghi / đọc bảng dbo.HashHistory và dbo.CertificateHistory trong database LAB5_HamBam.
 * Tất cả truy vấn có tham số đều dùng PreparedStatement để phòng chống SQL Injection.
 */
public final class HistoryDao {

    private HistoryDao() {
    }

    /** inputType: TEXT hoặc FILE; fileName = null khi băm văn bản. */
    public static void insertDigest(String algorithm, String inputType, String fileName, String hashValue)
            throws SQLException {
        String sql = "INSERT INTO dbo.HashHistory(Algorithm, InputType, FileName, HashValue) VALUES (?, ?, ?, ?)";
        try (Connection con = DbConfig.open(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, algorithm);
            ps.setString(2, inputType);
            ps.setString(3, fileName);
            ps.setString(4, hashValue);
            ps.executeUpdate();
        }
    }

    public static String tryInsertDigest(String algorithm, String inputType, String fileName, String hashValue) {
        if (!DbConfig.isReady()) {
            return "(Chưa kết nối SQL Server - chưa lưu lịch sử)";
        }
        try {
            insertDigest(algorithm, inputType, fileName, hashValue);
            return "(Đã lưu lịch sử SQL Server)";
        } catch (SQLException ex) {
            return "(Lỗi lưu lịch sử: " + ex.getMessage() + ")";
        }
    }

    /**
     * Lưu đồng thời nhiều bản ghi băm (dùng cho Bài 5.2 SHA-1, SHA-256, SHA-512).
     * Chỉ báo đã lưu toàn bộ khi tất cả các bản ghi đều ghi thành công.
     */
    public static String tryInsertMultipleDigests(String[][] records) {
        if (!DbConfig.isReady()) {
            return "(Chưa kết nối SQL Server - chưa lưu lịch sử)";
        }
        int saved = 0;
        String lastError = null;
        for (String[] rec : records) {
            try {
                insertDigest(rec[0], rec[1], rec[2], rec[3]);
                saved++;
            } catch (SQLException ex) {
                lastError = ex.getMessage();
            }
        }
        if (saved == records.length) {
            return "(Đã lưu đủ " + saved + "/" + records.length + " bản ghi vào SQL Server)";
        }
        return "(Chỉ lưu được " + saved + "/" + records.length + " bản ghi SQL Server"
                + (lastError != null ? ": " + lastError : "") + ")";
    }

    public static String tryInsertCertificate(X509Certificate cert) {
        if (!DbConfig.isReady()) {
            return "(Chưa kết nối SQL Server - chưa lưu lịch sử)";
        }
        String sql = "INSERT INTO dbo.CertificateHistory(SubjectDN, SerialHex, Sha256Fingerprint) VALUES (?, ?, ?)";
        try (Connection con = DbConfig.open(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cert.getSubjectX500Principal().getName());
            ps.setString(2, cert.getSerialNumber().toString(16).toUpperCase());
            ps.setString(3, HashUtil.toHex(MessageDigest.getInstance("SHA-256").digest(cert.getEncoded())));
            ps.executeUpdate();
            return "(Đã lưu thông tin chứng chỉ vào SQL Server)";
        } catch (Exception ex) {
            return "(Lỗi lưu lịch sử: " + ex.getMessage() + ")";
        }
    }

    public static DefaultTableModel emptyModel() {
        return new DefaultTableModel(
                new Object[]{"Id", "Thời gian", "Thuật toán", "Loại", "Tên tệp", "Giá trị băm"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static DefaultTableModel loadLatest(int top) throws SQLException {
        DefaultTableModel model = emptyModel();
        String sql = "SELECT TOP (?) Id, CreatedAt, Algorithm, InputType, FileName, HashValue "
                + "FROM dbo.HashHistory ORDER BY Id DESC";
        try (Connection con = DbConfig.open(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, top);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String rawHash = rs.getString(6);
                    model.addRow(new Object[]{
                        rs.getLong(1),
                        rs.getTimestamp(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rawHash == null ? "" : rawHash.trim()
                    });
                }
            }
        }
        return model;
    }
}
