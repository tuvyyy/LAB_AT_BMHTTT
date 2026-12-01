# TH4 - LAB 4: Trao đổi khóa Diffie–Hellman và TCP Socket

Bài thực hành thuộc học phần An toàn và Bảo mật Hệ thống Thông tin.

## Nội dung thực hành

- Bài 4.1: Trao đổi khóa Diffie–Hellman 2048 bit giữa Alice và Bob, dẫn xuất khóa DES, mã hóa và giải mã DES-CBC.
- Bài 4.2: TCP Socket kết hợp Diffie–Hellman và AES-GCM ở chế độ CLI và Java Swing.
- Kết nối SQL Server, ghi và truy xuất lịch sử thao tác, không lưu thông điệp hoặc khóa mật mã.

## Môi trường

Java 17, Maven, Apache NetBeans, Swing, SQL Server Express, JDBC và JUnit 5.

## Cấu trúc

- `Source/LAB4_DHSocket/`: project Maven.
- `SQL/`: script tạo cơ sở dữ liệu, tài khoản và truy vấn lịch sử.
- `IMG/`: ảnh minh chứng.
- `BaoCao_TH4_LAB4.docx`: báo cáo thực hành.

## Kết quả

Theo kết quả kiểm thử trên máy thực hành, 33/33 kiểm thử JUnit đạt, gồm 31 kiểm thử độc lập và 2 kiểm thử tích hợp SQL Server. Tình huống truyền nhận qua LAN giữa hai máy riêng biệt chưa được kiểm thử.

Đang bổ sung mã nguồn và các tệp minh chứng vào repository.
