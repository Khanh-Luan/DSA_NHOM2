# Nhóm 02 — Đề tài 15: Bộ đệm LRU cho trình duyệt

## Thành viên
- Nguyễn Đình Tuấn Tú - 25133081
- Nguyễn Ngọc Bảo Nguyên - 25133048
- Nguyễn Bảo Duy - 25133014
- Trần Khánh Luân - 25133041

---

## Cấu trúc thư mục (giữ format chia gói gốc, code đơn giản dễ đọc)

```text
DSA-Group2/
├── data/
│   ├── access_trace.txt            # Chuỗi truy cập mẫu (300 lượt, 20 URL)
│   └── access_trace_demo.txt       # Chuỗi ngắn (16 lượt, 7 URL) dễ dò tay với k = 3
├── output/                         # Sinh ra khi chạy mô phỏng (--simulate)
│   ├── ket_qua_theo_k.csv          # Dữ liệu CSV mở bằng Excel/Google Sheets
│   └── bieu_do_theo_k.html         # Biểu đồ đường SVG đơn giản + bảng số liệu
└── source/
    ├── model/
    │   ├── CacheNode.java          # Nút danh sách liên kết kép (url, freq, prev, next)
    │   └── CacheStats.java         # Thống kê HIT, MISS, Eviction, Hit Rate (%)
    ├── ds/
    │   ├── DoublyLinkedList.java   # DSLK kép 2 nút canh head/tail (Buổi 9)
    │   └── MyHashMap.java          # Bảng băm dây chuyền + tự động rehash (Buổi 8)
    ├── core/
    │   ├── CachePolicy.java        # Interface chung cho LRU, FIFO, LFU
    │   ├── LRUCache.java           # Chiến lược LRU O(1) — Bắt buộc
    │   ├── FIFOCache.java          # Chiến lược FIFO O(1) — Bắt buộc
    │   └── LFUCache.java           # Chiến lược LFU O(1) — Nâng cao
    ├── app/
    │   ├── TraceSimulator.java     # Đọc file trace, mô phỏng theo k, xuất ASCII/CSV/HTML
    │   └── BrowserCLI.java         # Menu tương tác & cờ --demo / --simulate
    ├── test/
    │   └── CacheTest.java          # 6 test case kiểm tra nhanh (không dùng JUnit)
    ├── report/
    │   └── BaoCao_DSA_Nhom02_LRU_Cache.docx
    └── slide/
        └── BaoCao_DSA_Nhom02_BrowserLRUCache.pptx
```

> Toàn bộ CTDL (`MyHashMap`, `DoublyLinkedList`) viết bằng **Java thuần**, không dùng Java Collections Framework.

---

## Cách biên dịch và chạy

### Windows PowerShell
```powershell
New-Item -ItemType Directory -Force -Path bin | Out-Null
$files = Get-ChildItem -Path "source" -Recurse -Filter "*.java" | ForEach-Object { (Resolve-Path -Relative $_.FullName) }
javac -encoding UTF-8 -d bin $files

java -cp bin test.CacheTest           # Chạy 6 test kiểm tra
java -cp bin app.BrowserCLI --demo    # Demo từng bước với k = 3
java -cp bin app.BrowserCLI --simulate # So sánh LRU / FIFO / LFU theo k & xuất CSV + HTML
java -cp bin app.BrowserCLI           # Mở menu tương tác
```

### Linux / macOS
```bash
mkdir -p bin && javac -encoding UTF-8 -d bin $(find source -name "*.java")
java -cp bin test.CacheTest
java -cp bin app.BrowserCLI --demo
java -cp bin app.BrowserCLI --simulate
java -cp bin app.BrowserCLI
```
