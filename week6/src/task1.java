import java.util.*;

public class task1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int[][] courses = new int[n][2];//0:start time 1:end time
        boolean[] isVisited = new boolean[n];
        for (int i = 0; i < courses.length; i++) {
            courses[i][0] = sc.nextInt();
            courses[i][1] = sc.nextInt();
        }
        int occupied_start = 0;
        int count = 0;

        while (true) {
            boolean isFull = true;
            int[][] new_course = new int[n - count][2];
            int index = 0;
            for(int i = 0; i < courses.length; i++){
                if(!isVisited[i]){
                    new_course[index] = courses[i];
                    index++;
                }
            }

            new_course = Sort(new_course);
            for(int i = 0; i < new_course.length; i++){
                if(new_course[i][0] >= occupied_start){
                    occupied_start = new_course[i][1];
                    isVisited[i] = true;
                    count++;
                    isFull = false;
                }
            }
            if(isFull){
                break;
            }
        }

        System.out.println(count);
    }

    static int[][] Sort(int[][] arr) {
        if (arr == null || arr.length <= 1) return arr; // 兼容 null / 空数组 / 单元素

        int mid = arr.length / 2;
        int[][] left = Arrays.copyOfRange(arr, 0, mid);
        int[][] right = Arrays.copyOfRange(arr, mid, arr.length);

        return merge(Sort(left), Sort(right));
    }

    static int[][] merge(int[][] arr1, int[][] arr2) {
        int n = arr1.length;
        int m = arr2.length;
        int[][] sortedArr = new int[n + m][2];

        int j = 0; // arr1
        int k = 0; // arr2

        for (int i = 0; i < n + m; i++) {
            if (j == n) {
                sortedArr[i] = arr2[k++];
                continue;
            } else if (k == m) {
                sortedArr[i] = arr1[j++];
                continue;
            }

            if (arr1[j][1] > arr2[k][1]) {
                sortedArr[i] = arr2[k++];
            } else {
                sortedArr[i] = arr1[j++];
            }
        }
        return sortedArr;
    }
}
