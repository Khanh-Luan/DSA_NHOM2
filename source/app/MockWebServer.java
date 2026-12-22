package source.app;

import source.model.WebPage;

public class MockWebServer {
    public WebPage fetch(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL không được null hoặc rỗng");
        }
        long size = url.length() * 512L;
        return new WebPage(url, "Trang " + url, "Nội dung của " + url, size, 60_000);
    }
}
