# LAB 5 – Hàm băm, chứng chỉ số và BCrypt

**Học phần:** An toàn và Bảo mật Hệ thống Thông tin  
**Sinh viên:** Nguyễn Ngọc Tú Vy – 1150070050 – 11_DH_TMDT  
**Giảng viên hướng dẫn:** ThS. Phạm Trọng Huynh  
**Báo cáo thực hành:** [LAB5_NguyenNgocTuVy_1150070050.docx](LAB5_NguyenNgocTuVy_1150070050.docx)

---

## 1. Mục tiêu thực hành

- Hiểu và cài đặt các hàm băm mật mã **MD5**, **SHA-1**, **SHA-256**, **SHA-512** bằng Java `MessageDigest`, kiểm chứng tính xác định và hiệu ứng tuyết lở.
- Xây dựng chức năng kiểm tra tính toàn vẹn tệp tin bằng **SHA-256** đọc theo khối 8 KB và tệp sidecar `.sha256` (`MATCH` / `MISMATCH`).
- Tạo chứng chỉ số **X.509 tự ký** (RSA 2048 bit, `SHA256withRSA`, thời hạn 365 ngày) bằng **BouncyCastle**, xuất định dạng PEM/CRT và đối chiếu bằng `certutil`.
- Cài đặt băm và xác thực mật khẩu an toàn bằng **BCrypt** (`cost = 12`, salt ngẫu nhiên, xử lý giới hạn 72 byte UTF-8) kết hợp đăng ký/đăng nhập trên **Microsoft SQL Server**.
- Tích hợp **JDBC** (`PreparedStatement`), lưu lịch sử thao tác vào SQL Server và kiểm thử tự động bằng **JUnit 5**.

## 2. Công nghệ và yêu cầu môi trường

- **Java:** OpenJDK 17 (Temurin 17.0.21)
- **Build tool:** Apache Maven 3.9.16
- **IDE:** Apache NetBeans (tương thích GUI Builder `.form`)
- **Giao diện:** Java Swing (`SwingWorker` cho các tác vụ chậm)
- **CSDL:** Microsoft SQL Server Express 2022 (16.00.1220), cổng TCP `14333`, Mixed Mode Authentication
- **Thư viện Maven:**
  - `com.microsoft.sqlserver:mssql-jdbc:12.8.1.jre11`
  - `org.bouncycastle:bcprov-jdk18on:1.78.1`
  - `org.bouncycastle:bcpkix-jdk18on:1.78.1`
  - `org.mindrot:jbcrypt:0.4`
  - `org.junit.jupiter:junit-jupiter:5.10.3` (scope `test`)

## 3. Cấu trúc thư mục

```text
LAB5/
├── README.md
├── LAB5_NguyenNgocTuVy_1150070050.docx
├── Source/
│   └── LAB5_HamBam/
│       ├── pom.xml
│       ├── .gitignore
│       └── src/
│           ├── main/java/week_05/   (10 lớp nghiệp vụ + 8 JFrame Form & 8 tệp .form)
│           └── test/java/week_05/   (Unit test & SQL Integration test JUnit 5)
├── SQL/
│   ├── 01_TAO_CSDL.sql
│   ├── 02_TAO_TAI_KHOAN.sql
│   └── 03_KIEM_TRA.sql
├── Data/
│   ├── hopdong.txt
│   ├── hopdong.txt.sha256
│   ├── lab5_certificate.pem.txt
│   └── lab5_certificate.crt
└── images/                          (24 ảnh minh chứng thực tế từ ứng dụng)
```

## 4. Hướng dẫn thiết lập SQL Server

Chạy bằng `sqlcmd` (Windows Authentication) từ thư mục gốc của bài LAB:

```powershell
sqlcmd -S .\SQLEXPRESS -E -C -i SQL\01_TAO_CSDL.sql
sqlcmd -S .\SQLEXPRESS -E -C -i SQL\02_TAO_TAI_KHOAN.sql -v SQL_PASSWORD="<MatKhauThucHanh>"
```

Hoặc mở các script bằng **SQL Server Management Studio (SSMS)** (bật `Query -> SQLCMD Mode` khi chạy `02_TAO_TAI_KHOAN.sql`). Tài khoản `lab5_user` chỉ được cấp quyền tối thiểu `SELECT` và `INSERT` trên 3 bảng `dbo.HashHistory`, `dbo.PasswordUsers`, `dbo.CertificateHistory`.

Để kiểm tra dữ liệu đã ghi:

```powershell
sqlcmd -S 127.0.0.1,14333 -U lab5_user -P "<MatKhauThucHanh>" -d LAB5_HamBam -C -i SQL\03_KIEM_TRA.sql
```

## 5. Hướng dẫn mở và chạy ứng dụng

### Mở bằng Apache NetBeans
1. Chọn **File -> Open Project...** và trỏ tới thư mục `Source/LAB5_HamBam`.
2. Nhấp phải project chọn **Clean and Build (Shift+F11)**.
3. Nhấn **Run Project (F6)** để mở menu chính `week_05.frm_Menu`, hoặc mở từng form và nhấn **Run File (Shift+F6)**.

### Chạy bằng Maven (Command Line)
```powershell
cd Source/LAB5_HamBam
mvn compile exec:java
```

