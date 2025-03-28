import basic.BasicFileUtil;
import sun.misc.BASE64Encoder;

import java.io.*;

public class test {

    public String GetLogString(String logpath){
        System.out.println("----------------开始读取日志----------------");
        File logfile = new File(logpath+"\\1234.txt");
        String totalstr = "";
        if(logfile.exists()){
            try {
                FileReader fr = new FileReader(logfile);
                BufferedReader br = new BufferedReader(fr);
                String line = "";
                while ((line = br.readLine()) != null){  //按行读取文件流的内容
                    totalstr = totalstr + line +",";
                }
                fr.close();
                br.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else{
            System.out.println("日志文件不存在");
        }
        return totalstr;
    }

    public static void main(String[] args) {
//        List list = new ArrayList<>();
//        Map map1 = new HashMap<>();
//        map1.put("1","a");
//        map1.put("2","a");
//        map1.put("3","a");
//        Map map2 = new HashMap<>();
//        map2.put("1","a");
//        map2.put("2","a");
//        map2.put("3","a");
//        list.add(map1);
//        list.add(map2);
//        System.out.println(list.toString());
//        String aa = BasicJsonUtil.getJsonFromList(list);
//        System.out.println(aa);
//        List bb = BasicJsonUtil.getListFromJson(aa);
//        System.out.println(bb);
//        System.out.println(list.size());
//        String s = null;
//        try {
//             s = encodeBase64File("C:\\Users\\Administrator\\Desktop\\微信图片_20230223164629.jpg");
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        System.out.println(s);
//        File file = new File("C:\\Users\\Administrator\\Desktop\\新建 Notepad++ Document.txt");
//        try {
//            writeTxtFile(s,file);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
        String filePath="H:\\笔记\\删表数据 - 副本.txt";
        System.out.println(BasicFileUtil.deleteFile(filePath));


    }

    /**

     * 写入TXT，覆盖原内容
     * @param content
     * @param fileName
     * @return
     * @throws Exception
     */

    public static void writeTxtFile(String content,File fileName)throws Exception{
        FileWriter fw = new FileWriter(fileName);
        fw.write(content);
        fw.close();
    }


    public static String encodeBase64File(String path) throws Exception {
        File file = new File(path);
        FileInputStream inputFile = new FileInputStream(file);
        byte[] buffer = new byte[(int) file.length()];
        inputFile.read(buffer);
        inputFile.close();
        return (new BASE64Encoder()).encode(buffer);
    }

    public static void fileChaseFW(String filePath, String content) {
        try {
            //构造函数中的第二个参数true表示以追加形式写文件
            FileWriter fw = new FileWriter(filePath,true);
            fw.write(content);
            fw.close();
        } catch (IOException e) {
            System.out.println("文件写入失败！" + e);
        }
    }

}
