import java.util.*;

public class task2 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int node_num = sc.nextInt();
        int edge_num = sc.nextInt();

        Graph graph = new Graph(node_num);
        Graph reverse_graph = new Graph(node_num);

        for (int i = 0; i < edge_num; i++) {
            int from = sc.nextInt();
            int to = sc.nextInt();
            graph.addEdge(from, to);
            reverse_graph.addEdge(to, from);
        }

        int u = sc.nextInt();
        int v = sc.nextInt();

        // Input order is a topological sequence: topo[rank] = node.
        int[] topo = new int[node_num];
        int[] order = new int[node_num];
        for (int rank = 0; rank < node_num; rank++) {
            int node = sc.nextInt();
            topo[rank] = node;
            order[node] = rank;
        }

        if (order[u] < order[v]) {
            graph.addEdge(u, v);
            reverse_graph.addEdge(v, u);

            boolean[] empty = new boolean[node_num];
            printSet("B", empty);
            printSet("F", empty);
            printSet("I", empty);
            printUpdated(order);
            return;
        }

        int left = order[v];
        int right = order[u];

        boolean[] inB = bfsRestricted(reverse_graph, u, order, left, right);
        boolean[] inF = bfsRestricted(graph, v, order, left, right);

        boolean hasCycle = false;
        for (int node = 0; node < node_num; node++) {
            if (inB[node] && inF[node]) {
                hasCycle = true;
                break;
            }
        }

        boolean[] inI = new boolean[node_num];
        for (int node = 0; node < node_num; node++) {
            if (order[node] >= left && order[node] <= right && !inB[node] && !inF[node]) {
                inI[node] = true;
            }
        }

        printSet("B", inB);
        printSet("F", inF);
        printSet("I", inI);

        if (hasCycle) {
            System.out.println("CYCLE");
            return;
        }

        graph.addEdge(u, v);
        reverse_graph.addEdge(v, u);

        List<Integer> interval = new ArrayList<>();
        for (int node = 0; node < node_num; node++) {
            if (order[node] >= left && order[node] <= right) {
                interval.add(node);
            }
        }
        interval.sort(Comparator.comparingInt(a -> order[a]));

        List<Integer> relabeled = new ArrayList<>();
        for (int node : interval) {
            if (inB[node]) {
                relabeled.add(node);
            }
        }
        for (int node : interval) {
            if (inI[node]) {
                relabeled.add(node);
            }
        }
        for (int node : interval) {
            if (inF[node]) {
                relabeled.add(node);
            }
        }

        int rank = left;
        for (int node : relabeled) {
            order[node] = rank++;
        }

        printUpdated(order);
    }

    static boolean[] bfsRestricted(Graph graph, int startNode, int[] order, int left, int right) {
        boolean[] isVisited = new boolean[graph.n];
        Queue<Integer> queue = new ArrayDeque<>();

        if (order[startNode] < left || order[startNode] > right) {
            return isVisited;
        }

        queue.offer(startNode);
        isVisited[startNode] = true;

        while (!queue.isEmpty()) {
            int node = queue.poll();
            for (int neighbor : graph.adjList.get(node)) {
                if (order[neighbor] < left || order[neighbor] > right) {
                    continue;
                }
                if (!isVisited[neighbor]) {
                    isVisited[neighbor] = true;
                    queue.offer(neighbor);
                }
            }
        }
        return isVisited;
    }

    static void printSet(String name, boolean[] set) {
        System.out.print(name + ":");
        for (int i = 0; i < set.length; i++) {
            if (set[i]) {
                System.out.print(" " + i);
            }
        }
        System.out.println();
    }

    static void printUpdated(int[] order) {
        int n = order.length;
        int[] topo = new int[n];
        for (int node = 0; node < n; node++) {
            topo[order[node]] = node;
        }

        System.out.print("UPDATED");
        for (int i = 0; i < n; i++) {
            System.out.print(" " + topo[i]);
        }
        System.out.println();
    }
}
