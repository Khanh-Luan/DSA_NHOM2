package source.model;

public class CacheStats {
    private static final int MAX_LOG_ENTRIES = 10;

    private long totalRequests;
    private long hits;
    private long misses;
    private long evictions;
    private long expirations;

    private final String[] recentEvictions;
    private int logHead;
    private int logCount;

    public CacheStats() {
        this.recentEvictions = new String[MAX_LOG_ENTRIES];
    }

    public void recordHit() {
        totalRequests++;
        hits++;
    }

    public void recordMiss() {
        totalRequests++;
        misses++;
    }

    public void recordExpiration() {
        expirations++;
    }

    public void recordEviction(String url, String reason) {
        evictions++;
        String entry = url + " (" + reason + ")";
        int writeIndex = (logHead + logCount) % MAX_LOG_ENTRIES;
        if (logCount == MAX_LOG_ENTRIES) {
            recentEvictions[logHead] = entry;
            logHead = (logHead + 1) % MAX_LOG_ENTRIES;
        } else {
            recentEvictions[writeIndex] = entry;
            logCount++;
        }
    }

    public double getHitRate() {
        if (totalRequests == 0) {
            return 0.0;
        }
        return (hits * 100.0) / totalRequests;
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public long getHits() {
        return hits;
    }

    public long getMisses() {
        return misses;
    }

    public long getEvictions() {
        return evictions;
    }

    public long getExpirations() {
        return expirations;
    }

    public String[] getRecentEvictionLogs() {
        String[] result = new String[logCount];
        for (int i = 0; i < logCount; i++) {
            result[i] = recentEvictions[(logHead + i) % MAX_LOG_ENTRIES];
        }
        return result;
    }

    public void reset() {
        totalRequests = 0;
        hits = 0;
        misses = 0;
        evictions = 0;
        expirations = 0;
        logHead = 0;
        logCount = 0;
        for (int i = 0; i < MAX_LOG_ENTRIES; i++) {
            recentEvictions[i] = null;
        }
    }
}
