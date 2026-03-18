import java.io.*;
import java.util.*;

public class Brute_Force {
    private static final boolean PRINT_ALL_STABLE_MATCHINGS = true;

    public static void main(String[] args) {
        QReader in = new QReader("project1/input_multiple_pair.txt");
        QWriter out = new QWriter();

        HashMap<String, Integer> boys2index = new HashMap<>();
        HashMap<String, Integer> girls2index = new HashMap<>();

        HashMap<Integer, String> index2boys = new HashMap<>();
        HashMap<Integer, String> index2girls = new HashMap<>();

        int num = in.nextInt();
        int[][] boyPrefOrder = new int[num][num];   // boyPrefOrder[i][j] = preference order of girl j for boy i
        int[][] girlsPrefOrder = new int[num][num]; // girlsPrefOrder[i][j] = preference order of boy j for girl i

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
                boyPrefOrder[i][girlIndex] = j;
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

        int[] perm = new int[num];
        for (int i = 0; i < num; i++) {
            perm[i] = i;
        }

        int[] stableMatching = null; // index: boy, value: girl
        int stableMatchingIndex = -1;

        List<int[]> stableMatchings = new ArrayList<>();
        do {
            if (isStable(perm, num, boyPrefOrder, girlsPrefOrder)) {
                stableMatchings.add(Arrays.copyOf(perm, num));
            }
        } while (nextPermutation(perm));

        if (PRINT_ALL_STABLE_MATCHINGS) {
            printAllStableMatchings(stableMatchings, num, index2boys, index2girls, out);
        }

        int[] boyBestRank = new int[num];
        Arrays.fill(boyBestRank, Integer.MAX_VALUE);
        for (int[] m : stableMatchings) {
            for (int boy = 0; boy < num; boy++) {
                int rank = boyPrefOrder[boy][m[boy]];
                if (rank < boyBestRank[boy]) {
                    boyBestRank[boy] = rank;
                }
            }
        }
        // boy-optimal matching is the one where every boy achieves his best rank simultaneously
        for (int idx = 0; idx < stableMatchings.size(); idx++) {
            int[] m = stableMatchings.get(idx);
            boolean isBoyOptimal = true;
            for (int boy = 0; boy < num; boy++) {
                if (boyPrefOrder[boy][m[boy]] != boyBestRank[boy]) {
                    isBoyOptimal = false;
                    break;
                }
            }
            if (isBoyOptimal) {
                stableMatching = m;
                stableMatchingIndex = idx + 1;
                break;
            }
        }

        // output boy-optimal matching
        List<String> bruteForceOutputLines = buildSortedOutputLines(stableMatching, num, index2boys, index2girls);
        if (!PRINT_ALL_STABLE_MATCHINGS) {
            for (String line : bruteForceOutputLines) {
                out.println(line);
            }
        } else {
            out.println("Boy-optimal stable matching is #" + stableMatchingIndex);
        }

        compareWithReferenceOutput(bruteForceOutputLines, "project1/output.txt", out);
        out.close();
    }

    // check if the given matching (index: boy, value: girl) is stable
    private static boolean isStable(int[] matching, int num, int[][] boyPrefOrder, int[][] girlsPrefOrder) {
        // matchingGirl2Boy[girl] = boy
        int[] matchingGirl2Boy = new int[num];
        for (int boy = 0; boy < num; boy++) {
            matchingGirl2Boy[matching[boy]] = boy;
        }

        for (int boy = 0; boy < num; boy++) {
            int currentGirl = matching[boy];
            for (int girl = 0; girl < num; girl++) {
                if (girl == currentGirl) {
                    continue;
                }
                int currentBoy = matchingGirl2Boy[girl];

                if (boyPrefOrder[boy][girl] < boyPrefOrder[boy][currentGirl]
                        && girlsPrefOrder[girl][boy] < girlsPrefOrder[girl][currentBoy]) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean nextPermutation(int[] arr) {
        int n = arr.length;
        int i = n - 2;
        while (i >= 0 && arr[i] >= arr[i + 1]) {
            i--;
        }
        if (i < 0) {
            return false;
        }
        int j = n - 1;
        while (arr[j] <= arr[i]) {
            j--;
        }
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
        // reverse from i+1 to end
        int left = i + 1;
        int right = n - 1;
        while (left < right) {
            tmp = arr[left];
            arr[left] = arr[right];
            arr[right] = tmp;
            left++;
            right--;
        }
        return true;
    }

    private static List<String> buildSortedOutputLines(int[] matching, int num,
                                                       HashMap<Integer, String> index2boys,
                                                       HashMap<Integer, String> index2girls) {
        HashMap<String, String> processedPair = new HashMap<>(); // key: boys, value: girls
        String[] sortedBoys = new String[num];
        for (int i = 0; i < num; i++) {
            sortedBoys[i] = index2boys.get(i);
            processedPair.put(index2boys.get(i), index2girls.get(matching[i]));
        }
        Arrays.sort(sortedBoys);

        List<String> lines = new ArrayList<>();
        for (int i = 0; i < num; i++) {
            lines.add(sortedBoys[i] + " " + processedPair.get(sortedBoys[i]));
        }
        return lines;
    }

    private static void printAllStableMatchings(List<int[]> stableMatchings, int num,
                                                HashMap<Integer, String> index2boys,
                                                HashMap<Integer, String> index2girls, QWriter out) {
        out.println("All stable matchings count: " + stableMatchings.size());
        for (int i = 0; i < stableMatchings.size(); i++) {
            out.println("Stable matching #" + (i + 1) + ":");
            List<String> lines = buildSortedOutputLines(stableMatchings.get(i), num, index2boys, index2girls);
            for (String line : lines) {
                out.println(line);
            }
        }
    }

    private static void compareWithReferenceOutput(List<String> actualLines, String referencePath, QWriter out) {
        List<String> expectedLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(referencePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    expectedLines.add(line.trim());
                }
            }
        } catch (IOException e) {
            out.println("Comparison failed: cannot read reference file -> " + referencePath);
            return;
        }

        if (actualLines.size() != expectedLines.size()) {
            out.println("Comparison result: NOT一致");
            out.println("Reason: line count differs, brute force = " + actualLines.size()
                    + ", reference = " + expectedLines.size());
            return;
        }

        for (int i = 0; i < actualLines.size(); i++) {
            if (!actualLines.get(i).trim().equals(expectedLines.get(i).trim())) {
                out.println("Comparison result: NOT一致");
                out.println("First difference at line " + (i + 1));
                out.println("Brute force: " + actualLines.get(i));
                out.println("Reference : " + expectedLines.get(i));
                return;
            }
        }

        out.println("Comparison result: 一致");
    }
}
