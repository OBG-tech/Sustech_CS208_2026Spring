import java.io.*;
import java.util.*;

public class practice {
    public static void main(String[] args) {
//        QReader in = new QReader("week7/src/1.in");
        QReader in = new QReader("1.in");
//        QReader in = new QReader();
        QWriter out = new QWriter();

        int nodes = in.nextInt();
        int edges = in.nextInt();
        Graph graph = new Graph(nodes, edges);

        for(int i = 0; i < edges; i++) {
            int u =  in.nextInt();
            int v =  in.nextInt();
            int w = in.nextInt();
            graph.addEdge(u, v, w);
            graph.addEdge(v, u, w);
        }

        long[] dist = dijkstra(graph, nodes);

        for (long l : dist) {
            if (l == INF && l != dist[0]) {
                out.print("-1 ");
            } else {
                out.print(l + " ");
            }
        }
        out.close();
    }

    static final long INF = Long.MAX_VALUE / 4;
    static long[] dijkstra(Graph g, int n) {
        long[] dist = new long[n];
        boolean[] vis = new boolean[n];
        Arrays.fill(dist, INF);
        dist[0] = 0;

        PriorityQueue<long[]> pq = new PriorityQueue<>(
                (a, b) -> Long.compare(a[1], b[1])
        );
        pq.offer(new long[]{0, 0});

        while (!pq.isEmpty()) {
            long[] top = pq.poll();
            int u = (int) top[0];
            long du = top[1];

            if (vis[u]) continue;
            vis[u] = true;
            if (u == n-1) {
                dist[u] = du;
                return dist;
            }

            for (int e = g.head[u]; e != -1; e = g.next[e]) {
                int v = g.to[e];
                long w = g.w[e];
                if (!vis[v] && du + w < dist[v]) {
                    dist[v] = du + w;
                    pq.offer(new long[]{v, dist[v]});
                }
            }
        }

        return dist;
    }
}

class Graph {
    int n, m;
    int[] head, to, next;
    int idx = 0;
    int[] w;

    Graph(int n, int m) {
        this.n = n;
        this.m = m;
        head = new int[n];
        Arrays.fill(head, -1);
        to = new int[2*m + 5];
        w = new int[2*m + 5];
        next = new int[2*m + 5];
    }

    void addEdge(int u, int v, int weight) {
        to[idx] = v;
        w[idx] = weight;
        next[idx] = head[u];
        head[u] = idx++;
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