
package source.benchmark;

import source.core.LRUCache;
import source.model.WebPage;

public class NaiveArrayLRUCache implements LRUCache {

    private WebPage[] pages;
    private int size;
    private final int capacity;

    // Constructor
    public NaiveArrayLRUCache(int capacity) {

        if (capacity < 0) {
            throw new IllegalArgumentException(
                "Capacity cannot be negative"
            );
        }

        this.capacity = capacity;
        this.pages = new WebPage[capacity];
        this.size = 0;
    }

    // GET: Tìm trang theo URL
    public WebPage get(String url) {

        for (int i = 0; i < size; i++) {

            if (pages[i].url.equals(url)) {

                WebPage page = pages[i];

                // Đưa trang lên đầu mảng (MRU)
                for (int j = i; j > 0; j--) {
                    pages[j] = pages[j - 1];
                }

                pages[0] = page;

                return page;
            }
        }

        return null;
    }

    // PUT: Thêm hoặc cập nhật trang
    public void put(WebPage page) {

        if (page == null || capacity == 0) {
            return;
        }

        // Kiểm tra URL đã tồn tại
        for (int i = 0; i < size; i++) {

            if (pages[i].url.equals(page.url)) {
                for (int j = i; j > 0; j--) {
                    pages[j] = pages[j - 1];
                }
                pages[0] = page;
                return;
            }
        }

        // Nếu chưa đầy thì tăng size
        if (size < capacity) {
            size++;
        }

        // Dịch các phần tử sang phải
        // Nếu đầy, phần tử cuối sẽ bị loại (LRU)
        for (int i = size - 1; i > 0; i--) {
            pages[i] = pages[i - 1];
        }

        // Thêm trang mới vào đầu
        pages[0] = page;
    }

    // INVALIDATE: Xóa trang theo URL
    public void invalidate(String url) {

        for (int i = 0; i < size; i++) {

            if (pages[i].url.equals(url)) {

                // Dịch các phần tử phía sau sang trái
                for (int j = i; j < size - 1; j++) {
                    pages[j] = pages[j + 1];
                }

                pages[size - 1] = null;
                size--;

                return;
            }
        }
    }

    // CLEAR: Xóa toàn bộ cache
    public void clear() {

        for (int i = 0; i < size; i++) {
            pages[i] = null;
        }

        size = 0;
    }

    // Lấy số lượng trang hiện tại
    public int size() {
        return size;
    }
}
