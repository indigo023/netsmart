import basic.BasicStringUtil;

public class test {
    public static void main(String[] args) {
        String fileName= "11231d 5665  561 ";
        fileName=fileName.replaceAll(" ","");

        System.out.println(fileName);

        String ajNo="122";
        ajNo =  BasicStringUtil.fillLeftString(ajNo, 5, "0");

        System.out.println(ajNo);
    }
}
