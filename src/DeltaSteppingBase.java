import java.util.Set;
import java.util.concurrent.atomic.AtomicIntegerArray;

public abstract class DeltaSteppingBase implements IDeltaStepping {
    protected Graph graph;
    protected int n;
    protected int source;
    protected AtomicIntegerArray dist;
    protected int numBuckets;
    protected int delta;
    protected ArrayOfBuckets buckets;

    public DeltaSteppingBase(Graph graph, int source, int delta) {
        this.delta = delta;
        this.source = source;
        setGraph(graph);
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
        n = graph.n;

        int temp = (int)(Math.ceil((double) (n * graph.maxW) / delta)) + 2;
        numBuckets = Math.max(temp, 1);

        buckets = new ArrayOfBuckets(numBuckets, delta);
    }

    protected void initNewExecution(){
        dist = new AtomicIntegerArray(n);
        for (int i = 0; i < n; i++) {
            dist.set(i, DeltaSteppingFactory.INF);
        }
        dist.set(this.source, 0);
        buckets.insert(source, 0);
    }

    public abstract AtomicIntegerArray execute();

    public int getDelta() {
        return this.delta;
    }

    public void setSource(int source) {
        this.source = source;
    }

    public void setDelta(int delta) {
        this.delta = delta;
        int temp = (int)(Math.ceil((double) (n * graph.maxW) / delta)) + 2;
        this.numBuckets = Math.max(temp, 1);
    }
}
