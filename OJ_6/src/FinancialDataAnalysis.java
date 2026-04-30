import java.io.*;
import java.util.Arrays;
import java.util.StringTokenizer;

public class FinancialDataAnalysis {
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int[] range = new int[2];
        range[0] = in.nextInt();
        range[1] = in.nextInt();

        int n = in.nextInt();
        int[] nums = new int[n];
        for (int i = 0; i < n; i++) {
            nums[i] = in.nextInt();
        }
        long[] prefix =  new long[n+1];
        prefix[0] = 0;
        for(int i = 1; i <= n; i++){
            prefix[i] = nums[i-1] + prefix[i - 1];
        }
        long[] count = new long[1];

        long[] res = Sort(prefix, count, range);
        out.println(count[0]);
        out.close();

    }

    static long[] Sort(long[] arr, long[] count, int[] range) {
        if (arr == null || arr.length <= 1) return arr; // 兼容 null / 空数组 / 单元素

        int mid = arr.length / 2;
        long[] left = Arrays.copyOfRange(arr, 0, mid);
        long[] right = Arrays.copyOfRange(arr, mid, arr.length);

        return merge(Sort(left, count, range), Sort(right, count,range), count, range);
    }

    static long[] merge(long[] arr1, long[] arr2, long[] count, int[] range) {
        int n = arr1.length;
        int m = arr2.length;
        long[] sortedArr = new long[n + m];

        //count
        int front = 0;
        int rear = 0;
        for(int i = 0; i < n; i++){
            long x = arr1[i];
            long ProMin = x + range[0];
            long ProMax = x + range[1];
            while(front < arr2.length && arr2[front] < ProMin){
                front++;
            }
            while (rear < arr2.length && arr2[rear] <= ProMax) {
                rear++;
            }
            count[0]+=rear-front;
        }

        //sort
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