import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ArrayOfBuckets {
    private final int numBuckets;
    private final double delta;
    private final ConcurrentLinkedQueue<Integer>[] buckets;

    @SuppressWarnings("unchecked")
    ArrayOfBuckets(int numBuckets, double delta) {
        this.numBuckets = numBuckets;
        this.delta = delta;
        this.buckets = new ConcurrentLinkedQueue[numBuckets];
        for (int i = 0; i < numBuckets; i++)
            buckets[i] = new ConcurrentLinkedQueue<>();
    }

    int bucketIndex(int path_weight) {
        if (path_weight == DeltaSteppingFactory.INF) return numBuckets - 1;
        return (int)(path_weight / delta) % numBuckets;
    }

    void insert(int vertex, int path_weight) {
        buckets[bucketIndex(path_weight)].add(vertex);
    }

    Set<Integer> drain(int bucket_index) {
        Set<Integer> result = new HashSet<>();
        Integer v;

        while ((v = buckets[bucket_index].poll()) != null) {
            result.add(v);
        }

        return result;
    }

    boolean isEmpty(int bucket_index) {
        if(bucket_index >= buckets.length) return true;
        return buckets[bucket_index].isEmpty();
    }
}
