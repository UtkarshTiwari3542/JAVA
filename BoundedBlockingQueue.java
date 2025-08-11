import java.util.LinkedList;
import java.util.Queue;

public class BoundedBlockingQueue<T> {
    private final Queue<T> queue = new LinkedList<>();
    private final int capacity;

    public BoundedBlockingQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity > 0 required");
        this.capacity = capacity;
    }

    public synchronized void enqueue(T item) throws InterruptedException {
        while (queue.size() == capacity) {
            wait(); // wait for space
        }
        queue.add(item);
        notifyAll(); // notify consumers
    }

    public synchronized T dequeue() throws InterruptedException {
        while (queue.isEmpty()) {
            wait(); // wait for items
        }
        T item = queue.remove();
        notifyAll(); // notify producers
        return item;
    }

    public synchronized int size() {
        return queue.size();
    }

    // Demo
    public static void main(String[] args) {
        BoundedBlockingQueue<Integer> bbq = new BoundedBlockingQueue<>(5);

        // Producer
        Thread p = new Thread(() -> {
            try {
                for (int i = 1; i <= 20; i++) {
                    bbq.enqueue(i);
                    System.out.println("Produced " + i + " (size=" + bbq.size() + ")");
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Consumer
        Thread c = new Thread(() -> {
            try {
                for (int i = 1; i <= 20; i++) {
                    int v = bbq.dequeue();
                    System.out.println("Consumed " + v + " (size=" + bbq.size() + ")");
                    Thread.sleep(250);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        p.start();
        c.start();
        try {
            p.join();
            c.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
