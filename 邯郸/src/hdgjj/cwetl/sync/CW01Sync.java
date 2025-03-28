package hdgjj.cwetl.sync;

import basic.BasicParamString;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import org.apache.log4j.Logger;

import java.util.Map;

/**
 * 记账凭证数据获取
 * 
 * @author panhaopeng
 *
 */
public class CW01Sync implements CWSync {
	private static Logger logger = Logger.getLogger("hdgjj.cwetl.sync.CW01Sync");

	@Override
	public boolean syncSheetFloatData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate) {
		boolean syncFlag = true;
		String selectSql = "SELECT  BM,TO_CHAR(TO_DATE(JZRQ,'YYYY-MM-DD'),'YYYYMMDD') JZRQ,JZPZH,FJDJS,AGENTOP,CHKOP,INPUTOP FROM DANGAN.PZXXB WHERE ACCVOUSEQNO='1' AND FLAG='0' ORDER BY BM";
		BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfDbTran, CW01Sync.class.getName());
		Map tempMap = null;
		if (dbFileUtil.loadDbData(selectSql, 1000)) {
			if (dbTran.beginTran()) {
				String bm = null;
				while (dbFileUtil.hasNext()) {
					int i = dbFileUtil.getRow();
					tempMap = dbFileUtil.next();
					bm = (String) tempMap.get("BM");// 凭证编码
					if (!isExistFloatData(dbTran, tempMap)) {
						if (insertSheetFloatData(dbTran, tempMap)) {
							logger.info("迁移浮动区第" + i + "条数据成功！");
							// 浮动区迁移成功后，开始迁移表格区。由于该表格区数据特殊，所以将表格区放入浮动区中进行循环。
							if (!syncTjywrjdDaySheetGridData(dbTran, cnfDbTran, doDate, tempMap, bm)) {
								syncFlag = false;
								logger.info("表格区数据获取失败，表格区关联信息为：tempMap:" + tempMap);
							}
							// 获取流水对照表的浮动区信息
							if (!syncFloatData(dbTran, cnfDbTran, doDate, tempMap, bm)) {
								syncFlag = false;
								logger.info("流水对照表数据获取失败：tempMap:" + tempMap);
							}
							// 计算合计（借方合计，贷方合计） 添加在浮动区
							if (syncFlag) {
								String hejiSql = "SELECT SUM(TO_NUMBER(JFFSE)) JFFSE_HJ,SUM(TO_NUMBER(DFFSE)) DFFSE_HJ FROM DANGAN.PZXXB  WHERE BM='"
										+ bm + "'";
								Map hjMap = cnfDbTran.getSelectSQLFieldMap(hejiSql);
								tempMap.put("JFFSE_HJ", (String) hjMap.get("JFFSE_HJ"));
								tempMap.put("DFFSE_HJ", (String) hjMap.get("DFFSE_HJ"));
								String insertSql = "UPDATE BS_CW01_FLOAT SET JFFSE_HJ='{:JFFSE_HJ}' ,DFFSE_HJ='{:DFFSE_HJ}'  WHERE BM='"
										+ bm + "'";
								syncFlag = dbTran
										.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tempMap));
								System.out.println("合计核算完成");
							}
						} else {
							syncFlag = false;
							break;
						}
					} else {
						System.out.println("浮动区第" + i + "数据已迁移，dataMap=" + tempMap);
					}
				}
				if (syncFlag) {
					dbTran.commitTran();
					System.out.println("commitTran=====");
				} else {
					dbTran.roolbackTran();
					System.out.println("roolbackTran=====");
				}
			}
		}

		return syncFlag;
	}

	// 获取表格区数据
	private boolean syncTjywrjdDaySheetGridData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate,
			Map dataMap, String bm) {
		boolean syncFlag = true;
		String selectSql = "SELECT  BM,TO_CHAR(TO_DATE(JZRQ,'YYYY-MM-DD'),'YYYYMMDD') JZRQ,ZHAIYAO,KMBH,JFFSE,DFFSE,ACCVOUSEQNO FROM DANGAN.PZXXB WHERE BM='"
				+ bm + "'   ORDER BY ACCVOUSEQNO";
		selectSql = BasicParamString.getParseString(selectSql, dataMap);
		Map tempMap = null;
		BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfDbTran, CW01Sync.class.getName());
		if (dbFileUtil.loadDbData(selectSql, 10000)) {
			while (dbFileUtil.hasNext()) {
				int i = dbFileUtil.getRow();
				tempMap = dbFileUtil.next();
				if (!isExistGridData(dbTran, tempMap)) {
					if (insertSheetGridData(dbTran, tempMap)) {
						logger.info("迁移表格区第" + i + "条数据成功！");
						// 修改业务系统的数据状态
						String upsertSql = "UPDATE DANGAN.PZXXB SET FLAG='1' WHERE BM='{:BM}' AND ACCVOUSEQNO = '{:ACCVOUSEQNO}' ";
						boolean ywFlag = cnfDbTran
								.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(upsertSql, tempMap));
						if (!ywFlag) {
							logger.info("业务系统数据库" + bm + "数据修改失败！");
						}
					} else {
						syncFlag = false;
						logger.info("迁移表格区第" + i + "条数据失败了！");
						break;
					}
				} else {
					logger.info("表格区第" + i + "数据已迁移，dataMap=" + tempMap);
				}
			}
		}
		return syncFlag;
	}

	// 获取流水对照表数据
	private boolean syncFloatData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate, Map dataMap,
			String bm) {
		boolean syncFlag = true;
		String selectSql = "SELECT BM,JZRQ,JZPZH  FROM DANGAN.MXXXB WHERE BM='" + bm + "' GROUP BY BM,JZRQ,JZPZH ";
		Map tempMap = cnfDbTran.getSelectSQLFieldMap(selectSql);
		if (tempMap != null && tempMap.size() > 0) {
			String id = dbTran.getSequence("S_BS_CW02_FLOAT");
			tempMap.put("ID", id);
			String insertSql = "INSERT INTO BS_CW02_FLOAT (ID,BM,JZRQ,JZPZH) VALUES ('{:ID}','{:BM}','{:JZRQ}','{:JZPZH}')";
			return dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tempMap));
		}
		return syncFlag;
	}

	@Override
	public boolean syncSheetGridData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate) {
		return true;
	}

	@Override
	public boolean isExistGridData(DBExecuteTranMgr dbTran, Map tmpMap) {
		String selectSql = "SELECT BM FROM BS_CW01_GRID WHERE BM='{:BM}' AND ACCVOUSEQNO = '{:ACCVOUSEQNO}'";
		boolean isExist = dbTran.isExistsData(BasicParamString.getParseString(selectSql, tmpMap));
		return isExist;
	}

	@Override
	public boolean isExistFloatData(DBExecuteTranMgr dbTran, Map tempMap) {
		String selectSql = "SELECT BM FROM BS_CW01_FLOAT WHERE BM='{:BM}' AND JZRQ='{:JZRQ}' ";
		boolean isExist = dbTran.isExistsData(BasicParamString.getParseString(selectSql, tempMap));
		return isExist;
	}

	@Override
	public boolean insertSheetGridData(DBExecuteTranMgr dbTran, Map tempMap) {
		String id = dbTran.getSequence("S_BS_CW01_GRID");
		tempMap.put("ID", id);
		String insertSql = "INSERT INTO BS_CW01_GRID (ID,BM,JZRQ,ZHAIYAO,KMBH,JFFSE,DFFSE,ACCVOUSEQNO) VALUES ('{:ID}','{:BM}','{:JZRQ}','{:ZHAIYAO}','{:KMBH}','{:JFFSE}','{:DFFSE}','{:ACCVOUSEQNO}')";
		return dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tempMap));
	}

	@Override
	public boolean insertSheetFloatData(DBExecuteTranMgr dbTran, Map tempMap) {
		String id = dbTran.getSequence("S_BS_CW01_FLOAT");
		tempMap.put("ID", id);
		String insertSql = "INSERT INTO BS_CW01_FLOAT (ID,BM,JZRQ,JZPZH,FJDJS,AGENTOP,CHKOP,INPUTOP) VALUES ('{:ID}','{:BM}','{:JZRQ}','{:JZPZH}','{:FJDJS}','{:AGENTOP}','{:CHKOP}','{:INPUTOP}')";
		return dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tempMap));
	}
}
