public class Main {
    public static void main(String[] args) {
        int k = 4;
        int limit = 1 << k;

        for (int num = 0; num < limit; num++) {
            for (int i = k - 1; i >= 0; i--) {
                int bit = (num >> i) & 1;
                System.out.print(bit);
            }
            System.out.println();
        }
    }
}
