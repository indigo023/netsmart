//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package storeMgr.boxinfo;

import basic.BasicClass;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;

import java.util.Map;
import java.util.TreeMap;

public class stackBoxDbTranUtil extends BasicClass {
    private DBExecuteTranInterface _$1 = null;

    public stackBoxDbTranUtil(DBExecuteTranInterface var1) {
        this.actionMessage("文档盒操作成功!");
        if (var1 != null) {
            this._$1 = var1;
        } else {
            this._$1 = new DBExecuteTranMgr("storeMgr.boxinfo.stackBoxDbTranUtil");
        }
    }


    private String _$1(String var1) {
        String var2 = "SELECT PARENT_ID FROM BASIC_ROOM_INFO WHERE ID=" + var1;
        return this._$1.getSelectSQLFieldValue(var2, "PARENT_ID");
    }


    private String _$1(String var1, String var2) {
        String var3 = "SELECT ID FROM BASIC_ROOM_INFO WHERE LEVELS=2 and ROOM_FLAG=1 and STACK_FLAG=0 and MINBOX_TYPE='" + var2 + "' and BRANCH_CODE='" + var1 + "' ORDER BY ITEM_ORDER,ID";
        return this._$1.getSelectSQLFieldValue(var3, "ID");
    }


    private boolean _$1(roomStackField var1) {
        boolean var2 = false;
        if (var1 != null) {
            TreeMap var3;
            (var3 = new TreeMap()).put("STACK_ID", var1.stackId);
            var3.put("STACK_BACK", var1.stackBack);
            var3.put("STACK_ROW", var1.stackRow);
            var3.put("STACK_COL", var1.stackCol);
            var3.put("STACK_BOX", var1.stackBox);
            var3.put("BOX_PLACE", var1.stackBoxPlace);
            String var4 = "UPDATE BASIC_ROOM_STACKINFO SET BOX_PLACE=BOX_PLACE+1 where ROOM_ID={:STACK_ID} and STACK_BACK={:STACK_BACK} and STACK_ROW={:STACK_ROW} and STACK_COL={:STACK_COL}";
            String var5 = "SELECT STACK_BOX - BOX_PLACE LEAVE_BOX FROM BASIC_ROOM_STACKINFO where STACK_BOX - BOX_PLACE>0 and ROOM_ID={:STACK_ID} and STACK_BACK={:STACK_BACK} and STACK_ROW={:STACK_ROW} and STACK_COL={:STACK_COL}";
            String var6 = "UPDATE BASIC_ROOM_STACKINFO SET STACK_FLAG=1 where ROOM_ID={:STACK_ID} and STACK_BACK={:STACK_BACK} and STACK_ROW={:STACK_ROW} and STACK_COL={:STACK_COL}";
            String var7 = "SELECT ROOM_ID FROM BASIC_ROOM_STACKINFO where ROOM_ID={:STACK_ID} and STACK_FLAG=0";
            String var8 = "UPDATE BASIC_ROOM_INFO SET STACK_FLAG=1 where ID={:STACK_ID}";
            if (this._$1.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(var4, var3))) {
                if (!this._$1.isExistsData(BasicParamString.getParseString(var5, var3))) {
                    if (this._$1.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(var6, var3))) {
                        if (!this._$1.isExistsData(BasicParamString.getParseString(var7, var3))) {
                            if (this._$1.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(var8, var3))) {
                                var2 = true;
                            } else {
                                var2 = false;
                                this.actionMessage("更新档案架【" + (String)var3.get("STACK_ID") + "】的架满状态失败!");
                            }
                        } else {
                            var2 = true;
                        }
                    } else {
                        var2 = false;
                        this.actionMessage("更新档案架【" + (String)var3.get("STACK_ID") + "-" + (String)var3.get("STACK_ROW") + "-" + (String)var3.get("STACK_COL") + "】的格满状态失败!");
                    }
                } else {
                    var2 = true;
                }
            }
        }

        if (var2) {
            var1.setStackBoxPlace(String.valueOf(BasicNumberUtil.getNumber(var1.stackBoxPlace) + 1));
        }

        return var2;
    }

    private roomStackField _$2(String var1) {
        String var2 = "SELECT ROOM_ID,STACK_BACK,STACK_ROW,STACK_COL,STACK_BOX,BOX_PLACE FROM BASIC_ROOM_STACKINFO WHERE STACK_FLAG=0 and ROOM_ID=" + var1 + " ORDER BY STACK_BACK,STACK_COL,STACK_ROW";
        roomStackField var3 = null;
        Map var4;
        if ((var4 = this._$1.getSelectSQLFieldMap(var2)) != null && !var4.isEmpty()) {
            (var3 = new roomStackField()).roomId = this._$1(var1);
            var3.stackId = (String)var4.get("ROOM_ID");
            var3.stackBack = (String)var4.get("STACK_BACK");
            var3.stackRow = (String)var4.get("STACK_ROW");
            var3.stackCol = (String)var4.get("STACK_COL");
            var3.stackBox = (String)var4.get("STACK_BOX");
            var3.stackBoxPlace = (String)var4.get("BOX_PLACE");
        } else {
            this.actionMessage("获取档案架存取位置失败!");
        }

        return var3;
    }

    public roomStackField getBoxStackInfo(String var1, String var2) {
        roomStackField var3 = null;
        String var4;
        if (!BasicUtil.isNullString(var4 = this._$1(var1, var2))) {
            var3 = this._$2(var4);
            if (!this._$1(var3)) {
                var3 = null;
            }
        } else {
            this.actionMessage("获取档案室存取位置失败(没有找到类型空文档架)!");
        }

        return var3;
    }

    public String getClassName() {
        return "storeMgr.boxinfo.stackBoxDbTranUtil";
    }
}
