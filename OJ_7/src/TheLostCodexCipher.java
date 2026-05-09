import java.io.*;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class TheLostCodexCipher {
    static int A, B, C;

    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        A = in.nextInt();
        B = in.nextInt();
        C = in.nextInt();

        PriorityQueue<Number> pq = new PriorityQueue<>((a, b) -> {
            if (a.size != b.size) return Integer.compare(a.size, b.size);
            for (int i = a.size - 1; i >= 0; i--) {
                int va = a.num[a.offset + i];
                int vb = b.num[b.offset + i];
                if (va != vb) return Integer.compare(va, vb);
            }
            return 0;
        });
        for (int i = 1; i <= n; i++) {
            pq.offer(P(i));
        }

        while (pq.size() > 1) {
            Number n1 = pq.poll();
            Number n2 = pq.poll();
            pq.offer(Multi(n1, n2));
        }

        Number result = pq.poll();
        if (result != null) {
            int base = result.offset;
            out.print(result.num[base + result.size - 1]);
            for (int i = result.size - 2; i >= 0; i--) {
                String s = String.valueOf(result.num[base + i]);
                for (int k = s.length(); k < 4; k++) out.print("0");
                out.print(s);
            }
        }
        out.close();
    }

    static void normalize(Number number) {
        for (int i = 0; i < number.size; i++) {
            int idx = number.offset + i;
            int val = number.num[idx];
            if (val < 0) {
                int borrow = (-val + 9999) / 10000;
                if (i + 1 >= number.size) {
                    number.size++;
                    number.num[idx + 1] = 0;
                }
                number.num[idx + 1] -= borrow;
                number.num[idx] += borrow * 10000;
            } else if (val >= 10000) {
                int carry = val / 10000;
                if (i + 1 >= number.size) {
                    number.size++;
                    number.num[idx + 1] = 0;
                }
                number.num[idx + 1] += carry;
                number.num[idx] = val % 10000;
            }
        }
        while (number.size > 1 && number.num[number.offset + number.size - 1] == 0) number.size--;
    }

    static Number Multi(Number x, Number y) {
        if (x.size == 1 && y.size == 1) {
            long val = (long) x.num[x.offset] * y.num[y.offset];
            Number ans = new Number(2);
            ans.num[ans.size++] = (int) (val % 10000);
            if (val >= 10000) ans.num[ans.size++] = (int) (val / 10000);
            return ans;
        }

        int len = Math.max(x.size, y.size);
        int mid = len / 2;

        Number a = high(x, mid), b = low(x, mid);
        Number c = high(y, mid), d = low(y, mid);

        boolean bZero = b.size == 1 && b.num[b.offset] == 0;
        boolean dZero = d.size == 1 && d.num[d.offset] == 0;
        boolean aZero = a.size == 1 && a.num[a.offset] == 0;
        boolean cZero = c.size == 1 && c.num[c.offset] == 0;

        Number z0 = (bZero || dZero) ? Number.ZERO : Multi(b, d);
        Number z2 = (aZero || cZero) ? Number.ZERO : Multi(a, c);

        Number ab = Add(a, b), cd = Add(c, d);
        Number z1 = Sub(Multi(ab, cd), Add(z0, z2));

        int capacity = x.size + y.size + 2;
        Number ans = new Number(capacity);
        addShiftedInto(ans, z0, 0);
        addShiftedInto(ans, z1, mid);
        addShiftedInto(ans, z2, 2 * mid);
        normalize(ans);
        return ans;
    }

    static void addShiftedInto(Number dst, Number src, int shift) {
        int need = src.size + shift;
        if (dst.size < need) dst.size = need;
        int srcOff = src.offset;
        for (int i = 0; i < src.size; i++) {
            dst.num[shift + i] += src.num[srcOff + i];
        }
    }

    static Number high(Number x, int mid) {
        if (mid >= x.size) return Number.ZERO;
        return new Number(x.num, x.offset + mid, x.size - mid);
    }

    static Number low(Number x, int mid) {
        int sz = Math.min(mid, x.size);
        if (sz == 0) return Number.ZERO;
        return new Number(x.num, x.offset, sz);
    }

    static Number Add(Number a, Number b) {
        int sz = Math.max(a.size, b.size);
        Number ans = new Number(sz + 2);
        ans.size = sz;
        int aOff = a.offset, bOff = b.offset;
        for (int i = 0; i < a.size; i++) ans.num[i] += a.num[aOff + i];
        for (int i = 0; i < b.size; i++) ans.num[i] += b.num[bOff + i];
        normalize(ans);
        return ans;
    }

    static Number Sub(Number a, Number b) {
        int sz = Math.max(a.size, b.size);
        Number ans = new Number(sz + 2);
        ans.size = sz;
        int aOff = a.offset, bOff = b.offset;
        for (int i = 0; i < a.size; i++) ans.num[i] = a.num[aOff + i];
        for (int i = 0; i < b.size; i++) ans.num[i] -= b.num[bOff + i];
        normalize(ans);
        return ans;
    }

    static Number P(int i) {
        long val = (long) A * i * i + (long) B * i + C;
        Number rel = new Number(6);
        if (val == 0) { rel.num[0] = 0; rel.size = 1; return rel; }
        while (val > 0) {
            rel.num[rel.size++] = (int) (val % 10000);
            val /= 10000;
        }
        return rel;
    }
}

class Number {
    int[] num;
    int offset;
    int size;

    static final Number ZERO = new Number(new int[]{0}, 0, 1);

    Number(int capacity) {
        this.num = new int[capacity];
        this.offset = 0;
        this.size = 0;
    }

    Number(int[] num, int offset, int size) {
        this.num = num;
        this.offset = offset;
        this.size = size;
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