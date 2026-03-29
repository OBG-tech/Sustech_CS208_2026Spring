//TIP 要<b>运行</b>代码，请按 <shortcut actionId="Run"/> 或
// 点击装订区域中的 <icon src="AllIcons.Actions.Execute"/> 图标。
public class Main {
    public static void main(String[] args) {
        QReader in = new QReader();
        QWriter out = new QWriter();

        String[] str = new String[5];
        for(int i = 0; i < 5; i++){
            str[i] = in.nextLine();
        }

        for(int i = 0; i < 5; i++){
            out.println(str[i]);
        }
        out.close();
    }
}