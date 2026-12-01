package week_04;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.interfaces.DHPublicKey;
import javax.crypto.spec.DHParameterSpec;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Tiện ích Lab 4: Diffie-Hellman 2048 bit, dẫn xuất khóa phiên,
 * DES-CBC (minh họa) và AES-GCM (dùng cho kênh TCP Socket).
 */
public final class CryptoUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private CryptoUtil() {
    }

    // ---------------- Đổi định dạng ----------------
    public static String toHex(byte[] data) {
        if (data == null) {
            throw new IllegalArgumentException("Dữ liệu không được rỗng.");
        }
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) {
            sb.append(String.format("%02X", b & 0xFF));
        }
        return sb.toString();
    }

    public static byte[] fromHex(String hex) {
        if (hex == null) {
            throw new IllegalArgumentException("Khóa HEX không hợp lệ.");
        }
        String s = hex.trim();
        if (s.isEmpty() || s.length() % 2 != 0 || !s.matches("[0-9A-Fa-f]+")) {
            throw new IllegalArgumentException("Khóa HEX không hợp lệ.");
        }
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16);
        }
        return out;
    }

    public static String toBase64(byte[] data) {
        if (data == null) {
            throw new IllegalArgumentException("Dữ liệu không được rỗng.");
        }
        return Base64.getEncoder().encodeToString(data);
    }

    public static byte[] fromBase64(String s) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException("Dữ liệu không phải Base64 hợp lệ.");
        }
        try {
            return Base64.getDecoder().decode(s.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Dữ liệu không phải Base64 hợp lệ.", ex);
        }
    }

    // ---------------- Diffie-Hellman ----------------
    /** Alice: tạo cặp khóa DH 2048 bit (Java dùng sẵn số nguyên tố p và phần tử sinh g chuẩn). */
    public static KeyPair generateDhKeyPair() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("DH");
        gen.initialize(2048, RANDOM);
        return gen.generateKeyPair();
    }

    /** Bob: tạo cặp khóa DH dùng CÙNG tham số p, g với khóa công khai của Alice. */
    public static KeyPair generateDhKeyPair(PublicKey peer) throws Exception {
        if (!(peer instanceof DHPublicKey dhPeer)) {
            throw new IllegalArgumentException("Khóa công khai DH không hợp lệ.");
        }
        validateDhPublicKey(dhPeer);
        KeyPairGenerator gen = KeyPairGenerator.getInstance("DH");
        gen.initialize(dhPeer.getParams(), RANDOM);
        return gen.generateKeyPair();
    }

    /** Khóa công khai dạng byte X.509 -> đối tượng PublicKey (có kiểm tra tính hợp lệ DH). */
    public static PublicKey importPublicKey(byte[] x509) throws Exception {
        if (x509 == null || x509.length == 0) {
            throw new IllegalArgumentException("Khóa công khai DH rỗng.");
        }
        PublicKey key = KeyFactory.getInstance("DH").generatePublic(new X509EncodedKeySpec(x509));
        if (!(key instanceof DHPublicKey dhKey)) {
            throw new IllegalArgumentException("Khóa công khai không phải Diffie-Hellman.");
        }
        validateDhPublicKey(dhKey);
        return dhKey;
    }

    /** Kiểm tra tính hợp lệ của khóa công khai DH: nhóm p >= 2048 bit, 1 < g < p - 1, 1 < y < p - 1. */
    public static void validateDhPublicKey(DHPublicKey dhKey) {
        DHParameterSpec params = dhKey.getParams();
        if (params == null || params.getP() == null || params.getG() == null) {
            throw new IllegalArgumentException("Thiếu tham số p, g của khóa công khai DH.");
        }
        BigInteger p = params.getP();
        BigInteger g = params.getG();
        BigInteger y = dhKey.getY();
        BigInteger pMinusOne = p.subtract(BigInteger.ONE);
        if (p.bitLength() < 2048 || g.compareTo(BigInteger.ONE) <= 0 || g.compareTo(pMinusOne) >= 0) {
            throw new IllegalArgumentException(
                    "Tham số p, g của khóa công khai DH không hợp lệ (yêu cầu nhóm DH tối thiểu 2048 bit).");
        }
        if (y == null || y.compareTo(BigInteger.ONE) <= 0 || y.compareTo(pMinusOne) >= 0) {
            throw new IllegalArgumentException("Giá trị khóa công khai DH nằm ngoài miền hợp lệ.");
        }
    }

    /** Bí mật chung: Alice tính (B^a mod p), Bob tính (A^b mod p) -> hai kết quả GIỐNG NHAU. */
    public static byte[] sharedSecret(PrivateKey mine, PublicKey peer) throws Exception {
        if (mine == null || peer == null) {
            throw new IllegalArgumentException("Khóa riêng hoặc khóa công khai đối phương bị thiếu.");
        }
        if (peer instanceof DHPublicKey dhPeer) {
            validateDhPublicKey(dhPeer);
        }
        KeyAgreement ka = KeyAgreement.getInstance("DH");
        ka.init(mine);
        ka.doPhase(peer, true);
        return ka.generateSecret();
    }

    /** Dấu vân tay ngắn để so sánh nhanh bí mật chung giữa hai bên (16 ký tự HEX đầu của SHA-256). */
    public static String fingerprint(byte[] secret) throws Exception {
        if (secret == null || secret.length == 0) {
            throw new IllegalArgumentException("Bí mật chung không hợp lệ.");
        }
        return toHex(MessageDigest.getInstance("SHA-256").digest(secret)).substring(0, 16);
    }

    /** Khóa DES 8 byte = 8 byte đầu của SHA-256("LAB4-DES" || bí mật chung). */
    public static byte[] deriveDesKey(byte[] secret) throws Exception {
        if (secret == null || secret.length == 0) {
            throw new IllegalArgumentException("Bí mật chung không hợp lệ.");
        }
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        sha.update("LAB4-DES".getBytes(StandardCharsets.US_ASCII));
        return Arrays.copyOf(sha.digest(secret), 8);
    }

    /** Khóa AES 16 byte cho kênh socket = 16 byte đầu của SHA-256("LAB4-AES" || bí mật chung). */
    public static byte[] deriveAesKey(byte[] secret) throws Exception {
        if (secret == null || secret.length == 0) {
            throw new IllegalArgumentException("Bí mật chung không hợp lệ.");
        }
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        sha.update("LAB4-AES".getBytes(StandardCharsets.US_ASCII));
        return Arrays.copyOf(sha.digest(secret), 16);
    }

    // ---------------- DES (form DESCS) ----------------
    /** DES-CBC, khóa 8 byte HEX (16 ký tự). Bản mã = Base64(IV 8 byte || dữ liệu). */
    public static String encryptDes(String text, String keyHex) throws Exception {
        if (text == null) {
            throw new IllegalArgumentException("Bản rõ không được null.");
        }
        byte[] iv = new byte[8];
        RANDOM.nextBytes(iv);
        Cipher c = Cipher.getInstance("DES/CBC/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE, desKey(keyHex), new IvParameterSpec(iv));
        byte[] enc = c.doFinal(text.getBytes(StandardCharsets.UTF_8));
        byte[] out = new byte[8 + enc.length];
        System.arraycopy(iv, 0, out, 0, 8);
        System.arraycopy(enc, 0, out, 8, enc.length);
        return toBase64(out);
    }

    public static String decryptDes(String encoded, String keyHex) throws Exception {
        byte[] all = fromBase64(encoded);
        if (all.length < 16 || (all.length - 8) % 8 != 0) {
            throw new IllegalArgumentException("Bản mã quá ngắn hoặc sai độ dài khối DES.");
        }
        Cipher c = Cipher.getInstance("DES/CBC/PKCS5Padding");
        c.init(Cipher.DECRYPT_MODE, desKey(keyHex), new IvParameterSpec(Arrays.copyOf(all, 8)));
        return new String(c.doFinal(all, 8, all.length - 8), StandardCharsets.UTF_8);
    }

    private static SecretKeySpec desKey(String keyHex) {
        byte[] key = fromHex(keyHex);
        if (key.length != 8) {
            throw new IllegalArgumentException(
                    "Khóa DES phải 8 byte = 16 ký tự HEX. Bấm Open Alice's Key / Open Bob's Key.");
        }
        return new SecretKeySpec(key, "DES");
    }

    // ---------------- AES-GCM (kênh socket) ----------------
    /** Bản mã = Base64(IV 12 byte || dữ liệu || tag 16 byte). */
    public static String encryptAesGcm(String plain, byte[] aesKey) throws Exception {
        if (plain == null) {
            throw new IllegalArgumentException("Thông điệp không được null.");
        }
        if (aesKey == null || (aesKey.length != 16 && aesKey.length != 24 && aesKey.length != 32)) {
            throw new IllegalArgumentException("Khóa AES không hợp lệ.");
        }
        byte[] iv = new byte[12];
        RANDOM.nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(aesKey, "AES"), new GCMParameterSpec(128, iv));
        byte[] enc = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        byte[] out = new byte[12 + enc.length];
        System.arraycopy(iv, 0, out, 0, 12);
        System.arraycopy(enc, 0, out, 12, enc.length);
        return toBase64(out);
    }

    public static String decryptAesGcm(String encoded, byte[] aesKey) throws Exception {
        if (aesKey == null || (aesKey.length != 16 && aesKey.length != 24 && aesKey.length != 32)) {
            throw new IllegalArgumentException("Khóa AES không hợp lệ.");
        }
        byte[] all = fromBase64(encoded);
        if (all.length < 28) {
            throw new IllegalArgumentException("Bản mã không hợp lệ.");
        }
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(aesKey, "AES"), new GCMParameterSpec(128, all, 0, 12));
        return new String(c.doFinal(all, 12, all.length - 12), StandardCharsets.UTF_8);
    }
}
