import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class Magical_Potion_Brewing {
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        int m = in.nextInt();
        Node[] nodes = new Node[n + 1];
        int[] ai = new int[n + 1];
        int[] bi = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            ai[i] = in.nextInt();
        }
        for (int i = 1; i <= n; i++) {
            bi[i] = in.nextInt();
        }
        for (int i = 1; i <= n; i++) {
            nodes[i] = new Node(i, ai[i], bi[i]);
        }

        Graph graph = new Graph(n, nodes);
        for (int i = 0; i < m; i++) {
            int u = in.nextInt();
            int v = in.nextInt();
            graph.addEdge(u, v);
            graph.addEdge(v, u);
        }

        State OriState = new State(1, 0, 0);
        PriorityQueue<State> pq = new PriorityQueue<>(
                (a, b) -> Long.compare(a.cost, b.cost)
        );

        pq.offer(OriState);
//        int[] minK = new int[n + 1];
        ArrayList<State>[] states = new ArrayList[n + 1];
        for(int i = 0; i < states.length; i++) {
            states[i] = new ArrayList<>();
        }
        states[1].add(OriState);
//        Arrays.fill(minK, Integer.MAX_VALUE);
//        minK[1] = 0;
        while (!pq.isEmpty()) {
            State curState = pq.poll();
            if (!isStillUseful(states[curState.node], curState)) {
                continue;
            }

            if (curState.node == n) {
                out.println(curState.cost);
                break;
            }
//            if (curState.k > minK[curState.node]) {
//                continue;
//            }

            for (Node nextNode : graph.GetTo(curState.node)) {
                long newC = curState.cost + nextNode.a + curState.k;
                long newK = curState.k + nextNode.b;
                State nextState = new State(nextNode.index, newC, newK);
                if (CheckValid(states[nextNode.index], nextState)) {
//                    minK[nextNode.index] = newK;
                    states[nextNode.index].add(nextState);
                    pq.offer(nextState);
                }
            }
        }
        out.close();
    }

    static boolean CheckValid(ArrayList<State> state, State nextState){
        for (State value : state) {
            if (value.cost <= nextState.cost && value.k <= nextState.k) {
                return false;
            }
        }

        for (int i = state.size() - 1; i >= 0; i--) {
            State value = state.get(i);
            if (nextState.cost <= value.cost && nextState.k <= value.k) {
                state.remove(i);
            }
        }
        return true;
    }

    static boolean isStillUseful(ArrayList<State> list, State cur) {
        for (State s : list) {
            if (s != cur && s.cost <= cur.cost && s.k <= cur.k) {
                return false;
            }
        }
        return true;
    }
}

class State {
    int node;
    long cost;
    long k;

    State(int node, long cost, long k) {
        this.node = node;
        this.cost = cost;
        this.k = k;
    }
}

class Graph {
    int n;
    Node[] nodes;
    ArrayList<ArrayList<Node>> adjList;

    Graph(int n, Node[] nodes) {
        this.n = n;
        this.nodes = nodes;
        adjList = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            adjList.add(new ArrayList<>());
        }
    }

    void addEdge(int start, int end) {
        adjList.get(start).add(nodes[end]);
    }

    ArrayList<Node> GetTo(int start) {
        return adjList.get(start);
    }
}

class Node {
    int index;
    int a;
    int b;

    Node(int index, int a, int b) {
        this.index = index;
        this.a = a;
        this.b = b;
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
