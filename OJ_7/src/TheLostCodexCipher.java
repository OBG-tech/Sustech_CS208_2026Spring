import java.io.*;
import java.util.StringTokenizer;

class TheLostCodexCipher {
    static final int BASE = 10000;
    static final int KARATSUBA_THRESHOLD = 32;
    static final int LEAF_SIZE = 16;
    static int A, B, C;

    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        A = in.nextInt();
        B = in.nextInt();
        C = in.nextInt();

        long[] values = new long[n];
        for (int i = 0; i < n; i++) {
            values[i] = P(i + 1);
        }

        print(product(values, 0, n), out);
        out.close();
    }

    static Number product(long[] values, int left, int right) {
        int len = right - left;
        if (len == 1) return toNumber(values[left]);
        if (len <= LEAF_SIZE) {
            Number ans = toNumber(1);
            for (int i = left; i < right; i++) {
                ans = Multi(ans, values[i]);
            }
            return ans;
        }
        int mid = (left + right) >>> 1;
        Number a = product(values, left, mid);
        Number b = product(values, mid, right);
        return Multi(a, b);
    }

    static void normalize(Number number) {
        for (int i = 0; i < number.size; i++) {
            int idx = number.offset + i;
            int val = number.num[idx];
            if (val < 0) {
                int borrow = (-val + BASE - 1) / BASE;
                if (i + 1 >= number.size) {
                    number.size++;
                    number.num[idx + 1] = 0;
                }
                number.num[idx + 1] -= borrow;
                number.num[idx] += borrow * BASE;
            } else if (val >= BASE) {
                int carry = val / BASE;
                if (i + 1 >= number.size) {
                    number.size++;
                    number.num[idx + 1] = 0;
                }
                number.num[idx + 1] += carry;
                number.num[idx] = val % BASE;
            }
        }
        while (number.size > 1 && number.num[number.offset + number.size - 1] == 0) number.size--;
    }

    static Number Multi(Number x, long y) {
        if (isZero(x) || y == 0) return Number.ZERO;

        int ySize = longSize(y);
        int[] yDigits = new int[ySize];
        long val = y;
        for (int i = 0; i < ySize; i++) {
            yDigits[i] = (int) (val % BASE);
            val /= BASE;
        }

        Number ans = new Number(x.size + ySize + 2);
        ans.size = x.size + ySize;
        int xOff = x.offset;
        for (int i = 0; i < x.size; i++) {
            int xd = x.num[xOff + i];
            for (int j = 0; j < ySize; j++) {
                ans.num[i + j] += xd * yDigits[j];
            }
        }
        normalize(ans);
        return ans;
    }

    static Number Multi(Number x, Number y) {
        if (isZero(x) || isZero(y)) return Number.ZERO;
        if (Math.min(x.size, y.size) <= KARATSUBA_THRESHOLD) return simpleMulti(x, y);
        if (x.size == 1 && y.size == 1) {
            long val = (long) x.num[x.offset] * y.num[y.offset];
            Number ans = new Number(2);
            ans.num[ans.size++] = (int) (val % BASE);
            if (val >= BASE) ans.num[ans.size++] = (int) (val / BASE);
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

    static Number simpleMulti(Number x, Number y) {
        long[] temp = new long[x.size + y.size + 1];
        int xOff = x.offset, yOff = y.offset;
        for (int i = 0; i < x.size; i++) {
            long xd = x.num[xOff + i];
            for (int j = 0; j < y.size; j++) {
                temp[i + j] += xd * y.num[yOff + j];
            }
        }

        Number ans = new Number(temp.length);
        ans.size = temp.length;
        long carry = 0;
        for (int i = 0; i < temp.length; i++) {
            long val = temp[i] + carry;
            ans.num[i] = (int) (val % BASE);
            carry = val / BASE;
        }
        while (carry > 0) {
            if (ans.size == ans.num.length) {
                int[] next = new int[ans.num.length + 2];
                System.arraycopy(ans.num, 0, next, 0, ans.num.length);
                ans.num = next;
            }
            ans.num[ans.size++] = (int) (carry % BASE);
            carry /= BASE;
        }
        while (ans.size > 1 && ans.num[ans.size - 1] == 0) ans.size--;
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

    static long P(int i) {
        return (long) A * i * i + (long) B * i + C;
    }

    static Number toNumber(long val) {
        Number number = new Number(longSize(val));
        if (val == 0) {
            number.num[0] = 0;
            number.size = 1;
            return number;
        }
        while (val > 0) {
            number.num[number.size++] = (int) (val % BASE);
            val /= BASE;
        }
        return number;
    }

    static boolean isZero(Number number) {
        return number.size == 1 && number.num[number.offset] == 0;
    }

    static int longSize(long val) {
        if (val == 0) return 1;
        int size = 0;
        while (val > 0) {
            size++;
            val /= BASE;
        }
        return size;
    }

    static int compare(Number a, Number b) {
        if (a.size != b.size) return Integer.compare(a.size, b.size);
        for (int i = a.size - 1; i >= 0; i--) {
            int va = a.num[a.offset + i];
            int vb = b.num[b.offset + i];
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }

    static int compare(Number number, long val) {
        int valSize = longSize(val);
        if (number.size != valSize) return Integer.compare(number.size, valSize);

        long divisor = 1;
        for (int i = 1; i < valSize; i++) divisor *= BASE;
        for (int i = number.size - 1; i >= 0; i--) {
            int vd = (int) (val / divisor);
            int nd = number.num[number.offset + i];
            if (nd != vd) return Integer.compare(nd, vd);
            val %= divisor;
            divisor /= BASE;
        }
        return 0;
    }

    static void print(Number number, QWriter out) {
        int base = number.offset;
        out.print(number.num[base + number.size - 1]);
        for (int i = number.size - 2; i >= 0; i--) {
            String s = String.valueOf(number.num[base + i]);
            for (int k = s.length(); k < 4; k++) out.print("0");
            out.print(s);
        }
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
