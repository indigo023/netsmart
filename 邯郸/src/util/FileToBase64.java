package util;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import java.io.*;

public class FileToBase64 {
    /**
     * <p>将文件转成base64 字符串</p>
     * @param path 文件路径
     * @return
     * @throws Exception
     */
    public static String encodeBase64File(String path) throws Exception {
        File file = new File(path);
        FileInputStream inputFile = new FileInputStream(file);
        byte[] buffer = new byte[(int)file.length()];
        inputFile.read(buffer);
        inputFile.close();
        return new BASE64Encoder().encode(buffer);
    }
    /**
     * <p>将base64字符解码保存文件</p>
     * @param base64Code
     * @param targetPath
     * @throws Exception
     */
    public static void decoderBase64File(String base64Code,String targetPath) throws Exception {
        byte[] buffer = new BASE64Decoder().decodeBuffer(base64Code);
        FileOutputStream out = new FileOutputStream(targetPath);
        out.write(buffer);
        out.close();
    }
    /**
     * <p>将base64字符保存文本文件</p>
     * @param base64Code
     * @param targetPath
     * @throws Exception
     */
    public static void toFile(String base64Code,String targetPath) throws Exception {
        byte[] buffer = base64Code.getBytes();
        FileOutputStream out = new FileOutputStream(targetPath);
        out.write(buffer);
        out.close();
    }
    public static void main(String[] args) {


        File f=new File("C:\\Users\\indigo\\Desktop\\world.txt");//新建一个文件对象，如果不存在则创建一个该文件
        FileWriter fw;
        try {
            fw=new FileWriter(f);
            String base64=encodeBase64File("C:\\Users\\indigo\\Desktop\\微信图片_20221026181251.jpg");
            System.out.println(base64);
            fw.write(base64);//将字符串写入到指定的路径下的文件中
            fw.close();
        } catch (Exception e) { e.printStackTrace(); }


//
//        try {
//            String base64=encodeBase64File("C:\\Users\\indigo\\Desktop\\微信图片_20221026181251.jpg");
//            System.out.println(base64);
//            decoderBase64File(base64,"C:\\Users\\indigo\\Desktop\\123.jpg");
//        } catch (Exception e) {
//            e.printStackTrace();
//        }


        try {
            String fileName = "C:\\Users\\indigo\\Desktop\\123.txt";
            File file = new File(fileName);
            FileInputStream fis = new FileInputStream(file);
            InputStreamReader isr = new InputStreamReader(fis);
            BufferedReader br = new BufferedReader(isr);


//            String line;
//            while((line = br.readLine()) != null){
//                JSONObject jb = JSONObject.fromObject(line);
//                Map<String, Object> descMap = (Map<String, Object>)jb;
//                System.out.println(descMap);
//                decoderBase64File((String) descMap.get("filebase"), "C:\\Users\\indigo\\Desktop\\压缩包.zip");
//            }
//            br.close();
//            isr.close();
//            fis.close();
////            String base64Code = encodeBase64File("E:\\捕获.PNG");
//                    //System.out.println(base64Code);
//
//            //toFile(base64Code, "D:\\Test\\经办人人像.jpg");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
