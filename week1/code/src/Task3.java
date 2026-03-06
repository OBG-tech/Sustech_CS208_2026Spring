public class Task3 {
    public static void main(String[] args) {
        String s = "abc";
        int length = s.length();
        String fit = "";
        Pick(length, fit, s);
    }

    static void Pick(int length, String fit, String remain){
        char[] remainArr = remain.toCharArray();
        for(int i = 0; i < remain.length(); i++){
            String newFit = fit + remainArr[i];
            String newRemain = remain.substring(0,i) + remain.substring(i+1);
            if(newFit.length() == length){
                System.out.println(newFit);
                return;
            }else{
                Pick(length, newFit, newRemain);
            }
        }
    }
}

//分别锁定不同字符
