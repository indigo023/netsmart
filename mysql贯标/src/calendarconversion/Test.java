package calendarconversion;

import basic.BasicFileUtil;
import database.DBExecuteTranMgr;
import database.DBconnectionMgr;
import docftp.javaclient.docClient;
import util.ZipCompressor;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Test {

    public static boolean init() {
        DBconnectionMgr.setUserName("hfgjj");//用户名
        DBconnectionMgr.setPassword("123456");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }

    public static void main(String[] args) {


        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        init();
//        //类里面处理，返回一个List
//        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
//        Map addWhereMap =new HashedMap();
//        List aa = toDoSelect.getDataList("calendarconversion.daiban_yiban_banji_calendar_qian_tai",addWhereMap,"", "");
//        System.out.println("aa=============="+aa);

        docClient client = new docClient();
        String ip = "127.0.0.1";
        int port = 2131;
        System.out.println("ip:" + ip + ",port:" + port);
        if (client.connectServer(ip, port, "libo", "888888")) {
            String filePath = "F:\\test";//文件路径，下载文件存储路径
            client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径
            boolean loadAllAjxxFile = client.loadAllAjxxFile("2022000123600351");//下载案卷下所有文件
            String fullPath = BasicFileUtil.getMakeStandardFilePath(filePath, "2022000123600351");

            String outPath = fullPath + ".zip";

            if (loadAllAjxxFile) {
                System.out.println(zipFile(fullPath, outPath));


                DataHandler dataHandler = new DataHandler(new FileDataSource(new File(outPath)));


                FileInputStream is = null;
                try {
                    is = new FileInputStream(outPath);
                    byte[] b = new byte[1024];
                    int len = 0;
                    while ((len = is.read(b)) != -1) {
                        System.out.println(new String(b, 0, len));
                    }
                    is.close();
                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    try {
                        is.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }



                /*BufferedReader bre = null;
                try {
                    bre = new BufferedReader(new FileReader(outPath));//此时获取到的bre就是整个文件的缓存流
                    byte[] b = new byte[1024];
                    int len = 0;
                    while ((len = bre.read()) != -1) {//判断是不是到最后一个字节
                        System.out.println(new String(b, 0, len));//输出二进制内容
                    }
                    bre.close();//关闭流
                }catch (Exception e){
                    e.printStackTrace();
                }*/
            }


        }
        client.disConnectServer();


    }





    public static void setReturnData(HttpServletResponse response, DataHandler dhd, String zipName) {
//		response.setContentType("application/json;charset=UTF-8");
//		response.setCharacterEncoding("UTF-8");

        //1.设置文件ContentType类型，这样设置，会自动判断下载文件类型
        response.setContentType("multipart/form-data");
        //2.设置文件头：最后一个参数是设置下载文件名(假如我们叫a.pdf 或者a.zip)
        response.setHeader("Content-Disposition", "attachment;fileName=" + zipName);


        InputStream ins = null;
        OutputStream out = null;
        try {
            ins = dhd.getInputStream();
            out = response.getOutputStream();
            byte[] buf = new byte[1024];
            int length = 0;
            while ((length = ins.read(buf)) > 0) {
                out.write(buf);
            }


            out.flush();
            out.close();
            ins.close();


        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {


            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }

            if (ins != null) {
                try {
                    ins.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }


        }


        //测试方法：
//		getFileFromInput(ins);


    }

    /**
     * 将文件压缩打包
     *
     * @param zipPath      待压缩的文件路径
     * @param filenamePath 压缩输出的文件路径
     * @return
     */

    private static boolean zipFile(String zipPath, String filenamePath) {
        boolean flag = false;

        System.out.println("待压缩的文件路径：" + zipPath);
        System.out.println("压缩输出的文件路径：" + filenamePath);
        List<File> fileList = new ArrayList<File>();
        try {

            File file = new File(zipPath);
            File[] tempList = file.listFiles();
            ZipCompressor zc = new ZipCompressor(filenamePath);

            for (int i = 0; i < tempList.length; i++) {

                //文件路径
                String fileName = tempList[i].getAbsolutePath();
                System.out.println(fileName);
                fileList.add(new File(fileName));
            }
            zc.compress(fileList);

            //判断打包生成的文件.zip存在不
            if (BasicFileUtil.isExistFile(filenamePath)) {
                flag = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return flag;
    }


}
