import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicIntegerArray;

class DeltaSteppingForkJoin extends DeltaSteppingBase {
    final ForkJoinPool pool;

    public DeltaSteppingForkJoin(Graph graph,
                                 int source,
                                 int delta,
                                 ForkJoinPool pool){
        super(graph, source, delta);
        this.pool = pool;
    }

    @Override
    public AtomicIntegerArray execute() {
        initNewExecution();

        int currentBucket = 0;
        while (currentBucket < numBuckets) {
            currentBucket = 0;

            while (currentBucket < numBuckets && buckets.isEmpty(currentBucket))
                currentBucket++;
            if (currentBucket >= numBuckets) break;

            Set<Integer> overallUniqueContents = new HashSet<>();

            while (!buckets.isEmpty(currentBucket)) {
                Set<Integer> bucketContents = buckets.drain(currentBucket);
                if (bucketContents.isEmpty()) break;
                overallUniqueContents.addAll(bucketContents);

                initFindAndRelaxTask(bucketContents, true);
            }

            initFindAndRelaxTask(overallUniqueContents, false);
        }
        return dist;
    }

    private void initFindAndRelaxTask(Set<Integer> vertexes, boolean light){
        RelaxRecurcive findAndRelaxTask = new RelaxRecurcive(
                new ArrayList<>(vertexes), 0, vertexes.size(),
                graph.adj, dist, buckets, light, delta
        );
        pool.invoke(findAndRelaxTask);
    }
}
