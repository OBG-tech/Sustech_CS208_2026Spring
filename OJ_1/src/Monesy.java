import java.util.*;
import java.io.*;

public class Monesy {
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();// pile number
        int m = in.nextInt();// carry capacity
        int k = in.nextInt();// spacial pair

        int[] conflict = new int[n]; // use bit to represent the conflict state of each pile

        int[] posPastState = new int[1 << n + 1];// (2^(n+1))  num = steps , add with ilya state
        int[] navPastState = new int[1 << n + 1];
        Arrays.fill(posPastState, -1);
        Arrays.fill(navPastState, -1);

        for(int i = 0; i < k; i++) {
            int x = in.nextInt();
            int y = in.nextInt();
            conflict[x] |= (1 << y);
            conflict[y] |= (1 << x);
        }

        Queue<PileState> PosQueue = new LinkedList<>();
        Queue<PileState> NavQueue = new LinkedList<>();
        PosQueue.add(new PileState(0, 0, n));
        NavQueue.add(new PileState(1, (1 << n) - 1, n)); //all 1
        posPastState[0] = 0;
        navPastState[(1 << n + 1) - 1] = 0;
        int meetState = -1;
        // find possible state
        while(!PosQueue.isEmpty() && !NavQueue.isEmpty()){
            if(PosQueue.size() <= NavQueue.size()){
                PileState ps = PosQueue.poll();
                int state = (ps.ilya << ps.length) | ps.state;
                if(navPastState[state] != -1){
                    meetState = state;
                    break;
                }
                int curDist = posPastState[state];
                ChangePile(ps, PosQueue, m, conflict, posPastState, curDist);
            }else{
                PileState ps = NavQueue.poll();
                int state = (ps.ilya << ps.length) | ps.state;
                if(posPastState[state] != -1){
                    meetState = state;
                    break;
                }
                int curDist = navPastState[state];
                ChangePile(ps, NavQueue, m, conflict, navPastState, curDist);
            }
        }

        int steps = 0;
        if(meetState != -1){
            steps = posPastState[meetState] +  navPastState[meetState];
            out.println(steps);
        }else{
            out.println(-1);
        }
        out.close();
    }

    static void ChangePile(PileState original, Queue<PileState> TarQueue,
                           int k, int[] conflict, int[] PastState, int steps){
        //Determine the set of movable materials
        int movable;
        int ilyaState = original.ilya;
        int oriState = original.state;
        int oriBit = Integer.bitCount(original.state);
        if(ilyaState == 0){
            movable = ~oriState;
            movable &= (1 << original.length) - 1; // only keep the first n digits

            for (int i= movable; ; i= (i-1) & movable) { // i is the legal state
                int newState = oriState ^ i;
                if(Integer.bitCount(newState) - oriBit <= k){ //Check if dangerous
                    if(isValid(newState, conflict, original.length, 0)){
                        int state = (1 << original.length) | newState;
                        if(PastState[state] == -1){
                            TarQueue.add(new PileState(1, newState, original.length));
                            PastState[state] = steps + 1;
                        }
                    }
                }
                if(i == 0) break;
            }
        }else{
            movable = oriState;
            movable &= (1 << original.length) - 1;

            for (int i= movable; ; i= (i-1) & movable) { // i is the legal state
                int newState = oriState ^ i;
                if(oriBit - Integer.bitCount(newState) <= k){ //Check if dangerous
                    if(isValid(newState, conflict, original.length, 1)){
                        int state = (0) | newState;
                        if(PastState[state] == -1){
                            TarQueue.add(new PileState(0, newState, original.length));
                            PastState[state] = steps + 1;
                        }
                    }
                }
                if(i == 0) break;
            }
        }

    }

    static boolean isValid(int state, int[] conflict, int n, int ilya){
        int mask = (1 << n) - 1;
        int zeroSet;
        if(ilya == 0){ // state 中为 0 的那些位
            zeroSet = (~state) & mask;
        }else{
            zeroSet = (state) & mask;
        }

        for (int i = 0; i < n; i++) {
            if (((zeroSet >> i) & 1) == 1) {   // i 这一位是 0
                if ((conflict[i] & zeroSet) != 0) {
                    return false;               // 存在和 i 冲突的点也为 0
                }
            }
        }
        return true;
    }
}

class PileState{
    public int state;
    public int length;
    public int ilya;

    PileState(int ilya, int state, int length){
        this.ilya = ilya;
        this.state = state;
        this.length = length;
    }

    int getPlie(int x) {
        return (state >> x) & 1;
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
