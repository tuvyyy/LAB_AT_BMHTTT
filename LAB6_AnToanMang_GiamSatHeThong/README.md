# LAB 6 - AN TOÀN MẠNG VÀ GIÁM SÁT HỆ THỐNG

> **Học phần:** Thực hành Bảo mật thông tin nâng cao  
> **Sinh viên:** Nguyễn Ngọc Tú Vy – 1150070050 – 11_DH_TMDT  
> **Ngày thực hành:** 16–17/12/2026  
> **Môi trường chuẩn:** Python 3.12 – Visual Studio Code – Windows 10/11  
> **Phạm vi thực hành:** Cục bộ `127.0.0.1` và mạng riêng được phép quản lý  

---

**Báo cáo Word:** [11_DH_TMDT-Lab6_1150070050_NguyenNgocTuVy.docx](./11_DH_TMDT-Lab6_1150070050_NguyenNgocTuVy.docx)

## 1. Giới thiệu

LAB 6 thực hành các kỹ thuật cơ bản về an toàn mạng và giám sát hệ thống trên một máy Windows đóng vai trò đồng thời là máy khách và máy chủ:

| Bài | Chủ đề | Tập tin chính |
| --- | --- | --- |
| Môi trường | Kiểm tra Python, `.venv`, thư viện, Npcap và loopback | `hello.py`, `python_co_ban.py`, `kiem_tra_moi_truong.py` |
| Bài 01 | Tạo Web Server 3 bậc (văn bản, phân nhánh 200/404, HTML UTF-8) | `webserver/webserver_b1.py`, `webserver/webserver.py`, `webserver/webserver-html.py` |
| Bài 02 | Đối chiếu IPv4 và MAC của Default Gateway bằng ARP (Scapy) | `netscanner/network_scanner.py` |
| Bài 03 | Bắt gói TCP trên giao diện loopback và phân tích bắt tay 3 bước | `netcapture/network_capture.py` |
| Bài 04 | Kiểm tra trạng thái cổng TCP trước và sau khi dừng Web Server | `portscanner/port_scanner.py` |
| Bài 05 | Quan sát ICMP Ping cục bộ và chỉnh sửa bản sao gói tin ngoại tuyến | `icmp/icmp_listen.py`, `icmp/icmp_change.py` |
| Bài 06 | Giám sát tài nguyên hệ thống (`psutil`) và thông báo Telegram / ngoại tuyến | `monitor/monitor_b1.py`, `monitor/monitor.py`, `monitor/get_chat_id.py`, `monitor/send_test.py`, `monitor/monitor-bot.py`, `monitor/monitor-bot-offline.py` |
| Mở rộng | Giao diện Tkinter Port Scanner và bổ sung chỉ số Disk | `mo_rong/port_gui.py`, `monitor/monitor-bot-disk.py`, `monitor/monitor-bot-offline-disk.py` |

---

## 2. Yêu cầu môi trường

- Hệ điều hành: Windows 10/11 (64-bit)
- Python 3.12 (kèm `venv` và `tkinter`)
- Visual Studio Code (cài tiện ích Python của Microsoft)
- **Npcap** (cần thiết cho các bài bắt gói/ARP bằng Scapy: Bài 02, Bài 03 và Bài 05 phần `icmp_listen.py`)
- Các thư viện Python trong `requirements.txt`:
  - `scapy` — ARP, bắt gói TCP/ICMP và đọc/ghi PCAP
  - `requests` — Tra cứu hãng MAC (tùy chọn)
  - `psutil` — Đọc CPU, RAM, ổ đĩa, lưu lượng mạng và tiến trình
  - `python-telegram-bot` — Giao tiếp Telegram Bot API (async/await)

---

## 3. Hướng dẫn cài đặt

Mở PowerShell tại thư mục `LAB6_AnToanMang_GiamSatHeThong` (nơi chứa `requirements.txt`) và chạy lần lượt:

```powershell
Test-Path .\requirements.txt
py -3.12 -m venv .venv
.\.venv\Scripts\python.exe --version
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m pip check
```

> **Lưu ý:** Không cần chạy `Activate.ps1`. Mọi lệnh thực hành đều gọi trực tiếp `.\.venv\Scripts\python.exe`.

Kiểm tra môi trường trước khi thực hành:

```powershell
.\.venv\Scripts\python.exe .\hello.py
.\.venv\Scripts\python.exe .\python_co_ban.py
.\.venv\Scripts\python.exe .\kiem_tra_moi_truong.py
```

---

## 4. Cấu trúc project

```text
LAB6_AnToanMang_GiamSatHeThong/
├── 11_DH_TMDT-Lab6_1150070050_NguyenNgocTuVy.docx
├── requirements.txt
├── README.md
├── .gitignore
├── hello.py
├── python_co_ban.py
├── kiem_tra_moi_truong.py
├── webserver/
│   ├── webserver_b1.py
│   ├── webserver.py
│   ├── webserver-html.py
│   ├── index.html
│   └── admin.html
├── netscanner/
│   └── network_scanner.py
├── netcapture/
│   └── network_capture.py
├── portscanner/
│   └── port_scanner.py
├── icmp/
│   ├── icmp_listen.py
│   └── icmp_change.py
├── monitor/
│   ├── monitor_b1.py
│   ├── monitor.py
│   ├── get_chat_id.py
│   ├── send_test.py
│   ├── monitor-bot.py
│   ├── monitor-bot-disk.py
│   ├── monitor-bot-offline.py
│   └── monitor-bot-offline-disk.py
└── mo_rong/
    └── port_gui.py
```

---

## 5. Lệnh chạy từng chương trình

