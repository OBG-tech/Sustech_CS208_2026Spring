public class Brute_Force {
    public static void main(String[] args) {
        long startTime = System.nanoTime();
//        QReader in = new QReader();
        QReader in = new QReader("week9/1.in");
//        QReader in = new QReader("../1.in");
        QWriter out = new QWriter();


        int n = in.nextInt();
        long[] arr = new long[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            arr[i] = in.nextInt();
        }

        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 1; j < n; j++) {
                if (arr[i] > arr[j]) {
                    count++;
                }
            }
        }
        long end =  System.nanoTime();
        double time = (double) (end - startTime) / 1000_000;
        out.print(count + " " + time + "ms");
        out.close();
    }
}
