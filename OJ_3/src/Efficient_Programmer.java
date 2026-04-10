import java.io.*;
import java.util.StringTokenizer;

public class Efficient_Programmer { //Greedy
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        int[] nums = new int[n];
        for (int i = 0; i < n; i++) {
            nums[i] = in.nextInt();
        }

        nums[n-1] = 0;
        int now = 0;
        int count = 0;

        while (true) {
            int num = nums[now];
            int nextDay = now;
            int lastDay = now;
            if(now >= n - 1) {count++;break;}
            for (int i = 1; i <= num; i++) {
                int targetDay = now + i;
                if(targetDay >= n) {
                    targetDay = n - 1;
                }
                int thisLastDay = targetDay + nums[targetDay];
                if(thisLastDay >= n) {
                    thisLastDay = n - 1;
                }
                if (thisLastDay > lastDay || (thisLastDay == lastDay && nums[targetDay] < nums[nextDay])) {
                    nextDay = targetDay;
                    lastDay = thisLastDay;
                }
            }
            now = nextDay;
            count++;
        }
        out.println(count);
        out.close();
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
