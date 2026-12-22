package DSA_NHOM2.model;

public class CacheStats {
    private long totalRequests;
    private long hits;
    private long misses;
    private long evictions;

    public CacheStats() {
        reset();
    }

    public void recordHit() {
        totalRequests++;
        hits++;
    }

    public void recordMiss() {
        totalRequests++;
        misses++;
    }

    public void recordEviction() {
        evictions++;
    }

    public void reset() {
        totalRequests = 0;
        hits = 0;
        misses = 0;
        evictions = 0;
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

    public double getHitRate() {
        if (totalRequests == 0) {
            return 0.0;
        }
        return (hits * 100.0) / totalRequests;
    }

    @Override
    public String toString() {
        return String.format("Requests: %d | Hits: %d | Misses: %d | Evictions: %d | Hit Rate: %.2f%%", totalRequests, hits, misses, evictions, getHitRate());
    }
}
