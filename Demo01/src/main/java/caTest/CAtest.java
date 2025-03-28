package caTest;

import basic.BasicDbUtil;
import basic.BasicFileUtil;
import com.hebtx.exception.PDFServerSignException;
import com.hebtx.seal.sign.RemoteSign;
import database.DBExecuteTranMgr;
import database.DBconnectionMgr;
import org.apache.commons.io.output.ByteArrayOutputStream;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;

public class CAtest {

	public static void main(String[] args) {
		BasicDbUtil.setDbType("ORACLE");
		// oracle示例
		DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@192.0.2.70:1521:orcl");
		DBconnectionMgr.setUserName("hdgjj");
		DBconnectionMgr.setPassword("hdgjj");
		DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");
		// 初始化连接数
		DBconnectionMgr.setConnectionNumber(1);
		// 最大空闲数
		DBconnectionMgr.setMaxIdelNumber(10);

		if (DBconnectionMgr.initConnection())
			System.out.println("initConnection success");
		else
			System.out.println("initConnection error");
		
		//连接数据库查询表，来进行调整签章位置
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();


		/*Map sqlMap;
		Map tmpMap=null;
		Map finalMap= new LinkedHashMap();
		String code;
		sqlMap=dbTranMgr.ExecuteSelectAllSQL("select code from pdf_template where name like '%.%%-%'");
		for (int i = 1; i < sqlMap.size(); i++) {
			tmpMap= (Map) sqlMap.get(String.valueOf(i));
			finalMap.put(String.valueOf(i),tmpMap.get("CODE"));
		}
		for (int b = 1; b <= finalMap.size(); b++) {
			String fileCode=(String) finalMap.get(String.valueOf(b));;
			String pdf=fileCode+".pdf";
			String pdfPath="C:\\Users\\ysbyx\\Desktop\\签章前文件\\"+pdf;
			String outPdfPath="C:\\Users\\ysbyx\\Desktop\\签章后文件\\"+pdf;
			boolean a =  PdfTextSignAndSeal(dbTranMgr,pdfPath,fileCode,outPdfPath);
			System.out.println(a);
		}*/



		String fileCode="dpprtf0622";;
		String pdf=fileCode+".pdf";
		String pdfPath="C:\\Users\\ysbyx\\Desktop\\签章前文件\\"+pdf;
		String outPdfPath="C:\\Users\\ysbyx\\Desktop\\签章后文件\\"+pdf;
		boolean a =  PdfTextSignAndSeal(dbTranMgr,pdfPath,fileCode,outPdfPath);
		System.out.println(a);

	}

	/**
	 * 进行签章
	 * @param dbTran
	 * @param pdfPath
	 * @param outPdfPath
	 * @return
	 */
	public static boolean PdfTextSignAndSeal(DBExecuteTranMgr dbTran,String pdfPath,String fileCode, String outPdfPath)
	{
		//获取签章的位置
		Map fieldMap = dbTran.ExecuteSelectAllSQL("SELECT * FROM COMBINE_SIGN_POSITION WHERE FILE_CODE='"+fileCode+"'");
		if (fieldMap.size() > 1)
		{
			// 签章服务器地址
			String signUrl = "http://192.0.0.226:8080/TXSealService/";
			Map tmpMap = null;
			for (int i = 1; i < fieldMap.size(); i++)
			{
				
				
				tmpMap = (Map) fieldMap.get(String.valueOf(i));

				// 文件名称
				String fileName = BasicFileUtil.getFileName(pdfPath);// 1、文件名称
				// 签章指令集
				StringBuffer buffer = new StringBuffer();// 3、签章指令集
				buffer.append("<?xml version=\'1.0\' encoding=\'UTF-8\'?>");
				buffer.append("<SIGNACTIONS>");
				// 横板关键字定位
				buffer.append("<SIGNACTION>");
				buffer.append("<SEALTYPE>0</SEALTYPE>");//图片批注
				buffer.append("<MULTISHOW>1</MULTISHOW>");// 一次盖章，多处显示，如果是普通签章，此项可以省略
				buffer.append("<SEALUNIQUE>"+tmpMap.get("SEALUNIQUE")+"</SEALUNIQUE>");// 印章唯一编号
				buffer.append("<SEALCERTPASS>"+tmpMap.get("SEALCERTPASS")+"</SEALCERTPASS>");// 证书密码
				buffer.append("<PAGE>"+tmpMap.get("PAGE")+"</PAGE>");// 第几页
				buffer.append("<LOCATIONTYPE>"+tmpMap.get("LOCATIONTYPE")+"</LOCATIONTYPE>");

				if ("0".equals(tmpMap.get("LOCATIONTYPE")))//坐标定位
				{
					buffer.append("<COORDINATE>"+tmpMap.get("COORDINATE")+"</COORDINATE>");
				}
				else if ("1".equals(tmpMap.get("LOCATIONTYPE")))//关键字定位
				{
					buffer.append("<KEYWORD>"+tmpMap.get("KEYWORD")+"</KEYWORD>");
					buffer.append("<KEYWORDOFFSET>"+tmpMap.get("KEYWORDOFFSET")+"</KEYWORDOFFSET>");
				}

				buffer.append("</SIGNACTION>");
				buffer.append("</SIGNACTIONS>");

				System.out.println(buffer.toString());

				// 文件字节流
				try
				{
					FileInputStream in = new FileInputStream(pdfPath);
					ByteArrayOutputStream out = new ByteArrayOutputStream();
					int read;
					byte[] bytes = new byte[1024];
					while((read = in.read(bytes)) >0)
					{
						out.write(bytes, 0, read);
					}

					bytes = out.toByteArray();
					in.close();
					out.close();

					// 发起请求进行签章
					byte[] is = RemoteSign.textSignAndSealOnServer(signUrl, fileName, bytes, buffer.toString());
					// 将返回的签章pdf数据输出
					FileOutputStream fos = new FileOutputStream(outPdfPath);
					fos.write(is);
					fos.flush();
					fos.close();

					pdfPath = outPdfPath;
				}
				catch (FileNotFoundException e)
				{
					e.printStackTrace();
					return false;
				}
				catch (IOException e)
				{
					e.printStackTrace();
					return false;
				}
				catch (PDFServerSignException e)
				{
					e.printStackTrace();
					return false;
				}
			}
		}
		return true;
	}
}
