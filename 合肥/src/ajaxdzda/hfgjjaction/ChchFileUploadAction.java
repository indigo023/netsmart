package ajaxdzda.hfgjjaction;

//import httpvardefine.RequestDefine;
//import httpvardefine.SessionDefine;

import ajaxdzda.hfgjj.UnTarGzUtil;
import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ChchFileUploadAction extends HttpServlet
{
	private static final long serialVersionUID = 1L;
	private DBExecuteTranMgr dbTran = new DBExecuteTranMgr(ChchFileUploadAction.class.getName());
	static final Logger logger = Logger.getLogger("ajaxdzda.hfgjjaction.ChchFileUploadAction");

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
	{
		logger.info("001：进入档案系统文件上传接口");

		Map resultMap = new HashMap();
		Map<String, Object> dataMap = new HashMap<String, Object>();
		try
		{
//			String configString = systemConfigMgr.getConfigString("wt_resourcesFilePath");
			String configString = docServerConfig.getConfigString("debug.filepath");
			configString = BasicFileUtil.getMakeFilePath(configString, "WT_DZDA_GZ");
			
//			//每天，先把10天前的文件删掉。
//			String addBeforeDate = BasicDateUtil.getwhatBeforeDayDateString(10);
//			BasicFileUtil.deleteFolder(BasicFileUtil.getMakeFilePath(configString, addBeforeDate));
			
			//开始新建目录，存放当天的文件。
			String addPathStr = BasicDateUtil.getCurrentDateString();
			String addFilePath = BasicFileUtil.getMakeFilePath(configString, addPathStr);
			if(BasicFileUtil.makeDirectory(addFilePath))
			{
				configString = addFilePath;
			}
			
			
			dataMap.put("saveDir", configString);
			dataMap.put("charset", "GBK");
			
			String uuid = UUID.randomUUID().toString();
			dataMap.put("uuid", uuid);
			
			logger.info("002：开始接收压缩包");
			
			UploadUtil uputil = new UploadUtil();
			
			if (uputil.processUploadRequest(request, dataMap))
			{
				logger.info("003：接收压缩包成功,压缩包名称及路径等参数为："+dataMap);

				if (dataMap.containsKey("fileList"))
				{
					List<Map<String, String>> fileList = (List<Map<String, String>>) dataMap.get("fileList");
					if (fileList.size() > 0)
					{
						Map<String, String> map = fileList.get(0);
						String fileName = map.get("fileName");
						String filePath = map.get("filePath");
						
						String randomUUIDStr = map.get("randomUUIDStr");
						
						//压缩包字节大小
						long fileSize = BasicFileUtil.getFileSize(filePath);
						
						
						BasicFileUtil.writeFileString(BasicFileUtil.getMakeFilePath(docServerConfig.getConfigString("debug.filepath"), "WT_DZDA_GZ",BasicDateUtil.getCurrentDateString(),"1.txt"), uuid+"---fileName:"+fileName+"---filePath:"+filePath+"\n", "GBK",true);
						
						System.out.println("--------------------fileName:"+fileName);
						System.out.println("--------------------filePath:"+filePath);
						
						//------------------------------------------------------------
						
						if (BasicStringUtil.isNotNullString(filePath))
						{
							File file = new File(filePath);
							String unGzDir = BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(filePath), randomUUIDStr+ fileName.substring(0, fileName.indexOf(".")));
							
							
							boolean bRet = false;
							try
							{
								logger.info("004-进入图片上传接口--------开始解压："+unGzDir);		
								UnTarGzUtil.unTarGz(file, unGzDir);
								bRet = true;
							} catch (IOException e)
							{
								resultMap.put("code", "1007");
								resultMap.put("msg", "压缩包格式错误，解压文件失败");
								resultMap.put("FILE_PATH", filePath);
								resultMap.put("FILE_SIZE", fileSize);
								logger.info("压缩包格式错误，解压文件失败");
								e.printStackTrace();
							}
							if (bRet)
							{
								logger.info("005-进入图片上传接口--------已经解压成功，开始解析xml："+unGzDir);
								Map filePathMap = getDirAndXmlPath(unGzDir);
								if (filePathMap != null)
								{
									String dirPath = (String) filePathMap.get("dirPath");
									String xmlPath = (String) filePathMap.get("xmlPath");
									Map xmlDataMap = handleFlzlXMLMap(xmlPath);
									if (xmlDataMap != null)
									{
										String field01 = (String) xmlDataMap.get("imageid");
										logger.info("005-进入图片上传接口--------解析xml后，imageId为："+field01);
										
									
										
										
										String businessCode = (String) xmlDataMap.get("busino");

										if("GJ0106".equals(businessCode))
										{
											field01 =  (String) xmlDataMap.get("busiflowno");
											logger.info("---业务类型代码为GJ0106，业务流水号imageid更改为："+field01);
										}
										
										
										// 业务小类
										String typeCode = (String) xmlDataMap.get("busifuncno");

										// 上面的if判断，太傻逼了，每次处理一个业务类，都需要改代码，还不如在数据库中配置。
										String noTypeCode = DBExecuteMgr.getFirstSQLFieldValue("select MAX(NO_TYPE_CODE) FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE ='" + businessCode + "'");
										if ("1".equals(noTypeCode) && BasicStringUtil.isNullString(typeCode))
										{
											typeCode = "999";
											System.out.println("该业务类无子节点业务类型代码，遂网厅目录创建时，我们给默认值999。");
										}

										// 业务机构(如果业务小类不为空，那么需要根据 流水号+业务机构 确定唯一档案)
										String ajBranch = (String) xmlDataMap.get("centno");
										// 单位账号(如果业务小类为空，那么需要根据 流水号+单位账号 确定唯一档案)
										String dwField02 = (String) xmlDataMap.get("corpid");

										String ajCode = getAjCode(businessCode, field01, typeCode, ajBranch, dwField02);
										if (BasicStringUtil.isNullString(ajCode))
										{
											Map ajxxMap = new HashMap();

											String ajDateOver = "";
											String ajDate = (String) xmlDataMap.get("busidate");
											if (BasicStringUtil.isNotNullString(ajDate))
											{
												String[] dateField02 = ajDate.split("-");
												for (int k = 0; k < dateField02.length; k++)
												{
													System.out.println(dateField02[k]);
													ajDateOver = ajDateOver + dateField02[k];
												}
											}

											// 网厅的 这个userName是一个定值，为： wt_operid
											String userName = (String) xmlDataMap.get("userid");

											ajxxMap.put("AJ_NAME", "ding_zhi");
											ajxxMap.put("AJ_SCANMAN", userName);// ---------------
											ajxxMap.put("AJ_BRANCH", (String) xmlDataMap.get("centno"));
											ajxxMap.put("AJ_DATE", ajDateOver);
											ajxxMap.put("BUSINESS_CODE", businessCode);
											ajxxMap.put("user", userName);
											ajxxMap.put("mode", "scan");
											// 不得已，将flow_code设置成100，因为设置成1，创建档案的时候，会加载节点1中的部分目录。但是那太TM乱了。太难维护了。
											// 遂：所有的网厅目录，都直接通过xml中获取。
											ajxxMap.put("FLOW_CODE", "100");

											String ajScanbranch = this.dbTran.getFirstSQLFieldValue("select branch_code from users where name ='" + userName + "'");
											if (BasicStringUtil.isNullString(ajScanbranch))
											{
												ajScanbranch = "999";
											}
											ajxxMap.put("AJ_SCANBRANCH", ajScanbranch);

											ajxxMap.put("FIELD01", field01);
											ajxxMap.put("FIELD02", dwField02);
											ajxxMap.put("FIELD03", (String) xmlDataMap.get("corpname"));
											ajxxMap.put("FIELD04", ajDateOver);

											docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
											if (ajxxJnxx.createDocument(businessCode, ajxxMap, null))
											{
												ajCode = ajxxJnxx.getAjCode();
												System.out.println("Aj_Code:" + ajCode);
												logger.info(field01 + ";getAjName:" + ajxxJnxx.getAjName());
											} else
											{
												resultMap.put("code", "3000");
												resultMap.put("msg", ("创建案卷失败：" + ajxxJnxx.getMessage()));
												resultMap.put("FILE_PATH", filePath);
												resultMap.put("FILE_SIZE", fileSize);
												logger.info(field01 + ";创建案卷失败：" + ajxxJnxx.getMessage());
												logger.info(field01 + ";******resultMap******" + resultMap);
												
//												return null;
											}
										}
										
										
										if(BasicStringUtil.isNotNullString(ajCode))
										{
											docClient docClient = getDocClient();
											if (docClient != null)
											{
												if (appendFile(ajCode, dirPath, docClient, xmlDataMap))
												{
													resultMap.put("code", "1000");
													resultMap.put("msg", field01 + ";成功");
													resultMap.put("FILE_PATH", filePath);
													resultMap.put("FILE_SIZE", fileSize);
													logger.info("005-进入图片上传接口--------上传图片，imageId/field01为："+field01);
												} else
												{
													resultMap.put("code", "3000");
													resultMap.put("msg", "文件append失败");
													resultMap.put("FILE_PATH", filePath);
													resultMap.put("FILE_SIZE", fileSize);
													logger.info(field01 + ";文件append失败");
												}
												docClient.disConnectServer();
											} else
											{
												resultMap.put("code", "3000");
												resultMap.put("msg", "连接文档服务失败");
												resultMap.put("FILE_PATH", filePath);
												resultMap.put("FILE_SIZE", fileSize);
												logger.info(field01 + ";连接文档服务失败");
											}
										}
										
										
									} else
									{
										resultMap.put("code", "1005");
										resultMap.put("msg", "xml文件格式错误,imageid/busino/busifuncno/operid/centNo/busidate/businame/sysid  xml文件中缺少其中一个或多个标签");
										resultMap.put("FILE_PATH", filePath);
										resultMap.put("FILE_SIZE", fileSize);
										logger.info("xml文件格式错误,imageid/busino/busifuncno/operid/centNo/busidate/businame/sysid  xml文件中缺少其中一个或多个标签");
									}
								} else
								{
									resultMap.put("code", "1007");
									resultMap.put("msg", "压缩文件目录结构错误");
									resultMap.put("FILE_PATH", filePath);
									resultMap.put("FILE_SIZE", fileSize);
									logger.info("压缩文件目录结构错误");
								}
							}

						} else
						{
							resultMap.put("code", "1008");
							resultMap.put("msg", "文件不存在");
							resultMap.put("FILE_PATH", filePath);
							resultMap.put("FILE_SIZE", fileSize);
							logger.info("文件不存在");
						}
						
					//------------------------------------------------------	
						
					}
					else 
					{
						logger.info("接收文件为空001，fileList为空");
						resultMap.put("code", "1008");
						resultMap.put("msg", "接收文件为空001");
						resultMap.put("FILE_PATH", "fileList为空");
						resultMap.put("FILE_SIZE", "");
					}
				}
				else 
				{
					logger.info("接收文件为空002；dataMap不包含压缩包路径等数据，检查档案系统");
					resultMap.put("code", "1008");
					resultMap.put("msg", "接收文件为空002；dataMap不包含压缩包路径等数据，检查档案系统");
					resultMap.put("FILE_PATH", "dataMap不包含压缩包路径等数据，检查档案系统");
					resultMap.put("FILE_SIZE", "");
				}
			}
			else 
			{
				logger.info("接收压缩包失败了，或原压缩包不存在。");
				resultMap.put("code", "1008");
				resultMap.put("msg", "接收压缩包失败了，或原压缩包不存在。");
				resultMap.put("FILE_PATH", "");
				resultMap.put("FILE_SIZE", "");
			}
		
		
			String inserSql = "INSERT INTO WT_FILE_LOG (CODE,MSG,FILE_PATH,FILE_SIZE,CREATE_TIME) VALUES ('"+resultMap.get("code")+"','"+resultMap.get("msg")+"','"+resultMap.get("FILE_PATH")+"','"+resultMap.get("FILE_SIZE")+"',SYSDATE)";
			dbTran.ExecuteUpdateOnlyoneSQL(inserSql);
			
			response.setCharacterEncoding("UTF-8");
			PrintWriter writer = response.getWriter();
			writer.write(JSONObject.fromObject(resultMap).toString());
			writer.flush();
			writer.close();
		
		}
		catch (Exception e)
		{
			logger.info("程序未知异常");
			resultMap.put("code", "3000");
			resultMap.put("msg", "程序未知异常");
			resultMap.put("FILE_PATH", "");
			resultMap.put("FILE_SIZE", "");
			logger.info("警告警告001----程序未知异常，异常信息为:",e);
		}
	}
	
	public Map getDirAndXmlPath(String unGzPath)
	{
		Map fileMap = new HashMap();
		File gzDir = new File(unGzPath);
		File[] listFiles = gzDir.listFiles();
		if (listFiles.length == 2)
		{
			for (int i = 0; i < listFiles.length; i++)
			{
				File file = listFiles[i];
				if (file.isDirectory())
				{
					fileMap.put("dirPath", file.getPath());
				} else if (file.getName().lastIndexOf("xml") != -1)
				{
					fileMap.put("xmlPath", file.getPath());
				} else
				{
					return null;
				}
			}

		}

		return fileMap;
	}

	public Map handleFlzlXMLMap(String xmlPath)
	{
		HashMap xmlDataMap = new HashMap();
		try
		{
			SAXReader reader = new SAXReader();
			Document document = reader.read(new File(xmlPath));
			if (document != null)
			{
				
				
				if(document.selectSingleNode("/root/imageid")==null ||document.selectSingleNode("/root/busino")==null ||
						document.selectSingleNode("/root/busifuncno")==null || document.selectSingleNode("/root/operid")==null ||
						document.selectSingleNode("/root/centNo") ==null || document.selectSingleNode("/root/busidate")==null ||
						document.selectSingleNode("/root/businame") ==null || document.selectSingleNode("/root/sysid") ==null)
				{
					logger.info("imageid/busino/busifuncno/operid/centNo/busidate/businame/sysid 缺少其中一个或多个标签。xmlPath:"+xmlPath);
					return null;
				}
				
					String imageid = document.selectSingleNode("/root/imageid").getText().trim();
					String busino = document.selectSingleNode("/root/busino").getText().trim();
					String busifuncno = document.selectSingleNode("/root/busifuncno").getText().trim();
					String user = document.selectSingleNode("/root/operid").getText().trim();
					String centNo = document.selectSingleNode("/root/centNo").getText().trim();
					// String custname =
					// document.selectSingleNode("/root/custname").getText().trim();
					String busidate = document.selectSingleNode("/root/busidate").getText().trim();
					String businame = document.selectSingleNode("/root/businame").getText().trim();
					// String paperid =
					// document.selectSingleNode("/root/paperid").getText().trim();
					// String corpid =
					// document.selectSingleNode("/root/corpid").getText().trim();
					// String corpacctno =
					// document.selectSingleNode("/root/corpacctno").getText().trim();
					// String corpname =
					// document.selectSingleNode("/root/corpname").getText().trim();
					String sysid = document.selectSingleNode("/root/sysid").getText().trim();
					String busiflowno = document.selectSingleNode("/root/busiflowno").getText().trim();







				xmlDataMap.put("sysid", sysid);
				xmlDataMap.put("centno", centNo);
				xmlDataMap.put("imageid", imageid);
				xmlDataMap.put("busino", busino);
				xmlDataMap.put("userid", user);
				xmlDataMap.put("busifuncno", busifuncno);
				// xmlDataMap.put("custname", custname);
				xmlDataMap.put("busidate", busidate);
				xmlDataMap.put("businame", businame);
				// xmlDataMap.put("paperid", paperid);
				// xmlDataMap.put("corpid", corpid);
				// xmlDataMap.put("corpacctno", corpacctno);
				// xmlDataMap.put("corpname", corpname);
				xmlDataMap.put("mode", "scan");
				xmlDataMap.put("busiflowno", busiflowno);

				String businessCode = busino + "-" + busifuncno;
				// if (("GJ0206-0".equals(businessCode)) ||
				// ("GJ0208-0".equals(businessCode)))
				// {
				// if (imageid.length() < 10)
				// {
				// xmlDataMap.put("busino", "TQ0101");
				// xmlDataMap.put("busifuncno", "77");
				// }
				// }

				List flzlList = document.selectNodes("/root/imagedata/docs/doc");

				List fileList = null;
				Element flzlElement = null;
				Element fileElement = null;
				String flzlNo = null;
				String flzlName = null;
				String fileName = null;
				xmlDataMap.put("flzlSize", Integer.valueOf(flzlList.size()));
				for (int i = 0; i < flzlList.size(); i++)
				{
					flzlElement = (Element) flzlList.get(i);
					flzlNo = flzlElement.elementTextTrim("doctypeno");
					flzlName = flzlElement.elementTextTrim("doctypename");
					xmlDataMap.put("flzl-" + i, flzlNo);
					xmlDataMap.put("flzlName-" + i, flzlName);
					fileList = flzlElement.selectNodes("images/imagename");
					xmlDataMap.put(flzlNo + ".fileSize", Integer.valueOf(fileList.size()));

					for (int j = 0; j < fileList.size(); j++)
					{
						fileElement = (Element) fileList.get(j);
						fileName = fileElement.getTextTrim();
						xmlDataMap.put(flzlNo + ".fileName" + j, fileName);
					}
				}
			}
		} catch (DocumentException e)
		{
			e.printStackTrace();
			return null;
		}
		return xmlDataMap;
	}	
	
	public String getAjCode(String businessCode, String field01, String typeCode, String ajBranch, String dwField02)
	{
		// String getAjCodesql =
		// "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 +
		// "'  AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"
		// + businessCode + "'))  ";
		// return this.dbTran.getFirstSQLFieldValue(getAjCodesql);

		String getAjCodesql = "";
		if (BasicStringUtil.isNullString(typeCode))
		{
			getAjCodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND FIELD02 ='" + dwField02
					+ "'  AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "'))  ";
		} else
		{
			getAjCodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_BRANCH ='" + ajBranch
					+ "'  AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "'))  ";
		}
		return this.dbTran.getFirstSQLFieldValue(getAjCodesql);

	}	
	
	public static docClient getDocClient()
	{
		docClient client = new docClient();

		String ip = systemConfigMgr.getConfigString("sjdocsvrconfig.docsvraddr");
		int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("sjdocsvrconfig.docsvrport"));

		return client.connectServer(ip, port, "libo", "888888") ? client : null;
	}	
	
	
	public boolean appendFile(String ajCode, String dirPath, docClient docClient, Map xmlDataMap)
	{
		boolean bRet = false;
		int flzlSize = ((Integer) xmlDataMap.get("flzlSize")).intValue();
		String jnxxNo = null;
		String jnxxName = null;
		String fileName = null;
		for (int i = 0; i < flzlSize; i++)
		{
			jnxxNo = (String) xmlDataMap.get("flzl-" + i);
			jnxxName = (String) xmlDataMap.get("flzlName-" + i);
			docClient.setLocalDirectory(BasicFileUtil.getMakeFilePath(dirPath, jnxxNo));

			if (BasicStringUtil.isNotNullString(jnxxNo))
			{
				if (!this.dbTran.isExistsData("SELECT * FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo))
				{
					if (!addJnxxRecord(ajCode, jnxxNo, jnxxName))
					{
						bRet = false;
						System.out.println("创建目录失败jnxxNo：" + jnxxNo);
						System.out.println(docClient.getMessage());
						return bRet;
					}
				}

				if (docClient.openDocument(ajCode, jnxxNo, 1))
				{
					int fileSize = ((Integer) xmlDataMap.get(jnxxNo + ".fileSize")).intValue();
					for (int j = 0; j < fileSize; j++)
					{
						fileName = (String) xmlDataMap.get(jnxxNo + ".fileName" + j);

						
						// 在这里的时候，我们尝试，将jpg的图片格式，通过java代码重新转一遍，转成jpg的。因为部分jpg的图片，嵌套在IE里面的控件无法识别。
//						if(fileName.endsWith("jpg") || fileName.endsWith("JPG") || fileName.endsWith("png")  || fileName.endsWith("PNG")  || fileName.endsWith("bmp")  || fileName.endsWith("BMP") )
						if( fileName.endsWith("png")  || fileName.endsWith("PNG")  || fileName.endsWith("bmp")  || fileName.endsWith("BMP") )
						{
							String destFileName = picToJpg(fileName,"jpg"+fileName,BasicFileUtil.getMakeFilePath(dirPath, jnxxNo));
							if(BasicStringUtil.isNotNullString(destFileName))
							{
								//图片格式转换成功，新图片的名称为：
								fileName = destFileName;
							}
						}
						
						docClient.setFileDesc(fileName);
						if (docClient.appendFile(fileName))
						{
							bRet = true;
						} else
						{
							bRet = false;
							System.out.println("append文件失败");
							System.out.println(docClient.getMessage());
							docClient.closeDocument();
							return bRet;
						}
					}
					docClient.closeDocument();
				} else
				{
					bRet = false;
					System.out.println("打开目录失败。" + docClient.getMessage());
					return bRet;
				}
			} else
			{
				bRet = false;
				System.out.println("目录编号为空【doctypeno】");
				return bRet;
			}
		}
		return bRet;
	}
	
	private boolean addJnxxRecord(String ajcode, String jnxxNo, String jnxx_title)
	{
		Map ajMap = this.dbTran.getSelectSQLFieldMap("SELECT AJ_TYPE,AJ_BRANCH,AJ_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajcode + "'");
		DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE");
		dbField.addInsertField(new DbField("AJ_CODE", ajcode));
		dbField.addInsertField(new DbField("AJ_YEAR", BasicDateUtil.getCurrentYearString()));
		dbField.addInsertField(new DbField("AJ_TYPE", (String) ajMap.get("AJ_TYPE")));
		dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajMap.get("AJ_BRANCH")));
		dbField.addInsertField(new DbField("AJ_ONEEVENT", "0"));
		dbField.addInsertField(new DbField("JNXX_DATE", (String) ajMap.get("AJ_DATE")));
		dbField.addInsertField(new DbField("JNXX_NO", jnxxNo));
		dbField.addInsertField(new DbField("JNXX_TITLE", jnxx_title));
		return DBExecuteMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
	}
	
	private String picToJpg(String sourceFileName,String destFileName,String filePath)
	{
		sourceFileName = BasicFileUtil.getMakeFilePath(filePath, sourceFileName);
		destFileName = BasicFileUtil.getMakeFilePath(filePath, destFileName);
		
		BufferedImage bufferedImage;

		try
		{
			// read image file
			bufferedImage = ImageIO.read(new File(sourceFileName));

			// create a blank, RGB, same width and height, and a white
			// background
			BufferedImage newBufferedImage = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), BufferedImage.TYPE_INT_RGB);

			// TYPE_INT_RGB:创建一个RBG图像，24位深度，成功将32位图转化成24位

			newBufferedImage.createGraphics().drawImage(bufferedImage, 0, 0, Color.WHITE, null);

			// write to jpeg file
			ImageIO.write(newBufferedImage, "jpg", new File(destFileName));

			
			if(BasicFileUtil.isExistFile(destFileName))
			{
				return destFileName;
			}
			else
			{
				logger.info("转换图片的格式，失败了");
				return null;
			}
			

		} catch (IOException e)
		{
			e.printStackTrace();
		}
		
		logger.info("转换图片格式，异常");
		return null;
	}
	
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		doGet(req, resp);
	}
}