package hdgjj.cwetl;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BusUtil {
	private static Logger logger = Logger.getLogger("cwetl.BusUtil");

	public static Map getAjxxMap(DBExecuteTranMgr dbTran, String field01, String ajType) {
		String selectSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType
				+ "'";
		Map ajxxMaps = dbTran.getSelectSQLFieldMap(selectSql);
		return ajxxMaps;
	}

	public static boolean isExistAjxxData(DBExecuteTranMgr dbTran, String field01, String ajType) {
		boolean isExist = dbTran.isExistsData("SELECT T.AJ_CODE FROM LOAN_MAIN_AJXX T WHERE T.FIELD01='" + field01
				+ "' AND T.AJ_TYPE='" + ajType + "'");

		return isExist;
	}

	public static boolean appendSheetPdfFile(String ajCode, String jnxxNo, String fileName, String fileDesc,
			String pdfTempDirPath) {
		boolean appendFlag = false;
		docClient client = new docClient();
		String ip = docServerConfig.getConfigString("svrAddr");

		int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
		boolean connectServer = client.connectServer(ip, port, "libo", "888888");
		if (connectServer) {
			client.setLocalDirectory(pdfTempDirPath);

			boolean openDocument = client.openDocument(ajCode, jnxxNo, 1);
			if (openDocument) {
				client.setFileDescUTF(fileDesc);
				if (client.appendFile(fileName)) {
					BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath, fileName));
					appendFlag = true;
				} else {
					logger.info("文件上传失败:" + client.getMessage());
				}
			} else {
				logger.info("打开案卷失败:" + client.getMessage());
			}
			client.closeDocument();
		} else {
			logger.info("文档服务连接失败:" + client.getMessage());
		}
		client.disConnectServer();
		return appendFlag;
	}

	public static boolean appendSheetPdfFile(String ajCode, String jnxxNo, String fileName, String pdfTempDirPath) {
		boolean appendFlag = false;
		docClient client = new docClient();
		String ip = docServerConfig.getConfigString("svrAddr");

		int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
		boolean connectServer = client.connectServer(ip, port, "libo", "888888");
		if (connectServer) {
			client.setLocalDirectory(pdfTempDirPath);

			boolean openDocument = client.openDocument(ajCode, jnxxNo, 1);
			if (openDocument) {
				String branCode = DBExecuteMgr
						.getFirstSQLFieldValue("SELECT FIELD01 FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'");
				client.setFileDescUTF(branCode);
				if (client.appendFile(fileName)) {
					BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath, fileName));
					appendFlag = true;

					logger.info("文件上传成功案卷编号:" + ajCode);
				} else {
					logger.info("文件上传失败:" + client.getMessage());
				}
			} else {
				logger.info("打开案卷失败:" + client.getMessage());
			}
			client.closeDocument();
		} else {
			logger.info("文档服务连接失败:" + client.getMessage());
		}
		client.disConnectServer();
		return appendFlag;
	}

	public static boolean createJnxx(String ajCode, String jnxxNo, DBExecuteTranMgr dbTran, String ajType,
			String fileType) {
		boolean retFlag = false;
		String existJnxx = dbTran.getFirstSQLFieldValue(
				"SELECT AJ_CODE FROM  WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'");
		if (BasicStringUtil.isNullString(existJnxx)) {
			Map tmpMap = dbTran.getSelectSQLFieldMap(
					"SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,AJ_DATE JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='"
							+ ajCode + "'");
			String item_order = dbTran
					.getFirstSQLFieldValue("SELECT (COUNT(*)+1) FROM  WHERE AJ_CODE ='" + ajCode + "' ");
			String jnxxTitle = dbTran
					.getFirstSQLFieldValue("SELECT CW_JNXXTITLE FROM CW_JNXXNAME WHERE FILE_TYPE ='" + fileType + "'");
			tmpMap.put("ITEM_ORDER", item_order);
			tmpMap.put("JNXX_TITLE", jnxxTitle);
			tmpMap.put("JNXX_NO", jnxxNo);

			String insertSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}','{:JNXX_NO}'  ) ";
			if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tmpMap))) {
				System.out.println("插入目录数据成功");
				retFlag = true;
			} else {
				System.out.println("插入目录数据成功");
			}
		} else {
			retFlag = true;
		}
		return retFlag;
	}

	public static boolean createPdfTempDir(String pdfTempDirPath) {
		if (BasicStringUtil.isNotNullString(pdfTempDirPath)) {
			File pdfTempDir = new File(pdfTempDirPath);
			if (!pdfTempDir.exists()) {
				if (!pdfTempDir.mkdirs()) {
					return false;
				}
			}
		}
		return true;
	}

	public static String getRootPath() {
		String classpath = BusUtil.class.getClassLoader().getResource("/").getPath();
		String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
		return BasicFileUtil.getMakeFilePath(rootPath, "pdf_temp");
	}

	public static List initList(String cwMapStr) {
		List fileTypeList = new ArrayList();

		if (BasicStringUtil.isNullString(cwMapStr)) {
			fileTypeList.add("CW01");
			fileTypeList.add("CW02");
//			fileTypeList.add("CW03");
		} else {
			String[] cwMapStrArr = cwMapStr.split(",");
			for (int i = 0; i < cwMapStrArr.length; i++) {
				fileTypeList.add(cwMapStrArr[i]);
			}
		}
		return fileTypeList;
	}

	public static void updateAjName(DBExecuteTranMgr dbTran, String ajCode, String field02, String field04,
			String field05) {
		String ajName = "SELECT AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'";
		String ajNameReg = field02 + "记账凭证" + field05 + "号";
		if (!ajNameReg.equals(ajName)) {
			dbTran.ExecuteUpdateOnlyoneSQL(
					"UPDATE LOAN_MAIN_AJXX SET AJ_NAME = '" + ajNameReg + "' WHERE AJ_CODE = '" + ajCode + "'");
		}
	}

	public static List initListYear(String cwMapStr) {
		List fileTypeList = new ArrayList();
		if (BasicStringUtil.isNullString(cwMapStr)) {
			fileTypeList.add("CW30");
			fileTypeList.add("CW31");
//      fileTypeList.add("CW32");
		} else {
			String[] cwMapStrArr = cwMapStr.split(",");
			for (int i = 0; i < cwMapStrArr.length; i++) {
				fileTypeList.add(cwMapStrArr[i]);
			}
		}
		return fileTypeList;
	}

}