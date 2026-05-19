import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicIntegerArray;

public class Tester {
    final int[] sizes;
    final int[][] configs;
    final IDeltaStepping[] strategies;
    static final int VIEW_THRESHOLD = 50;
    static int THREADS;

    public Tester() {
        this.sizes = new int[]{};
        this.configs = new int[][]{new int[]{}};
        this.strategies = new IDeltaStepping[]{};
    }

    public Tester(int[] sizes, int[][] configs, IDeltaStepping[] strategies) {
        this.sizes = sizes;
        this.configs = configs;
        this.strategies = strategies;
    }

    public static void correctnessCheckArbitraryGraph(IDeltaStepping strategy) {
        System.out.println("── Малий граф (8 вершин) ─────────────────────────────────────────");
        Graph small = new Graph(8, 10);
        small.addEdge(0, 1, 2); small.addEdge(0, 2, 6);
        small.addEdge(1, 2, 3); small.addEdge(1, 3, 8); small.addEdge(1, 4, 5);
        small.addEdge(2, 4, 7); small.addEdge(3, 5, 2);
        small.addEdge(4, 3, 2); small.addEdge(4, 5, 1); small.addEdge(4, 6, 4);
        small.addEdge(5, 6, 3); small.addEdge(6, 7, 1); small.addEdge(3, 7, 9);

        strategy.setGraph(small);
        AtomicIntegerArray dsTest = strategy.execute();
        AtomicIntegerArray ref = new AtomicIntegerArray(new int[]{0, 2, 5, 9, 7, 8, 11, 12});


        System.out.printf("%-8s %-24s %-24s %s%n",
                "Вершина", "Послідовний алгоритм", "Правильні результати", "Збіг?");
        System.out.println("-".repeat(66));
        checkAgainstReference(dsTest, ref);
    }

    public static void correctnessCheckRandomGraph(int[] config, int source, int size, IDeltaStepping strategy) {
        System.out.printf("── Випадковий граф (%d вершин) ─────────────────────────────────────────\n", size);
        int degree = config[0], maxWeight = config[1], delta = strategy.getDelta();

        long seed = 42L;
        Graph graph = Graph.randomGraph(size, degree, maxWeight, seed, false);

        strategy.setGraph(graph);
        AtomicIntegerArray result = strategy.execute();
        AtomicIntegerArray ref = new DeltaSteppingFactory(graph, source, strategy.getDelta()).newSequential().execute();

        System.out.printf("\nКонфігурація графа: Ступінь[%d] Максимальна вага ребра [%d]", degree, maxWeight);
        System.out.printf("\nЗначення дельта: [%d]", delta);

        if(ref.length() <= VIEW_THRESHOLD){
            System.out.printf("%-8s %-24s %-24s %s%n",
                    "Вершина", "Послідовний алгоритм", "Правильні результати", "Збіг?");
            System.out.println("-".repeat(66));
        }
        checkAgainstReference(result, ref);
    }

    public void benchmark (IDeltaStepping strategy, int TRIES, int source, int[] deltas, boolean doSeq) {
        long seed = 42L;
        Graph g;

        System.out.println("── Бенчмарк ──────────────────────────────────────────────");
        for (int n : sizes){
            for (int[] config : configs) {
                int degree = config[0], maxWeight = config[1];
                g = Graph.randomGraph(n, degree, maxWeight, seed, false);
                IDeltaStepping seq;

                for (int delta : deltas) {
                    long avgPar = 0;
                    long avgSeq = 0;

                    if (doSeq) {
                        seq = new DeltaSteppingSequential(g, source, delta);

                        for (int j = 0; j < TRIES; j++) {
                            long t1 = System.nanoTime();
                            seq.execute();
                            avgSeq += (System.nanoTime() - t1) / 1_000_000;
                        }
                    }

                    strategy.setGraph(g);
                    strategy.setSource(source);
                    strategy.setDelta(delta);

                    for (int j = 0; j < TRIES; j++) {
                        long t0 = System.nanoTime();
                        strategy.execute();
                        avgPar += (System.nanoTime() - t0) / 1_000_000;
                    }

                    avgPar /= TRIES;
                    avgSeq /= TRIES;

                    System.out.println("\n──────────────────────────────────────────────────────────────");
                    System.out.printf("threads = %d ; n = %d ; d = %d ; maxWeight = %d ; delta = %d\n",
                            THREADS, n, degree, maxWeight, delta);

                    if(doSeq) System.out.print("Послідовний алгоритм |");
                    System.out.printf(" %s алгоритм (T = %d) | ",
                            strategy.getClass().getSimpleName(), THREADS);


                    if(doSeq) System.out.printf("\n %-16d мс | ", avgSeq);
                    System.out.printf("%-36d мс | ", avgPar);
                }
            }
        }
    }

    public static void checkAgainstReference (
            AtomicIntegerArray results,
            AtomicIntegerArray referenceResults
    ) {
        boolean allOk = true;
        for (int v = 0; v < referenceResults.length(); v++) {
            boolean ok = referenceResults.get(v) == results.get(v);
            allOk &= ok;
            if(referenceResults.length() <= VIEW_THRESHOLD){
                String dsStr = results.get(v) == DeltaSteppingFactory.INF ? "∞" : String.format("%d", results.get(v));
                String refStr = String.format("%d", referenceResults.get(v));
                System.out.printf("%-8d %-24s %-24s %s%n", v, dsStr, refStr, ok ? "✓" : "✗");
            }
        }
        System.out.println("\nРезультат: " + (allOk ? "ПРОЙДЕНО ✓" : "ПРОВАЛЕНО ✗") + "\n");
    }

    public static void main(String[] args) {
        THREADS = args.length > 0
                ? Integer.parseInt(args[0])
                : Runtime.getRuntime().availableProcessors();

        ForkJoinPool pool = new ForkJoinPool(THREADS);
        System.out.printf("%nКількість потоків: %d%n%n", THREADS);

        int[] sizes = {500_000, 750_000, 1_000_000, 1_250_000, 1_500_000, 2_000_000};
        int[][] graph_configs = {{16, 100}};
        int[] graph_config = {16, 100};
        int[] deltas = {3};
        int TRIES = 20, delta = 20, deg = 16, maxW = 100, source = 0;

        Tester.correctnessCheckArbitraryGraph(new DeltaSteppingForkJoin(new Graph(1, 1), source, delta, pool));

        Graph dummyGraph = new Graph(1, 1);
        DeltaSteppingFactory factory = new DeltaSteppingFactory(dummyGraph, source, delta, pool);

        IDeltaStepping strategyToCheck = factory.newForkJoin();
        System.out.printf("Перевірка коректності результатів роботи %s з послідовним алгоритмом\n",
                strategyToCheck.getClass().getSimpleName());
        for (int[] config : graph_configs) {
            for (int size : sizes)
                Tester.correctnessCheckRandomGraph(config, source, size, strategyToCheck);
        }


        int[] THREADS_ARRAY = new int[]{8};
        IDeltaStepping[] strategies = new IDeltaStepping[THREADS_ARRAY.length];
        Tester tests = new Tester(sizes, graph_configs, strategies);

        for (int i = 0; i < THREADS_ARRAY.length; i++) {
            THREADS = THREADS_ARRAY[i];
            pool = new ForkJoinPool(THREADS_ARRAY[i]);
            IDeltaStepping strategyToBenchmark = new DeltaSteppingPRAM(dummyGraph, source, delta, 8);
            tests.benchmark(strategyToBenchmark, TRIES, source, deltas, i == 0);
            pool.shutdown();
        }

        if(pool.isShutdown()) return;
        pool.shutdown();
    }
}
