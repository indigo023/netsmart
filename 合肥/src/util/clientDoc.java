package util;

import docftp.javaclient.docClient;

public class clientDoc {
    public static void main(String[] args) {
        String ip = "127.0.0.1";//文档服务IP
        int port = 2133;//文档服务端口，默认2131
        String name = "libo";//用户名，默认libo
        String passwd = "888888";//密码。默认888888
        docClient client = new docClient();
        if (client.connectServer(ip, port, name, passwd))
        {
            System.out.println("文档服务连接成功！");
            String ajCode = "2019000252200021";//档案编号
            String jnxxNo = "7074";//目录编号
			int mode = docClient.DOC_WRITE_MODE;//读写模式，默认docClient.DOC_WRITE_MODE 或 1
//            if (appendFileNoDir(client,ajCode,jnxxNo,mode)){
//
//            }
//            if (appendFileByDir(client,ajCode,jnxxNo,mode)){
//
//            }
//            downloadFile(client,ajCode,jnxxNo,mode);
//            downloadAllAjxxFile(client,ajCode);
//            downloadFileNewName(client,ajCode,jnxxNo,mode);
//            downloadAllAjxxFileFormat(client,ajCode);
//            downloadAllJnxxFile(client,ajCode,jnxxNo);
            downloadAllJnxxFileNotDir(client,ajCode,jnxxNo);
//            cleanFile(client,ajCode,jnxxNo);
//            deleteFile(client,ajCode,jnxxNo);
//            deleteFileByNo(client,ajCode,jnxxNo,mode);
//            deleteAjxx(client,ajCode);
//            deleteNotAjxx(client,ajCode);
            client.disConnectServer();//断开文档服务连接
        }
        else
        {
            System.out.println("文档服务连接失败！"+client.getMessage());
        }
    }
    /**
     * 删除指定案卷下目录文件数据及存储文件，保留案卷数据
     * @param client
     * @param ajCode
     */
    public static void deleteNotAjxx (docClient client, String ajCode)
    {
        boolean deleteMultDocument = client.deleteMultDocumentNotAjxx(ajCode);
        System.out.println(deleteMultDocument);
    }
    /**
     * 删除指定案卷下案卷目录文件数据及存储文件
     * @param client
     * @param ajCode
     */
    public static void deleteAjxx (docClient client, String ajCode)
    {
        boolean deleteMultDocument = client.deleteMultDocument(ajCode);
        System.out.println(deleteMultDocument);
    }
    /**
     * 删除案卷指定目录下序号为 i的文件
     * @param client
     * @param ajCode
     * @param jnxxNo
     * @param mode
     */
    public static void deleteFileByNo(docClient client, String ajCode, String jnxxNo, int mode)
    {
        if (client.openDocument(ajCode, jnxxNo, mode))
        {
            int i = 1;//需删除文件序号
            if (client.deleteFile(i))
            {
                System.out.println("删除上传成功！");
            }
            else
            {
                System.out.println("删除上传失败！"+client.getMessage());//client.getMessage() 获取失败原因
            }

            client.closeDocument();//关闭案卷
        }
        else
        {
            System.out.println("打开案卷失败！"+client.getMessage());
        }
    }
    /**
     * 清空案卷指定目录下所有文件,删除目录数据
     * @param client
     * @param ajCode
     * @param jnxxNo
     */
    public static void deleteFile(docClient client, String ajCode, String jnxxNo)
    {
        boolean loadAllJnxxFile = client.deleteDocument(ajCode, jnxxNo);
        System.out.println(loadAllJnxxFile);
    }
    /**
     * 清空案卷指定目录下所有文件,保留目录数据
     * @param client
     * @param ajCode
     * @param jnxxNo
     */
    public static void cleanFile(docClient client, String ajCode, String jnxxNo)
    {
        boolean loadAllJnxxFile = client.cleanDocument(ajCode, jnxxNo);
        System.out.println(loadAllJnxxFile);
    }
    /**
     * 下载案卷指定目录下所有文件，文件存储在设置的工作路径下
     * @param client
     * @param ajCode
     * @param jnxxNo
     */
    public static void downloadAllJnxxFileNotDir(docClient client, String ajCode, String jnxxNo)
    {
        String filePath = "D:/test/";//文件路径，下载文件存储路径
        client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径

        boolean loadAllJnxxFile = client.loadAllJnxxFileNotDirectory(ajCode, jnxxNo);
        System.out.println(loadAllJnxxFile);

//        SAXReader.
    }
    /**
     * 下载案卷指定目录下所有文件，文件存储在以目录编号和目录名称组成的文件夹中，并导出文件xml
     * @param client
     * @param ajCode
     * @param jnxxNo
     */
    public static void downloadAllJnxxFile(docClient client, String ajCode, String jnxxNo)
    {
        String filePath = "D:/test2/";//文件路径，下载文件存储路径
        client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径

        boolean loadAllJnxxFile = client.loadAllJnxxFile(ajCode, jnxxNo);
        System.out.println(loadAllJnxxFile);
    }
    /**
     * 下载案卷下所有文件，分目录存储，重命名文件名为目录编号加序号，并导出目录xml
     * @param client
     * @param ajCode
     */
    public static void downloadAllAjxxFileFormat(docClient client, String ajCode)
    {
        String filePath = "D:/test/";//文件路径，下载文件存储路径
        client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径
        boolean loadAllAjxxFileFormat = client.loadAllAjxxFileFormat(ajCode);
        System.out.println(loadAllAjxxFileFormat);
    }
    /**
     * 下载案卷下所有文件，分目录存储，并导出目录、文件xml
     * @param client
     * @param ajCode
     */
    public static void downloadAllAjxxFile(docClient client, String ajCode)
    {
        String filePath = "D:/测试数据/test";//文件路径，下载文件存储路径
        client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径

        boolean loadAllAjxxFile = client.loadAllAjxxFile(ajCode);//下载案卷下所有文件
        System.out.println(loadAllAjxxFile);
        System.out.println(client.getMessage());
    }
    /**
     * 通过文件表中顺序号下载文件并重命名
     * @param client 文档服务
     * @param ajCode 案卷编号
     * @param jnxxNo 目录编号
     * @param mode   读写模式
     */
    public static void downloadFileNewName(docClient client, String ajCode, String jnxxNo, int mode)
    {
        String filePath = "D:/测试数据/test";//文件路径，下载文件存储路径
        client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径
        if (client.openDocument(ajCode, jnxxNo, mode))
        {
            String fileName = "张瑞.jpg";
            int i = 4;//该案卷目录下文件表中文件顺序
            boolean loadFile = client.loadFile(i, fileName);//下载ajCode档案，jnxxNo目录下第 i个文件，并重命名为 fileName，返回boolean是否下载成功
            System.out.println(loadFile);
            System.out.println(fileName);
            System.out.println(client.getMessage());
        }
        else
        {
            System.out.println("打开案卷失败！"+client.getMessage());
        }
    }
    /**
     * 通过文件表中顺序号下载文件
     * @param client 文档服务
     * @param ajCode 案卷编号
     * @param jnxxNo 目录编号
     * @param mode   读写模式
     */
    public static void downloadFile(docClient client, String ajCode, String jnxxNo, int mode)
    {
        String filePath = "D:/测试数据/test";//文件路径，下载文件存储路径
        client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径

        if (client.openDocument(ajCode, jnxxNo, mode))
        {
            int i = 6;//该案卷目录下文件表中文件顺序
            String loadFile = client.loadFile(i);//下载ajCode档案，jnxxNo目录下第 i个文件，返回文件名
            System.out.println(loadFile);
        }
        else
        {
            System.out.println("打开案卷失败！"+client.getMessage());
        }
    }
    /**
     * 设置需上传文件工作路径，读取路径下文件上传
     * @param client 文档服务
     * @param ajCode 案卷编号
     * @param jnxxNo 目录编号
     * @param mode   读写模式
     * @return       是否上传成功
     */
    public static boolean appendFileByDir(docClient client, String ajCode, String jnxxNo, int mode)
    {
        boolean flag = false;
        String filePath = "D:/测试数据/图片/李四/";//文件路径，需上传的文件所在文件夹
        client.setLocalDirectory(filePath);//设置文件路径，文档服务器可直接访问，绝对路径
        if (client.openDocument(ajCode, jnxxNo, mode))
        {
            String fileName = "2021042600001.jpg";//需上传文件文件名
            if (client.appendFile(fileName))
            {
                System.out.println(fileName+"文件上传成功！");
                flag = true;
            }
            else
            {
                System.out.println("文件上传失败！"+client.getMessage());//client.getMessage() 获取失败原因
            }
            client.closeDocument();//关闭案卷
        }
        else
        {
            System.out.println("打开案卷失败！"+client.getMessage());
        }
        return flag;
    }
    /**
     * 不设置需上传文件工作路径，直接读取文件完整路径上传
     * @param client 文档服务
     * @param ajCode 案卷编号
     * @param jnxxNo 目录编号
     * @param mode   读写模式
     * @return       是否上传成功
     */
    public static boolean appendFileNoDir(docClient client, String ajCode, String jnxxNo, int mode)
    {
        boolean flag = false;
        if (client.openDocument(ajCode, jnxxNo, mode))
        {
            String fileName = "D:/测试数据/图片/李四/20210426.jpg";//需上传文件完整路径
            if (client.appendFile(fileName))
            {
                System.out.println(fileName+"文件上传成功！");
                flag = true;
            }
            else
            {
                System.out.println("文件上传失败！"+client.getMessage());//client.getMessage() 获取失败原因
            }
            client.closeDocument();//关闭案卷
        }
        else
        {
            System.out.println("打开案卷失败！"+client.getMessage());
        }
        return flag;
    }
}
