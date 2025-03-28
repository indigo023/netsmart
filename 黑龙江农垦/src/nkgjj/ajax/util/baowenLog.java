package nkgjj.ajax.util;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.ClobField;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;

import java.util.*;

public class baowenLog {
    private static final Logger log = Logger.getLogger(baowenLog.class.getName());


    private String getClobSignMessage(String doUuid, DBExecuteTranMgr dbTran) {
        ClobField getColbfield = new ClobField();
        getColbfield = dbTran.SelectClobField("select data_message from BS_BAOWEN_INFO where flag =0 and  do_uuid ='" + doUuid + "' ", getColbfield);
        String messageData = getColbfield.getClobString();
        return messageData;
    }

    //报文留痕
    public List RecordsOperatorLog(String ajCode, String field01, String businessCode, String jnxxNo) {
        Boolean retflag = false;


        List uuidList = new ArrayList();
        List resList = new ArrayList();

        //请求业务系统获取业务档案相关联uuid
        Map postMap = new HashMap();
        postMap.put("ywlsh", field01);
        postMap.put("ywlxdm", businessCode);
        String uuidListJson = "";

        try {
            uuidListJson = SignBaowenUtil.doPost("http://10.51.11.40:9080/wldwfsp/0000/wl/gjjsysteminterfaceywbwgl", postMap);
        } catch (Exception e) {
            e.printStackTrace();
        }

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(baowenLog.class.getName());

        if (BasicStringUtil.isNotNullString(uuidListJson)) {
            Map jsonDataMap = JSONObject.fromObject(uuidListJson);
            String code = (String) jsonDataMap.get("code");
            String message = (String) jsonDataMap.get("message");
            String uuiddata = (String) jsonDataMap.get("uuiddata");


            if ("1".equals(code)) {
                System.out.println("uuiddata: " + uuiddata);
                String[] ss = uuiddata.split(",");
                uuidList = Arrays.asList(ss);
                if (uuidList.size() > 0) {

                    for (int i = 0; i < uuidList.size(); i++) {
                        String uuid = (String) uuidList.get(i);
                        uuid=uuid.replaceAll("\"","");
                        if (BasicStringUtil.isNotNullString(uuid)) {
                            resList.add(uuid);
                            //获取未签名的报文。
                            String signMessage = getClobSignMessage(uuid, dbTran);
                            if (BasicStringUtil.isNotNullString(signMessage)) {
                                //拿着报文和uuid，重新走一次服务器签名。生成报文档案数据。
                                SignBaowenUtil baowen = new SignBaowenUtil();
                                if (baowen.doSignMessage(uuid, signMessage)) {
                                    //如果报文签名处理完成了，我们就将其状态变更。
                                    String updateSql = "update BS_BAOWEN_INFO set flag=200,run_time=sysdate  where  flag=0 and do_uuid ='" + uuid + "' ";
                                    if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                                        log.info("uuid:" + uuid + ",报文成功处理了一个！");
                                    } else {
                                        log.error("uuid:" + uuid + ",报文成功处理后，改动flag字段标识失败了！");
                                    }
                                }
                            } else {
                                //没有需要签名的报文。
                                log.info("没有需要签名的报文！uuid:" + uuid);
                            }


                            String uuidAjcode = dbTran.getFirstSQLFieldValue("select aj_code from loan_main_ajxx where field01 ='" + uuid + "'");
                            if (BasicStringUtil.isNotNullString(uuidAjcode)) {
                                // 如果该报文档案已经创建，再去判断该报文档案是否已经有报文文件
                                String uuidFileAjCode = dbTran.getFirstSQLFieldValue("select aj_code from loan_main_file where aj_code = '" + uuidAjcode + "' ");
                                if (BasicStringUtil.isNotNullString(uuidFileAjCode)) {
                                    // 若报文文件存在，则证明该报文已经归档过了，只需将报文与业务关联起来就可以了
                                    // 把报文的file文件上传到业务的报文目录下
                                    String BWflag = dbTran.getFirstSQLFieldValue("select bw_flag from loan_main_ajxx where aj_code = '" + uuidFileAjCode + "'");

                                    if (BWflag.equals("1")) {
                                        log.info("报文文件已关联,不需重复操作！");
                                    } else {
                                        log.info("10069-该uuid对应的报文档案已经创建，且报文文件已经存在，只需把报文的file文件上传到业务的报文目录下进行关联即可！");
                                        if (connectUuidFile(dbTran, uuidAjcode, ajCode, jnxxNo)) {
                                            retflag = true;
                                            log.info("10070-该uuid对应的业务处理完毕！uuidAjcode:" + uuidAjcode);
                                        } else {
                                            resList = null;
                                            log.info("10071-该uuid对应的业务处理失败！uuidAjcode:" + uuidAjcode);
                                        }
                                    }
                                } else {
                                    resList = null;
                                    log.info("10072-档案已创建，但没有报文文件！");
                                }
                            } else {
                                resList = null;
                                log.info("10073-该报文对应的报文档案还未创建！uuid:" + uuid);
                            }
                        } else {
                            resList = null;
                            log.info("获取到的参数中有空值，uuid:" + uuid);
                        }
                    }
                } else {
                    log.error("uuiddata为空或格式错误: " + uuiddata);
                }
            } else {
                log.error("请求失败，message：" + message);
            }
        } else {
            log.error("请求返回参数为空!");
        }


