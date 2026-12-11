import java.util.Arrays;
import java.util.Random;
import java.util.function.Consumer;

public class Sorting {
    public static void insertion(int[] a, Consumer<int[]> observer) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j] > key) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
            if (observer != null) observer.accept(a.clone());
        }
    }

    public static void mergeSort(int[] a, Consumer<int[]> observer) {
        divide(a, new int[a.length], 0, a.length, observer);
    }

    private static void divide(int[] a, int[] temp, int lo, int hi, Consumer<int[]> observer) {
        if (hi - lo < 2) return;
        int mid = (lo + hi) / 2;
        divide(a, temp, lo, mid, observer);
        divide(a, temp, mid, hi, observer);
        merge(a, temp, lo, mid, hi);
        if (observer != null) observer.accept(a.clone());
    }

    static void merge(int[] a, int[] temp, int lo, int mid, int hi) {
        int i = lo;
        int j = mid;
        int k = lo;
        while (i < mid && j < hi) {
            if (a[i] <= a[j]) {
                temp[k] = a[i];
                i++;
            } else {
                temp[k] = a[j];
                j++;
            }
            k++;
        }
        while (i < mid) {
            temp[k] = a[i];
            i++;
            k++;
        }
        while (j < hi) {
            temp[k] = a[j];
            j++;
            k++;
        }
        for (k = lo; k < hi; k++) a[k] = temp[k];
    }

    // Combine two already sorted halves using insertion.
    static void combineInsertion(int[] a) {
        for (int i = a.length / 2; i < a.length; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j] > key) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    static void combineMerge(int[] a) {
        merge(a, new int[a.length], 0, a.length / 2, a.length);
    }

    static int[] input(int n, String pattern, long seed) {
        if (n < 0) throw new IllegalArgumentException("Negative size");
        int[] a = new int[n];
        Random random = new Random(seed);
        for (int i = 0; i < n; i++) {
            if (pattern.equals("Sorted") || pattern.equals("Interleaved")) {
                a[i] = i;
            } else if (pattern.equals("Reverse")) {
                a[i] = n - i;
            } else if (pattern.equals("Random")) {
                a[i] = random.nextInt(100000);
            } else {
                throw new IllegalArgumentException("Unknown pattern");
            }
        }
        if (pattern.equals("Interleaved")) interleave(a, 0, n);
        return a;
    }

    // Distribute alternating ranks for challenging merge inputs.
    static void interleave(int[] a, int lo, int hi) {
        if (hi - lo < 2) return;
        int[] copy = Arrays.copyOfRange(a, lo, hi);
        int middle = (hi - lo) / 2;
        for (int i = 0; i < middle; i++) a[lo + i] = copy[2 * i + 1];
        for (int i = 0; i < hi - lo - middle; i++) a[lo + middle + i] = copy[2 * i];
        interleave(a, lo, lo + middle);
        interleave(a, lo + middle, hi);
    }

    static void run(int[] a, String operation, int method) {
        if (operation.equals("Sort")) {
            if (method == 0) insertion(a, null);
            else mergeSort(a, null);
        } else {
            if (method == 0) combineInsertion(a);
            else combineMerge(a);
        }
    }
}
