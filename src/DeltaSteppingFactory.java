import java.util.concurrent.ForkJoinPool;

public class DeltaSteppingFactory {
    static final int INF = Integer.MAX_VALUE;
    final Graph graph;
    final int delta, source;
    final ForkJoinPool pool;

    public DeltaSteppingFactory(Graph graph, int source, int delta) {
        this.graph = graph;
        this.source = source;
        this.delta = delta;
        this.pool = null;
    }

    public DeltaSteppingFactory(Graph graph, int source, int delta, ForkJoinPool pool) {
        this.graph = graph;
        this.source = source;
        this.delta = delta;
        this.pool = pool;
    }

    public IDeltaStepping newSequential() {
        return new DeltaSteppingSequential(graph, source, delta);
    }

    public IDeltaStepping newForkJoin() throws RuntimeException {
        if (pool == null) throw new RuntimeException("No pool initialized for Parallel Delta Stepping");
        return new DeltaSteppingForkJoin(graph, source, delta, pool);
    }
}
