import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        FastScanner in = new FastScanner(System.in);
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

        System.out.println(earliest[target]);
    }

    private static class State {
        int substance;
        long time;

        State(int substance, long time) {
            this.substance = substance;
            this.time = time;
        }
    }

    private static class FastScanner {
        private final InputStream input;
        private final byte[] buffer = new byte[1 << 16];
        private int pointer = 0;
        private int length = 0;

        FastScanner(InputStream input) {
            this.input = input;
        }

        int nextInt() throws IOException {
            int c;
            do {
                c = read();
            } while (c <= ' ' && c != -1);

            int sign = 1;
            if (c == '-') {
                sign = -1;
                c = read();
            }

            int value = 0;
            while (c > ' ') {
                value = value * 10 + c - '0';
                c = read();
            }
            return value * sign;
        }

        private int read() throws IOException {
            if (pointer >= length) {
                length = input.read(buffer);
                pointer = 0;
                if (length <= 0) {
                    return -1;
                }
            }
            return buffer[pointer++];
        }
    }
}
