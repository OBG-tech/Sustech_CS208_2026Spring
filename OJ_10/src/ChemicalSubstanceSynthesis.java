import java.io.*;
import java.util.*;

public class ChemicalSubstanceSynthesis {
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        int m = in.nextInt();
        int k = in.nextInt();
        int target = in.nextInt();

        int[] prepareTime = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            prepareTime[i] = in.nextInt();
        }

        int[] initial = new int[m];
        for (int i = 0; i < m; i++) {
            initial[i] = in.nextInt();
        }

        int[] left = new int[k];
        int[] right = new int[k];
        int[] product = new int[k];
        int[] remaining = new int[k];
        int[] degree = new int[n + 1];

        for (int i = 0; i < k; i++) {
            int a = in.nextInt();
            int b = in.nextInt();
            int c = in.nextInt();
            left[i] = a;
            right[i] = b;
            product[i] = c;
            remaining[i] = a == b ? 1 : 2;
            degree[a]++;
            if (a != b) {
                degree[b]++;
            }
        }

        int[][] relatedRules = new int[n + 1][];
        for (int i = 1; i <= n; i++) {
            relatedRules[i] = new int[degree[i]];
        }
        int[] position = new int[n + 1];
        for (int i = 0; i < k; i++) {
            int a = left[i];
            int b = right[i];
            relatedRules[a][position[a]++] = i;
            if (a != b) {
                relatedRules[b][position[b]++] = i;
            }
        }

        long[] earliest = new long[n + 1];
        Arrays.fill(earliest, Long.MAX_VALUE);
        PriorityQueue<State> heap = new PriorityQueue<>(Comparator.comparingLong(state -> state.time));
        for (int substance : initial) {
            if (earliest[substance] != 0) {
                earliest[substance] = 0;
                heap.offer(new State(substance, 0));
            }
        }

        boolean[] settled = new boolean[n + 1];
        while (!heap.isEmpty()) {
            State current = heap.poll();
            int substance = current.substance;
            if (settled[substance] || current.time != earliest[substance]) {
                continue;
            }
            settled[substance] = true;
            if (substance == target) {
                break;
            }

            for (int rule : relatedRules[substance]) {
                remaining[rule]--;
                if (remaining[rule] == 0) {
                    int a = left[rule];
                    int b = right[rule];
                    long candidate = Math.max(earliest[a], earliest[b]) + Math.max(prepareTime[a], prepareTime[b]);
                    int c = product[rule];
                    if (candidate < earliest[c]) {
                        earliest[c] = candidate;
                        heap.offer(new State(c, candidate));
                    }
                }
            }
        }

        out.println(earliest[target]);
        out.close();
    }

    private static class State {
        int substance;
        long time;

        State(int substance, long time) {
            this.substance = substance;
            this.time = time;
        }
    }
}

class QReader {
    private BufferedReader reader;
    private StringTokenizer tokenizer = new StringTokenizer("");

    public QReader() {
        reader = new BufferedReader(new InputStreamReader(System.in));
    }

    public QReader(String filePath) {
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath)));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private String innerNextLine() {
        try {
            return reader.readLine();
        } catch (IOException e) {
            return null;
        }
    }

    public boolean hasNext() {
        while (!tokenizer.hasMoreTokens()) {
            String nextLine = innerNextLine();
            if (nextLine == null) {
                return false;
            }
            tokenizer = new StringTokenizer(nextLine);
        }
        return true;
    }

    public String nextLine() {
        tokenizer = new StringTokenizer("");
        return innerNextLine();
    }

    public String next() {
        hasNext();
        return tokenizer.nextToken();
    }

    public int nextInt() {
        return Integer.parseInt(next());
    }

    public long nextLong() {
        return Long.parseLong(next());
    }
}

class QWriter implements Closeable {
    private BufferedWriter writer;

    public QWriter() {
        writer = new BufferedWriter(new OutputStreamWriter(System.out));
    }

    public QWriter(String filePath) {
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath)));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public void print(Object object) {
        try {
            writer.write(object.toString());
        } catch (IOException e) {
            return;
        }
    }

    public void println(Object object) {
        try {
            writer.write(object.toString());
            writer.write("\n");
        } catch (IOException e) {
            return;
        }
    }

    @Override
    public void close() {
        try {
            writer.close();
        } catch (IOException ignored) {
        }
    }
}
