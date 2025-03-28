import basic.BasicDateUtil;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Demo {
    public static void main(String[] args) {


//        System.out.println("1".equals("1")?"0":"1");

        String filewzPath = "H:\\app\\das\\dockerData\\data\\credible\\temporary\\guiDang\\temp\\guidangTempbatchZip\\20230921\\160746-batch-f7619aaf-f5cf-451a-af98-fcab103c99f0\\20230815-110101-62010001\\900002\\image[1]-900002.pdf";

        String result = getString(filewzPath);

        System.out.println("result:"+result);
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println();
        String batchNumber = BasicDateUtil.getCurrentDateFormatString("yyyyMMddHHmmssSSS");

        System.out.println(batchNumber);




/*
        boolean query = true;
        System.out.println(query?ChickenRabbit.java+"ChickenRabbit.java":0);


        String a="QZ_010,QZ_020_1,QZ_020_2,QZ_020_3";
        System.out.println(a.contains(",Q"));
*/

        /*String fileName ="1321654615.xml";
        if (fileName.endsWith(".xml")){
            System.out.println(true);
        }
        */

        String date = "2000-11-11";
        date = date.replace("-", "");
        System.out.println(date);

        int num = 48;
        System.out.println(num + " 的二进制是:" + Integer.toBinaryString(num));
        System.out.println(num + " 的八进制是:" + Integer.toOctalString(num));
        System.out.println(num + " 的十六进制是:" + Integer.toHexString(num));
        System.out.println(num + " 的4进制是:" + Integer.toString(num, 4));


    }

    //获取文件上一层
    private static String getString(String filewzPath) {
        File file = new File(filewzPath);

        String fileName = file.getName();  // 获取文件名

        String parentDirectory = new File(file.getParent()).getParent();  // 获取父级目录路径

        Path basePath = Paths.get(parentDirectory);  // 创建基础路径

        Path filePath = Paths.get(filewzPath);  // 创建完整路径

        Path relativePath = basePath.relativize(filePath);  // 获取相对路径

        String result = relativePath.toString();  // 将相对路径转换为字符串
        return result;
    }
}
