package week_05;

import java.security.cert.X509Certificate;
import java.sql.SQLException;
import java.time.Duration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho Bài 5.4 (Chứng chỉ X.509), Bài 5.5 (BCrypt) và cấu hình DbConfig.
 * Độc lập hoàn toàn với SQL Server.
 */
class SslAndBCryptTest {

    @Test
    void x509SelfSignedPropertiesAndPemRoundTrip() throws Exception {
        X509Certificate cert = SSLUtil.generate(
                "lab5.local", "Truong Dai hoc", "Khoa CNTT", "Ho Chi Minh", "Ho Chi Minh", "VN");

        // Chữ ký hợp lệ và còn hiệu lực
        assertDoesNotThrow(() -> cert.verify(cert.getPublicKey()));
        assertDoesNotThrow(() -> cert.checkValidity());

        // RSA 2048 bit, SHA256withRSA, tự ký (Subject == Issuer), serial dương
        assertEquals("RSA", cert.getPublicKey().getAlgorithm());
        assertEquals(2048, SSLUtil.keySize(cert));
        assertEquals("SHA256withRSA", cert.getSigAlgName());
        assertEquals(cert.getSubjectX500Principal(), cert.getIssuerX500Principal());
        assertTrue(cert.getSerialNumber().signum() > 0);

        long days = Duration.between(cert.getNotBefore().toInstant(), cert.getNotAfter().toInstant()).toDays();
        assertTrue(days >= 364 && days <= 366, "Thời hạn chứng chỉ phải xấp xỉ 365 ngày");

        // PEM round-trip và fingerprint trùng khớp
        String pem = SSLUtil.toPem(cert);
        assertTrue(pem.startsWith("-----BEGIN CERTIFICATE-----\n"));
        assertTrue(pem.endsWith("-----END CERTIFICATE-----\n"));

        X509Certificate reloaded = SSLUtil.fromPem(pem);
        assertEquals(SSLUtil.fingerprint(cert), SSLUtil.fingerprint(reloaded));
        assertEquals(cert.getSerialNumber(), reloaded.getSerialNumber());

        // Tạo lần 2 cho serial và fingerprint khác nhau
        X509Certificate cert2 = SSLUtil.generate("lab5.local", "Truong Dai hoc", "Khoa CNTT", "", "", "VN");
        assertNotEquals(cert.getSerialNumber(), cert2.getSerialNumber());
        assertNotEquals(SSLUtil.fingerprint(cert), SSLUtil.fingerprint(cert2));
    }

    @Test
    void x509ValidationRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> SSLUtil.generate("", "Org", "OU", "L", "ST", "VN"));
        assertThrows(IllegalArgumentException.class,
                () -> SSLUtil.generate("   ", "Org", "OU", "L", "ST", "VN"));
        assertThrows(IllegalArgumentException.class,
                () -> SSLUtil.generate("lab5.local", "Org", "OU", "L", "ST", "VNM"));
        assertThrows(IllegalArgumentException.class,
                () -> SSLUtil.generate("lab5.local", "Org", "OU", "L", "ST", "12"));
    }

    @Test
    void bcryptCost12RandomSaltVerifyAndLimits() {
        String h1 = BCryptUtil.hash("MatKhau@123");
        String h2 = BCryptUtil.hash("MatKhau@123");

        assertEquals(60, h1.length());
        assertEquals(60, h2.length());
        assertTrue(h1.startsWith("$2a$12$"));
        assertTrue(h2.startsWith("$2a$12$"));
        assertNotEquals(h1, h2, "Hai lần băm phải có salt ngẫu nhiên khác nhau");

        // Cả hai đều xác thực đúng với mật khẩu gốc, sai với mật khẩu khác hoặc có khoảng trắng thừa
        assertTrue(BCryptUtil.verify("MatKhau@123", h1));
        assertTrue(BCryptUtil.verify("MatKhau@123", h2));
        assertFalse(BCryptUtil.verify("MatKhau@124", h1));
        assertFalse(BCryptUtil.verify(" MatKhau@123", h1));
        assertFalse(BCryptUtil.verify("MatKhau@123 ", h1));

        // Mật khẩu quá ngắn
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.hash("123"));
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.hash("1234567"));

        // Mật khẩu vượt giới hạn 72 byte UTF-8 (tránh cắt ngầm)
        String tooLong = "A".repeat(73);
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.hash(tooLong));
        assertFalse(BCryptUtil.verify(tooLong, h1));

        // Chuỗi hash BCrypt rỗng, sai định dạng hoặc không được jBCrypt 0.4 hỗ trợ ($2b$, $2y$, cost < 4 hoặc > 30)
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.verify("MatKhau@123", ""));
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.verify("MatKhau@123", "not-bcrypt"));
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.verify("MatKhau@123", "$2a$12$short"));
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.verify("MatKhau@123", "$2b$12$" + h1.substring(7)));
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.verify("MatKhau@123", "$2y$12$" + h1.substring(7)));
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.verify("MatKhau@123", "$2a$03$" + h1.substring(7)));
        assertThrows(IllegalArgumentException.class, () -> BCryptUtil.verify("MatKhau@123", "$2a$31$" + h1.substring(7)));
    }

    @Test
    void dbConfigValidationAndClear() {
        DbConfig.clear();
        assertFalse(DbConfig.isReady());
        assertThrows(SQLException.class, DbConfig::open);

        assertThrows(IllegalArgumentException.class,
                () -> DbConfig.set("", 14333, "LAB5_HamBam", "lab5_user", "x".toCharArray()));
        assertThrows(IllegalArgumentException.class,
                () -> DbConfig.set("127.0.0.1", 0, "LAB5_HamBam", "lab5_user", "x".toCharArray()));
        assertThrows(IllegalArgumentException.class,
                () -> DbConfig.set("127.0.0.1", 70000, "LAB5_HamBam", "lab5_user", "x".toCharArray()));

        DbConfig.set("127.0.0.1", 14333, "LAB5_HamBam", "lab5_user", "dummy".toCharArray());
        assertTrue(DbConfig.isReady());
        DbConfig.clear();
        assertFalse(DbConfig.isReady());
    }
}
