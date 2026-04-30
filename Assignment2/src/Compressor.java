import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;

public class Compressor {
    private static final byte[] MAGIC = {'H', 'U', 'F', '2'};

    public static void main(String[] args) throws IOException {
        String inputPath;
        String outputPath;

        if (args.length >= 1) {
            inputPath = args[0];
            outputPath = args.length >= 2 ? args[1] : defaultOutputPath(inputPath);
        } else {
            Scanner input = new Scanner(System.in);
            inputPath = input.nextLine();
            outputPath = defaultOutputPath(inputPath);
        }

        byte[] data = Files.readAllBytes(Paths.get(inputPath));
        Node root = buildTree(data);
        Map<Byte, String> codes = new HashMap<>();
        buildCodes(root, "", codes);

        ByteArrayOutputStream encodedBytes = new ByteArrayOutputStream();
        BitWriter bitWriter = new BitWriter(encodedBytes);
        for (byte b : data) {
            bitWriter.writeBits(codes.get(b));
        }
        int paddingBits = bitWriter.finish();

        ByteArrayOutputStream treeBytes = new ByteArrayOutputStream();
        BitWriter treeWriter = new BitWriter(treeBytes);
        serializeTree(root, treeWriter);
        int treeBitLength = treeWriter.getBitCount();
        treeWriter.finish();

        createParentDirectory(outputPath);
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(outputPath))) {
            out.write(MAGIC);                  // 4 bytes: file signature
            out.writeInt(data.length);         // 4 bytes: original file size
            out.writeByte(paddingBits);        // 1 byte: padding bits in encoded data
            out.writeInt(treeBitLength);       // 4 bytes: number of valid tree bits
            out.write(treeBytes.toByteArray());
            out.write(encodedBytes.toByteArray());
        }
    }

    private static String defaultOutputPath(String inputPath) {
        return Paths.get("output_huff", Paths.get(inputPath).getFileName() + ".huff").toString();
    }

    private static void createParentDirectory(String outputPath) throws IOException {
        Path parent = Paths.get(outputPath).getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private static Node buildTree(byte[] data) {
        long[] freq = new long[256];
        for (byte b : data) {
            freq[b & 0xFF]++;
        }

        PriorityQueue<Node> pq = new PriorityQueue<>(
                Comparator.comparingLong((Node node) -> node.freq)
                        .thenComparingInt(node -> node.value)
        );

        for (int i = 0; i < freq.length; i++) {
            if (freq[i] > 0) {
                pq.offer(new Node(i, freq[i]));
            }
        }

        if (pq.isEmpty()) {
            return null;
        }

        if (pq.size() == 1) {
            return pq.poll();
        }

        int nextInternalValue = 256;
        while (pq.size() > 1) {
            Node left = pq.poll();
            Node right = pq.poll();
            Node parent = new Node(nextInternalValue++, left.freq + right.freq);
            parent.left = left;
            parent.right = right;
            pq.offer(parent);
        }

        return pq.poll();
    }

    private static void buildCodes(Node node, String code, Map<Byte, String> codes) {
        if (node == null) {
            return;
        }

        if (node.isLeaf()) {
            codes.put((byte) node.value, code.isEmpty() ? "0" : code);
            return;
        }

        buildCodes(node.left, code + "0", codes);
        buildCodes(node.right, code + "1", codes);
    }

    private static void serializeTree(Node node, BitWriter writer) throws IOException {
        if (node == null) {
            return;
        }

        if (node.isLeaf()) {
            writer.writeBit(1);
            writer.writeByte(node.value);
            return;
        }

        writer.writeBit(0);
        serializeTree(node.left, writer);
        serializeTree(node.right, writer);
    }
}

class Node {
    int value;
    long freq;
    Node left;
    Node right;

    Node(int value, long freq) {
        this.value = value;
        this.freq = freq;
    }

    boolean isLeaf() {
        return left == null && right == null;
    }
}

class BitWriter {
    private final ByteArrayOutputStream out;
    private int currentByte;
    private int bitCountInCurrentByte;
    private int totalBitCount;

    BitWriter(ByteArrayOutputStream out) {
        this.out = out;
    }

    void writeBits(String bits) throws IOException {
        for (int i = 0; i < bits.length(); i++) {
            writeBit(bits.charAt(i) == '1' ? 1 : 0);
        }
    }

    void writeBit(int bit) throws IOException {
        currentByte = (currentByte << 1) | (bit & 1);
        bitCountInCurrentByte++;
        totalBitCount++;

        if (bitCountInCurrentByte == 8) {
            out.write(currentByte);
            currentByte = 0;
            bitCountInCurrentByte = 0;
        }
    }

    void writeByte(int value) throws IOException {
        for (int i = 7; i >= 0; i--) {
            writeBit((value >>> i) & 1);
        }
    }

    int finish() throws IOException {
        if (bitCountInCurrentByte == 0) {
            return 0;
        }

        int paddingBits = 8 - bitCountInCurrentByte;
        currentByte <<= paddingBits;
        out.write(currentByte);
        currentByte = 0;
        bitCountInCurrentByte = 0;
        return paddingBits;
    }

    int getBitCount() {
        return totalBitCount;
    }
}
