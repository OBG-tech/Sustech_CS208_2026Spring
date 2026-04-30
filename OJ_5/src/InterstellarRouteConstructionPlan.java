import java.io.*;
import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class InterstellarRouteConstructionPlan {
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        int m = in.nextInt();
        int k = in.nextInt();

        Node[] nodes = new Node[n];
        Edge[] edges = new Edge[m];
        int min_must = Integer.MAX_VALUE;
        int must_num = 0;
        for (int i = 0; i < n; i++) {
            nodes[i] = new Node(i, 0);
            nodes[i].addParent(nodes[i]);
        }
        ArrayList<Edge> mustEdges = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            int first = in.nextInt();
            int second = in.nextInt();
            int weight = in.nextInt();
            int must = in.nextInt();
            edges[i] = new Edge(first, second, weight, must == 1);
            if (must == 1) {
                must_num++;
                if (weight < min_must) {
                    min_must = weight;
                }
            }
        }

        //original map
        for(int count = 0; count < m; count++) {
            if (edges[count].must) {
                Node rootA = nodes[edges[count].first].findParent();
                Node rootB = nodes[edges[count].second].findParent();
                if (rootA != rootB) {
                    if (rootA.depth < rootB.depth) {
                        rootA.parent = rootB;
                    } else if (rootA.depth > rootB.depth) {
                        rootB.parent = rootA;
                    } else {
                        rootB.parent = rootA;
                        rootA.depth++;
                    }
                }
            }
        }

        PriorityQueue<Edge> pq = new PriorityQueue<>(
                (a, b) -> Long.compare(b.weight, a.weight)
        );
        for (Edge edge : edges) {
            if (!edge.must) {
                pq.offer(edge);
            }
        }
        Edge[] SortedEdges = new Edge[pq.size()];
        for(int i = 0; i < SortedEdges.length; i++) {
            SortedEdges[i] = pq.poll();
        }

        //binary search
        int low = 1;
        int high = min_must;
        int mid = 0;
        while (low < high) {
            mid = low + (high - low + 1) / 2; // 向上取中
            int target = Check(mid, NodesCopy(nodes), edges, k, SortedEdges);

            if (target == 1) {
                low = mid;
            }
            if (target == -1){
                high = mid - 1;
            }
        }
        if (Check(low, NodesCopy(nodes), edges, k, SortedEdges) == -1){
            out.println(-1);
        }else{
            out.println(low);
        }
        out.close();
    }

    static int Check(int value, Node[] nodes, Edge[] edges, int k, Edge[] SortedEdges) {
        int components = 0;
        for (Node node : nodes) {
            if (node.findParent() == node) {
                components++;
            }
        }
        int count = 0;
        while (count < SortedEdges.length && components > 1) {
            Edge maxEdgeWeight = SortedEdges[count];
            int weight = maxEdgeWeight.weight;
            Node rootA = nodes[maxEdgeWeight.first].findParent();
            Node rootB = nodes[maxEdgeWeight.second].findParent();
            if (rootA != rootB) {
                while (weight < value) {
                    if (k == 0) {
                        return -1;
                    } else {
                        weight *= 2;
                        k--;
                    }
                }

                if (rootA.depth < rootB.depth) {
                    rootA.parent = rootB;
                } else if (rootA.depth > rootB.depth) {
                    rootB.parent = rootA;
                } else {
                    rootB.parent = rootA;
                    rootA.depth++;
                }
                components--;
            }
            count++;
        }
        Node parent = nodes[0].findParent();
        for (Node node : nodes) {
            if (node.findParent() != parent) {
                return -1;
            }
        }
        return 1;
    }

    static Node[] NodesCopy(Node[] nodes) {
        int n = nodes.length;
        Node[] oriNodes = new Node[n];
        for (int i = 0; i < n; i++) {
            oriNodes[i] = new Node(nodes[i].index, nodes[i].depth);
        }

        for (int i = 0; i < n; i++) {
            int pIdx = nodes[i].parent.index;
            oriNodes[i].parent = oriNodes[pIdx];
        }

        return oriNodes;
    }
}

//Nowadays, we have so many ways to spend our leisure time. If the weather not allows, we can play computer games in the dormitory. If the weather is good, we can go outside to play basketball

class Node {
    int index;
    Node parent;
    int depth;

    Node(int index, int depth) {
        this.index = index;
        this.depth = depth;
    }

    void addParent(Node parent) {
        this.parent = parent;
    }

    Node findParent() {
        if (parent != this) parent = parent.findParent();
        return parent;
    }
}

class Edge {
    int first;
    int second;
    int weight;
    boolean must;

    Edge(int first, int second, int weight, boolean must) {
        this.first = first;
        this.second = second;
        this.weight = weight;
        this.must = must;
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