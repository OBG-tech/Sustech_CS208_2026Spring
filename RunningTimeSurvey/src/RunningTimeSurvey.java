import java.util.*;
import java.io.File;
import java.lang.reflect.Method;
import jxl.Workbook;
import jxl.write.Label;
import jxl.write.WritableSheet;
import jxl.write.WritableWorkbook;
public class RunningTimeSurvey {
    // Task Configuration:
    //             Task Name            Method Name             Max Input Size
    static String[][] taskList = {
            {  "LinearTimeTest",        "linearTime",             "10000000"},
            {  "LinearTimeTest",        "linearTimeCollections",  "10000000"},
            // Uncomment tasks below as you complete them
            { "NlognTimeTest",       "NlognTime",              "1000000"},
            { "QuadraticTimeTest",   "QuadraticTime",          "100000"},
            { "CubicTimeTest",       "CubicTime",              "1000"},
            { "ExponentialTimeTest", "ExponentialTime",        "25"},
            { "FactorialTimeTest",   "FactorialTime",          "12"}

    };
    public static void main(String[] args) {
        String osName = System.getProperty("os.name");
        System.out.println(osName);
        try {
            // Framework Logic (Handles Excel Generation)
            File xlsFile = new File("RunningTimeSurvey.xls");
            // Create a workbook
            WritableWorkbook workbook = Workbook.createWorkbook(xlsFile);
            // Create a worksheet
            WritableSheet sheet = workbook.createSheet("RunningTime", 0);
            // the first row
            int max_upper=0,max_giant_upper=0;
            for(String[]taskInfo:taskList)
            {
                max_upper=Math.max(max_upper,Integer.parseInt(taskInfo[2]));
                if (taskInfo[0].equals("ExponentialTimeTest") || taskInfo[0].equals("FactorialTimeTest")) {
                    max_giant_upper=Math.max(max_giant_upper,Integer.parseInt(taskInfo[2]));
                }
            }
            for (int j = 1, n = 10; n <= max_upper; j++,n*=10) {
                sheet.addCell(new Label(j + 1, 0, "n = " + n));
            }
            int next_row=1;
            for (int i = 0; i < taskList.length; i++) {
                String[] taskInfo = taskList[i];
                if (taskInfo[0].equals("ExponentialTimeTest") || taskInfo[0].equals("FactorialTimeTest")) {
                    continue;
                }
                Class<?> me = Class.forName(Thread.currentThread().getStackTrace()[1].getClassName());
                Method method = me.getMethod(taskInfo[1], int.class);
                int upper = Integer.parseInt(taskInfo[2]);
                sheet.addCell(new Label(0, i + 1, taskInfo[0]));
                sheet.addCell(new Label(1, i + 1, taskInfo[1]));
                next_row=i+1;
                for (int j = 1, n = 1; Math.pow(10, j) <= upper; j++) {
                    n = 10 * n;
                    Long time = (Long) method.invoke(null, n);
                    // add data to sheet
                    sheet.addCell(new Label(j + 1, i + 1, time.toString()));
                }
            }
            ++next_row;
            for (int j = 1, n = 10; n <= max_giant_upper; j++,++n) {
                sheet.addCell(new Label(j + 1, next_row, "n = " + n));
            }
            ++next_row;
            for(String[]taskInfo:taskList)
            {
                if (!(taskInfo[0].equals("ExponentialTimeTest") || taskInfo[0].equals("FactorialTimeTest"))) {
                    continue;
                }
                Class<?> me = Class.forName(Thread.currentThread().getStackTrace()[1].getClassName());
                Method method = me.getMethod(taskInfo[1], int.class);
                int upper = Integer.parseInt(taskInfo[2]);
                sheet.addCell(new Label(0, next_row, taskInfo[0]));
                sheet.addCell(new Label(1, next_row, taskInfo[1]));
                for (int j = 1, n = 10; n <= upper; j++) {
                    ++n;
                    Long time = (Long) method.invoke(null, n);
                    // add data to sheet
                    sheet.addCell(new Label(j + 1, next_row, time.toString()));
                }
                ++next_row;
            }
            workbook.write();
            workbook.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
    // ================= Student Implementation Area =================
    // Example: linearTime using ArrayList
    public static long linearTimeCollections(int n) {
        // Generate Data
        ArrayList<Long> arrayList = new ArrayList<Long>(n);
        generateArrayList(n, arrayList);
        // Start Time
        long timeStart = System.currentTimeMillis();
        // Algorithm: get max value in a array
        getMax(n, arrayList);
        // End Time
        long timeEnd = System.currentTimeMillis();
        long timeCost = timeEnd - timeStart;
        return timeCost;// return timeCost
    }

    // Example: linearTime using array
    public static long linearTime(int n) {
        long[] list = new long[n];
        generateList(n, list);
        long timeStart = System.currentTimeMillis();
        getMax(n, list);
        long timeEnd = System.currentTimeMillis();
        long timeCost = timeEnd - timeStart;
        return timeCost;
    }

    // TODO: Implement NlognTime
    public static long NlognTime(int n) {
        // 1. Generate Data
        long[] List = new long[n];
        generateList(n, List);
        // 2. Start Time
        long timeStart = System.currentTimeMillis();
        // 3. Algorithm (Merge Sort)
        long[] sortedList = Sort(List);
        // 4. End Time
        long timeEnd = System.currentTimeMillis();
        long timeCost = timeEnd - timeStart;
        return timeCost;
    }

    // TODO: Implement QuadraticTime
    public static long QuadraticTime(int n) {
        // 1. Generate Data
        long[] ListX = new long[n];
        generateList(n, ListX);

        long[] ListY = new long[n];
        generateList(n, ListY);
        // 2. Start Time
        long timeStart = System.currentTimeMillis();
        // 3. Algorithm: find nearest pair (brute-force)
        long minDistance = Long.MAX_VALUE;
        for(int i = 0; i < n; i++) {
            for(int j = 0; j < n; j++) {
                long distance = (long) Math.pow(ListX[i] - ListX[j], 2) + (long) Math.pow(ListY[i] - ListY[j], 2);
                if(distance < minDistance) {
                    minDistance = distance;
                }
            }
        }
        minDistance = (long) Math.sqrt(minDistance);
        // 4. End Time
        long timeEnd = System.currentTimeMillis();
        long timeCost = timeEnd - timeStart;
        return timeCost;
    }

    // TODO: Implement CubicTime
    public static long CubicTime(int n) {
        // 1. Generate Data
        double p = 0.4;
        ArrayList<Integer>[] sets = generateRandomSets(n, p);
        // 2. Start Time
        long timeStart = System.currentTimeMillis();
        // 3. Algorithm
        boolean isJoint = false;
        for(int i = 0; i < n; i++){
            for(int j = i; j < n; j++){
                for(int k = 1; k <= n; k++){
                    if(sets[i].contains(k) && sets[j].contains(k)){
                        isJoint = true;
                    }
                }
            }
        }
        // 4. End Time
        long timeEnd = System.currentTimeMillis();
        long timeCost = timeEnd - timeStart;
        return timeCost;
    }

    // TODO: Implement ExponentialTime
    public static long ExponentialTime(int n) {

        // 1. Generate Data
        String sample = generateRandomSample(n);
        char[] path = new char[sample.length()];
        //2. Start Time
        long timeStart = System.currentTimeMillis();
        // 3. Algorithm
        dfs(sample, 0, path, 0);
        // 4. End Time
        long timeEnd = System.currentTimeMillis();
        long timeCost = timeEnd - timeStart;
        return timeCost;
    }

    // TODO: Implement FactorialTime
    public static long FactorialTime(int n) {
        // 1. Generate Data
        String s = generateRandomSample(n);
        int length = s.length();
        String fit = "";
        // 2. Start Time
        long timeStart = System.currentTimeMillis();
        // 3. Algorithm
        Pick(length, fit, s);
        // 4. End Time
        long timeEnd = System.currentTimeMillis();
        long timeCost = timeEnd - timeStart;
        return timeCost;
    }


    // ================= Helper Methods (Provided) =================
    public static void generateList(int n, long[] list) {
        for (int i = 0; i < n; i++) {
            list[i] = i;
        }
        // shuffle
        Random rnd = new Random();
        for (int i = list.length; i > 1; i--) {
            int j = rnd.nextInt(i);
            long temp = list[j];
            list[j] = list[i - 1];
            list[i - 1] = temp;
        }
    }
    public static void generateArrayList(int n, ArrayList<Long> arrayList) {
        for (long i = 0; i < n; i++) {
            arrayList.add(i);
        }
        // shuffle
        Collections.shuffle(arrayList);
    }

    public static ArrayList<Integer>[] generateRandomSets(int n, double probability) {
        Random rand = new Random();
        ArrayList<Integer>[] sets = new ArrayList[n];

        for (int i = 0; i < n; i++) {
            sets[i] = new ArrayList<>();
            for (int x = 1; x <= n; x++) {
                if (rand.nextDouble() < probability) {
                    sets[i].add(x);
                }
            }
        }

        return sets;
    }

    public static String generateRandomSample(int n) {
        char[] chars = "abcdefghijklmnopqrstuvwxyz".toCharArray();
        Random rand = new Random();

        // Fisher-Yates shuffle
        for (int i = chars.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }

        return new String(chars, 0, n);
    }

    public static long getMax(long n, ArrayList<Long> arrayList) {
        long max = arrayList.get(0);
        for (int i = 1; i < n; i++) {
            if (arrayList.get(i) > max) {
                max = arrayList.get(i);
            }
        }
        return max;
    }
    public static long getMax(long n, long[] list) {
        long max = list[0];
        for (int i = 1; i < n; i++) {
            if (list[i] > max) {
                max = list[i];
            }
        }
        return max;
    }

    // ================= Algorithm =================

    //Merge Sort
    static long[] Sort(long[] arr) {
        if (arr == null || arr.length <= 1) return arr; // 兼容 null / 空数组 / 单元素

        int mid = arr.length / 2;
        long[] left = Arrays.copyOfRange(arr, 0, mid);
        long[] right = Arrays.copyOfRange(arr, mid, arr.length);

        return merge(Sort(left), Sort(right));
    }

    static long[] merge(long[] arr1, long[] arr2) {
        int n = arr1.length;
        int m = arr2.length;
        long[] sortedArr = new long[n + m];

        int j = 0; // arr1
        int k = 0; // arr2

        for (int i = 0; i < n + m; i++) {
            if (j == n) {
                sortedArr[i] = arr2[k++];
                continue;
            } else if (k == m) {
                sortedArr[i] = arr1[j++];
                continue;
            }

            if (arr1[j] > arr2[k]) {
                sortedArr[i] = arr2[k++];
            } else {
                sortedArr[i] = arr1[j++];
            }
        }
        return sortedArr;
    }

    private static void dfs(String s, int index, char[] path, int len) {
        // 递归结束：已经处理完所有字符
        if (index == s.length()) {
            if (len > 0) {   // 排除空集
//                System.out.println(new String(path, 0, len));
            }
            return;
        }

        // 1. 不选当前字符
        dfs(s, index + 1, path, len);

        // 2. 选当前字符
        path[len] = s.charAt(index);
        dfs(s, index + 1, path, len + 1);
    }

    static void Pick(int length, String fit, String remain){
        char[] remainArr = remain.toCharArray();
        for(int i = 0; i < remain.length(); i++){
            String newFit = fit + remainArr[i];
            String newRemain = remain.substring(0,i) + remain.substring(i+1);
            if(newFit.length() == length){
//                System.out.println(newFit);
                return;
            }else{
                Pick(length, newFit, newRemain);
            }
        }
    }

}


