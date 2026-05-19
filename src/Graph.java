import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Graph {
    final int n;
    final int maxW;
    final List<List<Edge>> adj;

    Graph(int n, int maxW) {
        this.n = n;
        this.maxW = maxW;
        this.adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    void addEdge(int u, int v, int w) {
        adj.get(u).add(new Edge(v, w));
    }

    static Graph randomGraph(int n, int avgDegree, int maxWeight, long seed, boolean directed) {
        Graph g = new Graph(n, maxWeight);
        Random rng = new Random(seed);

        long edges = (long) n * avgDegree;
        if(!directed) edges = edges / 2;

        for (long i = 0; i < edges; i++) {
            int u = rng.nextInt(n), v = rng.nextInt(n);
            if (u != v) {
                int weight = rng.nextInt(1, maxWeight);

                if (!directed) g.addEdge(v, u, weight);
                g.addEdge(u, v, weight);
            }
        }
        return g;
    }
}
