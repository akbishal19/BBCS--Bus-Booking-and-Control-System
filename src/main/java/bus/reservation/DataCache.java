package bus.reservation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataCache {
    
    private static final long CACHE_DURATION = 300000;
    private static Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private static long lastCleanup = System.currentTimeMillis();
    private static final long CLEANUP_INTERVAL = 60000;
    
    private static class CacheEntry {
        Object data;
        long timestamp;
        CacheEntry(Object data) { this.data = data; this.timestamp = System.currentTimeMillis(); }
        boolean isExpired() { return System.currentTimeMillis() - timestamp > CACHE_DURATION; }
    }
    
    public static void put(String key, Object value) {
        cleanup();
        cache.put(key, new CacheEntry(value));
    }
    
    public static Object get(String key) {
        cleanup();
        CacheEntry entry = cache.get(key);
        if (entry != null && !entry.isExpired()) return entry.data;
        cache.remove(key);
        return null;
    }
    
    public static <T> T get(String key, Class<T> type) {
        Object value = get(key);
        return (value != null && type.isInstance(value)) ? type.cast(value) : null;
    }
    
    public static void remove(String key) { cache.remove(key); }
    public static void clear() { cache.clear(); }
    
    public static boolean contains(String key) {
        cleanup();
        CacheEntry entry = cache.get(key);
        return entry != null && !entry.isExpired();
    }
    
    public static int size() {
        cleanup();
        return cache.size();
    }
    
    private static void cleanup() {
        long now = System.currentTimeMillis();
        if (now - lastCleanup > CLEANUP_INTERVAL) {
            cache.entrySet().removeIf(entry -> entry.getValue().isExpired());
            lastCleanup = now;
        }
    }
}