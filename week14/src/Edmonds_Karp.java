import java.io.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.StringTokenizer;

public class Edmonds_Karp {
    public static void main(String[] args) {
        QReader in = new QReader("week14/1.in");
//        QReader in = new QReader(   );
        QWriter out = new QWriter();

        int n = in.nextInt();
        int m = in.nextInt();

        Node[] nodes = new Node[n];
        for (int i = 0; i < n; i++) {
            nodes[i] = new Node(i);
        }

        for (int i = 0; i < m; i++) {
            int from = in.nextInt();
            int to = in.nextInt();
            int weight = in.nextInt();

            Edge forward = new Edge(from, to, weight);
            Edge backward = new Edge(to, from, 0);

            forward.reverse = backward;
            backward.reverse = forward;

            nodes[from].Connections.add(forward);
            nodes[to].Connections.add(backward);
        }

        int source = 0;
        int sink = n - 1;
        int all_flow = 0;

        while (true) {
            Edge[] parentEdge = new Edge[n];
            boolean[] visited = new boolean[n];

            Queue<Node> queue = new LinkedList<>();
            queue.offer(nodes[source]);
            visited[source] = true;

            while (!queue.isEmpty() && !visited[sink]) {
                Node cur = queue.poll();

                for (Edge edge : cur.Connections) {
                    int to = edge.to;

                    if (!visited[to] && edge.remaining_flow > 0) {
                        visited[to] = true;
                        parentEdge[to] = edge;
                        queue.offer(nodes[to]);

                        if (to == sink) {
                            break;
                        }
                    }
                }
            }

            if (!visited[sink]) {
                break;
            }

            int min_flow = Integer.MAX_VALUE;

            for (int cur = sink; cur != source; ) {
                Edge edge = parentEdge[cur];
                min_flow = Math.min(min_flow, edge.remaining_flow);
                cur = edge.from;
            }

            for (int cur = sink; cur != source; ) {
                Edge edge = parentEdge[cur];

                edge.remaining_flow -= min_flow;
                edge.reverse.remaining_flow += min_flow;

                cur = edge.from;
            }

            all_flow += min_flow;
        }

        out.println(all_flow);
        out.close();
    }
}

class Node {
    int index;
    ArrayList<Edge> Connections;

    Node(int index) {
        this.index = index;
        Connections = new ArrayList<>();
    }
}

class Edge {
    int from;
    int to;
    int max_flow;

    int remaining_flow;

    Edge reverse;

    Edge(int from, int to, int max_flow) {
        this.from = from;
        this.to = to;
        this.max_flow = max_flow;
        this.remaining_flow = max_flow;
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