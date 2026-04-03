import java.util.*;
public class task2 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        float[][] courses = new float[n][2];
        ArrayList<Float> course_endtime = new ArrayList<>();
        for(int i = 0; i < n; i++){
            courses[i][0] = sc.nextFloat();
            courses[i][1] = sc.nextFloat();
        }

        courses = Sort(courses);
        for(int i = 0; i < n; i++){
            if(course_endtime.isEmpty()){
                course_endtime.add(courses[i][1]);
            }else{
                Collections.sort(course_endtime);
                if(courses[i][0] < course_endtime.get(0)){
                    course_endtime.add(courses[i][1]);
                }else{
                    course_endtime.set(0,  courses[i][1]);
                }
            }
        }

        System.out.println(course_endtime.size());
    }

    static float[][] Sort(float[][] arr) {
        if (arr == null || arr.length <= 1) return arr; // 兼容 null / 空数组 / 单元素

        int mid = arr.length / 2;
        float[][] left = Arrays.copyOfRange(arr, 0, mid);
        float[][] right = Arrays.copyOfRange(arr, mid, arr.length);

        return merge(Sort(left), Sort(right));
    }

    static float[][] merge(float[][] arr1, float[][] arr2) {
        int n = arr1.length;
        int m = arr2.length;
        float[][] sortedArr = new float[n + m][2];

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

            if (arr1[j][0] > arr2[k][0]) {
                sortedArr[i] = arr2[k++];
            } else {
                sortedArr[i] = arr1[j++];
            }
        }
        return sortedArr;
    }
}
