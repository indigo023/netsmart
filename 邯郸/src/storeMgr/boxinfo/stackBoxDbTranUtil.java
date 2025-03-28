package storeMgr.boxinfo;

import basic.BasicClass;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;

import java.util.Map;
import java.util.TreeMap;

public class stackBoxDbTranUtil extends BasicClass
{
  private DBExecuteTranInterface _$1;

  public stackBoxDbTranUtil(DBExecuteTranInterface paramDBExecuteTranInterface)
  {
    this._$1 = null;

    actionMessage("�ĵ��в����ɹ�!");

    if (paramDBExecuteTranInterface != null)
    {
      this._$1 = paramDBExecuteTranInterface;

      return;
    }

    this._$1 = new DBExecuteTranMgr("storeMgr.boxinfo.stackBoxDbTranUtil");
  }

  private String _$1(String paramString)
  {
    String str = "SELECT PARENT_ID FROM BASIC_ROOM_INFO WHERE ID=" + paramString;
    return this._$1.getSelectSQLFieldValue(str, "PARENT_ID");
  }

  private String _$1(String paramString1, String paramString2)
  {
    String str = "SELECT ID FROM BASIC_ROOM_INFO WHERE LEVELS=2 and ROOM_FLAG=1 and STACK_FLAG=0 and DOC_TYPE='" + paramString2 + "' and BRANCH_CODE='" + paramString1 + "' ORDER BY ITEM_ORDER,ID";
    return this._$1.getSelectSQLFieldValue(str, "ID");
  }

  private boolean _$1(roomStackField paramroomStackField)
  {
    int i = 0;

    if (paramroomStackField != null)
    {
      TreeMap localTreeMap;
      (
        localTreeMap = new TreeMap())
        .put("STACK_ID", paramroomStackField.stackId);
      localTreeMap.put("STACK_BACK", paramroomStackField.stackBack);
      localTreeMap.put("STACK_ROW", paramroomStackField.stackRow);
      localTreeMap.put("STACK_COL", paramroomStackField.stackCol);
      localTreeMap.put("STACK_BOX", paramroomStackField.stackBox);
      localTreeMap.put("BOX_PLACE", paramroomStackField.stackBoxPlace);

      String str1 = "UPDATE BASIC_ROOM_STACKINFO SET BOX_PLACE=BOX_PLACE+1 where ROOM_ID={:STACK_ID} and STACK_BACK={:STACK_BACK} and STACK_ROW={:STACK_ROW} and STACK_COL={:STACK_COL}";
      String str2 = "SELECT STACK_BOX - BOX_PLACE LEAVE_BOX FROM BASIC_ROOM_STACKINFO where STACK_BOX - BOX_PLACE>0 and ROOM_ID={:STACK_ID} and STACK_BACK={:STACK_BACK} and STACK_ROW={:STACK_ROW} and STACK_COL={:STACK_COL}";
      String str3 = "UPDATE BASIC_ROOM_STACKINFO SET STACK_FLAG=1 where ROOM_ID={:STACK_ID} and STACK_BACK={:STACK_BACK} and STACK_ROW={:STACK_ROW} and STACK_COL={:STACK_COL}";
      String str4 = "SELECT ROOM_ID FROM BASIC_ROOM_STACKINFO where ROOM_ID={:STACK_ID} and STACK_FLAG=0";
      String str5 = "UPDATE BASIC_ROOM_INFO SET STACK_FLAG=1 where ID={:STACK_ID}";

      if (this._$1.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(str1, localTreeMap)))
      {
        if (!this._$1.isExistsData(BasicParamString.getParseString(str2, localTreeMap)))
        {
          if (this._$1.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(str3, localTreeMap)))
          {
            if (!this._$1.isExistsData(BasicParamString.getParseString(str4, localTreeMap)))
            {
              if (this._$1.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(str5, localTreeMap)))
              {
                i = 1;
              }
              else
              {
                i = 0;
                actionMessage("���µ����ܡ�" + (String)localTreeMap.get("STACK_ID") + "���ļ���״̬ʧ��!");
              }
            }
            else
            {
              i = 1;
            }
          }
          else
          {
            i = 0;
            actionMessage("���µ����ܡ�" + (String)localTreeMap.get("STACK_ID") + "-" + (String)localTreeMap.get("STACK_ROW") + "-" + (String)localTreeMap.get("STACK_COL") + "���ĸ���״̬ʧ��!");
          }
        }
        else
        {
          i = 1;
        }
      }
    }

    if (i != 0)
    {
      paramroomStackField.setStackBoxPlace(String.valueOf(BasicNumberUtil.getNumber(paramroomStackField.stackBoxPlace) + 1));
    }

    return true;
  }

  private roomStackField _$2(String paramString)
  {
	 System.out.println("paramString===="+paramString);
    String str = "SELECT ROOM_ID,STACK_BACK,STACK_ROW,STACK_COL,STACK_BOX,BOX_PLACE FROM BASIC_ROOM_STACKINFO WHERE STACK_FLAG=0 and ROOM_ID=" + paramString + " ORDER BY STACK_BACK,STACK_COL,STACK_ROW";

    System.out.println("str====:"+str);
    roomStackField localroomStackField = null;
    Map localMap;
    if (((
      localMap = this._$1.getSelectSQLFieldMap(str)) != null) && 
      (!localMap.isEmpty()))
    {
      (
        localroomStackField = new roomStackField()).roomId = 
        _$1(paramString);
      localroomStackField.stackId = ((String)localMap.get("ROOM_ID"));
      localroomStackField.stackBack = ((String)localMap.get("STACK_BACK"));
      localroomStackField.stackRow = ((String)localMap.get("STACK_ROW"));
      localroomStackField.stackCol = ((String)localMap.get("STACK_COL"));
      localroomStackField.stackBox = ((String)localMap.get("STACK_BOX"));
      localroomStackField.stackBoxPlace = ((String)localMap.get("BOX_PLACE"));
    }
    else {
      actionMessage("��ȡ�����ܴ�ȡλ��ʧ��!");
    }
    return localroomStackField;
  }

  public roomStackField getBoxStackInfo(String paramString1, String paramString2)
  {
	  System.out.println("paramString1====:"+paramString1+"=====paramString2:"+paramString2);
	
    roomStackField localroomStackField = null;
    String str;
    if (!BasicUtil.isNullString(str = _$1(paramString1, paramString2)))
    {
      localroomStackField = _$2(str);

      if (!_$1(localroomStackField))
      {
        localroomStackField = null;
      }
    }
    else
    {
      actionMessage("��ȡ�����Ҵ�ȡλ��ʧ��(û���ҵ����Ϳ��ĵ���)!");
    }

    return localroomStackField;
  }

  public String getClassName()
  {
    return "storeMgr.boxinfo.stackBoxDbTranUtil";
  }
}