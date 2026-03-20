import java.util.*;

public class practice2 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        int m = sc.nextInt();

        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int i = 0; i < m; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            graph.get(u).add(v);
            graph.get(v).add(u);
        }

        int[] color = new int[n]; // 0 = 未染色, 1 = 一种颜色, -1 = 另一种颜色
        boolean isBipartite = true;

        for (int i = 0; i < n; i++) {
            if (color[i] != 0) continue;

            Queue<Integer> queue = new LinkedList<>();
            queue.offer(i);
            color[i] = 1;

            while (!queue.isEmpty() && isBipartite) {
                int cur = queue.poll();

                for (int next : graph.get(cur)) {
                    if (color[next] == 0) {
                        color[next] = -color[cur];
                        queue.offer(next);
                    } else if (color[next] == color[cur]) {
                        isBipartite = false;
                        break;
                    }
                }
            }

            if (!isBipartite) break;
        }

        System.out.println(isBipartite ? "YES" : "NO");
    }
}