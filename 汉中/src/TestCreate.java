//import java.io.*;
//import java.util.*;
//
//public class TestCreate {
//
//
//    public static void fileChaseFW(String filePath, String content) {
//        try {
//            //构造函数中的第二个参数true表示以追加形式写文件
//            FileWriter fw = new FileWriter(filePath,true);
//            fw.write(content);
//            fw.close();
//        } catch (IOException e) {
//            System.out.println("文件写入失败！" + e);
//        }
//    }
//
//    public String GetLogString(String logpath){
//        System.out.println("----------------开始读取日志----------------");
//        File logfile = new File(logpath+"\\log.txt");
//        String totalstr = "";
//        if(logfile.exists()){
//            try {
//                FileReader fr = new FileReader(logfile);
//                BufferedReader br = new BufferedReader(fr);
//                String line = "";
//                while ((line = br.readLine()) != null){  //按行读取文件流的内容
//                    totalstr = totalstr + line +",";
//                }
//                fr.close();
//                br.close();
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }else{
//            System.out.println("日志文件不存在");
//        }
//        return totalstr;
//    }
//
//
//    public static void main(String[] args) throws IOException {
//
//        Map<Integer, String> rowDataMap = readTxtFile("E:\\createTable\\mcc_sub_extend_001.txt");
//        Map<Integer, String> provinceMap = readTxtFile("E:\\createTable\\province.txt");
//
//        List<String> textList = new ArrayList<String>(10000);
//
//        Iterator<Integer> iterator = rowDataMap.keySet().iterator();
//        while (iterator.hasNext()) {
//            Integer key = iterator.next();
//            String rowdata = rowDataMap.get(key);
//            String province = provinceMap.get(key);
//            // 对文件进行行合并
//            textList.add(province + "," + rowdata);
//        }
//
//        // 将内容写入文件
//        writeTxtFile("E:\\createTable\\merge.txt", textList);
//
//    }
//
//    /**
//     * 根据文件路径读取文件
//     *
//     * @param filePath
//     *            文件路径
//     * @return Map<Integer, String>
//     */
//    private static Map<Integer, String> readTxtFile(String filePath) {
//
//        Map<Integer, String> textMap = new HashMap<Integer, String>(10000);
//
//        try (FileInputStream fileInputStream = new FileInputStream(filePath);
//             InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream, "UTF-8");
//             BufferedReader bufferedReader = new BufferedReader(inputStreamReader);) {
//
//            String line = null;
//            Integer i = 0;
//            while ((line = bufferedReader.readLine()) != null) {
//                i = i + 1;
//                textMap.put(i, line);
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//
//        }
//
//        return textMap;
//    }
//
//    /**
//     * 写入文件
//     *
//     * @param filePath
//     *            文件路径
//     * @param textList
//     *            文件行内容
//     * @throws IOException
//     *             异常信息
//     */
//    private static void writeTxtFile(String filePath, List<String> textList) throws IOException {
//
//        File file = new File(filePath);
//        file.createNewFile();
//
//        try (FileWriter fileWriter = new FileWriter(file);
//             BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);) {
//
//            for (String text : textList) {
//                bufferedWriter.write(text);
//                bufferedWriter.newLine();
//            }
//
//            bufferedWriter.flush();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }
//
//}