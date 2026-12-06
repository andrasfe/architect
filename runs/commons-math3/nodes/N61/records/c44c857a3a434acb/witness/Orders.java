package org.apache.commons.math3.util;

/**
 * N62 (with Hashes): the stable sorting permutation of a double array by Double.compare, increasing or
 * decreasing, and the reordering of an array by a permutation, with no state.
 */
final class Orders {
    private Orders() {
    }

    /** The indices of x in the order a stable sort by Double.compare puts them (a new array). */
    static int[] permutation(final double[] x, final boolean increasing) {
        final int n = x.length;
        int[] p = new int[n];
        for (int i = 0; i < n; i++) {
            p[i] = i;
        }
        int[] tmp = new int[n];
        // bottom-up merge sort: stable, the left run wins ties
        for (int width = 1; width < n; width *= 2) {
            for (int lo = 0; lo < n - width; lo += 2 * width) {
                final int mid = lo + width;
                final int hi = Math.min(lo + 2 * width, n);
                int i = lo;
                int j = mid;
                int k = lo;
                while (i < mid && j < hi) {
                    final int c = increasing ? Double.compare(x[p[j]], x[p[i]]) : Double.compare(x[p[i]], x[p[j]]);
                    tmp[k++] = c < 0 ? p[j++] : p[i++];
                }
                while (i < mid) {
                    tmp[k++] = p[i++];
                }
                while (j < hi) {
                    tmp[k++] = p[j++];
                }
                System.arraycopy(tmp, lo, p, lo, hi - lo);
            }
        }
        return p;
    }

    /** Reorders a in place: afterwards a[i] holds what a[order[i]] held before. */
    static void permute(final double[] a, final int[] order) {
        final double[] old = a.clone();
        for (int i = 0; i < a.length; i++) {
            a[i] = old[order[i]];
        }
    }
}
