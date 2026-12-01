package week_04;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import javax.swing.JButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.AEADBadTagException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bộ kiểm thử tự động JUnit 5 cho Bài 4.1 (Diffie-Hellman, DESCS) và Bài 4.2 (TCP Socket + AES-GCM).
 * Không phụ thuộc SQL Server.
 */
class Lab4CryptoAndSocketTest {

    private static KeyPair alicePair;
    private static KeyPair bobPair;
    private static byte[] aliceSecret;
    private static byte[] bobSecret;

    @BeforeAll
    static void initSharedDhSession() throws Exception {
        alicePair = CryptoUtil.generateDhKeyPair();
        bobPair = CryptoUtil.generateDhKeyPair(alicePair.getPublic());
        aliceSecret = CryptoUtil.sharedSecret(alicePair.getPrivate(), bobPair.getPublic());
        bobSecret = CryptoUtil.sharedSecret(bobPair.getPrivate(), alicePair.getPublic());
    }

    // ==================== BÀI 4.1: DIFFIE-HELLMAN & DES ====================

    @Test
    @DisplayName("01. Alice và Bob tính shared secret giống nhau")
    void test01SharedSecretMatches() {
        assertNotNull(aliceSecret);
        assertNotNull(bobSecret);
        assertTrue(aliceSecret.length >= 256);
        assertArrayEquals(aliceSecret, bobSecret);
    }

    @Test
    @DisplayName("02. Fingerprint SHA-256 của Alice và Bob giống nhau (16 ký tự HEX)")
    void test02FingerprintMatches() throws Exception {
        String fpAlice = CryptoUtil.fingerprint(aliceSecret);
        String fpBob = CryptoUtil.fingerprint(bobSecret);
        assertEquals(16, fpAlice.length());
        assertTrue(fpAlice.matches("[0-9A-F]{16}"));
        assertEquals(fpAlice, fpBob);
    }

    @Test
    @DisplayName("03. Khóa DES dẫn xuất của Alice và Bob giống nhau (8 byte / 16 ký tự HEX)")
    void test03DesKeyMatches() throws Exception {
        byte[] desAlice = CryptoUtil.deriveDesKey(aliceSecret);
        byte[] desBob = CryptoUtil.deriveDesKey(bobSecret);
        assertEquals(8, desAlice.length);
        assertArrayEquals(desAlice, desBob);
        assertEquals(CryptoUtil.toHex(desAlice), CryptoUtil.toHex(desBob));
    }

    @Test
    @DisplayName("04. DES encrypt/decrypt thành công giữa khóa Alice và Bob")
    void test04DesEncryptDecryptSuccess() throws Exception {
        String keyAlice = CryptoUtil.toHex(CryptoUtil.deriveDesKey(aliceSecret));
        String keyBob = CryptoUtil.toHex(CryptoUtil.deriveDesKey(bobSecret));
        String plain = "Hello Diffie-Hellman LAB 4!";
        String cipher = CryptoUtil.encryptDes(plain, keyAlice);
        assertNotEquals(plain, cipher);
        String decrypted = CryptoUtil.decryptDes(cipher, keyBob);
        assertEquals(plain, decrypted);
    }

    @Test
    @DisplayName("05. DES xử lý chính xác tiếng Việt có dấu (UTF-8)")
    void test05DesVietnameseUtf8() throws Exception {
        String keyHex = CryptoUtil.toHex(CryptoUtil.deriveDesKey(aliceSecret));
        String plain = "Nguyễn Ngọc Tú Vy - 1150070050 - Thực hành Diffie–Hellman và DES!";
        String cipher = CryptoUtil.encryptDes(plain, keyHex);
        assertEquals(plain, CryptoUtil.decryptDes(cipher, keyHex));
    }

