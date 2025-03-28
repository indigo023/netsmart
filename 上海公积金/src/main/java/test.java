import basic.BasicFileUtil;
import database.DBExecuteTranMgr;
import database.DBconnectionMgr;
import docftp.javaclient.docClient;

import java.util.List;

public class test {
    public static boolean init() {
        DBconnectionMgr.setUserName("shanghai");//用户名
        DBconnectionMgr.setPassword("shanghai");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }

    public static void main(String[] args) {
//        if (!InitDBConn.DamengPro()) {
//            System.err.println("数据库连接失败");
//            return;
//        }


        init();
        System.out.println("数据库连接成功");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(test.class.getName());
        List list = dbTran.ExecuteSelectAllSQL2List("select distinct JIANCE_FENZU from loan_main_ajxxname where JIANCE_FENZU is not null ");

        System.out.println("list = " + list);
//        String ip = "101.102.62.12";//文档服务IP
        String ip = "101.102.37.199";//文档服务IP
        int port = 2133;//文档服务端口，默认2131
//        String ip = "127.0.0.1";//文档服务IP
//        int port = 3131;//文档服务端口，默认2131
        String name = "libo";//用户名，默认libo
        String passwd = "888888";//密码。默认888888
        docClient client = new docClient();
        if (client.connectServer(ip, port, name, passwd)) {
            downloadAllAjxxFile(client,"2024000367400837");
        System.out.println("文档服务连接成功！");
            client.disConnectServer();
        } else {
            System.err.println("文档服务连接失败！" + client.getMessage());

        }
    }

    /**
     * 下载案卷下所有文件，分目录存储，并导出目录、文件xml
     */
    public static void downloadAllAjxxFile(docClient client, String ajCode) {
        String filePath = "E:\\桌面";//文件路径，下载文件存储路径
        client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径

        boolean loadAllAjxxFile = client.loadAllAjxxFileFormat(ajCode);//下载案卷下所有文件
        System.out.println(loadAllAjxxFile);
    }


    private static boolean copyDocumentWithJnxxNo(String fuyong_aj_code, String fuyong_jnxx_no, String aj_code, String jnxx_no, docClient client, DBExecuteTranMgr dbTran) {
        boolean success = false;
        String localPath = "E:\\桌面";//文件路径，下载文件存储路径
        client.setLocalDirectory(localPath);//设置文件路径，程序运行系统可以直接访问，绝对路径


        int fileNum = Integer.parseInt(dbTran.getFirstSQLFieldValue("select FILE_NUM from loan_main_jnxx where aj_code='" + fuyong_aj_code + "' and jnxx_no='" + fuyong_jnxx_no + "'"));
        for (int i = 1; i <= fileNum; i++) {
            if (client.openDocument(fuyong_aj_code, fuyong_jnxx_no, 1)) {
                String loadFile = client.loadFile(i);//下载ajCode档案，jnxxNo目录下第 i个文件，返回文件名
                if (loadFile != null && !loadFile.isEmpty()) {
                    String filePath = BasicFileUtil.getMakeStandardFilePath(localPath, loadFile);
                    if (BasicFileUtil.isExistFile(filePath)) {
                        client.closeDocument();
                        if (dbTran.isExistsData("select aj_code from loan_main_jnxx where aj_code='" + aj_code + "' and jnxx_no='" + jnxx_no + "'")) {
                            System.out.println("新档案目录存在，继续");
                            if (client.openDocument(aj_code, jnxx_no, 1)) {
                                if (!client.appendFile(filePath)) {
                                    System.out.println("文件复用上传失败！" + client.getMessage());
                                    success = false;
                                } else {
                                    success = true;
                                }
                                client.closeDocument();
                            } else {
                                System.out.println("打开新案卷失败！" + client.getMessage());
                            }
                        } else {
                            System.out.println("新档案" + aj_code + "目录" + jnxx_no + "不存在，跳过！");
                        }
                        BasicFileUtil.deleteFile(filePath);
                    } else {
                        System.out.println("文件实际不存在！" + filePath);
                    }
                } else {
                    System.out.println("下载文件失败！" + client.getMessage());
                }
                client.closeDocument();
            } else {
                System.out.println("打开被复用案卷失败！" + client.getMessage());
            }
        }


        return success;

    }
}
