package model;

// Luu thong ke HIT, MISS, so lan loai trang va ti le trung (Hit Rate %)
public class CacheStats {
    private int hits;
    private int misses;
    private int evictions;

    public void recordHit() {
        hits++;
    }

    public void recordMiss() {
        misses++;
    }

    public void recordEviction() {
        evictions++;
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return misses;
    }

    public int getEvictions() {
        return evictions;
    }

    public int getTotal() {
        return hits + misses;
    }

    public double getHitRate() {
        int total = getTotal();
        return total == 0 ? 0.0 : (hits * 100.0) / total;
    }
}
