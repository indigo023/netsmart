package hdgjj.cwetl;

import basic.BasicClassUtil;
import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * 邯郸公积金 固化etl
 * 
 * @author panhaopeng
 *
 */
public class MainAppendPDFEtl implements EtlCustomRunInterface {
	private static Logger logger = Logger.getLogger("cwetl.MainAppendPDFEtl");

	@Override
	public int etlRun(EtlField etlField) {
		logger.info("进入凭证固化etl程序...start... ");
		String businessCode = "fn001";
		// 获取备注信息
		Map descMap = BasicStringUtil.getParseMapString(etlField.etlRunDesc);
		String doDate = (String) descMap.get("doDate");
		String cwMapStr = (String) descMap.get("cwMap");
		System.out.println(cwMapStr);
		// 如果时间为空，则获取前一天的时间
		if (BasicStringUtil.isNullString(doDate)) {
			// 获取前一天数据
			doDate = BasicDateUtil.getBeforeDateString();
		}
		// 获取备注中的cwMapStr代码，放入集合中
		// 如果cwMapStr不为空，说明有开发人员在进行独立的测试。不需要加载其他。
		List fileTypeList = BusUtil.initList(cwMapStr);

		// 连接我们自己的数据库
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

		String fileType = "";
		// 循环所有表单
		for (int i = 0; i < fileTypeList.size(); i++) {
			fileType = (String) fileTypeList.get(i);

			if (BasicStringUtil.isNotNullString(doDate)) {
				if (createSheetPdf(dbTran, doDate, businessCode, (String) fileTypeList.get(i))) {
					logger.info("当天：" + doDate + "财务版式化" + fileType + "完成！");
				}
			} else {
				logger.info("分配日期为空，请检查程序！");
			}
		}
		logger.info("进入凭证固化etl程序...end...");
		return 1;
	}

	private boolean createSheetPdf(DBExecuteTranMgr dbTran, String doDate, String businessCode, String fileType) {
		String localClassName = "hdgjj.cwetl.pdf." + fileType + "Append";
		boolean bool = false;
		int i = 0;
		try {
			if (BasicStringUtil.isNotNullString(fileType)) {
				Class<?> localClass;
				Object localObject = (localClass = Class.forName(localClassName)).newInstance();
				i = 1;
				Object[] arrayOfObject = { dbTran, doDate, businessCode, fileType };
				Method localMethod = BasicClassUtil.getClassMethd(localClass, "createPDF");
				i = 2;
				bool = ((Boolean) localMethod.invoke(localObject, arrayOfObject)).booleanValue();
			} else {
				logger.error("createPDF customClass 不能为空！" + fileType);
			}
		} catch (Exception localException) {
			if (i == 0) {
				logger.error("调用自定义createPDF方法【" + fileType + "】错误,执行类并不存在！");
				localException.printStackTrace();
			} else if (i == 1) {
				logger.error("调用自定义createPDF方法【" + fileType + "】错误,自定义类方法错误！");
				localException.printStackTrace();
			} else if (i == 2) {
				logger.error("调用自定义createPDF方法【" + fileType + "】错误,自定义方法执行失败！");
				localException.printStackTrace();
			} else {
				logger.error("调用自定义createPDF方法【" + fileType + "】错误,自定义其他错误！");
				localException.printStackTrace();
			}
		}

		return bool;
	}
}
