import java.io.*;
import java.util.Arrays;
import java.util.StringTokenizer;

//DP
public class Main {
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        Work works[] = new Work[n];
        for (int i = 0; i < n; i++) {
            works[i] = new Work(in.nextInt(), in.nextInt(), in.nextInt());
        }

        Work[] Sorted = Sort(works);
        //在排序后第 i 个 job 之前，最后一个和 job i 不冲突的 job 的编号。
        int[] p = new int[n];
//        outer:
//        for (int i = 0; i < n; i++) {
//            if (i == 0) {
//                p[i] = -1;
//                continue;
//            }
//            for (int j = i - 1; j >= 0; j--) {
//                if (Sorted[i].start >= Sorted[j].end) {
//                    p[i] = j;
//                    continue outer;
//                }
//            }
//            p[i] = -1;
//        }
        for (int i = 0; i < n; i++) {
            p[i] = findP(Sorted, i);
        }

        int[] opt = new int[n];
        for (int i = 0; i < n; i++) {
            //selection1:
            int opt1 = 0;
            if (i != 0) {
                opt1 = opt[i - 1];
            }

            //solution2:
            int opt2 = 0;
            if (p[i] != -1) {
                opt2 = opt[p[i]] + Sorted[i].weight;
            } else {
                opt2 = Sorted[i].weight;
            }
            opt[i] = Math.max(opt1, opt2);
        }
        out.println(opt[n - 1]);

        int i = n - 1;

        while (i >= 0) {
            int notChoose = 0;
            if (i > 0) {
                notChoose = opt[i - 1];
            }

            int choose = Sorted[i].weight;
            if (p[i] != -1) {
                choose += opt[p[i]];
            }

            if (choose >= notChoose) {
                out.println("(" + Sorted[i].start + "-" + Sorted[i].end + ") " + Sorted[i].weight);
                i = p[i];
            } else {
                i--;
            }
        }
        out.close();
    }

    static int findP(Work[] sorted, int i) {
        int left = 0;
        int right = i - 1;
        int ans = -1;

        while (left <= right) {
            int mid = left + (right - left) / 2;

            if (sorted[mid].end <= sorted[i].start) {
                ans = mid;
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        return ans;
    }

    static Work[] Sort(Work[] arr) {
        if (arr == null || arr.length <= 1) return arr; // 兼容 null / 空数组 / 单元素

        int mid = arr.length / 2;
        Work[] left = Arrays.copyOfRange(arr, 0, mid);
        Work[] right = Arrays.copyOfRange(arr, mid, arr.length);

        return merge(Sort(left), Sort(right));
    }

    static Work[] merge(Work[] arr1, Work[] arr2) {
        int n = arr1.length;
        int m = arr2.length;
        Work[] sortedArr = new Work[n + m];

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

            if (arr1[j].end > arr2[k].end) {
                sortedArr[i] = arr2[k++];
            } else {
                sortedArr[i] = arr1[j++];
            }
        }
        return sortedArr;
    }
}

class Work {
    int start;
    int end;
    int weight;

    Work(int start, int end, int weight) {
        this.start = start;
        this.end = end;
        this.weight = weight;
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