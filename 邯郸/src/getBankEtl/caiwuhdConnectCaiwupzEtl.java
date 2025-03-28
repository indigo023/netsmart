package getBankEtl;

import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class caiwuhdConnectCaiwupzEtl
        implements EtlCustomRunInterface {
    private Logger logger = Logger.getLogger(caiwuhdConnectCaiwupzEtl.class.getName());

    public int etlRun(EtlField arg0) {
        this.logger.info("欢迎进入财务回单关联跑批etl------------begin----------------");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String selSql = "select aj_code,field01 from loan_main_ajxx where connect_pz_hd_flag is null and aj_type in (select code from basic_doc_info where id = (select doc_id from basic_doc_business where business_code = 'CAIWU_HD' ))";
        Map allMap = dbTran.ExecuteSelectAllSQL(selSql);
        if (allMap.size() > 1) {
            Map tempMap = new HashMap();
            String hdAjCode = "";
            for (int i = 1; i < allMap.size(); i++) {
                boolean retflag = false;
                tempMap = (Map) allMap.get(String.valueOf(i));
                hdAjCode = (String) tempMap.get("AJ_CODE");


                Map pzAjMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where field01 = '" + tempMap.get("FIELD01") + "' and aj_type = (select code from basic_doc_info where id = (select doc_id from basic_doc_business where business_code = 'fn001' ))");
                String pzAjCode = (String) pzAjMap.get("AJ_CODE");
                if (BasicStringUtil.isNotNullString(pzAjCode)) {
                    Map allJnxxMap = dbTran.ExecuteSelectAllSQL("select aj_code,jnxx_no from  where aj_code = '" + hdAjCode + "'  and aj_code in (select aj_code from loan_main_file where aj_code ='" + hdAjCode + "')");
                    if (allJnxxMap.size() > 1) {
                        for (int k = 1; k < allJnxxMap.size(); k++) {
                            Map tempJnxxMap = (Map) allJnxxMap.get(String.valueOf(k));
                            String hdJnxxNo = (String) tempJnxxMap.get("JNXX_NO");

                            docClient client = getDocClient();

                            client.insertDocJnxx(pzAjCode, hdJnxxNo, "dzhd");
                            dbTran.ExecuteUpdateOnlyoneSQL("update  set jnxx_title ='电子回单' where aj_code = '" + pzAjCode + "' and jnxx_no = " + hdJnxxNo);

                            boolean flag = client.copyDocumentWithJnxxNoNotDelete(hdAjCode, hdJnxxNo, pzAjCode, hdJnxxNo);
                            if (flag) {
                                retflag = true;
                                this.logger.info("同步成功一笔！hdAjCode：" + hdAjCode + ";pzAjCode:" + pzAjCode);
                            } else {
                                retflag = false;
                                this.logger.error("将回单文件拷贝到凭证档案中，失败了！hdAjCode:" + hdAjCode + ";hdJnxxNo:" + hdJnxxNo + ";pzAjCode:" + pzAjCode + ";hdJnxxNo:" + hdJnxxNo);
                                return 0;
                            }
                        }
                    }
                    if (retflag) {
                        String upSql = "update loan_main_ajxx set connect_pz_hd_flag = '1' where aj_code = '" + hdAjCode + "'";
                        int upCount = dbTran.ExecuteUpdateSQL(upSql);
                        this.logger.info("upCount-----:" + upCount);
                        if (upCount > 0) {
                            this.logger.info("同步成功，并回写成功！");
                        } else {
                            this.logger.error("-----------同步成功后，回写状态到回单档案中时，失败了！sql:" + upSql);
                            return 0;
                        }
                    }
                } else {
                    this.logger.info("该回单还没有对应的凭证生成，暂时不需要关联。流水号为：" + tempMap.get("FIELD01"));
                }
            }
        } else {
            this.logger.info("没有需要关联的数据！sql:" + selSql);
        }
        this.logger.info("欢迎进入财务回单关联跑批etl------------end----------------");
        return 0;
    }

    private docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        this.logger.info("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }
}
