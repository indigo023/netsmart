package util;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import systemconfig.systemConfigMgr;

import java.io.RandomAccessFile;

public class WriteErrorLogUtil {
    public static synchronized boolean writeErrLog(String strClassName, String strFunName, String strMsg, String strLogDir, String strFile) {
        boolean bRet = false;
        String tempString = null;
        String strPath = null;
        String strParDir = "WEB-INF";
        try {
            if (BasicStringUtil.isNotNullString(strClassName, strFunName, strMsg)) {
                strPath = systemConfigMgr.getSystemRunPath();
                if (!BasicFileUtil.isExistFolder(strPath))
                    strPath = BasicFileUtil.removeLastSplit(System.getProperty("java.home"));
                if (BasicStringUtil.isNotNullString(strPath) && BasicFileUtil.makeDirectory(BasicFileUtil.getMakeFilePath(strPath, strParDir, strLogDir))) {
                    RandomAccessFile kk = new RandomAccessFile(BasicFileUtil.getMakeFilePath(strPath, strParDir, strLogDir, String.valueOf(BasicDateUtil.getCurrentDateString()) + "-" + strFile), "rw");
                    kk.seek(kk.length());
                    tempString = String.valueOf(BasicDateUtil.getCurrentDateTimeString()) + "\t";
                    tempString = String.valueOf(tempString) + strClassName + "\t";
                    tempString = String.valueOf(tempString) + strFunName + "\t";
                    tempString = String.valueOf(tempString) + strMsg + "\r\n";
                    kk.writeBytes(BasicStringUtil.GBK2ISO(tempString));
                    kk.close();
                }
            }
        } catch (Exception exception) {}
        return bRet;
    }

    public static synchronized boolean writeErrLog(String strClassName, String strFunName, String strMsg) {
        boolean bRet = false;
        String tempString = null;
        String strPath = null;
        String strParDir = "WEB-INF";
        String strLogDir = "jngjj";
        String strFile = "updateSFZ.txt";
        try {
            if (BasicStringUtil.isNotNullString(strClassName, strFunName, strMsg)) {
                strPath = systemConfigMgr.getSystemRunPath();
                if (!BasicFileUtil.isExistFolder(strPath))
                    strPath = BasicFileUtil.removeLastSplit(System.getProperty("java.home"));
                if (BasicStringUtil.isNotNullString(strPath) && BasicFileUtil.makeDirectory(BasicFileUtil.getMakeFilePath(strPath, strParDir, strLogDir))) {
                    RandomAccessFile kk = new RandomAccessFile(BasicFileUtil.getMakeFilePath(strPath, strParDir, strLogDir, String.valueOf(BasicDateUtil.getCurrentDateString()) + "-" + strFile), "rw");
                    kk.seek(kk.length());
                    tempString = String.valueOf(BasicDateUtil.getCurrentDateTimeString()) + "\t";
                    tempString = String.valueOf(tempString) + strClassName + "\t";
                    tempString = String.valueOf(tempString) + strFunName + "\t";
                    tempString = String.valueOf(tempString) + strMsg + "\r\n";
                    kk.writeBytes(BasicStringUtil.GBK2ISO(tempString));
                    kk.close();
                }
            }
        } catch (Exception exception) {}
        return bRet;
    }
}
