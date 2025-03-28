package hdgjj.ETL;

import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class AddMissingJnxxsEtl implements EtlCustomRunInterface {
    static final Logger log = Logger.getLogger(AddMissingJnxxsEtl.class.getName());

    public static void main(String[] args) {
        Map<String, String> ajxxnameMap = new LinkedHashMap<>();
        ajxxnameMap.put("贷款申请表", "3");
        ajxxnameMap.put("个人征信报告", "0");
        ajxxnameMap.put("其他贷款资料（包备忘录、承诺书等）", "2");
        ajxxnameMap.put("借款（抵押）合同", "13");
        ajxxnameMap.put("放款通知书", "1");
        ajxxnameMap.put("其他", "0");
        ajxxnameMap.put("放款凭证（借据）", "1");
        ajxxnameMap.put("婚姻状况证明", "0");
        ajxxnameMap.put("不动产预抵押证和抵押证", "1");
        for (Map.Entry<String, String> entry : ajxxnameMap.entrySet()) {
            System.out.println("Key: " + entry.getKey() + ", Value: " + entry.getValue());
        }
    }

    public static Set<String> findMissingValues(Map<String, String> map1, Map<String, String> map2) {
        return map1.values().stream()
                .filter(value -> !map2.containsValue(value))
                .collect(Collectors.toSet());
    }

    /**
     * 根据loan_main_ajxxname表的目录，检索loan_main_jnxx表中缺失的目录并添加。
     * 针对业务类型：贷款审批   aj_type：2771
     *
     * @param etlField s
     * @return s
     */
    @Override
    public int etlRun(EtlField etlField) {
        log.info("开始执行。。。");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(AddMissingJnxxsEtl.class.getName());
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, AddMissingJnxxsEtl.class.getName());
        String ajCode = "";
        String ajType = "";
        String etlDesc = etlField.getEtlRunDesc();
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("运行备注信息：   " + etlDesc);

            Map<String, String> paramMap = getMapFromString(etlDesc);

            if (!ObjectUtils.isEmpty(paramMap)) {
                ajCode = paramMap.get("ajCode");
                ajType = paramMap.get("ajType");
            } else {
                log.error("运行备注信息转换Map失败:   " + etlDesc);
            }
            log.info("备注获取结构化数据  = " + paramMap);
        }

        String sql;
        if (BasicStringUtil.isNotNullString(ajCode)) {
            sql = "SELECT AJ_CODE,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE CHECK_JNXX_FLAG = 0 AND AJ_CODE='" + ajCode + "' AND AJ_YEAR IN ('2019','2020','2021','2022') AND paperjuanhao IS NULL";
        } else if (BasicStringUtil.isNotNullString(ajType)) {
            sql = "SELECT AJ_CODE,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE CHECK_JNXX_FLAG = 0 AND AJ_TYPE='" + ajType + "' AND AJ_YEAR IN ('2019','2020','2021','2022') AND paperjuanhao IS NULL ORDER BY AJ_CODE";
        } else {
            log.error("备注未指定单笔档案或档案类型，备注格式：  ajCode=xxxxxxxxxxxx 或 ajType=xxxx");
            return 0;
        }
        log.info("开始执行sql：  " + sql);
        Map<String, String> nextMap;
        Map<String, String> ajxxnameMap = new LinkedHashMap<>();
        ajxxnameMap.put("贷款申请表", "3");
        ajxxnameMap.put("个人征信报告", "0");
        ajxxnameMap.put("其他贷款资料（包备忘录、承诺书等）", "2");
        ajxxnameMap.put("借款（抵押）合同", "13");
        ajxxnameMap.put("放款通知书", "1");
        ajxxnameMap.put("其他", "0");
        ajxxnameMap.put("放款凭证（借据）", "1");
        ajxxnameMap.put("婚姻状况证明", "0");
        ajxxnameMap.put("不动产预抵押证和抵押证", "1");
        log.info("该档案类型目录配置:  " + ajxxnameMap);
        String JNXX_TITLE;
        String papernum;
        String jnxxNo;
        if (util.loadDbData(sql, 100)) {
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("——————etl手动停止!——————");
                    break;
                }
                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }
                ajCode = nextMap.get("AJ_CODE");
                log.info("AJ_CODE:  " + ajCode);
                docClient client = getDocClient();
                if (client != null) {
                    if (client.deleteMultDocumentNotAjxx(ajCode)) {

                        int i = 0;
                        boolean result = false;
                        if (dbTran.beginTran()) {
                            for (Map.Entry<String, String> entry : ajxxnameMap.entrySet()) {
                                i++;
                                jnxxNo = String.valueOf(getJnxxNo(dbTran, ajCode, i));
                                JNXX_TITLE=entry.getKey();
                                papernum=entry.getValue();
                                if (createJnxx(ajCode, jnxxNo, JNXX_TITLE, papernum,dbTran, String.valueOf(i))) {
                                    log.info("目录创建成功:   " + i + "-" + JNXX_TITLE);
                                    result = true;
                                } else {
                                    result = false;
                                    break;
                                }
                            }
                            if (result) {
                                dbTran.commitTran();
                                log.info("事务提交");
                                dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET CHECK_JNXX_FLAG = 1 WHERE AJ_CODE='" + ajCode + "'");
                            } else {
                                dbTran.rollbackTran();
                                log.info("事务回滚");
                            }

                        } else {
                            log.error("事务开启失败：  " + dbTran.getMessage());
                        }

                    } else {
                        log.error("案卷目录清空失败！" + client.getMessage());
                    }
                    client.disConnectServer();

                } else {
                    log.error("文档服务器连接失败！");
                }


            }
        } else {
            log.info("无待处理数据。。。");
        }

        log.info("执行结束。。。");

        return 1;

    }

    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        return (client.connectServer(ip, port, "libo", "888888")) ? client : null;
    }

    public int getJnxxNo(DBExecuteTranMgr dbExecute, String ajCode, int jnxxNo) {
        int res = jnxxNo;
        if (dbExecute.isExistsData("SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
            res += 1;
            return getJnxxNo(dbExecute, ajCode, res);
        } else {
            return res;
        }

    }

    private boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, String papernum, DBExecuteTranMgr dbTran, String itemOrder) {
        boolean retFlag = false;

        Map<String, String> ajxxMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where aj_code ='" + ajCode + "'");
        Map<String, String> jnxxMap = new HashMap<>();

        jnxxMap.put("JNXX_DATE", ajxxMap.get("AJ_DATE"));
        jnxxMap.put("JNXX_TITLE", jnxxTitle);
        jnxxMap.put("JNXX_NO", jnxxNo);
        jnxxMap.put("ITEM_ORDER", itemOrder);
        jnxxMap.put("PAPERNUM", papernum);

        String insertSql = "insert into  loan_main_jnxx (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE,PAPERNUM) values ('{:AJ_CODE}'," +
                "'{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}','{:PAPERNUM}')";
        insertSql = BasicParamString.getParseString(insertSql, ajxxMap, jnxxMap);

        if (dbTran.ExecuteUpdateSQL(insertSql) > 0) {
            retFlag = true;
        } else {
            log.error("创建目录失败了，insertSql :" + insertSql);
        }


        return retFlag;
    }

    public static Map<String, String> getMapFromString(String input) {
        Map<String, String> map;


        try {
            // 创建一个HashMap来存储键值对
            map = new HashMap<>();

            // 去除字符串中的花括号和空格
            String cleanedInput = input.replace("{", "").replace("}", "").replace(" ", "").replace("\n", "");

            // 按逗号分割字符串
            String[] keyValuePairs = cleanedInput.split(",");


            // 遍历键值对数组，将每个键值对添加到map中
            for (String pair : keyValuePairs) {
                // 按等号分割键值对
                String[] entry = pair.split("=");

                // 检查数组长度，处理空值情况
                if (entry.length == 2) {
                    // 将键值对添加到map中
                    map.put(entry[0], entry[1]);
                } else if (entry.length == 1) {
                    // 将没有值的键值对添加到map中，值为空字符串
                    map.put(entry[0], "");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return map;
    }

}
