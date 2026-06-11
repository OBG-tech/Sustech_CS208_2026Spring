import java.util.Arrays;

public class DivideConquer {
    static int n;
    static double[] px, py;
    // order[l..r] = indices into px/py sorted by py value (filled as side effect of solve)
    static int[] order, tmpOrder, stripIdx;

    static double dist(int i, int j) {
        double dx = px[i] - px[j], dy = py[i] - py[j];
        return Math.sqrt(dx * dx + dy * dy);
    }

    static double solve(int l, int r) {
        int sz = r - l + 1;

        // Base case: brute force + insertion sort for order[l..r]
        if (sz <= 3) {
            double best = Double.MAX_VALUE;
            for (int i = l; i <= r; i++)
                for (int j = i + 1; j <= r; j++)
                    best = Math.min(best, dist(i, j));

            for (int i = l; i <= r; i++) order[i] = i;
            for (int i = l + 1; i <= r; i++) {
                int key = order[i];
                double keyY = py[key];
                int j = i - 1;
                while (j >= l && py[order[j]] > keyY) {
                    order[j + 1] = order[j];
                    j--;
                }
                order[j + 1] = key;
            }
            return best;
        }

        int mid = l + (r - l) / 2;
        double midX = px[mid];

        double d = Math.min(solve(l, mid), solve(mid + 1, r));

        // Merge order[l..mid] and order[mid+1..r] by py into tmpOrder, copy back
        int i = l, j = mid + 1, k = l;
        while (i <= mid && j <= r) {
            tmpOrder[k++] = (py[order[i]] <= py[order[j]]) ? order[i++] : order[j++];
        }
        while (i <= mid) tmpOrder[k++] = order[i++];
        while (j <= r) tmpOrder[k++] = order[j++];
        System.arraycopy(tmpOrder, l, order, l, sz);

        // Collect strip candidates (already y-sorted via order[l..r])
        int cnt = 0;
        for (int si = l; si <= r; si++) {
            int idx = order[si];
            if (Math.abs(px[idx] - midX) < d)
                stripIdx[cnt++] = idx;
        }

        // At most 7 comparisons per point by geometry
        for (int si = 0; si < cnt; si++) {
            for (int sj = si + 1; sj < cnt; sj++) {
                if (py[stripIdx[sj]] - py[stripIdx[si]] >= d) break;
                d = Math.min(d, dist(stripIdx[si], stripIdx[sj]));
            }
        }

        return d;
    }

    public static void main(String[] args) {
        QReader in = args.length > 0 ? new QReader(args[0]) : new QReader();
        QWriter out = new QWriter();

        n = in.nextInt();
        double[][] pts = new double[n][2];
        for (int i = 0; i < n; i++) {
            pts[i][0] = in.nextDouble();
            pts[i][1] = in.nextDouble();
        }

        if (n < 2) {
            out.println(String.format(java.util.Locale.US, "%.9f", 0.0));
            out.close();
            return;
        }

        // Pre-sort by x once (tiebreak by y for deterministic split)
        Arrays.sort(pts, (a, b) -> {
            int c = Double.compare(a[0], b[0]);
            return c != 0 ? c : Double.compare(a[1], b[1]);
        });

        px = new double[n];
        py = new double[n];
        for (int i = 0; i < n; i++) {
            px[i] = pts[i][0];
            py[i] = pts[i][1];
        }

        order = new int[n];
        tmpOrder = new int[n];
        stripIdx = new int[n];

        double result = solve(0, n - 1);
        out.println(String.format(java.util.Locale.US, "%.9f", result));
        out.close();
    }
}
