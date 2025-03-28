package storeMgr;

import UserMgr.OracleUserMgrProcedure;
import basic.BasicHmacMd5;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.axiom.om.util.Base64;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class resetPwdAction implements AjaxJsonInterface {

    private String keyIvStr = "['1234123412ABCDEF','ABCDEF1234123412']";

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        String j_username = request.getParameter("j_username");
        String old_password = request.getParameter("old_password");
        String new_password = request.getParameter("new_password");
        String str8 = request.getRemoteHost();
        j_username = AESUtils.decrypt(j_username, this.keyIvStr).trim();
        old_password = AESUtils.decrypt(old_password, this.keyIvStr).trim();
        new_password = AESUtils.decrypt(new_password, this.keyIvStr).trim();
        boolean flag = false;
        String message = "";
        Map<Object, Object> resultMap = new HashMap<Object, Object>();
        int i = OracleUserMgrProcedure.LoginProcedure(j_username, old_password, str8);
        System.out.println(j_username);
        System.out.println(old_password);
        System.out.println(str8);
        System.out.println(i);
        System.out.println("——————————————————————————————————————————————————");

        if (i == 0) {
            if (CheckPasswordUtil.checkPasswordLength(new_password, "8", "12")) {
                if (CheckPasswordUtil.isSpecialChar(new_password)) {
                    if (CheckPasswordUtil.HasDigit(new_password)) {
                        flag = true;
                    } else {
                        message = "密码必须包含数字！";
                    }
                } else {
                    message = "密码必须包含特殊字符！";
                }
            } else {
                message = "密码长度必须大于8至12位";
            }
            if (flag) {
                flag = false;
                DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(resetPwdAction.class.getName());
                String userId = dbTranMgr.getFirstSQLFieldValue("SELECT ID FROM USERS WHERE NAME='" + j_username + "'");
                try {
                    new_password = BasicHmacMd5.HMAC_MD5(userId, new_password);
                    if (BasicStringUtil.isNotNullString(new_password)) {
                        if (dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE USERS SET PASSWORD='" + new_password + "' WHERE ID=" + userId)) {
                            flag = true;
                            message = "修改密码成功！";
                        } else {
                            message = "修改密码失败！";
                        }
                    } else {
                        message = "密码加密失败！";
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    message = "密码加密失败！";
                }
            }
        } else if (i == 1) {
            message = "该用户并不存在!";
        } else if (i == 2) {
            message = "该用户已经锁定!";
        } else if (i == 3) {
            message = "该用户已过期!";
        } else if (i == 4) {
            message = "该用户密码输入不正确!";
        } else if (i == 5) {
            message = "该用户已注销!";
        } else {
            message = "用户名和密码输入不正确!";
        }
        resultMap.put("flag", Boolean.valueOf(flag));
        resultMap.put("msg", message);
        actionItem.setAjaxReturnMap(resultMap);
        return true;
    }

    public static String decrypt(String data) {
        try {

            String key;

            String iv ;
            key = ("1234123412ABCDEF");
            iv =("ABCDEF1234123412");
            byte[] encrypted1 = Base64.decode(data);

            Cipher cipher = Cipher.getInstance("AES/CBC/NOPadding");
            SecretKeySpec keyspec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());

            cipher.init(Cipher.DECRYPT_MODE, keyspec, ivspec);
            byte[] original = cipher.doFinal(encrypted1);
            String originalString = new String(original);
            return originalString;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
