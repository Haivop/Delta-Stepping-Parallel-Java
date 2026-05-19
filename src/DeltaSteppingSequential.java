import java.util.*;
import java.util.concurrent.atomic.AtomicIntegerArray;

class DeltaSteppingSequential extends DeltaSteppingBase {
    public DeltaSteppingSequential(Graph graph,
                                   int source,
                                   int delta) {
        super(graph, source, delta);
    }

    public AtomicIntegerArray execute() {
        initNewExecution();

        int currentBucket = 0;
        while (currentBucket < numBuckets) {
            currentBucket = 0;
            while (currentBucket < numBuckets && buckets.isEmpty(currentBucket))
                currentBucket++;
            if (currentBucket >= numBuckets) break;

            Set<Integer> overallBucketContents = new HashSet<>();

            while (!buckets.isEmpty(currentBucket)) {
                Set<Integer> bucketContents = buckets.drain(currentBucket);
                overallBucketContents.addAll(bucketContents);

                findAndRelax(bucketContents, true);
            }

            findAndRelax(overallBucketContents, false);
            currentBucket++;
        }

        return dist;
    }

    private void findAndRelax(Set<Integer> vertexes, boolean light){
        for (int v : vertexes) {
            for (Edge e : graph.adj.get(v)) {
                if ((e.weight() <= delta) != light) continue;
                relax(e.to(), dist.get(v) + e.weight());
            }
        }
    }

    private void relax(int dest_vertex, int path_weight) {
        if (path_weight < dist.get(dest_vertex)) {
            dist.set(dest_vertex, path_weight);
            buckets.insert(dest_vertex, path_weight);
        }
    }
}
