import java.util.*;

public class Test {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int a = sc.nextInt();
        int b = sc.nextInt();
        // int[] arr = new int[]{1, 2, 3, 4, 5};
        // int n = 10000;
        // long count = 0;
        // for (int i = 0; i < n; i++) {
        //     for (int j = 0; j < n; j++) {
        //         for (int k = 0; k < n; k++) {
        //             count += i + j + k;
        //         }
        //     }
        // }
        // Integer c = null;
        // int d = arr[c];
        sc.close();
        if(a > 2) throw new StackOverflowError("manual overflow");
        System.out.println(a+b);

    }
}
