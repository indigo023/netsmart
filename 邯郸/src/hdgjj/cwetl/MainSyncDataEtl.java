package hdgjj.cwetl;

import basic.BasicClassUtil;
import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * 邯郸公积金 数据获取
 * 
 * @author panhaopeng
 */

public class MainSyncDataEtl implements EtlCustomRunInterface {
	// 开启日志
	private static Logger logger = Logger.getLogger("cwetl.MainSyncDataEtl");

	@Override
	public int etlRun(EtlField etlField) {
		logger.info("进入同步全部数据etl程序...start...");
		// 财务类型的businessCode
		String businessCode = "fn001";

		// 获取备注信息
		Map descMap = BasicStringUtil.getParseMapString(etlField.etlRunDesc);
		String doDate = (String) descMap.get("doDate");
		String cwMapStr = (String) descMap.get("cwMap");
		String testFlag = (String) descMap.get("test");//单个测试使用
		testFlag = "";
		// 如果时间为空，则获取前一天的时间
		if (BasicStringUtil.isNullString(doDate)) {
			doDate = BasicDateUtil.getBeforeDateString();
		}

		// 获取备注中的cwMapStr代码，放入集合中
		// 如果cwMapStr不为空，说明有开发人员在进行独立的测试。不需要加载其他。
		List<?> fileTypeList = BusUtil.initList(cwMapStr);

		// 连接我们自己的数据库
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		// 连接业务系统数据库
		cnfDBExecuteTranMgr cnfDbTran = new cnfDBExecuteTranMgr("ntgjj");

		// 用于接收返回的财务表单类型代码
		String fileType = "";
		for (int i = 0; i < fileTypeList.size(); i++) { // 循环遍历业务代码

			fileType = (String) fileTypeList.get(i);

			if (BasicStringUtil.isNotNullString(doDate)) {
				System.out.println("财务代码：" + fileType);

				// 对于通用表单，用以下方法处理。
				if (syncSheetGridData(dbTran, cnfDbTran, doDate, fileType)) {
					// 获取浮动区的数据
					if (syncSheetFloatData(dbTran, cnfDbTran, doDate, fileType)) {
						logger.info("当天：" + doDate + " 财务数据，" + fileType + "，同步完成！");
					}
				}else {
					logger.info("当天：" + doDate + " 财务数据，" + fileType + "，同步失败！");
				}
			} else {
				logger.info("分配日期为空，请检查程序！");
			}
		}

		logger.info("进入同步全部数据etl程序...end...");

		return 1;
	}

	private boolean syncSheetGridData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate,
			String fileType) {
		String localClassName = "hdgjj.cwetl.sync." + fileType + "Sync";
		boolean bool = false;
		int i = 0;
		try {
			if (BasicStringUtil.isNotNullString(fileType)) {
				Class localClass;
				Object localObject = (localClass = Class.forName(localClassName)).newInstance();
				i = 1;
				Object[] arrayOfObject = { dbTran, cnfDbTran, doDate };
				Method localMethod = BasicClassUtil.getClassMethd(localClass, "syncSheetGridData");
				i = 2;
				bool = ((Boolean) localMethod.invoke(localObject, arrayOfObject)).booleanValue();
			} else {
				logger.error("syncSheetGridData customClass 不能为空！" + fileType);
			}
		} catch (Exception localException) {
			if (i == 0) {
				logger.error("调用自定义syncSheetGridData方法【" + fileType + "】错误,执行类并不存在！");
				localException.printStackTrace();
			} else if (i == 1) {
				logger.error("调用自定义syncSheetGridData方法【" + fileType + "】错误,自定义类方法错误！");
				localException.printStackTrace();
			} else if (i == 2) {
				logger.error("调用自定义syncSheetGridData方法【" + fileType + "】错误,自定义方法执行失败！");
				localException.printStackTrace();
			} else {
				logger.error("调用自定义syncSheetGridData方法【" + fileType + "】错误,自定义其他错误！");
				localException.printStackTrace();
			}
		}

		return bool;
	}

	private static boolean syncSheetFloatData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate,
			String fileType) {
		// hdgjj.cwetl.sync.CW01Sync
		String localClassName = "hdgjj.cwetl.sync." + fileType + "Sync";
		boolean bool = false;
		int i = 0;
		try {
			if (BasicStringUtil.isNotNullString(fileType)) {
				Class localClass;
				Object localObject = (localClass = Class.forName(localClassName)).newInstance();
				i = 1;
				Object[] arrayOfObject = { dbTran, cnfDbTran, doDate };
				Method localMethod = BasicClassUtil.getClassMethd(localClass, "syncSheetFloatData");
				i = 2;
				bool = ((Boolean) localMethod.invoke(localObject, arrayOfObject)).booleanValue();
			} else {
				logger.error("syncSheetFloatData customClass 不能为空！" + fileType);
			}
		} catch (Exception localException) {
			if (i == 0) {
				logger.error("调用自定义syncSheetFloatData方法【" + fileType + "】错误,执行类并不存在！");
				localException.printStackTrace();
			} else if (i == 1) {
				logger.error("调用自定义syncSheetFloatData方法【" + fileType + "】错误,自定义类方法错误！");
				localException.printStackTrace();
			} else if (i == 2) {
				logger.error("调用自定义syncSheetFloatData方法【" + fileType + "】错误,自定义方法执行失败！");
				localException.printStackTrace();
			} else {
				logger.error("调用自定义syncSheetFloatData方法【" + fileType + "】错误,自定义其他错误！");
				localException.printStackTrace();
			}
		}

		return bool;
	}
}