        return resList;
    }


    private boolean connectUuidFile(DBExecuteTranMgr dbTran, String uuidAjcode, String ajCode, String jnxxNo) {
        boolean flag = false;
//		查询到报文文件的ajCode,jnxxNo,pageNo
//		Map uuidAjMap = dbTran.ExecuteSelectAllSQL("select aj_code,jnxx_no,page_no,file_desc,uuid_name from loan_main_file where aj_code ='" + uuidAjcode
//				+ "' and jnxx_no =(select min(jnxx_no) from  where aj_code ='" + uuidAjcode + "')");
        Map uuidAjMap = dbTran.ExecuteSelectAllSQL("select aj_code,jnxx_no,page_no,file_desc from loan_main_file where aj_code ='" + uuidAjcode + "' and jnxx_no in (select jnxx_no from  where aj_code ='" + uuidAjcode + "') order by jnxx_no");
        String uuidJnxxNo = "";
        String uuidPageNo = "";
        String uuidName = "";
        Map tmpMap = new HashMap();
        // 循环逐个上传
        if (uuidAjMap.size() > 1) {
            for (int j = 1; j < uuidAjMap.size(); j++) {
                tmpMap = (Map) uuidAjMap.get(String.valueOf(j));
                uuidJnxxNo = (String) tmpMap.get("JNXX_NO");
                uuidPageNo = (String) tmpMap.get("PAGE_NO");
                uuidName = (String) tmpMap.get("FILE_DESC");

                /*
                 * 需要上传到报文原文目录
                 *
                 */

                if (downLoadAndUpload(ajCode, jnxxNo, uuidAjcode, uuidJnxxNo, uuidPageNo, dbTran, uuidName)) {
                    log.info("10075-成功将报文档案文件，关联到业务档案中，业务档案ajCode：" + ajCode + ";报文档案uuidAjcode:" + uuidAjcode);
                    flag = true;
                } else {
                    log.info("10076-将报文临时案卷中的档案，转移到业务档案中时，失败了。：uuidAjcode:" + uuidAjcode + ";uuidJnxxNo:" + uuidJnxxNo + ";uuidPageNo:" + uuidPageNo + ";ywAjcode:" + ajCode);
                    flag = false;
                    break;
                }
            }
            /*
             * 档案完结的时候也需要调用此接口进行查询，所以不能直接注销，须在完结之后进行注销
             *
             */
            if (flag) {
                // 这一笔报文处理完了以后，我们将该笔报文档案进行注销，避免下次被重复操作。
                String updateCleanSql = "update loan_main_ajxx set bw_flag='1'  where aj_code ='" + uuidAjcode + "'";
                if (!dbTran.ExecuteUpdateOnlyoneSQL(updateCleanSql)) {
                    log.info("10078-该笔报文档案已全部关联上业务档案时，更新注销报文档案时，失败了，updateCleanSql：" + updateCleanSql);
                    flag = false;
                }
            } else {
                flag = false;
            }
        }

        return flag;
    }


    // 下载报文文件中的file ，然后上传到业务的报文目录中
    public boolean downLoadAndUpload(String ajCode, String jnxxNo, String uuidAjcode, String uuidJnxxNo, String uuidPageNo, DBExecuteTranMgr dbTran, String uuidName) {
        boolean bRet = false;

        String rootTempPath = FuncUtil.getRootPath();
        rootTempPath = BasicFileUtil.getMakeFilePath(rootTempPath, "temp", ajCode);
        BasicFileUtil.makeDirectory(rootTempPath);

        docClient client = FuncUtil.getDocClient();

        if (client != null) {
            System.out.println("文档服务连接成功");
            log.info("文档服务连接成功");

            String existData = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
            if (BasicStringUtil.isNotNullString(existData)) {

                // 设置工作路径。即指定待上传图片/文件所在的路径。
                client.setLocalDirectory(rootTempPath);
                String fileName = "";
                boolean downFlag = false;
                if (client.openDocument(uuidAjcode, uuidJnxxNo, 1)) {
                    fileName = client.loadFile(BasicNumberUtil.getNumber(uuidPageNo));
                    if (BasicStringUtil.isNotNullString(fileName)) {
                        downFlag = true;
                    }
                    client.closeDocument();

                } else {
                    log.info("10082-打开待上传的报文案卷失败!" + client.getMessage());
                }

                if (downFlag) {
                    if (client.openDocument(ajCode, jnxxNo, 1)) {
                        // 设置文件名称
                        log.info("设置报文文件别名：" + uuidName);
                        client.setFileDescUTF(uuidName);
                        log.info("10083-案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷成功");
                        if (client.appendFile(fileName)) {
                            System.out.println(fileName + "上传成功");
                            bRet = true;
                        } else {
                            log.info(fileName + "上传失败，1039-");
                        }
                        client.closeDocument();

                    } else {
                        log.info("1040-打开待上传的报文案卷失败!" + client.getMessage());
                    }
                }

            } else {
                System.out.println("1041-案卷" + ajCode + "下不存在目录:" + jnxxNo);
            }

            client.disConnectServer();
        } else {
            log.info("1042-文档服务连接失败了。。。。");
        }

        /*
         * 取消uuidname
         */
//		if (bRet)
//		{
//			// 将字段标识
//			// 更新标识，防止下次再次被调用
////			if(!updateFileUuidName(dbTran,ajCode,jnxxNo,uuidName))
////			{
////				bRet = false;
////				log.info("1043-上传文件成功后，更新文件数据失败了！失败ajCode：" + ajCode+";jnxxNo:"+jnxxNo+";uuidName"+uuidName);
////			}
//
////			// 将字段标识，
////			String pageNo = dbTran.getFirstSQLFieldValue("select page_no from loan_main_file where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + " and file_desc ='" + uuidName + "'");
////			String updateSql = "update loan_main_file set uuid_name='" + uuidName + "' where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + " and page_no =" + pageNo + "";
////			if (!dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
////			{
////				bRet = false;
////				log.info("上传文件成功后，更新文件数据失败了！失败sql为：" + updateSql);
////			}
//
//		}

        return bRet;
    }

}
