# TH4 - LAB 4: Trao đổi khóa Diffie–Hellman và TCP Socket

**Học phần:** An toàn và Bảo mật Hệ thống Thông tin  
**Sinh viên:** Nguyễn Ngọc Tú Vy – 1150070050 – 11_DH_TMDT  
**Giảng viên:** ThS. Phạm Trọng Huynh

## Nội dung thực hành

- Bài 4.1: Trao đổi khóa Diffie–Hellman 2048 bit giữa Alice và Bob, đối chiếu bí mật chung, dẫn xuất khóa DES và thực hiện mã hóa, giải mã bằng DES-CBC.
- Bài 4.2: Truyền nhận thông điệp qua TCP Socket kết hợp Diffie–Hellman và AES-GCM ở chế độ CLI và Java Swing.
- Kết nối SQL Server, lưu và tra cứu lịch sử thao tác mà không lưu thông điệp hoặc khóa mật mã.
- Kiểm thử các trường hợp lỗi và nhận xét về nguy cơ tấn công người đứng giữa (MITM).

## Môi trường

Java 17, Apache Maven, Apache NetBeans, Java Swing, SQL Server Express, Microsoft JDBC Driver và JUnit 5.

## Cấu trúc thư mục

- [Source](Source/LAB4_DHSocket/): Project Maven, mã nguồn Java, 8 form NetBeans và bộ kiểm thử JUnit.
- [SQL](SQL/): Script tạo cơ sở dữ liệu, tài khoản và truy vấn lịch sử.
- [IMG](IMG/): 25 ảnh minh chứng thực hành.
- [Báo cáo thực hành](BaoCao_TH4_LAB4.docx): Nội dung thực hiện, sơ đồ, kết quả kiểm thử và nhận xét.

## Hướng dẫn chạy

Tại thư mục TH4_LAB4, tạo cơ sở dữ liệu và tài khoản bằng SQL Server Management Studio (SQLCMD Mode đối với script 02) hoặc chạy:

~~~powershell
sqlcmd -S .\SQLEXPRESS -E -i SQL\01_Tao_CSDL.sql
sqlcmd -S .\SQLEXPRESS -E -i SQL\02_Tao_User_SQL.sql -v SQL_PASSWORD="<MatKhauThucHanh>"
~~~

Mở project Source/LAB4_DHSocket bằng NetBeans, chọn Clean and Build rồi nhấn F6. Hoặc mở terminal tại thư mục project và chạy:

~~~powershell
mvn compile exec:java
~~~

Trên menu chính, chọn Kết nối SQL Server. Cấu hình mặc định: 127.0.0.1, cổng 14333, database LAB4_DHSocket, tài khoản lab4_user. Nhập mật khẩu thực hành đã thiết lập. Dùng SQL/03_Kiem_Tra.sql để đối chiếu lịch sử.

Để chạy TCP Socket CLI, mở hai terminal tại thư mục project sau khi biên dịch (mvn compile):

~~~powershell
# Terminal 1 - Server
java "-Dfile.encoding=UTF-8" -cp target/classes week_04.socket_Server 12345

# Terminal 2 - Client
java "-Dfile.encoding=UTF-8" -cp target/classes week_04.socket_Client 127.0.0.1 12345
~~~

Nhập thông điệp tại Client và gõ exit để ngắt kết nối.

## Kiểm thử và kết quả

~~~powershell
mvn test -Dtest=Lab4CryptoAndSocketTest

# Chạy thêm kiểm thử tích hợp SQL Server
$env:LAB4_SQL_PASSWORD = "<MatKhauThucHanh>"
mvn clean verify
~~~

Bộ kiểm thử cần môi trường đồ họa cho ca kiểm thử Swing. Nên chạy trên bản project riêng, không chứa khóa hoặc dữ liệu thực hành cần giữ lại. Có thể cấu hình LAB4_SQL_SERVER, LAB4_SQL_PORT, LAB4_SQL_DB và LAB4_SQL_USER nếu khác mặc định.

Kết quả trên máy thực hành: 31/31 kiểm thử độc lập và 2/2 kiểm thử tích hợp SQL Server đạt, tổng cộng 33/33. Đã kiểm tra trao đổi khóa, DES-CBC, AES-GCM, TCP Socket CLI/Swing và ghi nhận 31 sự kiện trong phiên minh chứng SQL Server.

Tình huống truyền nhận giữa hai máy riêng biệt qua mạng LAN chưa được kiểm thử. Chi tiết các bước và hình ảnh kết quả được trình bày trong báo cáo Word. Không đưa mật khẩu hoặc khóa phát sinh khi chạy chương trình lên GitHub.
