import java.util.List;
import java.util.concurrent.RecursiveAction;
import java.util.concurrent.atomic.AtomicIntegerArray;

public class RelaxRecurcive extends RecursiveAction {
    private static final int THRESHOLD = 128;

    private final List<Integer> nodes;
    private final int lo, hi;
    private final List<List<Edge>> adj;
    private final AtomicIntegerArray dist;
    private final ArrayOfBuckets buckets;
    private final boolean lightOnly;
    private final double delta;

    public RelaxRecurcive(List<Integer> nodes, int lo, int hi,
                          List<List<Edge>> adj, AtomicIntegerArray dist,
                          ArrayOfBuckets buckets, boolean lightOnly, double delta) {
        this.nodes = nodes; this.lo = lo; this.hi = hi;
        this.adj = adj; this.dist = dist;
        this.buckets = buckets; this.lightOnly = lightOnly;
        this.delta = delta;
    }

    @Override
    protected void compute() {
        if (hi - lo <= THRESHOLD) {
            findAndRelax();
        } else {
            int mid = (lo + hi) >>> 1;
            invokeAll(
                    new RelaxRecurcive(nodes, lo, mid, adj, dist, buckets, lightOnly, delta),
                    new RelaxRecurcive(nodes, mid, hi, adj, dist, buckets, lightOnly, delta)
            );
        }
    }

    private void findAndRelax() {
        for (int i = lo; i < hi; i++) {
            int u = nodes.get(i);
            int du = dist.get(u);
            if (du == DeltaSteppingFactory.INF) continue;
            for (Edge e : adj.get(u)) {
                if((e.weight() <= delta) != lightOnly) continue;
                relax(e.to(), du + e.weight());
            }
        }
    }

    private void relax(int dest_vertex, int path_weight) {
        while (true) {
            int oldPathWeight = dist.get(dest_vertex);
            if (path_weight >= oldPathWeight) return;
            if (dist.compareAndSet(dest_vertex, oldPathWeight, path_weight)) {
                buckets.insert(dest_vertex, path_weight);
                return;
            }
        }
    }
}
