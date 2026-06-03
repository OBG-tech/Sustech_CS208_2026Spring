import java.util.Random;

public class Generator {

    static String fmt(double v) {
        return String.format(java.util.Locale.US, "%.10f", v);
    }

    static void genRandom(QWriter out, int n, Random rng) {
        out.println(n);
        for (int i = 0; i < n; i++) {
            double x = (rng.nextDouble() * 2 - 1) * 1000;
            double y = (rng.nextDouble() * 2 - 1) * 1000;
            out.println(fmt(x) + " " + fmt(y));
        }
    }

    static void genCollinear(QWriter out, int n, Random rng) {
        out.println(n);
        for (int i = 0; i < n; i++) {
            double x = (rng.nextDouble() * 2 - 1) * 1000;
            out.println(fmt(x) + " " + fmt(0.0));
        }
    }

    // Front half clustered near x=0, back half random — stresses strip check
    static void genVerticalSplit(QWriter out, int n, Random rng) {
        out.println(n);
        int half = n / 2;
        for (int i = 0; i < half; i++) {
            double x = (rng.nextDouble() - 0.5) * 0.001;
            double y = (rng.nextDouble() * 2 - 1) * 1000;
            out.println(fmt(x) + " " + fmt(y));
        }
        for (int i = half; i < n; i++) {
            double x = (rng.nextDouble() * 2 - 1) * 1000;
            double y = (rng.nextDouble() * 2 - 1) * 1000;
            out.println(fmt(x) + " " + fmt(y));
        }
    }

    // n/2 pairs of duplicate points → minimum distance = 0
    static void genDuplicate(QWriter out, int n, Random rng) {
        out.println(n);
        int pairs = n / 2;
        for (int i = 0; i < pairs; i++) {
            double x = (rng.nextDouble() * 2 - 1) * 1000;
            double y = (rng.nextDouble() * 2 - 1) * 1000;
            out.println(fmt(x) + " " + fmt(y));
            out.println(fmt(x) + " " + fmt(y));
        }
        if (n % 2 == 1) {
            out.println(fmt((rng.nextDouble() * 2 - 1) * 1000) + " "
                      + fmt((rng.nextDouble() * 2 - 1) * 1000));
        }
    }

    static void genLargeCoords(QWriter out, int n, Random rng) {
        out.println(n);
        for (int i = 0; i < n; i++) {
            double x = (rng.nextDouble() * 2 - 1) * 1e9;
            double y = (rng.nextDouble() * 2 - 1) * 1e9;
            out.println(fmt(x) + " " + fmt(y));
        }
    }

    // Two columns at x=±0.5, interleaved y → strip captures all points at every split
    static void genWorstCase(QWriter out, int n, Random rng) {
        out.println(n);
        int half = n / 2;
        for (int i = 0; i < half; i++) {
            double x = -0.5 + (rng.nextDouble() - 0.5) * 0.001;
            double y = i * 1.5;
            out.println(fmt(x) + " " + fmt(y));
        }
        for (int i = 0; i < n - half; i++) {
            double x = 0.5 + (rng.nextDouble() - 0.5) * 0.001;
            double y = i * 1.5 + 0.75;
            out.println(fmt(x) + " " + fmt(y));
        }
    }

    public static void main(String[] args) {
        if (args.length < 3) {
            System.err.println("Usage: Generator <type> <n> <output_file> [seed]");
            System.exit(1);
        }
        String type = args[0];
        int n       = Integer.parseInt(args[1]);
        String outFile = args[2];
        long seed   = args.length >= 4 ? Long.parseLong(args[3]) : 42L;
        Random rng  = new Random(seed);
        QWriter out = new QWriter(outFile);

        switch (type) {
            case "random":          genRandom(out, n, rng);        break;
            case "collinear":       genCollinear(out, n, rng);     break;
            case "vertical_split":  genVerticalSplit(out, n, rng); break;
            case "duplicate":       genDuplicate(out, n, rng);     break;
            case "large_coords":    genLargeCoords(out, n, rng);   break;
            case "worstcase":       genWorstCase(out, n, rng);     break;
            case "performance":     genRandom(out, n, rng);        break;
            default:
                System.err.println("Unknown type: " + type);
                out.close();
                System.exit(1);
        }
        out.close();
    }
}
