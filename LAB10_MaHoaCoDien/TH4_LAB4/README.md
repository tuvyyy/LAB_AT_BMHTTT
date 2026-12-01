# TH4 - LAB 4: Trao đổi khóa Diffie–Hellman và TCP Socket

Bài thực hành thuộc học phần **An toàn và Bảo mật Hệ thống Thông tin** (Trường Đại học Tài nguyên và Môi trường TP.HCM). Chương trình được xây dựng bằng Java 17 (Maven, Java Swing, Apache NetBeans GUI Builder), sử dụng thư viện mật mã chuẩn JCA/JCE và Microsoft SQL Server để lưu lịch sử sự kiện.

- **Sinh viên thực hiện:** Nguyễn Ngọc Tú Vy
- **MSSV:** 1150070050
- **Lớp:** 11_DH_TMDT
- **Giảng viên hướng dẫn:** ThS. Phạm Trọng Huynh

## Nội dung thực hành

- **Bài 4.1 – Giao thức Diffie–Hellman (Alice – Bob – DESCS):**
  - Sinh cặp khóa Diffie–Hellman 2048 bit (`frm_Alice`) và sinh khóa cùng tham số `p, g` (`frm_Bob`).
  - Trao đổi khóa công khai qua `data_lab4/A.pub`, `data_lab4/B.pub` (kiểm tra nhóm DH tối thiểu 2048 bit, từ chối nhóm yếu 512/1024 bit; khóa riêng chỉ tồn tại trong bộ nhớ); khi tạo lại cặp khóa DH giữa phiên, tự động xóa trạng thái `peerKey` cũ trên giao diện, xóa shared secret cũ và xóa tệp khóa DES cũ (`A.txt`/`B.txt`, thông báo lỗi rõ nếu xóa thất bại), yêu cầu nạp lại khóa đối phương trước khi tính bí mật chung mới.
  - Tính độc lập shared secret (256 byte), đối chiếu vân tay SHA-256 rút gọn (16 ký tự HEX) và dẫn xuất khóa DES 8 byte (`data_lab4/A.txt`, `data_lab4/B.txt`).
  - Mã hóa và giải mã văn bản tiếng Việt UTF-8 bằng DES/CBC/PKCS5Padding (IV 8 byte ngẫu nhiên), lưu/mở tệp bản mã `.txt` và kiểm thử 3 trường hợp khóa lỗi (ký tự không phải HEX, sai độ dài, khóa 16 HEX đúng định dạng nhưng sai 56-bit hiệu dụng) trên `frm_DESCS`.
- **Bài 4.2 – Diffie–Hellman kết hợp TCP Socket:**
  - Giao thức bắt tay DH trên TCP Socket (cổng mặc định `12345`, timeout bắt tay 15 giây, giới hạn thông điệp ứng dụng 16.000 byte UTF-8), sinh khóa phiên AES-128 mới cho mỗi kết nối và mã hóa xác thực bằng AES/GCM/NoPadding (IV 12 byte, tag 128 bit).
  - Chế độ dòng lệnh (CLI) với hai tiến trình Java độc lập: `socket_Server` và `socket_Client`.
  - Chế độ giao diện Swing đa luồng: `frm_socket_Server` (`ServerWorker`) và `frm_socket_Client` (`SwingWorker`), hỗ trợ Start/Stop giải phóng cổng và Disconnect/Connect tạo khóa phiên mới.
- **SQL Server và lịch sử thao tác:**
  - Cơ sở dữ liệu `LAB4_DHSocket`, bảng `dbo.EventHistory` (5 cột: `id`, `event_time`, `actor`, `action_name`, `result_status`), tài khoản phân quyền tối thiểu `lab4_user` (chỉ `SELECT` và `INSERT`), sử dụng `PreparedStatement`.
  - Form `frm_KetNoiSQL` và `frm_LichSu` hiển thị 50 sự kiện gần nhất; không lưu bản rõ, bản mã, khóa riêng, bí mật chung, khóa DES/AES hay mật khẩu vào CSDL.

## Môi trường sử dụng

Java JDK 17 (Temurin 17.0.21), Apache Maven 3.9.16, Apache NetBeans IDE 31, Java Swing, Microsoft SQL Server Express 16.00.1220 (TCP/IP `127.0.0.1:14333`, Mixed Mode), Microsoft JDBC Driver `12.8.1.jre11` và JUnit 5 (`5.10.3`).

## Cấu trúc thư mục

