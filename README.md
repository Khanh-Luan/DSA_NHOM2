# browser-lru-cache/
# ├── src/
# │ ├── model/
# │ │ ├── WebPage.java / url, title, content, sizeBytes, createdAt, ttlMs
# │ │ ├── CacheNode.java / node của DLL: key (url), value (WebPage), prev, next
# │ │ └── CacheStats.java / thống kê totalRequests, hits, misses, evictions, hitRate
# │ ├── ds/ / TỰ CÀI ĐẶT CẤU TRÚC DỮ LIỆU
# │ │ ├── CustomDoublyLinkedList.java
# │ │ └── CustomHashTable.java / Separate Chaining + tự viết hash() + rehash()
# │ ├── core/
# │ │ ├── LRUCache.java / Interface chung (get, put, invalidate, clear. )
# │ │ └── BrowserLRUCache.java / Kết hợp HashTable + DLL đạt O(1)
# │ ├── benchmark/
# │ │ ├── NaiveArrayLRUCache.java / Bản đối chứng dùng mảng tĩnh O(N) để so sánh
# │ │ └── BenchmarkRunner.java / Sinh 10k–100k truy vấn (Uniform & Zipf) và đo tốc độ
# │ ├── app/
# │ │ ├── MockWebServer.java / Giả lập máy chủ trả về trang web khi bị Cache MISS
# │ │ └── BrowserCLI.java / Menu console tương tác & in sơ đồ [HEAD] <-> [TAIL]
# │ └── test/
# │ └── LRUCacheTest.java / Bộ kiểm thử tự động các ca chuẩn & ca biên
# └── data/
# └── sample_urls.txt / Tập dữ liệu URL mẫu để chạy demo
