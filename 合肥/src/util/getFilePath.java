package util;

import basic.BasicFileUtil;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;

public class getFilePath {

    public static void main(String[] args) {

    }

    public String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName)
    {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
//这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
//这个再拼上文件名，就是完整路径。
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath,fileName);
        return ajxxJnxxPath;
    }
}
