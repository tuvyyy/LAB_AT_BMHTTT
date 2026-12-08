package week_05;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho Bài 5.1 (MD5), Bài 5.2 (SHA-1/256/512) và Bài 5.3 (Toàn vẹn tệp SHA-256).
 * Độc lập hoàn toàn với SQL Server.
 */
class HashAndFileIntegrityTest {

    private static final String SHA512_ABC =
            "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a"
            + "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f";

    @Test
    void md5StandardAndAvalancheAndNoTrim() throws Exception {
        String hAbc = MD5Util.md5("abc");
        assertEquals("900150983cd24fb0d6963f7d28e17f72", hAbc);
        assertEquals(32, hAbc.length());

        String hAbd = MD5Util.md5("abd");
        assertEquals(32, hAbd.length());
        assertNotEquals(hAbc, hAbd);

        assertEquals("d41d8cd98f00b204e9800998ecf8427e", MD5Util.md5(""));
        // Không tự trim khoảng trắng hoặc ký tự xuống dòng
        assertNotEquals(hAbc, MD5Util.md5("abc "));
        assertNotEquals(hAbc, MD5Util.md5("abc\n"));
        // Tính xác định
        assertEquals(hAbc, MD5Util.md5("abc"));

        // Tiếng Việt và văn bản dài
        String vn = MD5Util.md5("An toàn và bảo mật hệ thống thông tin");
        assertEquals(32, vn.length());
        assertTrue(vn.matches("^[0-9a-f]{32}$"));

        String longText = "LAB5-MD5-".repeat(2000);
        assertEquals(32, MD5Util.md5(longText).length());
    }

    @Test
    void shaFamilyStandardVectorsAndProperties() throws Exception {
        assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", SHAUtil.sha1("abc"));
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", SHAUtil.sha256("abc"));
        assertEquals(SHA512_ABC, SHAUtil.sha512("abc"));

        assertEquals(40, SHAUtil.sha1("abc").length());
        assertEquals(64, SHAUtil.sha256("abc").length());
        assertEquals(128, SHAUtil.sha512("abc").length());

        // Hiệu ứng tuyết lở: abc vs abd
        assertNotEquals(SHAUtil.sha1("abc"), SHAUtil.sha1("abd"));
        assertNotEquals(SHAUtil.sha256("abc"), SHAUtil.sha256("abd"));
        assertNotEquals(SHAUtil.sha512("abc"), SHAUtil.sha512("abd"));

        // Chuỗi rỗng chuẩn
        assertEquals("da39a3ee5e6b4b0d3255bfef95601890afd80709", SHAUtil.sha1(""));
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", SHAUtil.sha256(""));
        assertEquals(128, SHAUtil.sha512("").length());

        // Tiếng Việt nhiều dòng & tính ổn định
        String multi = "Dòng 1: Nguyễn Ngọc Tú Vy\nDòng 2: 1150070050";
        assertEquals(SHAUtil.sha256(multi), SHAUtil.sha256(multi));
        assertNotEquals(SHAUtil.sha256(multi), SHAUtil.sha256(multi + " "));
    }

    @Test
    void fileIntegrityFullLifecycle(@TempDir Path tempDir) throws Exception {
        Path contract = tempDir.resolve("hopdong.txt");
        String original = "Hợp đồng số 01/2026. Bên A trả cho bên B 10.000.000 đồng.";
        String tampered = "Hợp đồng số 01/2026. Bên A trả cho bên B 90.000.000 đồng.";

        Files.writeString(contract, original, StandardCharsets.UTF_8);
        String expected = SHAUtil.sha256(original);
        assertEquals(expected, FileHashUtil.sha256(contract));

        // Save Hash & Verify MATCH (chỉ tính SHA-256 một lần qua saveHashWithDigest / verifyWithHash)
        FileHashUtil.SaveResult saved = FileHashUtil.saveHashWithDigest(contract);
        assertTrue(Files.exists(saved.sidecarPath()));
        assertEquals(expected, saved.sha256());

        FileHashUtil.VerifyResult vr1 = FileHashUtil.verifyWithHash(contract);
        assertTrue(vr1.matched());
        assertEquals(expected, vr1.actualSha256());

        // Sửa nội dung -> MISMATCH
        Files.writeString(contract, tampered, StandardCharsets.UTF_8);
        FileHashUtil.VerifyResult vr2 = FileHashUtil.verifyWithHash(contract);
        assertFalse(vr2.matched());
        assertEquals(SHAUtil.sha256(tampered), vr2.actualSha256());

        // Khôi phục nội dung gốc -> MATCH trở lại
        Files.writeString(contract, original, StandardCharsets.UTF_8);
        assertTrue(FileHashUtil.verify(contract));
    }

    @Test
    void fileHashEdgeCases(@TempDir Path tempDir) throws Exception {
        // Tệp rỗng
        Path emptyFile = tempDir.resolve("empty.bin");
        Files.write(emptyFile, new byte[0]);
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", FileHashUtil.sha256(emptyFile));

        // Tệp nhị phân & tên tiếng Việt có khoảng trắng
        Path vnBin = tempDir.resolve("Tệp mẫu kiểm thử 01.bin");
        byte[] binData = new byte[256];
        for (int i = 0; i < 256; i++) {
            binData[i] = (byte) i;
        }
        Files.write(vnBin, binData);
        FileHashUtil.saveHash(vnBin);
        assertTrue(FileHashUtil.verify(vnBin));

        // Tệp lớn > 1 MB (đọc theo khối 8 KB)
        Path largeFile = tempDir.resolve("large_test.dat");
        byte[] chunk = new byte[1024 * 1024 + 12345];
        for (int i = 0; i < chunk.length; i++) {
            chunk[i] = (byte) (i % 251);
        }
        Files.write(largeFile, chunk);
        assertEquals(64, FileHashUtil.sha256(largeFile).length());

        // Thiếu sidecar
        Path noSidecar = tempDir.resolve("noside.txt");
        Files.writeString(noSidecar, "data", StandardCharsets.UTF_8);
        assertThrows(IllegalStateException.class, () -> FileHashUtil.verify(noSidecar));

        // Sidecar rỗng
        Files.writeString(FileHashUtil.sidecar(noSidecar), "   ", StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> FileHashUtil.verify(noSidecar));

        // Sidecar sai định dạng
        Files.writeString(FileHashUtil.sidecar(noSidecar), "not-a-valid-sha256 noside.txt", StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> FileHashUtil.verify(noSidecar));

        // Tệp không tồn tại
        assertThrows(IllegalArgumentException.class, () -> FileHashUtil.sha256(tempDir.resolve("missing.txt")));
    }
}