### Đổi cổng khi cổng `8080` bị chiếm (tùy chọn)
Sáu tệp (`webserver_b1.py`, `webserver.py`, `webserver-html.py`, `network_capture.py`, `port_scanner.py`, `port_gui.py`) dùng chung biến môi trường `LAB6_PORT`:

```powershell
$env:LAB6_PORT = "18080"
# Trả về cổng mặc định 8080:
Remove-Item Env:LAB6_PORT -ErrorAction SilentlyContinue
```

### Bài 01 — Web Server
```powershell
# Bậc 1: Trả văn bản thuần
.\.venv\Scripts\python.exe .\webserver\webserver_b1.py

# Bậc 2: Phân nhánh /, /admin (200) và /missing (404)
.\.venv\Scripts\python.exe .\webserver\webserver.py

# Bậc 3: Đọc và trả file HTML UTF-8
.\.venv\Scripts\python.exe .\webserver\webserver-html.py
```

### Bài 02 — Đối chiếu IP và MAC của Gateway (cần Npcap & mạng riêng)
```powershell
netsh wlan show interfaces
ipconfig
.\.venv\Scripts\python.exe .\netscanner\network_scanner.py
arp -a
```

### Bài 03 — Bắt gói TCP trên Loopback (cần Npcap)
```powershell
# Terminal A: chạy webserver-html.py
.\.venv\Scripts\python.exe .\webserver\webserver-html.py

# Terminal B: bắt gói TCP trên loopback rồi truy cập http://127.0.0.1:8080/admin
.\.venv\Scripts\python.exe .\netcapture\network_capture.py
```

### Bài 04 — Kiểm tra cổng trước và sau khi dừng Server
```powershell
# Lần 1: chạy khi webserver-html.py đang lắng nghe
.\.venv\Scripts\python.exe .\portscanner\port_scanner.py

# Dừng webserver-html.py bằng Ctrl+C, sau đó chạy lại lần 2:
.\.venv\Scripts\python.exe .\portscanner\port_scanner.py
```

### Bài 05 — Quan sát Ping và chỉnh sửa bản sao ICMP
```powershell
# Terminal A (cần Npcap): bắt Echo Request / Reply cục bộ
.\.venv\Scripts\python.exe .\icmp\icmp_listen.py

# Terminal B: tạo ping loopback
ping -n 3 127.0.0.1

# Chỉnh sửa bản sao ngoại tuyến (tự tạo gói luyện tập nếu chưa có icmp_original.pcap)
.\.venv\Scripts\python.exe .\icmp\icmp_change.py
```

### Bài 06 — Giám sát hệ thống và thông báo
```powershell
# Đọc nhanh CPU & RAM
.\.venv\Scripts\python.exe .\monitor\monitor_b1.py

# Ghi 3 mẫu đầy đủ vào monitor/system_monitor.log
.\.venv\Scripts\python.exe .\monitor\monitor.py

# Nhánh Telegram thật (khi có bot token & Chat ID)
.\.venv\Scripts\python.exe .\monitor\get_chat_id.py
.\.venv\Scripts\python.exe .\monitor\send_test.py
.\.venv\Scripts\python.exe .\monitor\monitor-bot.py
.\.venv\Scripts\python.exe .\monitor\monitor-bot-disk.py
```

### Cách chạy Telegram ngoại tuyến (không cần tài khoản Telegram hay Internet)
```powershell
# Bản chuẩn (CPU + RAM, 3 mẫu cách nhau 60 giây)
.\.venv\Scripts\python.exe .\monitor\monitor-bot-offline.py

# Bản mở rộng bổ sung Disk (CPU + RAM + Disk, 3 mẫu cách nhau 60 giây)
.\.venv\Scripts\python.exe .\monitor\monitor-bot-offline-disk.py
```

### Bài tập mở rộng — Giao diện Tkinter Port Scanner
```powershell
.\.venv\Scripts\python.exe .\mo_rong\port_gui.py
```

---

## 6. Lưu ý an toàn

1. Chỉ thực hành trên `127.0.0.1` (loopback) và mạng riêng (hotspot cá nhân/Wi-Fi gia đình) được phép quản lý.
2. Không quét cả dải IP, không chạy ARP trên mạng trường/công ty hoặc mạng chưa được phép.
3. Tuyệt đối **không truyền gói ICMP đã chỉnh sửa** lên mạng (`icmp_change.py` chỉ ghi ra file PCAP ngoại tuyến).
4. Không hardcode, không lưu và không chụp ảnh Bot Token, Chat ID hoặc thông tin nhạy cảm vào mã nguồn / kho Git.
5. Không đánh đồng kết quả ngoại tuyến (`Local:`) với kết quả gửi Telegram thật (`Sent:`), và không đánh đồng gói ICMP luyện tập ngoại tuyến với gói bắt ping thật.

---

## 7. Cách đóng gói nộp bài

1. Tạo thư mục tạm `Lab06_MSSV` (thay `MSSV` bằng mã số sinh viên) bên ngoài `Lab06`.
2. Sao chép `requirements.txt`, `README.md`, `hello.py`, `python_co_ban.py`, `kiem_tra_moi_truong.py` và 7 thư mục (`webserver`, `netscanner`, `netcapture`, `portscanner`, `icmp`, `monitor`, `mo_rong`).
3. Xóa toàn bộ `.venv`, `__pycache__`, `*.pyc`, `.git`, `*.pcap`, `*.log`, file tạm tạo lỗi và thông tin đăng nhập khỏi thư mục tạm.
4. Nén thành `Lab06_MSSV.zip` và nộp kèm báo cáo (`BaoCao_Lab06_MSSV.docx`, `BaoCao_Lab06_MSSV.pdf`).
