import java.security.SecureRandom;
import java.util.*;
import java.io.*;

public class GenerateScript {
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static List<String> generateUniqueStringList(int count, int length) {
        if (count <= 0 || length <= 0) {
            throw new IllegalArgumentException("count and length must be > 0");
        }

        double maxPossible = Math.pow(CHARS.length(), length);
        if (count > maxPossible) {
            throw new IllegalArgumentException("count is too large for the given length");
        }

        Set<String> set = new HashSet<>();
        while (set.size() < count) {
            StringBuilder sb = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
            }
            set.add(sb.toString());
        }

        return new ArrayList<>(set);
    }

    public static void main(String[] args) {
        int nums = 10;
        List<String> list = generateUniqueStringList(2*nums, 4);
        List<String> list1 = new ArrayList<>(list.subList(0, nums));
        List<String> list2 = new ArrayList<>(list.subList(nums, 2*nums));

        QReader in = new QReader();
        QWriter out = new QWriter();

//        out.println(list1);
//        out.println(list2);

        List<Integer> numbers = new ArrayList<>();
        // 生成 0-999
        for (int i = 0; i < nums; i++) {
            numbers.add(i);
        }

        String filePath = "project1/input.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(String.valueOf(nums));
            writer.newLine(); // 换行
            for (String s : list1) {
                writer.write(s + " ");
            }

            writer.newLine(); // 换行
            for (String s : list2) {
                writer.write(s + " ");
            }
            writer.newLine(); // 换行

            for(int i = 0; i < nums; i++) {
                Collections.shuffle(numbers);
                for(int j = 0; j < nums; j++) {
                    writer.write(list2.get(numbers.get(j)) + " ");
                }
                writer.newLine(); // 换行
            }

            for(int i = 0; i < nums; i++) {
                Collections.shuffle(numbers);
                for(int j = 0; j < nums; j++) {
                    writer.write(list1.get(numbers.get(j)) + " ");
                }
                writer.newLine(); // 换行
            }
            System.out.println(filePath);
            System.out.println("写入成功");
        } catch (IOException e) {
            e.printStackTrace();
        }

        out.close();
    }
}
