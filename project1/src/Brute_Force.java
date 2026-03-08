import java.io.*;
import java.util.*;
import java.util.StringTokenizer;

public class Brute_Force {
    public static void main(String[] args) {
        QReader in = new QReader("project1/input.txt");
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

        // brute-force part
        // generate all permutations of girls indices [0, 1, ..., num-1]
        // each permutation represents: boy i is matched with girl perm[i]
        int[] perm = new int[num];
        for (int i = 0; i < num; i++) {
            perm[i] = i;
        }

        int[] stableMatching = null; // index: boy, value: girl

        // collect all stable matchings, then pick boy-optimal one
        List<int[]> stableMatchings = new ArrayList<>();
        do {
            if (isStable(perm, num, boyPrefOrder, girlsPrefOrder)) {
                stableMatchings.add(Arrays.copyOf(perm, num));
            }
        } while (nextPermutation(perm));

        // boy-optimal stable matching: the unique stable matching where
        // every boy gets his best possible partner across all stable matchings.
        // For each boy, compute the best (minimum rank) girl he gets in any stable matching.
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
        for (int[] m : stableMatchings) {
            boolean isBoyOptimal = true;
            for (int boy = 0; boy < num; boy++) {
                if (boyPrefOrder[boy][m[boy]] != boyBestRank[boy]) {
                    isBoyOptimal = false;
                    break;
                }
            }
            if (isBoyOptimal) {
                stableMatching = m;
                break;
            }
        }

        // output part
        HashMap<String, String> ProcessedPair = new HashMap<>(); // key: boys, value: girls
        String[] SortedBoys = new String[num];
        for (int i = 0; i < num; i++) {
            SortedBoys[i] = index2boys.get(i);
            ProcessedPair.put(index2boys.get(i), index2girls.get(stableMatching[i]));
        }

        Arrays.sort(SortedBoys);

        for (int i = 0; i < num; i++) {
            out.println(SortedBoys[i] + " " + ProcessedPair.get(SortedBoys[i]));
        }

        out.close();
    }

    // check if the given matching (index: boy, value: girl) is stable
    private static boolean isStable(int[] matching, int num, int[][] boyPrefOrder, int[][] girlsPrefOrder) {
        // matchingGirl2Boy[girl] = boy, reverse lookup
        int[] matchingGirl2Boy = new int[num];
        for (int boy = 0; boy < num; boy++) {
            matchingGirl2Boy[matching[boy]] = boy;
        }

        // for each pair (boy, girl) not in the matching, check if they form a blocking pair
        for (int boy = 0; boy < num; boy++) {
            int currentGirl = matching[boy];
            for (int girl = 0; girl < num; girl++) {
                if (girl == currentGirl) {
                    continue;
                }
                int currentBoy = matchingGirl2Boy[girl];
                // blocking pair: boy prefers girl over currentGirl, AND girl prefers boy over currentBoy
                if (boyPrefOrder[boy][girl] < boyPrefOrder[boy][currentGirl]
                        && girlsPrefOrder[girl][boy] < girlsPrefOrder[girl][currentBoy]) {
                    return false;
                }
            }
        }
        return true;
    }

    // generate next permutation in-place, returns false if already at last permutation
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
}