### Kết nối SQL Server trên ứng dụng
1. Từ menu chính, bấm **Kết nối SQL Server**.
2. Cấu hình mặc định: `Server = 127.0.0.1`, `Port = 14333`, `Database = LAB5_HamBam`, `User = lab5_user`.
3. Nhập mật khẩu thực hành đã thiết lập vào ô **Password** (ô mặc định để trống) rồi bấm **Test Connection**.
4. Các chức năng băm văn bản, băm tệp, tạo chứng chỉ và BCrypt cục bộ vẫn hoạt động bình thường khi chưa kết nối SQL Server.

## 6. Hướng dẫn sử dụng 5 bài thực hành

- **Bài 5.1 (MD5):** Nhập văn bản (không tự trim khoảng trắng/xuống dòng), bấm **MD5 Hash** để xem chuỗi 32 ký tự HEX chữ thường.
- **Bài 5.2 (SHA):** Nhập văn bản, bấm **SHA Hash** để tính đồng thời SHA-1 (40), SHA-256 (64) và SHA-512 (128 ký tự HEX), ghi đủ 3 bản ghi vào `dbo.HashHistory`.
- **Bài 5.3 (File Hash):** Bấm **Choose File** (ví dụ `Data/hopdong.txt`), **File Hash** để tính SHA-256, **Save Hash** để tạo tệp sidecar `.sha256`, và **Verify Hash** để kiểm tra toàn vẹn (`MATCH` / `MISMATCH`).
- **Bài 5.4 (X.509):** Nhập thông tin chủ thể (`CN` bắt buộc, `C` gồm 2 chữ cái), bấm **Generate Certificate** để tạo chứng chỉ tự ký RSA 2048 bit + `SHA256withRSA`, bấm **Save Certificate** để xuất PEM/CRT (không xuất private key).
- **Bài 5.5 (BCrypt):** Nhập mật khẩu (>= 8 ký tự, <= 72 byte UTF-8), dùng **Hash Password** / **Verify Password** để kiểm thử cục bộ, và **Register SQL** / **Login SQL** để đăng ký/đăng nhập với bảng `dbo.PasswordUsers`.

## 7. Kiểm thử tự động và kết quả thực tế

```powershell
cd Source/LAB5_HamBam

# 1. Chạy Unit Test độc lập với SQL Server
mvn clean test

# 2. Chạy đầy đủ Unit Test + SQL Integration Test (kết nối SQL Server thật)
$env:LAB5_SQL_PASSWORD = "<MatKhauThucHanh>"
mvn clean verify
```

**Kết quả thực tế trên máy thực hành:**
- **Unit Test (`mvn clean test`):** `Tests run: 8, Failures: 0, Errors: 0, Skipped: 0` – **BUILD SUCCESS**.
- **Integration Test (`mvn verify` với SQL Server thật):** `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0` – **BUILD SUCCESS** (tổng **12/12 PASS**).
- **Đối chiếu độc lập:**
  - `certutil -hashfile Data/hopdong.txt SHA256` khớp 100%: `b4ec0e76b621ad4ac438ead1a74b56a6e9031f11ba59e92eb972d8792e68f21e`.
  - `certutil -dump Data/lab5_certificate.crt`: `Signature matches Public Key`, `Cert Hash(sha256): 853ccffd6b25d02502502f304dc10b4cf452dddde109b19cae3f0e9b5981be5a` khớp 100% với ứng dụng và SQL Server.

## 8. Một số ảnh minh chứng

| Menu chính | Kiểm tra toàn vẹn tệp (MATCH) |
|---|---|
| ![Menu chính](images/01_MenuChinh.png) | ![File Hash MATCH](images/11_FileHash_MATCH.png) |

| Chứng chỉ X.509 tự ký | BCrypt Login SQL thành công |
|---|---|
| ![X.509](images/15_X509_Generate.png) | ![BCrypt Login](images/25_BCrypt_Login_ThanhCong.png) |

## 9. Lưu ý bảo mật

- **MD5 và SHA-1** đã có va chạm thực tế (MD5 bị phá hoàn toàn, SHA-1 có tấn công SHAttered 2017) – chỉ dùng cho mục đích học tập; trong thực tế cần dùng **SHA-256** hoặc **SHA-512**.
- **SHA-256** chỉ đảm bảo tính toàn vẹn khi giá trị băm đối chiếu được cung cấp qua kênh đáng tin cậy, không tự chứng minh danh tính người gửi (cần chữ ký số hoặc HMAC).
- **Chứng chỉ tự ký (Self-signed X.509)** chỉ phục vụ môi trường thực hành/phát triển, không mặc nhiên được trình duyệt hoặc hệ điều hành tin cậy và không được cài vào Trusted Root CA của hệ thống. Không xuất hoặc đưa private key vào kho mã nguồn.
- **Mật khẩu** không bao giờ được lưu dạng rõ hoặc băm trực tiếp bằng MD5/SHA-256; phải dùng hàm băm chậm có salt ngẫu nhiên như **BCrypt** (`cost >= 12`), đồng thời kiểm soát giới hạn 72 byte UTF-8.
- Tham số JDBC `trustServerCertificate=true` chỉ dùng cho SQL Server local trong phạm vi bài LAB. Không lưu mật khẩu SQL vào mã nguồn hoặc kho GitHub.
