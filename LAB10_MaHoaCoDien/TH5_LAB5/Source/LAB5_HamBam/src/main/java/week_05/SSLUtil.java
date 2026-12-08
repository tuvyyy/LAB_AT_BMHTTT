package week_05;

import java.io.ByteArrayInputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.X500NameBuilder;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

/**
 * Bài 5.4 - Tạo chứng chỉ X.509 TỰ KÝ (self-signed): cặp khóa RSA 2048 bit, chữ ký SHA256withRSA, hạn 365 ngày.
 * Dùng thư viện BouncyCastle (bcpkix). Chỉ phục vụ thực hành - chứng chỉ thực tế do CA cấp.
 */
public final class SSLUtil {

    public static final int RSA_KEY_SIZE = 2048;
    public static final long VALIDITY_DAYS = 365L;

    private SSLUtil() {
    }

    public static X509Certificate generate(String cn, String o, String ou, String l, String st, String c)
            throws Exception {
        if (cn == null || cn.isBlank()) {
            throw new IllegalArgumentException("CN (Common Name) không được để trống.");
        }
        String country = c == null ? "" : c.trim();
        if (!country.isEmpty() && !country.matches("[A-Za-z]{2}")) {
            throw new IllegalArgumentException("C (Country) phải là mã 2 chữ cái, ví dụ VN.");
        }

        // 1) Tạo cặp khóa RSA 2048 bit
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(RSA_KEY_SIZE, new SecureRandom());
        KeyPair kp = gen.generateKeyPair();

        // 2) Xây dựng tên chủ thể (Subject / Issuer giống nhau do tự ký)
        X500NameBuilder dn = new X500NameBuilder(BCStyle.INSTANCE);
        dn.addRDN(BCStyle.CN, cn.trim());
        add(dn, BCStyle.O, o);
        add(dn, BCStyle.OU, ou);
        add(dn, BCStyle.L, l);
        add(dn, BCStyle.ST, st);
        add(dn, BCStyle.C, country.toUpperCase());
        X500Name name = dn.build();

        Instant now = Instant.now();
        BigInteger serial = new BigInteger(64, new SecureRandom()).setBit(63);
        JcaX509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(
                name,
                serial,
                Date.from(now.minusSeconds(60)),
                Date.from(now.plusSeconds(VALIDITY_DAYS * 24 * 3600)),
                name,
                kp.getPublic()
        );

        // 3) Ký chứng chỉ bằng SHA256withRSA
        X509Certificate cert = new JcaX509CertificateConverter()
                .getCertificate(builder.build(new JcaContentSignerBuilder("SHA256withRSA").build(kp.getPrivate())));

        // 4) Tự kiểm tra chữ ký và thời hạn hiệu lực
        cert.verify(kp.getPublic());
        cert.checkValidity();
        return cert;
    }

    private static void add(X500NameBuilder b, ASN1ObjectIdentifier oid, String v) {
        if (v != null && !v.isBlank()) {
            b.addRDN(oid, v.trim());
        }
    }

    /** Định dạng PEM: Base64 của DER, 64 ký tự mỗi dòng, giữa 2 dòng BEGIN/END. */
    public static String toPem(X509Certificate cert) throws Exception {
        String b64 = Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(cert.getEncoded());
        return "-----BEGIN CERTIFICATE-----\n" + b64 + "\n-----END CERTIFICATE-----\n";
    }

    /** Đọc lại chứng chỉ X.509 từ chuỗi PEM. */
    public static X509Certificate fromPem(String pem) throws Exception {
        if (pem == null || pem.isBlank()) {
            throw new IllegalArgumentException("Nội dung PEM không được để trống.");
        }
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        try (ByteArrayInputStream in = new ByteArrayInputStream(pem.getBytes(StandardCharsets.UTF_8))) {
            return (X509Certificate) cf.generateCertificate(in);
        }
    }

    public static String fingerprint(X509Certificate cert) throws Exception {
        return HashUtil.toHex(MessageDigest.getInstance("SHA-256").digest(cert.getEncoded()));
    }

    public static int keySize(X509Certificate cert) {
        if (cert.getPublicKey() instanceof RSAPublicKey rsa) {
            return rsa.getModulus().bitLength();
        }
        return -1;
    }

    /** Tóm tắt thông tin chứng chỉ để hiển thị lên form. */
    public static String describe(X509Certificate cert) throws Exception {
        int bits = keySize(cert);
        return "Subject            : " + cert.getSubjectX500Principal().getName() + "\n"
                + "Issuer             : " + cert.getIssuerX500Principal().getName() + "\n"
                + "Serial             : " + cert.getSerialNumber().toString(16).toUpperCase() + "\n"
                + "Valid From         : " + cert.getNotBefore() + "\n"
                + "Valid To           : " + cert.getNotAfter() + "\n"
                + "Signature Algorithm: " + cert.getSigAlgName() + "\n"
                + "Public Key         : " + cert.getPublicKey().getAlgorithm()
                + (bits > 0 ? " (" + bits + " bit)" : "") + "\n"
                + "SHA-256 Fingerprint: " + fingerprint(cert);
    }
}
