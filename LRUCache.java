public import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

class LRUCache<K, V> {
    private final int capacity;
    private final Map<K, V> cache;
    private final ReentrantLock lock = new ReentrantLock();

    public LRUCache(int capacity) {
        this.capacity = capacity;
        // LinkedHashMap with accessOrder = true for LRU
        this.cache = new LinkedHashMap<>(capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > capacity;
            }
        };
    }
    

    public V get(K key) {
        lock.lock();
        try {
            return cache.getOrDefault(key, null);
        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value) {
        lock.lock();
        try {
            cache.put(key, value);
        } finally {
            lock.unlock();
        }
    }

    public void display() {
        lock.lock();
        try {
            System.out.println(cache);
        } finally {
            lock.unlock();
        }
    }

    public static void main(String[] args) {
        LRUCache<Integer, String> lru = new LRUCache<>(3);
        lru.put(1, "A");
        lru.put(2, "B");
        lru.put(3, "C");
        lru.display();
        lru.get(1);
        lru.put(4, "D"); 
        lru.display();
    }
}
 {
    
}
