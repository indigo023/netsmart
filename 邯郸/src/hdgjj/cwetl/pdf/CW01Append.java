package hdgjj.cwetl.pdf;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import hdgjj.cwetl.BusUtil;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 记账凭证固化
 * 
 * @author panhaopeng
 *
 */
public class CW01Append implements CWAppend {
	// 开启日志方便查看系统运行的状态，也可以方便的查看异常
	private static Logger logger = Logger.getLogger("hdgjj.cwetl.pdf.CW01Append");
	private String rootPath = "";

	@Override
	public boolean createPDF(DBExecuteTranMgr dbTran, String doDate, String businessCode, String fileType) {
		rootPath = CW01Append.class.getResource("").getPath();
		rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
		boolean ghFlag = true;
		String ajType = dbTran.getFirstSQLFieldValue(
				"SELECT CODE FROM BASIC_DOC_INFO WHERE ID =(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE ='"
						+ businessCode + "')");
		// 查当天所有浮动区的数据
		String selectSql = "SELECT BM,JZRQ,JZPZH,FJDJS,AGENTOP,CHKOP,INPUTOP FROM BS_CW01_FLOAT WHERE  FLAG=0 ORDER BY BM";
		BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(dbTran, CW01Append.class.getName());
		Map dataMap = null;
		// 100行分页一次
		if (dbFileUtil.loadDbData(selectSql, 100)) { // 循环
			String field01 = null;
			while (dbFileUtil.hasNext()) { // 取值放入map中
				dataMap = dbFileUtil.next();
				boolean createFlag = false;
				field01 = (String) dataMap.get("BM");// 凭证编号 档案流水号
				// 判断该流水号有没有对应案卷
				if (BusUtil.isExistAjxxData(dbTran, field01, ajType)) {
					createFlag = true;
				} else {
					// 没有案卷就创建一个档案。
					createFlag = createDaySheetAjxxJnxx(dbTran, dataMap, businessCode, ajType);
				}

				// 如果有了/创建成功了。
				if (createFlag) {
					Map ajxxMap = BusUtil.getAjxxMap(dbTran, field01, ajType);
					String ajCode = (String) ajxxMap.get("AJ_CODE");
					// 获取目录ID ，根据目录对应的类型编码查询
					String jnxxNo = dbTran.getFirstSQLFieldValue(
							"SELECT CW_JNXXNO FROM CW_JNXXNAME WHERE FILE_TYPE = '" + fileType + "' ");

					// 如果目录没有创建，我们就创建目录信息（该步骤可省略）
					if (!BusUtil.createJnxx(ajCode, jnxxNo, dbTran, ajType, fileType)) {
						ghFlag = false;
						logger.info("案卷创建案卷成功后，创建目录清单失败了！");
						break;
					}

					// 创建PDF存放位置
					String pdfTempDirPath = BasicFileUtil.getMakeFilePath(BusUtil.getRootPath(), "temp", ajCode);
					// 创建存放PDF的文件夹
					if (BusUtil.createPdfTempDir(pdfTempDirPath)) {
						// 给PDF命名
						String fileName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
						// 生成PDF
						if (createDaySheetPdf(dataMap, pdfTempDirPath, fileName)) {
							System.out.println("pdfTempDirPath===" + pdfTempDirPath + "---------------" + fileName);
							// 上传PDF到指定案卷的指定目录中
							if (BusUtil.appendSheetPdfFile(ajCode, jnxxNo, fileName, pdfTempDirPath)) {
								System.out.println("上传成功了。。。");
								// 成功以后，我们将这条浮动区数据做一个标记。让这个浮动区的数据，以后不要再重复生成PDF
								String updateSql = "UPDATE BS_CW01_FLOAT SET FLAG='1' WHERE BM='{:BM}' ";
								if (!dbTran
										.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, dataMap))) {
									// 生成好了以后，将档案的名称改动一下。（可忽略）
									BusUtil.updateAjName(dbTran, ajCode, "", "", "");
									logger.info("完成上传记账凭证后，更新表BS_CW01_FLOAT浮动状态失败，失败语句为："
											+ BasicParamString.getParseString(updateSql, dataMap));
								} else {
									logger.info("上传记账凭证成功，并更新flag=1成功！");
								}
							} else {
								ghFlag = false;
								logger.warn("上传记账凭证失败！");
								break;
							}
						} else {
							ghFlag = false;
							logger.warn("固化记账凭证失败！");
							break;
						}
					} else {
						ghFlag = false;
						logger.warn("创建pdf文件上级文件夹失败！");
						break;
					}
				} else {
					ghFlag = false;
					logger.info("案卷创建失败！");
					break;
				}
			}
		} else {
			logger.info("当天不存在内部占用资金结转清单需固化！");
		}

		return ghFlag;
	}

	@Override
	public boolean createDaySheetAjxxJnxx(DBExecuteTranMgr dbTran, Map dataMap, String businessCode, String ajType) {
		boolean createFlag = false;
		String field01 = (String) dataMap.get("BM");// 凭证ID
		String field02 = (String) dataMap.get("JZRQ");
		// 业务类型代码
		String field03 = businessCode;
		String jzpzh = (String) dataMap.get("JZPZH");
		// 案卷名称
		String ajName = field02 + "记账凭证" + jzpzh + "号";
		String AJ_SCANMAN = "libo";// 创建人
		String AJ_BRANCH = "00031011";// 创建机构
		// 获取扫描机构
		String AJ_SCANBRANCH = dbTran
				.getFirstSQLFieldValue("SELECT BRANCH_CODE FROM USERS WHERE NAME ='" + AJ_SCANMAN + "'");
		// 判断扫描机构是否为空
		if (BasicStringUtil.isNullString(AJ_SCANBRANCH)) {
			AJ_SCANBRANCH = "00031011";
		}

		Map ajxxMap = new HashMap();
		ajxxMap.put("AJ_NAME", ajName);// 案卷名称
		ajxxMap.put("AJ_SCANMAN", AJ_SCANMAN);// 创建人
		ajxxMap.put("AJ_BRANCH", AJ_BRANCH);// 创建机构
		ajxxMap.put("AJ_SCANBRANCH", AJ_SCANBRANCH);// 扫描机构
		ajxxMap.put("AJ_DATE", field02);// 日期

		ajxxMap.put("FIELD01", field01);// 流水号
		ajxxMap.put("FIELD02", field02);// 日期字段
		ajxxMap.put("FIELD03", field03);// 业务类型代码
		ajxxMap.put("FIELD04", "00031011");// 机构名称
		ajxxMap.put("FIELD05", jzpzh);// 初始凭证号

		// 因为，下面调用方法是封装在工具类里面，带了这个参数，所以创建，可以为空，没有意义
		RSMemoryMgr mgr = new RSMemoryMgr();

		docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(dbTran);
		if (BasicStringUtil.isNotNullString(field01)) {
			if (BasicStringUtil.isNotNullString(businessCode)) {
				if (BasicStringUtil.isNotNullString(ajType)) {
					if (BasicStringUtil.isNotNullString(ajName)) {
						if (ajxxJnxx.createDocument(businessCode, ajxxMap, mgr)) {
							createFlag = true;
							logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
						} else {
							logger.info("流水号(field01)为" + field01 + "的档案创建失败！  ajxxMap：" + ajxxMap);
						}
					} else {
						logger.info("案卷名(aj_name)为空！");
					}
				} else {
					logger.info("业务代码" + businessCode + "对应的档案类型(aj_type)未定义！");
				}
			} else {
				logger.info("业务代码" + businessCode + "为空！");
			}
		} else {
			logger.info("field01:" + field01 + "凭证号号为空,案卷创建失败");
		}

		return createFlag;
	}

	@Override
	public boolean createDaySheetPdf(Map dataMap, String pdfTempDirPath, String fileName) {
		boolean createFlag = false;
		PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode("CW01");
		File ghPdfFile = new File(BasicFileUtil.getMakeFilePath(pdfTempDirPath, fileName));
		Map paramMap = new HashMap();
		paramMap.put("BM", (String) dataMap.get("BM"));
		createFlag = tmpField.writePdfTemplateFile(ghPdfFile, paramMap);
		return createFlag;
	}
}