    @Test
    @DisplayName("06. DES từ chối khóa HEX không hợp lệ")
    void test06DesRejectsInvalidHexKey() {
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtil.encryptDes("test", "ZZZZ1234567890AB"));
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtil.encryptDes("test", "123"));
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtil.encryptDes("test", "   "));
    }

    @Test
    @DisplayName("07. DES từ chối khóa sai độ dài (không đủ hoặc vượt 16 ký tự HEX)")
    void test07DesRejectsWrongLengthKey() {
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtil.encryptDes("test", "0123456789ABCD"));
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtil.encryptDes("test", "0123456789ABCDEF00"));
    }

    @Test
    @DisplayName("07b. DES với khóa HEX đúng độ dài nhưng sai giá trị (khác bit hiệu dụng 56-bit)")
    void test07bDesWrongValidHexKey() throws Exception {
        byte[] realKey = CryptoUtil.deriveDesKey(aliceSecret);
        String realKeyHex = CryptoUtil.toHex(realKey);
        byte[] wrongKey = new byte[8];
        for (int i = 0; i < 8; i++) {
            // Đảo các bit hiệu dụng (không chỉ bit chẵn lẻ LSB)
            wrongKey[i] = (byte) (realKey[i] ^ 0xFE);
        }
        String wrongKeyHex = CryptoUtil.toHex(wrongKey);
        assertEquals(16, wrongKeyHex.length());
        assertNotEquals(realKeyHex, wrongKeyHex);

        String plain = "Thông điệp kiểm thử DES-CBC với khóa sai giá trị";
        String cipher = CryptoUtil.encryptDes(plain, realKeyHex);

        try {
            String wrongOut = CryptoUtil.decryptDes(cipher, wrongKeyHex);
            // Trong trường hợp hiếm byte cuối vô tình hợp lệ padding PKCS5, bản rõ vẫn phải khác bản gốc
            assertNotEquals(plain, wrongOut);
        } catch (javax.crypto.BadPaddingException expected) {
            assertNotNull(expected.getMessage());
        }
        // Xác nhận giải mã lại bằng khóa đúng vẫn thành công
        assertEquals(plain, CryptoUtil.decryptDes(cipher, realKeyHex));
    }

    @Test
    @DisplayName("08. DES sử dụng IV 8 byte ngẫu nhiên nên mã hóa cùng bản rõ cho bản mã khác nhau")
    void test08DesUsesRandomIv() throws Exception {
        String keyHex = CryptoUtil.toHex(CryptoUtil.deriveDesKey(aliceSecret));
        String plain = "Same plaintext for IV test";
        String c1 = CryptoUtil.encryptDes(plain, keyHex);
        String c2 = CryptoUtil.encryptDes(plain, keyHex);
        assertNotEquals(c1, c2);
        assertEquals(plain, CryptoUtil.decryptDes(c1, keyHex));
        assertEquals(plain, CryptoUtil.decryptDes(c2, keyHex));
    }

    @Test
    @DisplayName("08b. DES từ chối bản mã Base64 không hợp lệ hoặc quá ngắn")
    void test08bDesRejectsInvalidCiphertext() throws Exception {
        String keyHex = CryptoUtil.toHex(CryptoUtil.deriveDesKey(aliceSecret));
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtil.decryptDes("khong-phai-base64!!!", keyHex));
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtil.decryptDes(CryptoUtil.toBase64(new byte[10]), keyHex));
    }

    // ==================== AES-GCM ====================

    @Test
    @DisplayName("09. AES-GCM encrypt/decrypt thành công với khóa dẫn xuất 16 byte")
    void test09AesGcmEncryptDecryptSuccess() throws Exception {
        byte[] aesAlice = CryptoUtil.deriveAesKey(aliceSecret);
        byte[] aesBob = CryptoUtil.deriveAesKey(bobSecret);
        assertEquals(16, aesAlice.length);
        assertArrayEquals(aesAlice, aesBob);

        String plain = "Thông điệp bảo mật AES-128-GCM tiếng Việt có dấu ✔";
        String cipher = CryptoUtil.encryptAesGcm(plain, aesAlice);
        assertEquals(plain, CryptoUtil.decryptAesGcm(cipher, aesBob));
    }

    @Test
    @DisplayName("10. AES-GCM sử dụng IV 12 byte ngẫu nhiên")
    void test10AesGcmUsesRandomIv() throws Exception {
        byte[] aesKey = CryptoUtil.deriveAesKey(aliceSecret);
        String plain = "Same message for AES-GCM IV test";
        String c1 = CryptoUtil.encryptAesGcm(plain, aesKey);
        String c2 = CryptoUtil.encryptAesGcm(plain, aesKey);
        assertNotEquals(c1, c2);
        assertEquals(plain, CryptoUtil.decryptAesGcm(c1, aesKey));
        assertEquals(plain, CryptoUtil.decryptAesGcm(c2, aesKey));
    }

    @Test
    @DisplayName("11. AES-GCM phát hiện ciphertext bị chỉnh sửa dù chỉ 1 bit")
    void test11AesGcmDetectsTamperedCiphertext() throws Exception {
        byte[] aesKey = CryptoUtil.deriveAesKey(aliceSecret);
        String cipher = CryptoUtil.encryptAesGcm("Dữ liệu cần bảo vệ toàn vẹn", aesKey);
        byte[] raw = Base64.getDecoder().decode(cipher);
        raw[raw.length - 1] ^= 0x01; // đảo 1 bit cuối
        String tampered = Base64.getEncoder().encodeToString(raw);
        assertThrows(AEADBadTagException.class,
                () -> CryptoUtil.decryptAesGcm(tampered, aesKey));
    }

    @Test
    @DisplayName("12. AES-GCM từ chối khóa sai")
    void test12AesGcmRejectsWrongKey() throws Exception {
        byte[] aesKey = CryptoUtil.deriveAesKey(aliceSecret);
        byte[] wrongKey = aesKey.clone();
        wrongKey[0] ^= 0xFF;
        String cipher = CryptoUtil.encryptAesGcm("Secret payload", aesKey);
        assertThrows(AEADBadTagException.class,
                () -> CryptoUtil.decryptAesGcm(cipher, wrongKey));
    }

    // ==================== EXPORT / IMPORT KHÓA CÔNG KHAI ====================

    @Test
    @DisplayName("13. Import/Export khóa công khai DH X.509 và tệp LocalExchange")
    void test13ImportExportPublicKey(@TempDir Path tempDir) throws Exception {
        LocalExchange.savePublicKey(tempDir, "A.pub", alicePair.getPublic());
        PublicKey loadedAlice = LocalExchange.loadPublicKey(tempDir, "A.pub");
        assertArrayEquals(alicePair.getPublic().getEncoded(), loadedAlice.getEncoded());

        KeyPair bobFromFile = CryptoUtil.generateDhKeyPair(loadedAlice);
        LocalExchange.savePublicKey(tempDir, "B.pub", bobFromFile.getPublic());
        PublicKey loadedBob = LocalExchange.loadPublicKey(tempDir, "B.pub");

        byte[] s1 = CryptoUtil.sharedSecret(alicePair.getPrivate(), loadedBob);
        byte[] s2 = CryptoUtil.sharedSecret(bobFromFile.getPrivate(), loadedAlice);
        assertArrayEquals(s1, s2);

        String desHex = CryptoUtil.toHex(CryptoUtil.deriveDesKey(s1));
        LocalExchange.saveText(tempDir, "A.txt", desHex);
        assertEquals(desHex, LocalExchange.loadText(tempDir, "A.txt"));

        // Từ chối dữ liệu không phải khóa X.509 DH hợp lệ
        assertThrows(Exception.class, () -> CryptoUtil.importPublicKey(new byte[] {1, 2, 3, 4}));
    }

    @Test
    @DisplayName("13b. Từ chối khóa công khai DH thuộc nhóm yếu (< 2048 bit, như 512/1024 bit)")
    void test13bRejectWeakDhPublicKey() throws Exception {
        for (int weakBits : new int[] {512, 1024}) {
            KeyPairGenerator weakGen = KeyPairGenerator.getInstance("DH");
            weakGen.initialize(weakBits);
            KeyPair weakPair = weakGen.generateKeyPair();
            byte[] encoded = weakPair.getPublic().getEncoded();
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> CryptoUtil.importPublicKey(encoded));
            assertTrue(ex.getMessage().contains("2048"));
        }
    }

    @Test
    @DisplayName("14. Bob báo lỗi rõ ràng khi chưa có tệp A.pub")
    void test14BobMissingAlicePublicKey(@TempDir Path tempDir) {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> LocalExchange.loadPublicKey(tempDir, "A.pub"));
        assertTrue(ex.getMessage().contains("A.pub"));
    }

    @Test
    @DisplayName("14b. Xóa tệp khóa DES cũ khi tạo lại khóa hoặc đổi khóa đối phương")
    void test14bDeleteStaleDesKeyFile(@TempDir Path tempDir) throws Exception {
        LocalExchange.saveText(tempDir, "A.txt", "0123456789ABCDEF");
        assertEquals("0123456789ABCDEF", LocalExchange.loadText(tempDir, "A.txt"));
        LocalExchange.deleteIfExists(tempDir, "A.txt");
        assertThrows(IllegalStateException.class, () -> LocalExchange.loadText(tempDir, "A.txt"));
    }

    @Test
    @DisplayName("14c. LocalExchange.deleteIfExists báo lỗi IOException nếu không xóa được tệp khóa cũ")
    void test14cDeleteIfExistsPropagatesIoError(@TempDir Path tempDir) throws Exception {
        // Tạo thư mục không rỗng trùng tên để Files.deleteIfExists chắc chắn ném DirectoryNotEmptyException (IOException)
        Path blockingDir = tempDir.resolve("A.txt");
        Files.createDirectories(blockingDir);
        Files.writeString(blockingDir.resolve("lock.tmp"), "busy", StandardCharsets.UTF_8);
        IOException ex = assertThrows(IOException.class,
                () -> LocalExchange.deleteIfExists(tempDir, "A.txt"));
        assertTrue(ex.getMessage().contains("Không thể xóa tệp khóa DES cũ"));
    }

    @Test
    @DisplayName("14d. Tạo lại cặp khóa giữa phiên trên frm_Alice và frm_Bob xóa peerKey, kết quả cũ và tệp DES cũ")
    void test14dMidSessionRekeyClearsPeerAndRequiresReload() throws Exception {
        DbConfig.clear();
        AtomicReference<Throwable> edtErr = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                frm_Alice alice = new frm_Alice();
                frm_Bob bob = new frm_Bob();
                try {
                    // Phiên 1: trao đổi khóa hoàn chỉnh
                    click(alice, "btn_generate");
                    click(bob, "btn_generate");
                    click(alice, "btn_display");
                    click(bob, "btn_display");
                    click(alice, "btn_secret");
                    click(bob, "btn_secret");
                    click(alice, "btn_encryptkey");
                    click(bob, "btn_encryptkey");

                    String fp1 = ((JTextField) field(alice, "txt_fingerprint")).getText();
                    String des1 = ((JTextField) field(alice, "txt_deskey")).getText();
                    assertEquals(fp1, ((JTextField) field(bob, "txt_fingerprint")).getText());
                    assertEquals(des1, ((JTextField) field(bob, "txt_deskey")).getText());
                    assertTrue(Files.exists(LocalExchange.DIR.resolve("A.txt")));
                    assertTrue(Files.exists(LocalExchange.DIR.resolve("B.txt")));

                    // Tạo lại khóa giữa phiên trên Alice: phải xóa peerKey, txt_peerkey, secret, fingerprint, deskey và A.txt
                    click(alice, "btn_generate");
                    assertNull(field(alice, "peerKey"));
                    assertNull(field(alice, "secret"));
                    assertEquals("", ((JTextArea) field(alice, "txt_peerkey")).getText());
                    assertEquals("", ((JTextArea) field(alice, "txt_secret")).getText());
                    assertEquals("", ((JTextField) field(alice, "txt_fingerprint")).getText());
                    assertEquals("", ((JTextField) field(alice, "txt_deskey")).getText());
                    assertFalse(Files.exists(LocalExchange.DIR.resolve("A.txt")));

                    // Tạo lại khóa trên Bob với A.pub mới: phải xóa peerKey cũ của Bob và B.txt cũ
                    click(bob, "btn_generate");
                    assertNull(field(bob, "peerKey"));
                    assertNull(field(bob, "secret"));
                    assertEquals("", ((JTextArea) field(bob, "txt_peerkey")).getText());
                    assertFalse(Files.exists(LocalExchange.DIR.resolve("B.txt")));

                    // Phiên 2: nạp lại khóa công khai đối phương mới và tính lại khóa chung mới
                    click(alice, "btn_display");
                    click(bob, "btn_display");
                    click(alice, "btn_secret");
                    click(bob, "btn_secret");
                    click(alice, "btn_encryptkey");
                    click(bob, "btn_encryptkey");

                    String fp2 = ((JTextField) field(alice, "txt_fingerprint")).getText();
                    String des2 = ((JTextField) field(alice, "txt_deskey")).getText();
                    assertEquals(fp2, ((JTextField) field(bob, "txt_fingerprint")).getText());
                    assertEquals(des2, ((JTextField) field(bob, "txt_deskey")).getText());
                    assertNotEquals(fp1, fp2);
                    assertNotEquals(des1, des2);
                } catch (Throwable t) {
                    edtErr.set(t);
                } finally {
                    alice.dispose();
                    bob.dispose();
                }
            });
            if (edtErr.get() != null) {
                throw new AssertionError(edtErr.get());
            }
        } finally {
            LocalExchange.deleteIfExists("A.pub");
            LocalExchange.deleteIfExists("B.pub");
            LocalExchange.deleteIfExists("A.txt");
            LocalExchange.deleteIfExists("B.txt");
            Files.deleteIfExists(LocalExchange.DIR);
        }
    }

    private static void click(Object form, String buttonField) throws Exception {
        ((JButton) field(form, buttonField)).doClick();
    }

    private static Object field(Object obj, String name) throws Exception {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(obj);
    }

    // ==================== BÀI 4.2: TCP SOCKET & SERVERWORKER ====================

    private static int findFreePort() throws Exception {
        try (ServerSocket s = new ServerSocket(0)) {
            return s.getLocalPort();
        }
    }

    @Test
    @DisplayName("15. TCP Socket handshake Diffie-Hellman thành công")
    void test15SocketHandshakeSuccess() throws Exception {
        int port = findFreePort();
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            Future<String> serverTask = pool.submit(() -> {
                try (Socket s = serverSocket.accept();
                        SocketProtocol.Channel ch = SocketProtocol.server(s)) {
                    return ch.keyFingerprint();
                }
            });
            try (Socket clientSocket = new Socket("127.0.0.1", port);
                    SocketProtocol.Channel ch = SocketProtocol.client(clientSocket)) {
                assertNotNull(ch.keyFingerprint());
                assertNotNull(serverTask.get(15, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("16. Fingerprint khóa AES của Client và Server giống nhau")
    void test16SocketAesFingerprintMatches() throws Exception {
        int port = findFreePort();
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            Future<String> serverFp = pool.submit(() -> {
                try (Socket s = serverSocket.accept();
                        SocketProtocol.Channel ch = SocketProtocol.server(s)) {
                    return ch.keyFingerprint();
                }
            });
            try (Socket clientSocket = new Socket("127.0.0.1", port);
                    SocketProtocol.Channel ch = SocketProtocol.client(clientSocket)) {
                String clientFp = ch.keyFingerprint();
                assertEquals(16, clientFp.length());
                assertEquals(clientFp, serverFp.get(15, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("17. Truyền thông điệp UTF-8 tiếng Việt có dấu qua Socket thành công")
    void test17SocketUtf8MessageSuccess() throws Exception {
        int port = findFreePort();
        ExecutorService pool = Executors.newSingleThreadExecutor();
        String expected = "Xin chào Lab 4 - Nguyễn Ngọc Tú Vy - 1150070050 ✔";
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            Future<String> serverMsg = pool.submit(() -> {
                try (Socket s = serverSocket.accept();
                        SocketProtocol.Channel ch = SocketProtocol.server(s)) {
                    String plain = ch.receive();
                    assertNotNull(ch.lastCiphertext);
                    assertNotEquals(plain, ch.lastCiphertext);
                    return plain;
                }
            });
            try (Socket clientSocket = new Socket("127.0.0.1", port);
                    SocketProtocol.Channel ch = SocketProtocol.client(clientSocket)) {
                String sentCipher = ch.send(expected);
                assertNotNull(sentCipher);
                assertEquals(expected, serverMsg.get(15, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("18. Truyền nhiều thông điệp liên tiếp trong cùng một phiên Socket")
    void test18SocketMultipleMessagesInOneSession() throws Exception {
        int port = findFreePort();
        ExecutorService pool = Executors.newSingleThreadExecutor();
        List<String> sentMessages = List.of(
                "Hello Server",
                "Xin chào Lab 4",
                "Nguyễn Ngọc Tú Vy - 1150070050",
                "Thông điệp tiếng Việt có dấu thứ tư"
        );
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            Future<List<String>> serverReceived = pool.submit(() -> {
                List<String> received = new ArrayList<>();
                try (Socket s = serverSocket.accept();
                        SocketProtocol.Channel ch = SocketProtocol.server(s)) {
                    for (int i = 0; i < sentMessages.size(); i++) {
                        received.add(ch.receive());
                    }
                }
                return received;
            });
            try (Socket clientSocket = new Socket("127.0.0.1", port);
                    SocketProtocol.Channel ch = SocketProtocol.client(clientSocket)) {
                for (String msg : sentMessages) {
                    ch.send(msg);
                }
                assertEquals(sentMessages, serverReceived.get(15, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("19. Từ chối thông điệp vượt giới hạn 16.000 byte UTF-8")
    void test19RejectOversizedMessage() throws Exception {
        int port = findFreePort();
        ExecutorService pool = Executors.newSingleThreadExecutor();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            Future<?> serverTask = pool.submit(() -> {
                try (Socket s = serverSocket.accept();
                        SocketProtocol.Channel ch = SocketProtocol.server(s)) {
                    // Đọc cho đến khi client đóng
                    try {
                        ch.receive();
                    } catch (Exception ignored) {
                    }
                } catch (Exception ignored) {
                }
            });

            try (Socket clientSocket = new Socket("127.0.0.1", port);
                    SocketProtocol.Channel ch = SocketProtocol.client(clientSocket)) {
                String oversized = "A".repeat(16001);
                assertTrue(oversized.getBytes(StandardCharsets.UTF_8).length > 16000);
                assertThrows(IllegalArgumentException.class, () -> ch.send(oversized));
            }
            serverTask.get(15, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("19b. Chấp nhận thông điệp đúng ngưỡng 16.000 byte UTF-8 qua Socket")
    void test19bExact16000ByteUtf8MessageAccepted() throws Exception {
        int port = findFreePort();
        ExecutorService pool = Executors.newSingleThreadExecutor();
        String exact16k = "B".repeat(16000);
        assertEquals(16000, exact16k.getBytes(StandardCharsets.UTF_8).length);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            Future<String> serverMsg = pool.submit(() -> {
                try (Socket s = serverSocket.accept();
                        SocketProtocol.Channel ch = SocketProtocol.server(s)) {
                    assertEquals(0, s.getSoTimeout());
                    return ch.receive();
                }
            });
            try (Socket clientSocket = new Socket("127.0.0.1", port);
                    SocketProtocol.Channel ch = SocketProtocol.client(clientSocket)) {
                assertEquals(0, clientSocket.getSoTimeout());
                ch.send(exact16k);
                assertEquals(exact16k, serverMsg.get(15, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("19c. Kiểm thử timeout bắt tay DH thực tế với kết nối TCP không phản hồi (mặc định 15 giây)")
    void test19cRealHandshakeTimeoutUnresponsivePeer() throws Exception {
        // Xác nhận giá trị timeout mặc định của chương trình vẫn là 15 giây
        assertEquals(15000, SocketProtocol.HANDSHAKE_TIMEOUT_MS);
        assertEquals(16000, SocketProtocol.MAX_MESSAGE_BYTES);
        assertEquals(12345, SocketProtocol.DEFAULT_PORT);

        // 1) Phía Client timeout khi Server chấp nhận TCP nhưng không gửi khóa DH
        int port1 = findFreePort();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try (ServerSocket silentServer = new ServerSocket(port1)) {
            CountDownLatch releaseSilentServer = new CountDownLatch(1);
            Future<?> serverHolder = pool.submit(() -> {
                try (Socket accepted = silentServer.accept()) {
                    releaseSilentServer.await(5, TimeUnit.SECONDS);
                } catch (Exception ignored) {
                }
            });
            try (Socket clientSocket = new Socket("127.0.0.1", port1)) {
                assertThrows(SocketTimeoutException.class,
                        () -> SocketProtocol.client(clientSocket, 400));
            } finally {
                releaseSilentServer.countDown();
                serverHolder.get(5, TimeUnit.SECONDS);
            }

            // 2) Phía Server timeout khi Client kết nối TCP nhưng không phản hồi khóa DH
            int port2 = findFreePort();
            try (ServerSocket serverSocket = new ServerSocket(port2)) {
                CountDownLatch releaseSilentClient = new CountDownLatch(1);
                Future<?> silentClient = pool.submit(() -> {
                    try (Socket s = new Socket("127.0.0.1", port2)) {
                        releaseSilentClient.await(5, TimeUnit.SECONDS);
                    } catch (Exception ignored) {
                    }
                });
                try (Socket accepted = serverSocket.accept()) {
                    assertThrows(SocketTimeoutException.class,
                            () -> SocketProtocol.server(accepted, 400));
                } finally {
                    releaseSilentClient.countDown();
                    silentClient.get(5, TimeUnit.SECONDS);
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("20. Kết nối lại tạo khóa phiên AES mới (fingerprint khác nhau)")
    void test20ReconnectGeneratesNewSessionKey() throws Exception {
        int port = findFreePort();
        List<String> logs = new CopyOnWriteArrayList<>();
        ServerWorker worker = new ServerWorker(port, logs::add);
        worker.start();
        try {
            String fp1;
            try (Socket s1 = new Socket("127.0.0.1", port);
                    SocketProtocol.Channel ch1 = SocketProtocol.client(s1)) {
                fp1 = ch1.keyFingerprint();
                ch1.send("Phiên kết nối thứ nhất");
            }

            // Chờ server ghi nhận client 1 ngắt và quay lại accept()
            Thread.sleep(300);

            String fp2;
            try (Socket s2 = new Socket("127.0.0.1", port);
                    SocketProtocol.Channel ch2 = SocketProtocol.client(s2)) {
                fp2 = ch2.keyFingerprint();
                ch2.send("Phiên kết nối thứ hai");
            }

            assertNotNull(fp1);
            assertNotNull(fp2);
            assertNotEquals(fp1, fp2, "Mỗi phiên kết nối phải sinh khóa phiên DH/AES mới.");
        } finally {
            worker.stop();
        }
    }

    @Test
    @DisplayName("21. Stop Server khi đang có Client kết nối và báo lỗi khi cổng bị chiếm dụng")
    void test21StopServerWhileClientConnected() throws Exception {
        int port = findFreePort();
        CountDownLatch clientAccepted = new CountDownLatch(1);
        List<String> logs = new CopyOnWriteArrayList<>();

        ServerWorker worker = new ServerWorker(port, line -> {
            logs.add(line);
            if (line.contains("Client kết nối:")) {
                clientAccepted.countDown();
            }
        });
        worker.start();
        assertTrue(worker.isRunning());

        // Kiểm tra xử lý cổng đã bị chiếm dụng
        ServerWorker duplicateWorker = new ServerWorker(port, msg -> {});
        assertThrows(Exception.class, duplicateWorker::start);

        try (Socket client = new Socket("127.0.0.1", port);
                SocketProtocol.Channel ch = SocketProtocol.client(client)) {
            assertTrue(clientAccepted.await(10, TimeUnit.SECONDS));
            ch.send("Tin nhắn trước khi Stop Server");
            Thread.sleep(150);

            // Stop server ngay khi client đang kết nối
            worker.stop();
            assertFalse(worker.isRunning());
        }
        assertTrue(logs.stream().anyMatch(l -> l.contains("Server đã dừng.")));
    }

    @Test
    @DisplayName("22. Start lại Server trên cùng cổng sau khi Stop thành công")
    void test22RestartServerAfterStop() throws Exception {
        int port = findFreePort();
        ServerWorker first = new ServerWorker(port, msg -> {});
        first.start();
        assertTrue(first.isRunning());
        first.stop();
        assertFalse(first.isRunning());

        CountDownLatch received = new CountDownLatch(1);
        ServerWorker restarted = new ServerWorker(port, line -> {
            if (line.contains("Sau khi Start lại")) {
                received.countDown();
            }
        });
        restarted.start();
        try {
            assertTrue(restarted.isRunning());
            try (Socket client = new Socket("127.0.0.1", port);
                    SocketProtocol.Channel ch = SocketProtocol.client(client)) {
                ch.send("Sau khi Start lại");
                assertTrue(received.await(10, TimeUnit.SECONDS));
            }
        } finally {
            restarted.stop();
        }
    }

    @Test
    @DisplayName("22b. Chức năng mật mã vẫn chạy khi chưa cấu hình SQL Server và báo rõ chưa lưu lịch sử")
    void test22bHistoryTryInsertWithoutSqlConfig() {
        DbConfig.clear();
        assertFalse(DbConfig.isReady());
        String status = HistoryDao.tryInsert("Alice", "GENERATE_KEY", "SUCCESS");
        assertTrue(status.contains("Chưa kết nối SQL Server"));
    }
}
