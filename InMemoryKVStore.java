import java.util.Map;
import java.util.concurrent.*;

public class InMemoryKVStore<K, V> {
    private static class Entry<V> {
        final V value;
        final long expiryAt; // epoch millis, Long.MAX_VALUE => never

        Entry(V value, long expiryAt) {
            this.value = value;
            this.expiryAt = expiryAt;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryAt;
        }
    }

    private final ConcurrentHashMap<K, Entry<V>> store = new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor();

    public InMemoryKVStore() {
        // periodic cleanup to remove expired entries
        cleaner.scheduleAtFixedRate(this::cleanup, 1, 1, TimeUnit.SECONDS);
    }

    public void set(K key, V value) {
        store.put(key, new Entry<>(value, Long.MAX_VALUE));
    }

    public void set(K key, V value, long ttlMillis) {
        long expiry = (ttlMillis <= 0) ? Long.MAX_VALUE : System.currentTimeMillis() + ttlMillis;
        store.put(key, new Entry<>(value, expiry));
    }

    public V get(K key) {
        Entry<V> e = store.get(key);
        if (e == null) return null;
        if (e.isExpired()) {
            store.remove(key, e);
            return null;
        }
        return e.value;
    }

    public void delete(K key) {
        store.remove(key);
    }

    private void cleanup() {
        long now = System.currentTimeMillis();
        for (Map.Entry<K, Entry<V>> en : store.entrySet()) {
            Entry<V> e = en.getValue();
            if (e.expiryAt != Long.MAX_VALUE && e.expiryAt <= now) {
                store.remove(en.getKey(), e);
            }
        }
    }

    public void stop() {
        cleaner.shutdownNow();
    }

    // Demo
    public static void main(String[] args) throws InterruptedException {
        InMemoryKVStore<String, String> kv = new InMemoryKVStore<>();
        kv.set("perm", "I live forever");
        kv.set("short", "I expire soon", 2000); // 2 seconds

        System.out.println("perm: " + kv.get("perm"));    // present
        System.out.println("short: " + kv.get("short"));  // present
        Thread.sleep(2500);
        System.out.println("after 2.5s -> short: " + kv.get("short")); // should be null
        kv.stop();
    }
}
