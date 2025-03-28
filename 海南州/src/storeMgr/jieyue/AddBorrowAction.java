package storeMgr.jieyue;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.*;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import storeMgr.util.GetBusiUtil;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.*;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

public class AddBorrowAction extends Action {
    private String borrowCode;

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest req, HttpServletResponse res) throws Exception {
        Map<Object, Object> reqMap = new HashMap<Object, Object>();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        req.setCharacterEncoding("GBK");
        this.borrowCode = req.getParameter("borrowCode");
        String branchCode = req.getParameter("branchcode");
        String userName = req.getParameter("username");
        String mode = req.getParameter("mode");
        String flag = req.getParameter("flag");
        String completeFlag = req.getParameter("completeFlag");
        String ajType = req.getParameter("myadvanceAJ_TYPE");
        if ("download".equals(mode)) {
            String fileId = req.getParameter("fileId");
            if (downloadFileFunc(fileId, req, res)) {
                System.out.println("下载成功");
            } else {
                System.out.println("下载失败");
            }
        } else if ("update".equals(mode)) {
            System.out.println("保存借阅表单");
            if (updateBorrowWkbl(dbTran, req, res, completeFlag)) {
                String path = "";
                if ("0".equals(completeFlag)) {
                    System.out.println("借阅单未完成，跳转到明细");
                    path = "/RSMemoryAction.do?action=EmptyPageAction&lockfinddata=true&queryincludefile=advanceform/advancersmemorydefinequery.jsp&rsmemoryname=ChooseAJ&userAddOtherName=queryincludefile,BORROW_CODE,AJ_TYPE&VIEW_FLAG=0&BORROW_CODE=" + this.borrowCode + "&AJ_TYPE=" + ajType;
                } else if ("1".equals(completeFlag)) {
                    String selSql1 = "SELECT * FROM BORROW_LINK_AJ WHERE BORROW_CODE ='" + this.borrowCode + "'";
                    String selSql2 = "SELECT * FROM BORROW_FILE_LINK WHERE BORROW_CODE ='" + this.borrowCode + "'";
                    if (DBExecuteMgr.getRowCount(selSql1) <= 0 && DBExecuteMgr.getRowCount(selSql2) <= 0) {
                        System.out.println("请至少上传一份附件或添加一份明细");
                        String upSql = "UPDATE BORROW_DOC_INFO SET BORROW_STATE = 0 WHERE BORROW_CODE ='" + this.borrowCode + "'";
                        DBExecuteMgr.ExecuteUpdateOnlyoneSQL(upSql);
                        path = "/index_RSMemoryShowServlet.jsp?includefile=/jieyue/borrowSecond.jsp&flag=edit&errorMsg=noFile&VIEW_FLAG=1&borrowCode=" + this.borrowCode + "&branchcode=" + branchCode + "&user=" + userName;
                    } else {
                        System.out.println("借阅单已完成，跳转到借阅单主表");
                        path = "/RSMemoryAction.do?action=FindExecAction&rsmemoryname=BORROW_DOC_INFO&VIEW_FLAG=2&userAddOtherName=BORROW_CODE,queryincludefile&queryincludefile=advanceform/advancersmemorydefinequery.jsp&BORROW_CODE=" + this.borrowCode;
                    }
                } else if ("2".equals(completeFlag)) {
                    System.out.println("借阅单未完成，点击查看明细跳转到明细");
                    String borrowState = DBExecuteMgr.getFirstSQLFieldValue("SELECT BORROW_STATE FROM BORROW_DOC_INFO WHERE BORROW_CODE='" + this.borrowCode + "'");
                    path = "/RSMemoryAction.do?action=FindExecAction&lockfinddata=true&queryincludefile=advanceform/advancersmemorydefinequery.jsp&rsmemoryname=BORROW_LINK_AJ&BORROW_STATE=" + borrowState + "&userAddOtherName=queryincludefile,flag,BORROW_STATE,BORROW_CODE&BORROW_CODE=" + this.borrowCode + "&flag=" + flag;
                }
                System.out.println(path);
                res.sendRedirect(path);
            }
        } else if ("view".equals(mode)) {
            String path = "/index_RSMemoryShowServlet.jsp?includefile=/jieyue/borrowSecond.jsp&flag=view&VIEW_FLAG=1&borrowCode=" + this.borrowCode + "&branchcode=" + branchCode + "&user=" + userName;
            System.out.println(path);
            res.sendRedirect(path);
        } else if ("back".equals(mode)) {
            String path = "/index_RSMemoryShowServlet.jsp?includefile=/jieyue/borrowSecond.jsp&flag=edit&VIEW_FLAG=1&borrowCode=" + this.borrowCode + "&branchcode=" + branchCode + "&user=" + userName;
            System.out.println(path);
            res.sendRedirect(path);
        } else if ("insert".equals(mode)) {
            System.out.println("新建借阅表单");
            if (insertBorrowWkbl(dbTran, req, res, reqMap, branchCode)) {
                String path = "/index_RSMemoryShowServlet.jsp?includefile=/jieyue/borrowSecond.jsp&flag=edit&borrowCode=" + this.borrowCode + "&branchcode=" + branchCode + "&user=" + userName;
                System.out.println(path);
                res.sendRedirect(path);
            } else {
                System.out.println("新建借阅单号失败");
            }
        }
        return null;
    }

    private boolean downloadFileFunc(String fileId, HttpServletRequest req, HttpServletResponse res) {
        boolean bRet = false;
        System.out.println("进入下载模式");
        String path = DBExecuteMgr.getFirstSQLFieldValue("SELECT SERVER_FILE_PATH FROM BORROW_FILE_LINK WHERE BORROW_CODE = '" + this.borrowCode + "' AND FILE_ID = '" + fileId + "'");
        String fileName = DBExecuteMgr.getFirstSQLFieldValue("SELECT FILE_NAME FROM BORROW_FILE_LINK WHERE BORROW_CODE = '" + this.borrowCode + "' AND FILE_ID = '" + fileId + "'");
        System.out.println(fileName);
        try {
            InputStream in = new FileInputStream(path);
            ByteArrayOutputStream outStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len = -1;
            while ((len = in.read(buffer)) != -1)
                outStream.write(buffer, 0, len);
            outStream.close();
            in.close();
            byte[] data = outStream.toByteArray();
            res.setContentType(req.getSession().getServletContext().getMimeType(fileName));
            res.setHeader("Content-Disposition", "attachment;fileName=" + URLEncoder.encode(fileName, "UTF-8"));
            res.setHeader("Content-Length", String.valueOf(data.length));
            BufferedOutputStream outputStream = new BufferedOutputStream((OutputStream)res.getOutputStream());
            outputStream.write(data);
            outputStream.flush();
            outputStream.close();
            bRet = true;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bRet;
    }

    private boolean updateBorrowWkbl(DBExecuteTranMgr dbTran, HttpServletRequest req, HttpServletResponse res, String completeFlag) {
        boolean bRet = false;
        this.borrowCode = req.getParameter("borrowCode");
        String dafs = req.getParameter("dafs");
        String cateType = req.getParameter("cateType");
        String borrowtype = req.getParameter("borrowtype");
        String ajType = req.getParameter("myadvanceAJ_TYPE");
        String mudi = req.getParameter("mudi");
        String juanshu = req.getParameter("juanshu");
        String yeshu = req.getParameter("yeshu");
        String sysx = req.getParameter("sysx");
        String shjz = req.getParameter("shjz");
        String jjjz = req.getParameter("jjjz");
        String jyyt = req.getParameter("jyyt");
        String desc = req.getParameter("desc");
        String readContent = req.getParameter("readContent");
        readContent = getReplaceStr(readContent);
        System.out.println("shjz:" + shjz + "   jjjz:" + jjjz + "   jyyt:" + jyyt);
        jyyt = getReplaceStr(jyyt);
        desc = getReplaceStr(desc);
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("BORROW_DOC_INFO", "BORROW_CODE");
        dbField.addUpdateField(new DbField("DA_TYPE", dafs));
        dbField.addUpdateField(new DbField("BORROW_WAY", borrowtype));
        dbField.addUpdateField(new DbField("AJ_TYPE", ajType));
        dbField.addUpdateField(new DbField("MUDI", mudi));
        dbField.addUpdateField(new DbField("CATEGORY_ID", cateType));
        dbField.addUpdateField(new DbField("BORROW_TIME", sysx));
        dbField.addUpdateField(new DbField("SHJZ", shjz));
        dbField.addUpdateField(new DbField("JJJZ", jjjz));
        dbField.addInsertField(new DbField("YESHU", yeshu));
        dbField.addInsertField(new DbField("JUANSHU", juanshu));
        dbField.addUpdateField(new DbField("BORROW_USE", jyyt));
        dbField.addUpdateField(new DbField("BORROW_DESC", desc));
        if ("1".equals(completeFlag))
            dbField.addUpdateField(new DbField("BORROW_STATE", "5", "NUMBER"));
        dbField.addUpdateField(new DbField("READCONTENT", readContent));
        dbField.addWhereField(new DbField("BORROW_CODE", this.borrowCode));
        System.out.println("++++---------------------" + dbField.getUpdateSql());
        if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getUpdateSql()))
            bRet = true;
        return bRet;
    }

    private boolean insertBorrowWkbl(DBExecuteTranMgr dbTran, HttpServletRequest req, HttpServletResponse res, Map reqMap, String branchCode) {
        boolean bRet = false;
        if (GetBusiUtil.getBorrowCode((DBExecuteTranInterface)dbTran, reqMap, branchCode)) {
            this.borrowCode = (String)reqMap.get("BORROW_CODE");
            System.out.println("进入addBorrowAction");
            HttpSession session = req.getSession(false);
            String userCode = (String)session.getAttribute("SessionUserCode");
            String dafs = req.getParameter("dafs");
            String borrowtype = req.getParameter("borrowtype");
            String ajType = req.getParameter("myadvanceAJ_TYPE");
            String mudi = req.getParameter("mudi");
            String sysx = req.getParameter("sysx");
            String shjz = req.getParameter("shjz");
            String jjjz = req.getParameter("jjjz");
            String jyyt = req.getParameter("jyyt");
            String desc = req.getParameter("desc");
            System.out.println("desc:" + desc);
            String readContent = req.getParameter("readContent");
            String centerBranch = systemConfigMgr.getConfigString("rootBranch");
            if (BasicStringUtil.isNullString(centerBranch))
                centerBranch = "000100";
            int isCenter = centerBranch.equals(branchCode) ? 0 : 1;
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("BORROW_DOC_INFO");
            dbField.addInsertField(new DbField("BORROW_CODE", this.borrowCode));
            dbField.addInsertField(new DbField("BORROW_MAN", userCode));
            dbField.addInsertField(new DbField("BORROW_BRANCH", branchCode));
            dbField.addInsertField(new DbField("BORROW_CREATE_TIME", BasicDateUtil.getCurrentDateString()));
            dbField.addInsertField(new DbField("DA_TYPE", dafs));
            dbField.addInsertField(new DbField("BORROW_WAY", borrowtype));
            dbField.addInsertField(new DbField("AJ_TYPE", ajType));
            dbField.addInsertField(new DbField("MUDI", mudi));
            dbField.addInsertField(new DbField("BORROW_TIME", sysx));
            dbField.addInsertField(new DbField("SHJZ", shjz));
            dbField.addInsertField(new DbField("JJJZ", jjjz));
            dbField.addInsertField(new DbField("BORROW_USE", jyyt));
            dbField.addInsertField(new DbField("BORROW_DESC", desc));
            dbField.addInsertField(new DbField("BORROW_STATE", "0", "NUMBER"));
            dbField.addInsertField(new DbField("READCONTENT", readContent));
            dbField.addInsertField(new DbField("ISCENTER", String.valueOf(isCenter), "NUMBER"));
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
            System.out.println("插入完毕");
        } else {
            System.out.println("获取借阅单号失败");
        }
        return bRet;
    }

    public String getReplaceStr(String str) {
        if (!BasicStringUtil.isNullString(str))
            if (str.indexOf("br_") != -1)
                return str.replaceAll("br_", "\r\n");
        return str;
    }
}
