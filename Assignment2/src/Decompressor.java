import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Scanner;

public class Decompressor {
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

        try (DataInputStream in = new DataInputStream(new FileInputStream(inputPath))) {
            byte[] magic = new byte[4];
            in.readFully(magic);
            if (!Arrays.equals(magic, MAGIC)) {
                throw new IOException("Invalid compressed file format.");
            }

            int originalSize = in.readInt();
            int paddingBits = in.readUnsignedByte();
            int treeBitLength = in.readInt();

            int treeByteLength = (treeBitLength + 7) / 8;
            byte[] treeBytes = new byte[treeByteLength];
            in.readFully(treeBytes);

            byte[] encodedBytes = in.readAllBytes();
            DecodeNode root = deserializeTree(treeBytes, treeBitLength);
            byte[] decodedBytes = decode(encodedBytes, root, originalSize, paddingBits);

            createParentDirectory(outputPath);
            try (FileOutputStream out = new FileOutputStream(outputPath)) {
                out.write(decodedBytes);
            }
        }
    }

    private static String defaultOutputPath(String inputPath) {
        String fileName = Paths.get(inputPath).getFileName().toString();
        if (fileName.endsWith(".huff")) {
            fileName = fileName.substring(0, fileName.length() - 5);
        }
        return Paths.get("output_huff", "decoded_" + fileName).toString();
    }

    private static void createParentDirectory(String outputPath) throws IOException {
        Path parent = Paths.get(outputPath).getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private static DecodeNode deserializeTree(byte[] treeBytes, int treeBitLength) throws IOException {
        if (treeBitLength == 0) {
            return null;
        }

        BitReader reader = new BitReader(treeBytes, treeBitLength);
        return readNode(reader);
    }

    private static DecodeNode readNode(BitReader reader) throws IOException {
        int flag = reader.readBit();
        if (flag == 1) {
            return new DecodeNode(reader.readByte());
        }

        DecodeNode node = new DecodeNode(-1);
        node.left = readNode(reader);
        node.right = readNode(reader);
        return node;
    }

    private static byte[] decode(byte[] encodedBytes, DecodeNode root, int originalSize, int paddingBits) throws IOException {
        if (originalSize == 0) {
            return new byte[0];
        }

        if (root == null) {
            throw new IOException("Missing Huffman tree.");
        }

        if (root.isLeaf()) {
            byte[] decoded = new byte[originalSize];
            Arrays.fill(decoded, (byte) root.value);
            return decoded;
        }

        int encodedBitLength = encodedBytes.length * 8 - paddingBits;
        BitReader reader = new BitReader(encodedBytes, encodedBitLength);
        ByteArrayOutputStream decoded = new ByteArrayOutputStream(originalSize);

        DecodeNode current = root;
        while (reader.hasNext() && decoded.size() < originalSize) {
            current = reader.readBit() == 0 ? current.left : current.right;
            if (current.isLeaf()) {
                decoded.write(current.value);
                current = root;
            }
        }

        if (decoded.size() != originalSize) {
            throw new IOException("Decoded size does not match original file size.");
        }

        return decoded.toByteArray();
    }
}

class DecodeNode {
    int value;
    DecodeNode left;
    DecodeNode right;

    DecodeNode(int value) {
        this.value = value;
    }

    boolean isLeaf() {
        return left == null && right == null;
    }
}

class BitReader {
    private final ByteArrayInputStream in;
    private final int bitLimit;
    private int currentByte;
    private int bitCountInCurrentByte;
    private int totalBitCount;

    BitReader(byte[] data, int bitLimit) {
        this.in = new ByteArrayInputStream(data);
        this.bitLimit = bitLimit;
    }

    boolean hasNext() {
        return totalBitCount < bitLimit;
    }

    int readBit() throws IOException {
        if (!hasNext()) {
            throw new IOException("Unexpected end of bitstream.");
        }

        if (bitCountInCurrentByte == 0) {
            currentByte = in.read();
            if (currentByte == -1) {
                throw new IOException("Unexpected end of byte stream.");
            }
            bitCountInCurrentByte = 8;
        }

        int bit = (currentByte >>> 7) & 1;
        currentByte <<= 1;
        bitCountInCurrentByte--;
        totalBitCount++;
        return bit;
    }

    int readByte() throws IOException {
        int value = 0;
        for (int i = 0; i < 8; i++) {
            value = (value << 1) | readBit();
        }
        return value;
    }
}
