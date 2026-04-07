import java.io.*;
import java.util.*;

public class DLCS {
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        ArrayList<Node> nodeList = new ArrayList<>();
        Graph nodeGraph;
        int N = in.nextInt();
        int K = in.nextInt();
        int T = in.nextInt();
        int nodeIndex = 0;
        nodeGraph = new Graph(N);

        // read op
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
                // add to graph
                if (gateType != GateType.NOT) {
                    nodeGraph.addEdge(input2, newNode);
                }
                nodeGraph.addEdge(input1, newNode);
            }
        }

        int[] target = new int[K];
        for (int i = 0; i < K; i++) {
            target[i] = in.nextInt();
        }

        int globalVersion = 0;
        for (int i = 0; i < T; i++) {
            String s = in.next();
            if (s.compareTo("ADD") == 0) {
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
                // add to graph
                if (gateType != GateType.NOT) {
                    nodeGraph.addEdge(input2, newNode);
                }
                nodeGraph.addEdge(input1, newNode);
                nodeIndex++;
//                resetOutputs(nodeList);
                printTargets(out, nodeList, target, nodeGraph, globalVersion);
            } else if (s.compareTo("MODIFY") == 0) {
                int gate_id = in.nextInt();
                int input_index = in.nextInt();
                int new_src = in.nextInt();

                Node gate_node = nodeList.get(gate_id);
                Node new_src_node = nodeList.get(new_src);

                boolean hasLoop = BFS(nodeGraph, gate_node, new_src_node);

                if (hasLoop) {
                    out.println("Loop");
                } else {
                    Node oriNode = gate_node.inputs[input_index];
                    nodeGraph.deleteEdge(oriNode, gate_node);
                    gate_node.inputs[input_index] = new_src_node;
                    nodeGraph.addEdge(new_src_node, gate_node);
//                    resetOutputs(nodeList);
                    globalVersion++;
                    printTargets(out, nodeList, target, nodeGraph, globalVersion);
                }
            } else if (s.compareTo("DELETE") == 0) {
                int gate_id = in.nextInt();
                Node gate_node = nodeList.get(gate_id);

                nodeGraph.deleteEdge(gate_node.inputs[0], gate_node);
                if (gate_node.gateType != GateType.NOT) {
                    nodeGraph.deleteEdge(gate_node.inputs[1], gate_node);
                }
                nodeGraph.deleteNode(gate_id);
                nodeList.set(gate_id, null);
//                resetOutputs(nodeList);
                printTargets(out, nodeList, target, nodeGraph, globalVersion);
            }
        }
        out.close();
    }

