import java.io.*;
import java.util.StringTokenizer;

class Main {
    static final long BASE = 100000000;
    static final int WIDTH = 8;
    static final int KARATSUBA_THRESHOLD = 32;
    static final int LEAF_SIZE = 16;
    static long A, B, C;

    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        int n = in.nextInt();
        A = in.nextLong();
        B = in.nextLong();
        C = in.nextLong();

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
        Number x = product(values, left, mid);
        Number y = product(values, mid, right);
        return Multi(x, y);
    }

    static long P(int i) {
        return A * i * i + B * i + C;
    }

    static Number Multi(Number x, long y) {
        if (isZero(x) || y == 0) return Number.ZERO;

        int ySize = longSize(y);
        long[] yDigits = new long[ySize];
        long val = y;
        for (int i = 0; i < ySize; i++) {
            yDigits[i] = val % BASE;
            val /= BASE;
        }

        long[] ans = new long[x.size + ySize + 1];
        int xOff = x.offset;
        for (int i = 0; i < x.size; i++) {
            long xd = x.num[xOff + i];
            for (int j = 0; j < ySize; j++) {
                ans[i + j] += xd * yDigits[j];
            }
        }
        return normalize(ans, ans.length);
    }

    static Number Multi(Number x, Number y) {
        if (isZero(x) || isZero(y)) return Number.ZERO;
        if (Math.min(x.size, y.size) <= KARATSUBA_THRESHOLD) return simpleMulti(x, y);

        int len = Math.max(x.size, y.size);
        int mid = len / 2;

        Number a = high(x, mid), b = low(x, mid);
        Number c = high(y, mid), d = low(y, mid);

        Number z0 = (isZero(b) || isZero(d)) ? Number.ZERO : Multi(b, d);
        Number z2 = (isZero(a) || isZero(c)) ? Number.ZERO : Multi(a, c);
        Number z1 = Sub(Multi(Add(a, b), Add(c, d)), Add(z0, z2));

        long[] ans = new long[x.size + y.size + 2];
        addShiftedInto(ans, z0, 0);
        addShiftedInto(ans, z1, mid);
        addShiftedInto(ans, z2, mid << 1);
        return normalize(ans, ans.length);
    }

    static Number simpleMulti(Number x, Number y) {
        long[] ans = new long[x.size + y.size + 1];
        int xOff = x.offset, yOff = y.offset;
        for (int i = 0; i < x.size; i++) {
            long xd = x.num[xOff + i];
            for (int j = 0; j < y.size; j++) {
                ans[i + j] += xd * y.num[yOff + j];
            }
        }
        return normalize(ans, ans.length);
    }

    static Number Add(Number x, Number y) {
        int size = Math.max(x.size, y.size);
        long[] ans = new long[size + 1];
        int xOff = x.offset, yOff = y.offset;
        for (int i = 0; i < x.size; i++) ans[i] += x.num[xOff + i];
        for (int i = 0; i < y.size; i++) ans[i] += y.num[yOff + i];
        return normalize(ans, ans.length);
    }

    static Number Sub(Number x, Number y) {
        int size = Math.max(x.size, y.size);
        long[] ans = new long[size + 1];
        int xOff = x.offset, yOff = y.offset;
        for (int i = 0; i < x.size; i++) ans[i] += x.num[xOff + i];
        for (int i = 0; i < y.size; i++) ans[i] -= y.num[yOff + i];
        return normalize(ans, ans.length);
    }

    static Number high(Number x, int mid) {
        if (mid >= x.size) return Number.ZERO;
        return new Number(x.num, x.offset + mid, x.size - mid);
    }

    static Number low(Number x, int mid) {
        int size = Math.min(mid, x.size);
        if (size == 0) return Number.ZERO;
        return new Number(x.num, x.offset, size);
    }

    static void addShiftedInto(long[] dst, Number src, int shift) {
        int srcOff = src.offset;
        for (int i = 0; i < src.size; i++) {
            dst[shift + i] += src.num[srcOff + i];
        }
    }

    static Number normalize(long[] num, int size) {
        for (int i = 0; i < size; i++) {
            if (num[i] < 0) {
                long borrow = (-num[i] + BASE - 1) / BASE;
                if (i + 1 == num.length) num = grow(num);
                num[i] += borrow * BASE;
                num[i + 1] -= borrow;
                if (i + 2 > size) size = i + 2;
            } else if (num[i] >= BASE) {
                long carry = num[i] / BASE;
                if (i + 1 == num.length) num = grow(num);
                num[i] %= BASE;
                num[i + 1] += carry;
                if (i + 2 > size) size = i + 2;
            }
        }
        while (size > 1 && num[size - 1] == 0) size--;
        return new Number(num, 0, size);
    }

    static long[] grow(long[] num) {
        long[] next = new long[num.length + 2];
        System.arraycopy(num, 0, next, 0, num.length);
        return next;
    }

    static Number toNumber(long val) {
        long[] num = new long[longSize(val)];
        int size = 0;
        if (val == 0) {
            num[0] = 0;
            return new Number(num, 0, 1);
        }
        while (val > 0) {
            num[size++] = val % BASE;
            val /= BASE;
        }
        return new Number(num, 0, size);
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

    static boolean isZero(Number number) {
        return number.size == 1 && number.num[number.offset] == 0;
    }

    static void print(Number number, QWriter out) {
        int base = number.offset;
        out.print(number.num[base + number.size - 1]);
        for (int i = number.size - 2; i >= 0; i--) {
            String s = String.valueOf(number.num[base + i]);
            for (int k = s.length(); k < WIDTH; k++) out.print("0");
            out.print(s);
        }
    }
}

class Number {
    long[] num;
    int offset;
    int size;

    static final Number ZERO = new Number(new long[]{0}, 0, 1);

    Number(long[] num, int offset, int size) {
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

    public void print(Object object) {
        try {
            writer.write(object.toString());
        } catch (IOException ignored) {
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
