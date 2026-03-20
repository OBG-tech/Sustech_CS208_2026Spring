import java.util.*;

public class practice1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int x = sc.nextInt();
        int y = sc.nextInt();
        int[][] matrix = new int[x][y];

        for (int i = 0; i < x; i++){
            for(int j = 0; j < y; j++){
                matrix[i][j] = sc.nextInt();
            }
        }

        int target_x = sc.nextInt();
        int target_y = sc.nextInt();
        int target = sc.nextInt();

        Queue<int[]> index = new LinkedList<>();
        index.offer(new int[]{target_x, target_y});
        int origin = matrix[target_x][target_y];
        matrix[target_x][target_y] = target;
        while(!index.isEmpty()){
            int[] pos = index.poll();
            if(pos[0] - 1 >= 0 && matrix[pos[0] - 1][pos[1]] == origin){
                matrix[pos[0] - 1][pos[1]] = target;
                index.offer(new int[]{pos[0] - 1, pos[1]});
            }
            if(pos[1] - 1 >= 0 && matrix[pos[0]][pos[1] - 1] == origin){
                matrix[pos[0]][pos[1] - 1] = target;
                index.offer(new int[]{pos[0], pos[1] - 1});
            }
            if(pos[0] + 1 < x && matrix[pos[0] + 1][pos[1]] == origin){
                matrix[pos[0] + 1][pos[1]] = target;
                index.offer(new int[]{pos[0] + 1, pos[1]});
            }
            if(pos[1] + 1 < y && matrix[pos[0]][pos[1] + 1] == origin){
                matrix[pos[0]][pos[1] + 1] = target;
                index.offer(new int[]{pos[0], pos[1] + 1});
            }
        }

        for (int i = 0; i < x; i++){
            for(int j = 0; j < y; j++){
                System.out.print(matrix[i][j] + " ");
            }
            System.out.println();
        }
    }
}