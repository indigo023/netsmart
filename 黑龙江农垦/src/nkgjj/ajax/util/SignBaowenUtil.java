package nkgjj.ajax.util;

import basic.BasicDateUtil;
import basic.BasicFileSHA1;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SignBaowenUtil {
    private final Logger logger = Logger.getLogger(SignBaowenUtil.class.getName());

    public boolean doSignMessage(String doUuid, String messageData) {
        boolean retFlag = false;
//		logger.info("****进入报文处理接口****");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        Map<String, String> dataMap = new HashMap<String, String>();
        String filePath = BasicFileUtil.getMakeFilePath(FuncUtil.getRootPath(), "temp", "WZ_DZDA_BAOWWEN_QM");
        // 始新建目录
        String localPath = BasicFileUtil.getMakeFilePath(filePath, BasicDateUtil.getCurrentDateString(), doUuid);
        boolean pdfPathFlag = false;

        if (BasicFileUtil.isExistFolder(localPath)) {
            pdfPathFlag = true;
        } else {
            pdfPathFlag = BasicFileUtil.makeDirectory(localPath);
        }

        if (pdfPathFlag) {
            logger.info("-getSignResult-:" + localPath);

            String ywUuid = doUuid + "-bwyw.xml";// 原文txt
            String qmsjUuid = doUuid + "-bwmw.xml";// 时间戳txt

            String businessCode = "99999";
            try {
                if (dataSign(localPath, messageData, ywUuid, qmsjUuid)) {
                    logger.info("数据签名成功!");
                    String branchCode = "99999";
                    String userCode = "auto";
                    dataMap.put("BUSINESS_CODE", businessCode);
                    dataMap.put("FLOW_CODE", "0");
                    dataMap.put("AJ_BRANCH", branchCode);
                    dataMap.put("AJ_SCANBRANCH", branchCode);
                    dataMap.put("user", userCode);
                    dataMap.put("AJ_NAME", "报文签名临时档案");
                    dataMap.put("AJ_DATE", BasicDateUtil.getCurrentDateString());
                    dataMap.put("FIELD01", doUuid);
                    dataMap.put("FIELD02", BasicDateUtil.getCurrentDateString());
                    dataMap.put("FIELD03", businessCode);

                    dataMap.put("mode", "scan");

                    docAjxxJnxxCreateUtil ajxxUtil = new docAjxxJnxxCreateUtil(null);
                    boolean createDocument = ajxxUtil.createDocument(businessCode, dataMap, null);
                    if (createDocument) {
                        logger.info("创建案卷成功！");
                        String ajCode = ajxxUtil.getAjCode();
                        String sql = "SELECT JNXX_NO FROM  WHERE aj_code ='" + ajCode + "'";
                        String jnxxNo = DBExecuteMgr.getFirstSQLFieldValue(sql);

                        if (BasicStringUtil.isNotNullString(jnxxNo)) {
                            List list = new ArrayList();
                            list.add(ywUuid);
                            list.add(qmsjUuid);

                            boolean uploadFlag = false;
                            String fileName = null;

                            docClient client = FuncUtil.getDocClient();
                            if (client != null) {
                                System.out.println("文档服务连接成功");
                                // 设置工作路径。即指定待上传图片/文件所在的路径。
                                client.setLocalDirectory(localPath);
                                if (client.openDocument(ajCode, jnxxNo, 1)) {
                                    for (Object o : list) {
                                        fileName = (String) o;
                                        uploadFlag = uploadSignFile(client, dbTran, ajCode, jnxxNo, fileName, localPath);
                                        if (uploadFlag) {
                                            System.out.println("报文签名成功上传一个文件：" + fileName);
                                            retFlag = true;
                                        } else {
                                            logger.info("签名文件上传失败了！fileName:" + BasicFileUtil.getMakeFilePath(localPath, fileName));
//											uploadFlag = false;
                                            retFlag = false;
                                            break;
                                        }
                                    }
                                } else {
                                    this.logger.info("案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷失败！" + client.getMessage());
                                }
                                client.closeDocument();
                                client.disConnectServer();

                            } else {
                                this.logger.info("文档服务连接失败了。。。。");
                            }


                        } else {
                            logger.info("该笔档案没有正常创建目录，请核实该业务类是否正确配置业务目录");
                        }

                    } else {
                        logger.info("创建案卷失败！");
                        logger.info(ajxxUtil.getMessage());

                    }

                }
            } catch (Exception e) {
                e.printStackTrace();
                logger.info("操作未知异常", e);
            }
        } else {
            logger.info("目录创建失败了。 ");
        }

        if (!retFlag) {
            //如果异常了，就将数据写入数据库表中。
            insertErrMessageData(doUuid, messageData, dbTran);
        }

        if (localPath.contains("WZ_DZDA_BAOWWEN_QM")) {
            if (BasicFileUtil.deleteFolder(localPath)) {
                logger.info("93991---删除报文临时文件夹成功！");
            } else {
                logger.info("93992---删除报文临时文件夹失败！path:" + localPath);
            }
        }

        return retFlag;

    }


    public static String doPost(String url, Map<String, String> reqParam) throws Exception {
        CloseableHttpClient httpclient = HttpClients.createDefault();
        try {
            // 创建httppost.
            HttpPost httppost = new HttpPost(url);
            //setConnectTimeout：设置连接超时时间，单位毫秒。
            // setConnectionRequestTimeout：设置从connect Manager获取Connection 超时时间，单位毫秒。
            // setSocketTimeout：请求获取数据的超时时间，单位毫秒。 如果访问一个接口，多少时间内无法返回数据，就直接放弃此次调用。
            RequestConfig defaultRequestConfig = RequestConfig.custom().setConnectTimeout(5000).setConnectionRequestTimeout(5000).setSocketTimeout(15000).build();
            httppost.setConfig(defaultRequestConfig);
            //装填参数
            List<NameValuePair> nvps = new ArrayList<NameValuePair>();
            if (reqParam != null) {
                for (Map.Entry<String, String> entry : reqParam.entrySet()) {
                    nvps.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
                }
            }
            UrlEncodedFormEntity reqEntity = new UrlEncodedFormEntity(nvps, "utf-8");
            httppost.setEntity(reqEntity);
            // 执行post请求.
            CloseableHttpResponse response = httpclient.execute(httppost);
            try {
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode != 200) {
                    throw new RuntimeException("请求失败");
                } else {
                    // 响应实体
                    HttpEntity entity = response.getEntity();
                    if (entity != null) {
                        // 响应内容
                        return EntityUtils.toString(entity, Charset.forName("UTF-8"));
                    }
                }
            } finally {
                response.close();
            }
        } finally {
            // 关闭连接,释放资源
            try {
                httpclient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }


    public boolean uploadSignFile(docClient client, DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName, String localPath) {
        boolean bRet = false;
        client.setFileDescUTF(fileName);
        System.out.println("案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷成功");
        if (client.appendFile(fileName)) {
            System.out.println(fileName + "上传成功");
            bRet = true;
        } else {
            this.logger.info(fileName + "上传失败");
        }

//		if (bRet)
//		{
//			// 将字段标识，
//			String pageNo = dbTran.getFirstSQLFieldValue("select page_no from loan_main_file where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + " and file_desc ='" + fileName + "'");
//			String updateSql = "update loan_main_file set uuid_name='" + fileName + "' where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + " and page_no =" + pageNo + "";
//			if (!dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
//			{
//				bRet = false;
//				logger.info("上传文件成功后，更新文件数据失败了！失败sql为：" + updateSql);
//			}
//		}
        return bRet;
    }

    private boolean insertErrMessageData(String doUuid, String messageData, DBExecuteTranMgr dbTran) {
        //记录表：  bs_error_baowen_info  (id,do_Uuid,message_Data,create_time);

        String updeSql = "update bs_baowen_info set flag = '400' where do_Uuid='" + doUuid + "'";
        if (dbTran.ExecuteUpdateOnlyoneSQL(updeSql)) {
            System.out.println("记录异常处理的报文clob成功，doUuid:" + doUuid);
            return true;
        } else {
            logger.info("将失败的报文数据写库，失败了！doUuid:" + doUuid);
        }
        return false;
    }

    public boolean dataSign(String localPath, String messageData, String ywUuid, String qmsjUuid) {
        String textPathMessageName = null;// 报文数据（txt）
        String hashData = null;
        String timeString = null;
        String signedTextB64 = null;
        //try {
        textPathMessageName = BasicFileUtil.getMakeFilePath(localPath, ywUuid);
        logger.info("******数据签名位置：textPathMessageName" + textPathMessageName);

        hashData = BasicFileSHA1.getStringSHA1(messageData);
        signedTextB64 = BasicDateUtil.getCurrentDateSeriesString();

           /* // 签名
            //签名原文
            byte[] laintext = hashData.getBytes();
            //签名证书DN，null表示用服务器默认证书进行签名
            String subject = null;
            //摘要算法，null表示用服务器默认的摘要算法
            String digestAlg = null;
            //是否做TSA签名
            boolean useTSA = false;
            //签名
            NetSignResult result = NetSignAgent.detachedSignature(laintext, subject, digestAlg, useTSA);
            //获取byte形式的签名结果
            byte[] signedText = result.getByteArrayResult(NetSignResult.SIGN_TEXT);
            //获取base64编码后的签名结果
            signedTextB64 = result.getStringResult(NetSignResult.SIGN_TEXT);

            System.out.println("signedTextB64:" + signedTextB64);
        } catch (NetSignAgentException e) {
            e.printStackTrace();
        } catch (ServerProcessException e) {
            e.printStackTrace();
        }*/


        boolean ywFlag = BasicFileUtil.writeFileString(textPathMessageName, messageData, "UTF-8", false);
        if (ywFlag)
            if (ywFlag && getXmlSignData(hashData, signedTextB64, localPath, qmsjUuid)) {
                return true;
            }


        return false;
    }

    private boolean getXmlSignData(String hashData, String timeSignData, String localPath, String signFileName) {
        // Map xmlMap = null;
        boolean retFlag = false;
        Element root = DocumentHelper.createElement("root");
        String comtext = "根据uuidname后缀，来区分该文件: 报文原文(uuid-bwyw);报文密文(uuid-bwmw)";
        root.addComment(comtext);
        root.addElement("hashData").addText(hashData);
        root.addElement("signResultBase64").addText(timeSignData);
        Document document = DocumentHelper.createDocument(root);
        OutputFormat format = OutputFormat.createPrettyPrint();
        format.setEncoding("UTF-8");

        if (BasicFileUtil.makeDirectory(localPath)) {
            String xmlPath = BasicFileUtil.getMakeFilePath(localPath, signFileName);
            try {
                OutputStream out = new FileOutputStream(xmlPath);
                XMLWriter writer = new XMLWriter(new OutputStreamWriter(out, "utf-8"), format);
                writer.write(document);
                writer.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (BasicFileUtil.isExistFile(xmlPath)) {
                System.out.println("u1002-报文 签名结果的xml数据处理成功了");
                retFlag = true;
            } else {
                logger.info("bw1003-生成描述文件失败了;xmlPath:" + xmlPath);
            }
        } else {
            logger.info("bw1004-创建存放xml 报文签名描述文件的目录路径失败了。");
        }

        return retFlag;
    }


}
