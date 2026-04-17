import java.util.HashMap;

public class CheckResult {
    public static void main(String[] args) {
        QReader input = new QReader("project1/input_multiple_pair.txt");
        QReader output = new QReader("project1/output.txt");
        QWriter out = new QWriter();

        HashMap<String, Integer> boys2index = new HashMap<>();
        HashMap<String, Integer> girls2index = new HashMap<>();

        HashMap<Integer, String> index2boys = new HashMap<>();
        HashMap<Integer, String> index2girls = new HashMap<>();

        int num = input.nextInt();
        int[][] boyPref = new int[num][num];
        int[][] boysPrefOrder = new int[num][num];//0: boy index, 1:girl , value:prefer order
        int[][] girlPref = new int[num][num];
        int[][] girlsPrefOrder = new int[num][num];

        boolean[] isBoysChosen = new boolean[num];
        boolean[] isGirlsChosen = new boolean[num];

        //input part
        //boys
        for (int i = 0; i < num; i++) {
            String boy = input.next();
            boys2index.put(boy, i);
            index2boys.put(i, boy);
        }

        //girls
        for (int i = 0; i < num; i++) {
            String girl = input.next();
            girls2index.put(girl, i);
            index2girls.put(i, girl);
        }

        //boys' preferences
        for (int i = 0; i < num; i++) {
            for (int j = 0; j < num; j++) {
                //i: which boy, j: preference order
                String girl = input.next();
                int girlIndex = girls2index.get(girl);
                boyPref[i][j] = girlIndex;
                boysPrefOrder[i][girlIndex] = j;
            }
        }

        //girls' preferences
        for (int i = 0; i < num; i++) {
            for (int j = 0; j < num; j++) {
                //i: which girl, j: preference order
                String boy = input.next();
                int boyIndex = boys2index.get(boy);
                girlPref[i][j] = boyIndex;
                girlsPrefOrder[i][boyIndex] = j;
            }
        }

        //outputs
        String[] boys = new String[num];
        HashMap<String, String> boys2girlsPairs = new HashMap<>();
        HashMap<String, String> girls2boysPairs = new HashMap<>();
        for(int i = 0; i < num; i++) {
            String boy = output.next();
            String girl = output.next();
            boys[i] = boy;
            boys2girlsPairs.put(boy, girl);
            girls2boysPairs.put(girl, boy);
        }

//        for(int i = 0; i < num; i++) {
//            out.println(boys[i] + " " + outputPairs.get(boys[i]));
//        }

        //check part
        boolean isStable = true;
        for(int boyIndex = 0; boyIndex < num; boyIndex++) {
            int girlFriendIndex = girls2index.get(boys2girlsPairs.get(index2boys.get(boyIndex)));
            //Check isStable
            int girlFriendOrder = boysPrefOrder[boyIndex][girlFriendIndex];
            for(int girlOrder = 0; girlOrder < girlFriendOrder; girlOrder++) {
                int girlIndex = boyPref[boyIndex][girlOrder];
                int girlIndexFriendIndex = boys2index.get(girls2boysPairs.get(index2girls.get(girlIndex)));
                if(girlsPrefOrder[girlIndex][girlIndexFriendIndex] > girlsPrefOrder[girlIndex][boyIndex]) {
                    isStable = false;
                    out.println(index2boys.get(boyIndex) + " " + boys2girlsPairs.get(index2boys.get(boyIndex)));
                    break;
                }
            }
        }

        if(isStable){
            out.println("Stable");
        }else{
            out.println("Unstable");
        }

        out.close();
    }
}