- [Source/LAB4_DHSocket](Source/LAB4_DHSocket/): Dự án Maven gồm 9 lớp xử lý/CLI, 8 JFrame Form kèm 8 tệp `.form` hợp lệ và bộ kiểm thử JUnit 5 (33 test).
- [SQL](SQL/): Kịch bản `01_Tao_CSDL.sql`, `02_Tao_User_SQL.sql` và `03_Kiem_Tra.sql`.
- [IMG](IMG/): 25 ảnh minh chứng kết quả chạy thực tế.
- [Báo cáo thực hành](BaoCao_TH4_LAB4.docx): Báo cáo chi tiết lý thuyết, sơ đồ nguyên lý, bảng kiểm thử, ảnh minh chứng và nhận xét bảo mật.

## Hướng dẫn cài đặt và chạy

### 1. Tạo cơ sở dữ liệu và tài khoản SQL Server

Chạy theo thứ tự bằng `sqlcmd` (Windows Authentication) hoặc SSMS (bật SQLCMD Mode cho script 02):

```powershell
sqlcmd -S .\SQLEXPRESS -E -i SQL\01_Tao_CSDL.sql
sqlcmd -S .\SQLEXPRESS -E -i SQL\02_Tao_User_SQL.sql -v SQL_PASSWORD="<MatKhauThucHanh>"
```

Đối chiếu dữ liệu lịch sử sau khi chạy chương trình:

```powershell
sqlcmd -S .\SQLEXPRESS -E -W -s " | " -i SQL\03_Kiem_Tra.sql
```

### 2. Build và kiểm thử bằng Apache Maven

Mở terminal tại thư mục `Source/LAB4_DHSocket`:

```powershell
# Chế độ 1: Chạy 31 unit test độc lập (không phụ thuộc SQL Server)
mvn test -Dtest=Lab4CryptoAndSocketTest

# Chế độ 2: Chạy toàn bộ 33 test (gồm 2 integration test SQL Server)
$env:LAB4_SQL_PASSWORD = "<MatKhauThucHanh>"
# Tùy chọn nếu khác mặc định: LAB4_SQL_SERVER (127.0.0.1), LAB4_SQL_PORT (14333),
# LAB4_SQL_DB (LAB4_DHSocket), LAB4_SQL_USER (lab4_user)
mvn clean verify

# Khởi chạy cửa sổ chính frm_Menu
mvn exec:java
```

### 3. Mở và chạy bằng Apache NetBeans IDE

1. Chọn **File → Open Project...** và chọn `Source/LAB4_DHSocket`.
2. Nhấn **Shift+F11** (Clean and Build), sau đó nhấn **F6** (Run Project) để chạy `week_04.frm_Menu`.
3. Mở bất kỳ tệp `frm_*.java` nào để xem hoặc chỉnh sửa trực tiếp trong tab **Design**.

### 4. Chạy chế độ dòng lệnh (CLI) hai tiến trình riêng

Mở hai cửa sổ terminal tại `Source/LAB4_DHSocket` sau khi biên dịch (`mvn compile`):

```powershell
# Terminal 1 - Server (chạy trước)
java -Dfile.encoding=UTF-8 -cp target\classes week_04.socket_Server 12345

# Terminal 2 - Client (nhập từng thông điệp UTF-8, gõ exit để thoát)
java -Dfile.encoding=UTF-8 -cp target\classes week_04.socket_Client 127.0.0.1 12345
```

### 5. Kết nối SQL Server trên giao diện

Từ `frm_Menu`, chọn **Kết nối SQL Server**, giữ mặc định `127.0.0.1`, cổng `14333`, database `LAB4_DHSocket`, user `lab4_user`, nhập mật khẩu thực hành đã tạo ở bước 1 và bấm **Test Connection**.

## Tóm tắt kết quả

- Bộ kiểm thử JUnit 5 đạt **33/33 PASS** (31 unit test độc lập không cần SQL Server và 2 integration test SQL Server).
- Cả 8 tệp `.form` đã được kiểm tra đồng bộ XML–Java và mở trực tiếp trong Apache NetBeans IDE 31 với 0 lỗi.
- Đã kiểm thử thực tế Alice/Bob (gồm từ chối nhóm DH yếu 512/1024 bit và tạo lại khóa giữa phiên), DESCS (gồm 3 trường hợp khóa lỗi và khôi phục giải mã bằng khóa đúng), Socket CLI (2 tiến trình), Socket Swing (Start/Stop, Connect/Disconnect/Reconnect, Connection refused, timeout bắt tay thực tế) và SQL Server (31 sự kiện đối chiếu khớp giữa `frm_LichSu` và `03_Kiem_Tra.sql`).
- Do môi trường thực hành chưa có máy thứ hai hoặc máy ảo khả dụng, tình huống truyền nhận dữ liệu giữa hai máy qua mạng LAN chưa được kiểm thử.
- Chi tiết kết quả, sơ đồ nguyên lý, bảng kiểm thử, phân tích bảo mật và 25 ảnh minh chứng được trình bày trong [BaoCao_TH4_LAB4.docx](BaoCao_TH4_LAB4.docx).
