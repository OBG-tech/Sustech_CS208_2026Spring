import java.util.*;

public class task1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int node_num = sc.nextInt();
        int edge_num = sc.nextInt();

        Graph graph = new Graph(node_num);
        int[] indegree = new int[node_num];

        for (int i = 0; i < edge_num; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            graph.addEdge(u, v);
            indegree[v]++;
        }

        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < node_num; i++) {
            if (indegree[i] == 0) q.offer(i);
        }

        int[] topological = new int[node_num];
        int index = 0;

        while (!q.isEmpty()) {
            int u = q.poll();
            topological[index++] = u;

            for (int v : graph.adjList.get(u)) {
                indegree[v]--;
                if (indegree[v] == 0) q.offer(v);
            }
        }

        if (index != node_num) {
            System.out.println("CYCLE");
        } else {
            for (int i = 0; i < node_num; i++) {
                System.out.print(topological[i]);
                if (i + 1 < node_num) System.out.print(" ");
            }
        }
    }
}

class Graph {
    int n;
    List<List<Integer>> adjList;

    Graph(int n) {
        this.n = n;
        adjList = new ArrayList<>();
        for (int i = 0; i < n; i++) adjList.add(new ArrayList<>());
    }

    public void addNode() {
        n++;
        adjList.add(new ArrayList<>());
    }

    public void addEdge(int u, int v) {
        adjList.get(u).add(v);
    }
}
