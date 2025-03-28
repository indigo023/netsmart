package etl;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class KeepOneFileEtl implements EtlCustomRunInterface {
    Logger logger = Logger.getLogger(getClass());


    @Override
    public int etlRun(EtlField etlField) {
        long count = 0;
        int num = 0;
        int notExistNum = 0;
        int existNum = 0;

        logger.info("开始清理重复数据");
        String desc = etlField.etlRunDesc;
        logger.info("备注信息为:all时,清理全部重复数据，备注信息为档案编号时，指定清理一笔。");
        logger.info("当前备注信息为：" + desc);

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(KeepOneFileEtl.class.getName());

        Map<String, String> ajxxTepMap = new HashMap();
        Map fileMap = new HashMap();
        BasicLoadDbDynamicFileUtil fileutil = new BasicLoadDbDynamicFileUtil(dbTran, KeepOneFileEtl.class.getName());
        String AJ_CODE = "";
        String JNXX_NO = "";
        String FILE_NUM = "";
        String FILE_SIZE = "";
        String batchPath = docServerConfig.getConfigString("destPath");
        String backPath = batchPath.replace("batch", "batch_bak");
        String selectAjxxSQL = "";
        Map<String, String> fileTempMap;
        String filePath;
        if (!BasicFileUtil.isExistFolder(backPath)) {
            BasicFileUtil.makeDirectory(backPath);
        }


        if ("all".equalsIgnoreCase(desc)) {
            selectAjxxSQL = "select *\n" +
                    "  from (select aj_code, jnxx_no, count(FILE_SIZE) file_num, FILE_SIZE\n" +
                    "          from loan_main_file\n" +
                    "         group by aj_code, jnxx_no, FILE_SIZE\n" +
                    "         order by AJ_CODE, JNXX_NO)\n" +
                    " where file_num > 1 order by AJ_CODE\n";
        } else if (desc != null && desc.length() > 4) {
            selectAjxxSQL = "select *" +
                    "  from (select aj_code, jnxx_no, count(FILE_SIZE) file_num, FILE_SIZE" +
                    "          from loan_main_file" +
                    "         group by aj_code, jnxx_no, FILE_SIZE" +
                    "         order by AJ_CODE, JNXX_NO)" +
                    " where file_num > 1 and aj_code='" + desc + "'";
        } else if (desc != null && desc.length() == 4) {
            selectAjxxSQL = "select *" +
                    "  from (select aj_code, jnxx_no, count(FILE_SIZE) file_num, FILE_SIZE" +
                    "          from loan_main_file" +
                    "         group by aj_code, jnxx_no, FILE_SIZE" +
                    "         order by AJ_CODE, JNXX_NO)" +
                    " where file_num > 1 and aj_type='" + desc + "'";
        }


        logger.info("--------selectAjxxSQL-----------:" + selectAjxxSQL);
        if (selectAjxxSQL.length() > 0) {
            if (fileutil.loadDbData(selectAjxxSQL, 1000)) {
                while (fileutil.hasNext()) {
                    ajxxTepMap = fileutil.next();
                    AJ_CODE = ajxxTepMap.get("AJ_CODE");
                    JNXX_NO = ajxxTepMap.get("JNXX_NO");
                    FILE_NUM = ajxxTepMap.get("FILE_NUM");
                    FILE_SIZE = ajxxTepMap.get("FILE_SIZE");
                    fileMap = dbTran.ExecuteSelectAllSQL("select *" +
                            "  from loan_main_file" +
                            " where aj_code = '" + AJ_CODE + "'" +
                            "   and jnxx_no = '" + JNXX_NO + "'" +
                            "   and file_size = '" + FILE_SIZE + "'" +
                            " order by PAGE_NO desc");
                    docClient client = getDocClient();
                    if (client != null) {
                        for (int i = 2; i < fileMap.size(); i++) {
                            fileTempMap = (Map) fileMap.get(String.valueOf(i));
                            filePath = getAjxxJnxxPath(dbTran, AJ_CODE, JNXX_NO, fileTempMap.get("FILE_NAME"));

                            if (BasicStringUtil.isNotNullString(filePath)) {
                                if (BasicFileUtil.isExistFile(filePath)) {
                                    backPath = filePath.replace("batch", "batch_bak");
                                    if (BasicFileUtil.CopyFile(filePath, backPath)) {
                                        System.out.println("文件备份复制成功");
                                        existNum += 1;
                                        count += Integer.parseInt(FILE_SIZE);
                                    }
                                } else {
                                    System.out.println("文件在存储中并不存在");
                                    notExistNum += 1;
                                }
                            } else {
                                System.out.println("文件路径为空");
                                notExistNum += 1;
                            }

                            if (client.openDocument(AJ_CODE, JNXX_NO, docClient.DOC_WRITE_MODE)) {
                                if (client.deleteFile(Integer.parseInt(fileTempMap.get("PAGE_NO")))) {
                                    System.out.println("清理重复文件数据成功。");
                                    num += 1;
                                } else {
                                    logger.error("删除文件失败：" + client.getMessage());
                                }
                                client.closeDocument();
                            } else {
                                logger.error("打开文档失败：" + client.getMessage());
                            }
                        }
                        client.disConnectServer();
                    }


                }
            }
        }

        count = count / 1024 / 1024;
        logger.info("不存在的文件数量为:" + notExistNum + "个。（空数据）");
        logger.info("fiel表数据清理数量为:" + num + "条。");
        logger.info("存在并备份成功的文件数量为:" + existNum + "个。");
        logger.info("存在并备份成功的重复文件数据大小一共为:" + count + "Mb。");
        return 1;
    }

    /**
     * 链接文档服务
     *
     * @return
     */
    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return (client.connectServer(ip, port, "libo", "888888") != false) ? client : null;
    }

    /**
     * 获取文件存储路径
     *
     * @param dbTran
     * @param ajCode
     * @param jnxxNo
     * @param fileName
     * @return
     */
    public static String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
        return fileNamePath;
    }


}
