import java.util.concurrent.atomic.AtomicIntegerArray;

public interface IDeltaStepping {
    AtomicIntegerArray execute();

    int getDelta();

    void setSource(int source);

    void setDelta(int delta);

    void setGraph(Graph graph);
}
