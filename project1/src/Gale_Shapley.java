import java.io.*;
import java.util.*;
import java.util.StringTokenizer;

public class Gale_Shapley {
    public static void main(String[] args) {
        QReader in = new QReader("project1/input_multiple_pair.txt");
        QWriter out = new QWriter();

        HashMap<String, Integer> boys2index = new HashMap<>();
        HashMap<String, Integer> girls2index = new HashMap<>();

        HashMap<Integer, String> index2boys = new HashMap<>();
        HashMap<Integer, String> index2girls = new HashMap<>();

        int num = in.nextInt();
        int[][] boyPref = new int[num][num];
        int[][] girlsPrefOrder = new int[num][num];//0: girl index, 1:boy , value:prefer order

        boolean[] isGirlsChosen = new boolean[num];

        int[] SuccessPair = new int[num];//index: girls, value: boys

        //input part
        //boys
        for (int i = 0; i < num; i++) {
            String boy = in.next();
            boys2index.put(boy, i);
            index2boys.put(i, boy);
        }

        //girls
        for (int i = 0; i < num; i++) {
            String girl = in.next();
            girls2index.put(girl, i);
            index2girls.put(i, girl);
        }

        //boys' preferences
        for (int i = 0; i < num; i++) {
            for (int j = 0; j < num; j++) {
                //i: which boy, j: preference order
                String girl = in.next();
                int girlIndex = girls2index.get(girl);
                boyPref[i][j] = girlIndex;
            }
        }

        //girls' preferences
        for (int i = 0; i < num; i++) {
            for (int j = 0; j < num; j++) {
                //i: which girl, j: preference order
                String boy = in.next();
                int boyIndex = boys2index.get(boy);
                girlsPrefOrder[i][boyIndex] = j;
            }
        }

        long start = System.nanoTime();
        //while part
        Queue<Integer> freeBoys = new LinkedList<>();
        //Initialization
        for (int j = 0; j < num; j++) {
            //add to queue
            freeBoys.offer(j);
            //initialize SuccessPair
            SuccessPair[j] = -1;
        }

        while (!freeBoys.isEmpty()) {
            int boy = freeBoys.poll();
            int[] pref = boyPref[boy];
            outerLoop:
            for (int i = 0; i < num; i++) {
                int girl = pref[i];
                if (!isGirlsChosen[girl]) {
                    //accept
                    SuccessPair[girl] = boy;
                    isGirlsChosen[girl] = true;
                    break outerLoop;
                } else {
                    int preBoyFriend = SuccessPair[girl];
                    if (girlsPrefOrder[girl][boy] < girlsPrefOrder[girl][preBoyFriend]) {
                        //accept
                        SuccessPair[girl] = boy;
                        freeBoys.offer(preBoyFriend);
                        break outerLoop;
                    }
                    //else reject
                }
            }
        }

        HashMap<String, String> ProcessedPair = new HashMap<>();//key: boys, value: girls

        String[] SortedBoys = new String[num];
        for (int i = 0; i < num; i++) {
            SortedBoys[i] = index2boys.get(i);
            ProcessedPair.put(index2boys.get(SuccessPair[i]), index2girls.get(i));
        }

        Arrays.sort(SortedBoys);

        long end = System.nanoTime();
        for (int i = 0; i < num; i++) {
            out.println(SortedBoys[i] + " " + ProcessedPair.get(SortedBoys[i]));
        }

        long duration = end - start;
//        out.println("运行时间: " + duration + " ns");
        out.println("运行时间: " + duration / 1_000_000.0 + " ms");

        String filePath = "project1/output.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (int i = 0; i < num; i++) {
                writer.write(SortedBoys[i] + " " + ProcessedPair.get(SortedBoys[i]));
                if(i != num - 1) writer.newLine(); // 换行
            }
            out.println("写入成功");
        } catch (IOException e) {
            e.printStackTrace();
        }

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
    private BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(System.out));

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