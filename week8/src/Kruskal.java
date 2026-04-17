import java.io.*;
import java.util.*;

public class Kruskal {
    public static void main(String[] args) {
//        QReader in = new QReader("../1.in");
//        QReader in = new QReader("week8/1.in");
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        int m = in.nextInt();

        Node[] nodes = new Node[n];
        for(int i = 0; i < n; i++){
            nodes[i] = new Node(i, 0);
            nodes[i].addParent(nodes[i]);
        }

        PriorityQueue<Edge> pq = new PriorityQueue<>(
                (a, b) -> Long.compare(a.weight, b.weight)
        );
        for(int i = 0; i < m; i++){
            int u = in.nextInt();
            int v = in.nextInt();
            int w = in.nextInt();
            pq.offer(new Edge(nodes[u], nodes[v], w));
        }

        int edgeCount = 0;
        int totalWeight = 0;
        while(edgeCount < n-1){
            Edge smallEdgeWeight = pq.poll();
            Node rootA = smallEdgeWeight.first.findParent();
            Node rootB = smallEdgeWeight.second.findParent();
            if (rootA != rootB) {
                if(rootA.height < rootB.height){
                    rootA.parent = rootB;
                } else if (rootA.height > rootB.height) {
                    rootB.parent = rootA;
                } else {
                    rootB.parent = rootA;
                    rootA.height++;
                }
                edgeCount++;
                totalWeight += smallEdgeWeight.weight;
            }
        }
        out.println(totalWeight);
        out.close();
    }
}

class Node{
    int index;
    Node parent;
    int height;

    Node(int index, int height){
        this.index = index;
        this.height = height;
    }

    void addParent(Node parent){
        this.parent = parent;
    }

    Node findParent(){
        if (parent == this) {
            return this;
        }
        return parent.findParent();
    }
}

class Edge {
    Node first;
    Node second;
    int weight;

    Edge(Node first, Node second, int weight){
        this.first = first;
        this.second = second;
        this.weight = weight;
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