public class Task2 {
    public static void main(String[] args) {
        int n = 4;
        int[] nums = new int[n+1];
        System.out.println(rectangle(n,nums));
    }

    static int rectangle(int n, int[] nums){
        if(n == 1) return 1;
        if(n == 2) return 2;
        nums[n] = rectangle(n-1,nums)+rectangle(n-2,nums);
        return nums[n];
    }
}