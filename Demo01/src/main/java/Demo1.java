import basic.BasicDateUtil;

public class Demo1 {

    public static void main(String[] args) {
        Character character;
        String str="我要敲代码";
        System.out.println(str.hashCode());
        int b = 0;
        for (char a : str.toCharArray()){
            System.out.println(a);
            character = a;
            System.out.println(character.hashCode());
            b = b+character.charValue();


        }
        System.out.println(b);
        System.out.println("---"+203.0/298*398);
        String a="{:QUANZHONGHAO}-DK.{:AJ_YEAR}-{:AJ_SAVETIME}-{:AJ_BRANCH}-";




// 0 代表前面补充0
// 4 代表长度为4
// d 代表参数为正数型
        String str2 = String.format("%08d", b);
        System.out.println(str);
        System.out.println("请查收你的个人专属哈希码："+str2); // 0001


        System.out.println(8^5);

        String dateStr = BasicDateUtil.getBeforeDateString();
        dateStr = BasicDateUtil.getSegmentDateString(dateStr, "-");
        System.out.println("开始转移" + dateStr + "贷款数据");
    }
}
