import java.util.Arrays;
import java.util.Locale;
import java.io.PrintWriter;

public class Benchmark {
    static final int[] SIZES = {100, 500, 1000, 2000, 5000};
    static final String[] PATTERNS = {"Sorted", "Random", "Reverse", "Interleaved"};
    static final String[] OPERATIONS = {"Sort", "Combine"};

    static void prepare(int[] array, String operation) {
        if (operation.equals("Combine")) {
            Arrays.sort(array, 0, array.length / 2);
            Arrays.sort(array, array.length / 2, array.length);
        }
    }

    static void check(int[] array, String operation, int method) {
        int[] expected = array.clone();
        Arrays.sort(expected);
        Sorting.run(array, operation, method);
        if (!Arrays.equals(array, expected)) {
            throw new AssertionError("Incorrect result");
        }
    }

    static void tests() {
        int[][] cases = {{}, {1}, {3,1,2}, {2,2,-1,0}, {5,4,3,2,1}};
        for (int[] array : cases) {
            for (int method = 0; method < 2; method++) {
                check(array.clone(), "Sort", method);
                int[] copy = array.clone();
                prepare(copy, "Combine");
                check(copy, "Combine", method);
            }
        }
        try {
            Sorting.input(-1, "Random", 1);
            throw new AssertionError();
        } catch (IllegalArgumentException expected) { }
        try {
            Sorting.input(3, "Unknown", 1);
            throw new AssertionError();
        } catch (IllegalArgumentException expected) { }
    }

    static void warmUp() {
        for (int i = 0; i < 100; i++) {
            for (int method = 0; method < 2; method++) {
                for (String operation : OPERATIONS) {
                    int[] array = Sorting.input(500, "Random", i);
                    prepare(array, operation);
                    Sorting.run(array, operation, method);
                }
            }
        }
    }

    static double[][] trials(String operation, String pattern, int size) {
        double[][] times = new double[2][5];
        for (int trial = 0; trial < 5; trial++) {
            int[] base = Sorting.input(size, pattern, 2026 + trial);
            prepare(base, operation);
            int[] expected = base.clone();
            Arrays.sort(expected);
            for (int k = 0; k < 2; k++) {
                // Alternate execution order for fairness.
                int method = (k + trial) % 2;
                int[] array = base.clone();
                long start = System.nanoTime();
                Sorting.run(array, operation, method);
                times[method][trial] = (System.nanoTime() - start) / 1000.0;
                if (!Arrays.equals(array, expected)) throw new AssertionError();
            }
        }
        return times;
    }

    static String measure() {
        tests();
        warmUp();
        StringBuilder out = new StringBuilder("operation,pattern,size,method,trial1,trial2,trial3,trial4,trial5,mean\n");
        for (String operation : OPERATIONS) {
            for (String pattern : PATTERNS) {
                for (int size : SIZES) {
                    double[][] times = trials(operation, pattern, size);
                    for (int method = 0; method < 2; method++) {
                        String name;
                        if (method == 0) name = "Insertion";
                        else name = "Merge";
                        out.append(operation + "," + pattern + "," + size + "," + name);
                        double sum = 0;
                        for (double time : times[method]) {
                            out.append(String.format(Locale.US, ",%.3f", time));
                            sum += time;
                        }
                        out.append(String.format(Locale.US, ",%.3f%n", sum / 5));
                    }
                }
            }
        }
        return out.toString();
    }

    public static void main(String[] args) throws Exception {
        try (PrintWriter writer = new PrintWriter("benchmark.csv")) {
            writer.print(measure());
        }
        System.out.println("Tests passed; benchmark.csv saved.");
    }
}
