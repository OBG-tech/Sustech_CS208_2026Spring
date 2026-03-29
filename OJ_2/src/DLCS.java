import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class DLCS {
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        ArrayList<Node> nodeList = new ArrayList<>();
        Graph nodeGraph;
        Graph reverseGraph;
        int N = in.nextInt();
        int K = in.nextInt();
        int T = in.nextInt();
        int nodeIndex = 0;
        nodeGraph = new Graph(N);

        //read op
        for (; nodeIndex < N; nodeIndex++) {
            String s = in.next();
            if (s.compareTo("INPUT") == 0) {
                int output = in.nextInt();
                nodeList.add(new Node(GateType.INPUT, null, null, output, nodeIndex));
            } else if (s.compareTo("GATE") == 0) {
                s = in.next();
                GateType gateType = null;
                if (s.compareTo("AND") == 0) {
                    gateType = GateType.AND;
                } else if (s.compareTo("OR") == 0) {
                    gateType = GateType.OR;
                } else if (s.compareTo("XOR") == 0) {
                    gateType = GateType.XOR;
                } else if (s.compareTo("NOT") == 0) {
                    gateType = GateType.NOT;
                } else {
                    return;
                }
                Integer inputIndex1 = in.nextInt();
                Node input1 = nodeList.get(inputIndex1);
                Integer inputIndex2 = null;
                Node input2 = null;
                if (gateType != GateType.NOT) {
                    inputIndex2 = in.nextInt();
                    input2 = nodeList.get(inputIndex2);
                }
                Node newNode = new Node(gateType, input1, input2, null, nodeIndex);
                nodeList.add(newNode);
                //add to graph
                if (gateType != GateType.NOT) {
                    nodeGraph.addEdge(input2, newNode);
                }
                nodeGraph.addEdge(input1, newNode);
            }
        }

        int[] target = new int[K];
        for(int i = 0; i < K; i++) {
            target[i] = in.nextInt();
        }

        for(int i = 0; i < T; i++){
            String s = in.next();
            if(s.compareTo("ADD") == 0){
                s = in.next();
                nodeGraph.addNode();
                GateType gateType = null;
                if (s.compareTo("AND") == 0) {
                    gateType = GateType.AND;
                } else if (s.compareTo("OR") == 0) {
                    gateType = GateType.OR;
                } else if (s.compareTo("XOR") == 0) {
                    gateType = GateType.XOR;
                } else if (s.compareTo("NOT") == 0) {
                    gateType = GateType.NOT;
                } else {
                    return;
                }
                Integer inputIndex1 = in.nextInt();
                Node input1 = nodeList.get(inputIndex1);
                Integer inputIndex2 = null;
                Node input2 = null;
                if (gateType != GateType.NOT) {
                    inputIndex2 = in.nextInt();
                    input2 = nodeList.get(inputIndex2);
                }
                Node newNode = new Node(gateType, input1, input2, null, nodeIndex);
                nodeList.add(newNode);
                //add to graph
                if (gateType != GateType.NOT) {
                    nodeGraph.addEdge(input2, newNode);
                }
                nodeGraph.addEdge(input1, newNode);
                nodeIndex++;
            }else if(s.compareTo("MODIFY") == 0){
                int gate_id = in.nextInt();
                int input_index = in.nextInt();
                int new_src = in.nextInt();

                Node gate_node = nodeList.get(gate_id);
                Node new_src_node = nodeList.get(new_src);

                // 先检查：如果把 new_src 连到 gate_node，会不会形成环
                boolean hasLoop = CheckGraph(nodeGraph, nodeList, gate_node, new_src_node);

                if (hasLoop) {
                    out.println("Loop");
                } else {
                    // 确认安全后，再真正修改图和节点
                    Node oriNode = gate_node.inputs[input_index];

                    nodeGraph.deleteEdge(oriNode, gate_node);
                    gate_node.inputs[input_index] = new_src_node;
                    nodeGraph.addEdge(new_src_node, gate_node);

                    // 然后重算并输出 target
                    // recomputeOutputs(...);
                    // printTargets(...);
                }
            }else if(s.compareTo("DELETE") == 0){
                int gate_id = in.nextInt();
                Node gate_node = nodeList.get(gate_id);

                nodeGraph.deleteEdge(gate_node.inputs[0], gate_node);
                if(gate_node.gateType != GateType.NOT) {
                    nodeGraph.deleteEdge(gate_node.inputs[1], gate_node);
                }
                nodeGraph.deleteNode(gate_id);
                nodeList.set(gate_id, null);
            }
        }

    }

    static boolean CheckGraph(Graph nodeGraph, ArrayList<Node> nodeList, Node u, Node v) { //Pearce-Kelly Algorithm
        return true;
        // 判断当前图中 gateNode 是否可达 newSrcNode
        // 如果可达，则 MODIFY 会成环，返回 true
        // 否则返回 false
    }
}

class Graph {
    int n;
    List<List<Node>> adjList;

    Graph(int n) {
        this.n = n;
        adjList = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            adjList.add(new ArrayList<>());
        }
    }

    public void addNode() {
        n++;
        adjList.add(new ArrayList<>());
    }
    public void addEdge(Node u, Node v) {
        adjList.get(u.index).add(v);
    }

    public void deleteEdge(Node u, Node v) {
        adjList.get(u.index).remove(v);
    }
    public void deleteNode(int index) {
        adjList.set(index, null);
    }
}

enum GateType {
    INPUT,
    AND,
    OR,
    XOR,
    NOT
}

class Node {
    GateType gateType;
    Node[] inputs;
    Integer output;
    int index;

    Node(GateType gateType, Node input1, Node input2, Integer output, int index) {
        this.index = index;
        this.gateType = gateType;
        this.inputs = new Node[2];
        if (gateType == GateType.INPUT) {
            this.inputs[0] = null;
            this.inputs[1] = null;
            this.output = output;
        } else if (gateType == GateType.NOT) {
            this.inputs[0] = input1;
            this.inputs[1] = null;
            this.output = null;
        } else {
            this.inputs[0] = input1;
            this.inputs[1] = input2;
            this.output = null;
        }
    }

    void UpdateOutput() {
        if (gateType == GateType.NOT) {
            output = (inputs[0].output == 0 ? 1 : 0);
        } else if (gateType == GateType.AND) {
            output = inputs[0].output & inputs[1].output;
        } else if (gateType == GateType.OR) {
            output = inputs[0].output | inputs[1].output;
        } else if (gateType == GateType.XOR) {
            output = inputs[0].output ^ inputs[1].output;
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
    private BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(System.out));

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
