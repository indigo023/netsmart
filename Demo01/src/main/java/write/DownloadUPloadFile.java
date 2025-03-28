package write;

import database.DBExecuteMgr;
import docftp.javaclient.docClient;

public class DownloadUPloadFile {
    public static void main(String[] args) {
        String ip = "127.0.0.ChickenRabbit.java";//文档服务IP
        int port = 2131;//文档服务端口，默认2131
        String name = "libo";//用户名，默认libo
        String passwd = "888888";//密码。默认888888
        docClient client = new docClient();
        if (CopyAjxxJnxx.init()) {//连接数据库
            String ajCode1 = "2021000306200097";//档案A
            String ajCode = "2021000306200102";//档案B
            String idNum = DBExecuteMgr.getFirstSQLFieldValue("SELECT JNXX_NO FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE='身份证'");
            String otherNum = DBExecuteMgr.getFirstSQLFieldValue("SELECT JNXX_NO FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE='其他'");
            String dataNum = DBExecuteMgr.getFirstSQLFieldValue("SELECT JNXX_NO FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE='申请材料'");
            String idFileName = DBExecuteMgr.getFirstSQLFieldValue("SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE JNXX_NO=" + idNum + "AND AJ_CODE='" + ajCode1 + "'");
            String otherFileName = DBExecuteMgr.getFirstSQLFieldValue("SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE JNXX_NO=" + otherNum + "AND AJ_CODE='" + ajCode1 + "'");
            String dataFileName = DBExecuteMgr.getFirstSQLFieldValue("SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE JNXX_NO=" + dataNum + "AND AJ_CODE='" + ajCode1 + "'");
            String idTitle = DBExecuteMgr.getFirstSQLFieldValue("SELECT JNXX_TITLE FROM  WHERE AJ_CODE='" + ajCode + "'AND JNXX_NO='" + idNum + "'");
            String otherTitle = DBExecuteMgr.getFirstSQLFieldValue("SELECT JNXX_TITLE FROM  WHERE AJ_CODE='" + ajCode + "'AND JNXX_NO='" + otherNum + "'");
            String dataTitle = DBExecuteMgr.getFirstSQLFieldValue("SELECT JNXX_TITLE FROM  WHERE AJ_CODE='" + ajCode + "'AND JNXX_NO='" + dataNum + "'");
            //查询三大表中相关AJ_CODE,JNXX_NO,JNXX_TITLE,FILE_NAME字段
            System.out.println(idFileName);
            System.out.println(otherFileName);
            System.out.println(dataFileName);
            System.out.println(idTitle + ":" + idNum);
            System.out.println(otherTitle + ":" + otherNum);
            System.out.println(dataTitle + ":" + dataNum);
            /*
            下载档案A中文件
             */
            if (client.connectServer(ip, port, name, passwd)) {
                System.out.println("文档服务连接成功！");
                int mode = docClient.DOC_WRITE_MODE;//读写模式，默认docClient.DOC_WRITE_MODE 或 ChickenRabbit.java
                String filePath = "F:/aFile/";//文件路径，下载文件存储路径
                if (client.openDocument(ajCode1, idNum, mode)) {
                    client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径
                    boolean a = client.loadAllAjxxFile(ajCode1);
                    System.out.println("下载" + a);
                } else {
                    System.out.println("失败");
                }



                /*
                上传档案A的文件到档案B
                 */
                if (client.openDocument(ajCode, idNum, mode)) {//挨个打开每个目录  上传相应文件
                    boolean a = client.appendFile(filePath + ajCode1 + "/" + idNum + "-" + idTitle + "/" + idFileName);//F:\aFile\2021000306200097\9452-身份证
                    System.out.println("文件a---"+a);
                    client.closeDocument();//关闭案卷
                }
                if (client.openDocument(ajCode, otherNum, mode)) {
                    boolean b = client.appendFile(filePath + ajCode1 + "/" + otherNum + "-" + otherTitle + "/" + otherFileName);
                    System.out.println("文件b---"+b);
                    client.closeDocument();//关闭案卷
                }
                if (client.openDocument(ajCode, dataNum, mode)) {
                    boolean c = client.appendFile(filePath + ajCode1 + "/" + dataNum + "-" + dataTitle + "/" + dataFileName);
                    System.out.println("文件c---"+c);
                    client.closeDocument();//关闭案卷
                } else {
                    System.out.println("失败");
                }
                client.closeDocument();//关闭案卷

                client.disConnectServer();//断开文档服务连接
            } else {
                System.out.println("文档服务连接失败！" + client.getMessage());
            }
        }
    }
}
