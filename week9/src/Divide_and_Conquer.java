import java.io.*;
import java.util.*;

public class Divide_and_Conquer {
    public static void main(String[] args) {
        long startTime = System.nanoTime();
//        QReader in = new QReader();
        QReader in = new QReader("week9/1.in");
//        QReader in = new QReader("../1.in");
        QWriter out = new QWriter();

        int n = in.nextInt();
        long[] arr = new long[n];
        int[] count = new int[1];
        count[0] = 0;
        for(int i = 0; i < n; i++){
            arr[i] = in.nextInt();
        }
        long[] SortedArr = Sort(arr, count);
        long end =  System.nanoTime();
        double time = (double) (end - startTime) / 1000_000;
        out.print(count[0] + " " + time + "ms");
        out.close();
    }

    static long[] Sort(long[] arr, int[] count) {
        if (arr == null || arr.length <= 1) return arr; // 兼容 null / 空数组 / 单元素

        int mid = arr.length / 2;
        long[] left = Arrays.copyOfRange(arr, 0, mid);
        long[] right = Arrays.copyOfRange(arr, mid, arr.length);

        return merge(Sort(left, count), Sort(right, count), count);
    }

    static long[] merge(long[] arr1, long[] arr2, int[] count) {
        int n = arr1.length;
        int m = arr2.length;
        long[] sortedArr = new long[n + m];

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

            if (arr1[j] > arr2[k]) {
                sortedArr[i] = arr2[k++];
                count[0] += n - j;
            } else {
                sortedArr[i] = arr1[j++];
            }
        }
        return sortedArr;
    }
}

class QReader {
    private BufferedReader reader;
    private StringTokenizer tokenizer = new StringTokenizer("");

    public QReader() {
        reader = new BufferedReader(new InputStreamReader(System.in));
    }

    public QReader(String filePath) {
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath)));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private String innerNextLine() {
        try {
            return reader.readLine();
        } catch (IOException e) {
            return null;
        }
    }

    public boolean hasNext() {
        while (!tokenizer.hasMoreTokens()) {
            String nextLine = innerNextLine();
            if (nextLine == null) {
                return false;
            }
            tokenizer = new StringTokenizer(nextLine);
        }
        return true;
    }

    public String nextLine() {
        tokenizer = new StringTokenizer("");
        return innerNextLine();
    }

    public String next() {
        hasNext();
        return tokenizer.nextToken();
    }

    public int nextInt() {
        return Integer.parseInt(next());
    }

    public long nextLong() {
        return Long.parseLong(next());
    }
}

class QWriter implements Closeable {
    private BufferedWriter writer;

    public QWriter() {
        writer = new BufferedWriter(new OutputStreamWriter(System.out));
    }

    public QWriter(String filePath) {
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath)));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public void print(Object object) {
        try {
            writer.write(object.toString());
        } catch (IOException e) {
            return;
        }
    }

    public void println(Object object) {
        try {
            writer.write(object.toString());
            writer.write("\n");
        } catch (IOException e) {
            return;
        }
    }

    @Override
    public void close() {
        try {
            writer.close();
        } catch (IOException ignored) {
        }
    }
}