package source.model;

public class CacheStats {
    public long totalRequests, hits, misses, evictions;

    public double hitRate() {
        return totalRequests == 0 ? 0 : hits * 100.0 / totalRequests;
    }
}