public class BruteForce {
    public static void main(String[] args) {
        QReader in = args.length > 0 ? new QReader(args[0]) : new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        double[] x = new double[n], y = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = in.nextDouble();
            y[i] = in.nextDouble();
        }

        double best = Double.MAX_VALUE;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                double dx = x[i] - x[j], dy = y[i] - y[j];
                best = Math.min(best, Math.sqrt(dx * dx + dy * dy));
            }

        out.println(String.format(java.util.Locale.US, "%.9f", best));
        out.close();
    }
}