//    static void resetOutputs(ArrayList<Node> nodeList) {
//        for (Node node : nodeList) {
//            if (node != null && node.gateType != GateType.INPUT) {
//                node.output = null;
//            }
//        }
//    }

    static void printTargets(QWriter out, ArrayList<Node> nodeList, int[] target, Graph nodeGraph, int globalVersion) {
        for (int j = 0; j < target.length; j++) {
            nodeList.get(target[j]).UpdateOutput(globalVersion);
            out.print(nodeList.get(target[j]).output);
            if (j != target.length - 1) {
                out.print(" ");
            } else {
                out.println("");
            }
        }
//        int n = nodeGraph.n;
//        int[] inDeree = new int[n];
//        Queue<Node> queue = new LinkedList<>();
//        for(Node node : nodeList) {
//            if(node != null) {
//                switch (node.gateType) {
//                    case INPUT -> {
//                        inDeree[node.index] = 0;
//                        queue.offer(node);
//                    }
//                    case NOT -> inDeree[node.index] = 1;
//                    case AND, OR, XOR -> inDeree[node.index] = 2;
//                    default -> {
//                    }
//                }
//            }
//        }
//
//        while(!queue.isEmpty()) {
//            Node node = queue.poll();
//            if(node.gateType != GateType.INPUT) {
//                node.UpdateOutput();
//            }
//            List<Node> neighbors = nodeGraph.adjList.get(node.index);
//            if(neighbors == null) {
//                continue;
//            }
//            for (Node neighbor : neighbors ) {
//                if (neighbor != null) {
//                    inDeree[neighbor.index]--;
//                    if(inDeree[neighbor.index] == 0) {
//                        queue.offer(neighbor);
//                    }
//                }
//            }
//        }
//
//        for (int j = 0; j < target.length; j++) {
//            // nodeList.get(target[j]).UpdateOutput();
//            out.print(nodeList.get(target[j]).output);
//            if (j != target.length - 1) {
//                out.print(" ");
//            } else {
//                out.println("");
//            }
//        }
    }

    static boolean BFS(Graph graph, Node startNode, Node targetNode) {
        boolean isVisited[] = new boolean[graph.n];
        Queue<Node> queue = new LinkedList<>();
        queue.offer(startNode);
        isVisited[startNode.index] = true;
        while (!queue.isEmpty()) {
            Node node = queue.poll();
            List<Node> neighbors = graph.adjList.get(node.index);
            if (neighbors == null) {
                continue;
            }
            for (Node neighbor : neighbors) {
                if (neighbor != null && !isVisited[neighbor.index]) {
                    isVisited[neighbor.index] = true;
                    queue.offer(neighbor);
                    if (neighbor.index == targetNode.index) {
                        return true;
                    }
                }
            }
        }
        return isVisited[targetNode.index];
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

    public Graph copy() {
        Graph copiedGraph = new Graph(this.n);
        Map<Node, Node> nodeMap = new HashMap<>();
        for (int i = 0; i < this.n; i++) {
            List<Node> neighbors = this.adjList.get(i);
            if (neighbors == null) {
                copiedGraph.adjList.set(i, null);
            } else {
                for (Node neighbor : neighbors) {
                    copiedGraph.adjList.get(i).add(cloneNode(neighbor, nodeMap));
                }
            }
        }
        return copiedGraph;
    }

    private Node cloneNode(Node node, Map<Node, Node> nodeMap) {
        if (node == null) {
            return null;
        }
        if (nodeMap.containsKey(node)) {
            return nodeMap.get(node);
        }

        Node copiedNode = new Node(node.gateType, null, null, node.output, node.index);
        nodeMap.put(node, copiedNode);
        copiedNode.inputs[0] = cloneNode(node.inputs[0], nodeMap);
        copiedNode.inputs[1] = cloneNode(node.inputs[1], nodeMap);
        return copiedNode;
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
    int calcVersion;

    Node(GateType gateType, Node input1, Node input2, Integer output, int index) {
        this.index = index;
        this.gateType = gateType;
        this.inputs = new Node[2];
        calcVersion = -1;
        if (null == gateType) {
            this.inputs[0] = input1;
            this.inputs[1] = input2;
            this.output = null;
        } else switch (gateType) {
            case INPUT -> {
                this.inputs[0] = null;
                this.inputs[1] = null;
                this.output = output;
            }
            case NOT -> {
                this.inputs[0] = input1;
                this.inputs[1] = null;
                this.output = null;
            }
            default -> {
                this.inputs[0] = input1;
                this.inputs[1] = input2;
                this.output = null;
            }
        }
    }

    void UpdateOutput(int globalVersion) {

        if (globalVersion != this.calcVersion && gateType != GateType.INPUT) {
            inputs[0].UpdateOutput(globalVersion);
        }
        if (null != gateType) switch (gateType) {
            case NOT -> output = (inputs[0].output == 0 ? 1 : 0);
            case AND -> {
                if (globalVersion != this.calcVersion) {
                    inputs[1].UpdateOutput(globalVersion);
                }
                output = inputs[0].output & inputs[1].output;
            }
            case OR -> {
                if (globalVersion != this.calcVersion) {
                    inputs[1].UpdateOutput(globalVersion);
                }
                output = inputs[0].output | inputs[1].output;
            }
            case XOR -> {
                if (globalVersion != this.calcVersion) {
                    inputs[1].UpdateOutput(globalVersion);
                }
                output = inputs[0].output ^ inputs[1].output;
            }
            default -> {
            }
        }
        this.calcVersion = globalVersion;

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
