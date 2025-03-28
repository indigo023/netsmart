package storeMgr.docindex.jnxxdir;

import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import basic.BasicUtil;
import html.HtmlItemBuild;
import rsmemory.RSMemoryMgr;
import storeMgr.LoanMainAjxxName;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class docJnxxAdvanceBatchUtil {
    public static String getJnxxBatchBuildString(Map paramMap, String paramString) {
        StringBuffer stringBuffer = new StringBuffer();
        String str1 = null;
        String str2 = null;
        String str3 = null;
        String str4 = null;
        String str5 = null;
        String str6 = null;
        int i = 0;
        int j = 0;
        boolean bool = false;
        TreeMap treeMap1 = new TreeMap();
        TreeMap treeMap2 = new TreeMap();
        byte b1 = 1;
        Map map = null;
        byte b2 = 1;
        if (paramMap != null) {
            for (byte b = 1; b < paramMap.size(); b++) {
                bool = false;
                str1 = (String) (map = (Map)paramMap.get(String.valueOf(b))).get("JNXX_TITLE");
                str2 = (String) map.get("JNXX_NO");
                str3 = (String) map.get("JNXX_PAGES");
                str5 = (String) map.get("AJ_DESC");
                if ("1".equalsIgnoreCase(paramString))
                    if ((i = BasicNumberUtil.getNumber(str3)) > 0) {
                        j += i;
                        map.put("JNXX_PAGES", String.valueOf(j));
                    }
                if (BasicStringUtil.isNotNullString(str5) && !str5.equals(str6)) {
                    str6 = str5;
                    treeMap1.put(String.valueOf(b2++), treeMap2);
                    b1 = 1;
                    treeMap2 = new TreeMap();
                    bool = true;
                }
                treeMap2.put(String.valueOf(b1++), map);
            }
            treeMap1.put(String.valueOf(b2++), treeMap2);
        }
        if (treeMap1 != null) {
            String str7 = "<span class=jnxxdir><span title='{:JNXX_TITLE}' style='width:240;display:inline-block;white-space:nowrap;text-overflow:ellipsis;overflow:hidden;'><input checked id=check{:rownumber} type='checkbox' name='resource'  currvalue={:rownumber} value='{:JNXX_NO}' disabled>{:rownumber}.{:JNXX_TITLE}</span> <input type=text id=text{:rownumber} name='ID{:JNXX_NO}' currvalue={:rownumber} size=10 defval='{:DEFAULT_NUMBER}' value='{:JNXX_PAGES}' readonly></span>\r\n";
            String str8 = "<span class=jnxxdir><span title='{:JNXX_TITLE}' style='width:240;display:inline-block;white-space:nowrap;text-overflow:ellipsis;overflow:hidden;'><input checked id=check{:rownumber} type='checkbox' name='resource'  currvalue={:rownumber} value='{:JNXX_NO}'>{:rownumber}.{:JNXX_TITLE}</span> <input type=text id=text{:rownumber} name='ID{:JNXX_NO}' currvalue={:rownumber} size=10 defval='{:DEFAULT_NUMBER}' value='{:JNXX_PAGES}'></span>\r\n";
            String str9 = "<span class=jnxxdir><span title='{:JNXX_TITLE}' style='width:240;display:inline-block;white-space:nowrap;text-overflow:ellipsis;overflow:hidden;'><input id=check{:rownumber} type='checkbox' name='resource'  currvalue={:rownumber} value='{:JNXX_NO}'>{:rownumber}.{:JNXX_TITLE}</span> <input type=text id=text{:rownumber} name='ID{:JNXX_NO}' currvalue={:rownumber} size=10 defval='{:DEFAULT_NUMBER}' value='{:JNXX_PAGES}'></span>\r\n";
            byte b3 = 0;
            int k = 0;
            Map map1 = null;
            Map map2 = null;
            boolean bool1 = false;
            boolean bool2 = false;
            for (byte b4 = 1; b4 <= treeMap1.size(); b4++) {
                bool1 = ((map = (Map)treeMap1.get(String.valueOf(b4))).size() % 2 != 0) ? false : true;
                k = map.size() / 2 + (bool1 ? 0 : 1);
                for (byte b = 1; b <= k; b++) {
                    b3++;
                    str1 = (String) (map1 = (Map)map.get(String.valueOf(b))).get("JNXX_TITLE");
                    str2 = (String) map1.get("JNXX_NO");
                    str3 = (String) map1.get("JNXX_PAGES");
                    str4 = (String) map1.get("DEFAULT_NUMBER");
                    bool2 = BasicUtil.getBoolean((String) map1.get("IS_SHARE"));
                    str5 = (String) map1.get("AJ_DESC");
                    if (b == 1)
                        if (BasicStringUtil.isNotNullString(str5)) {
                            stringBuffer.append("<div CLASS='thmod jnxxtitle'  height='25' >\r\n ");
                            stringBuffer.append(HtmlItemBuild.imageBuild("/images/2sk02.gif", "18", "18"));
                            stringBuffer.append("<b>" + str5 + "</b>");
                            stringBuffer.append("</div>");
                        }
                    map1.put("TEXTID", String.valueOf(b3));
                    if (BasicNumberUtil.getNumber(str3) > 0) {
                        if (bool2) {
                            stringBuffer.append(BasicParamString.getParseString(str7, map1));
                        } else {
                            stringBuffer.append(BasicParamString.getParseString(str8, map1));
                        }
                    } else {
                        stringBuffer.append(BasicParamString.getParseString(str9, map1));
                    }
                    if (b != k || bool1) {
                        b3++;
                        str1 = (String) (map2 = (Map)map.get(String.valueOf(b + k))).get("JNXX_TITLE");
                        str2 = (String) map2.get("JNXX_NO");
                        str3 = (String) map2.get("JNXX_PAGES");
                        str4 = (String) map2.get("DEFAULT_NUMBER");
                        bool2 = BasicUtil.getBoolean((String) map2.get("IS_SHARE"));
                        str5 = (String) map2.get("AJ_DESC");
                        map2.put("TEXTID", String.valueOf(b3));
                        if (BasicNumberUtil.getNumber(str3) > 0) {
                            if (bool2) {
                                stringBuffer.append(BasicParamString.getParseString(str7, map2));
                            } else {
                                stringBuffer.append(BasicParamString.getParseString(str8, map2));
                            }
                        } else {
                            stringBuffer.append(BasicParamString.getParseString(str9, map2));
                        }
                        if (b != k)
                            stringBuffer.append("<br>");
                    }
                }
            }
        }
        return stringBuffer.toString();
    }

    public static String getJnxxBatchBuildString(HttpServletRequest paramHttpServletRequest, String paramString) {
        StringBuffer stringBuffer = new StringBuffer();
        String str1 = null;
        String str2 = null;
        String str3 = null;
        String str4 = null;
        String str5 = null;
        String str6 = null;
        int i = 0;
        int j = 0;
        HttpSession httpSession = paramHttpServletRequest.getSession();
        RSMemoryMgr rSMemoryMgr = null;
        if ((rSMemoryMgr = RSMemoryMgr.getRSMemoryMgrfromSession(httpSession, String.valueOf(LoanMainAjxxName.getLoanMainAjxxNameTrim()) + "_BATCH")) != null) {
            boolean bool = false;
            TreeMap treeMap1 = new TreeMap();
            TreeMap treeMap2 = new TreeMap();
            byte b1 = 1;
            Map map = rSMemoryMgr.getBatchQueryResultMap();
            Map map1 = null;
            byte b2 = 1;
            if (map != null) {
                for (byte b = 1; b < map.size(); b++) {
                    bool = false;
                    str1 = (String) (map1 = (Map)map.get(String.valueOf(b))).get("NAME");
                    str2 = (String) map1.get("ID");
                    str3 = (String) map1.get("JNXX_PAGES");
                    str5 = (String) map1.get("AJ_DESC");
                    if ("1".equalsIgnoreCase(paramString))
                        if ((i = BasicNumberUtil.getNumber(str3)) > 0) {
                            j += i;
                            map1.put("JNXX_PAGES", String.valueOf(j));
                        }
                    if (BasicStringUtil.isNotNullString(str5) && !str5.equals(str6)) {
                        str6 = str5;
                        treeMap1.put(String.valueOf(b2++), treeMap2);
                        b1 = 1;
                        treeMap2 = new TreeMap();
                        bool = true;
                    }
                    treeMap2.put(String.valueOf(b1++), map1);
                }
                treeMap1.put(String.valueOf(b2++), treeMap2);
            }
            if (treeMap1 != null) {
                String str7 = "<span class=jnxxdir><span title='{:NAME}' style='width:240;display:inline-block;white-space:nowrap;text-overflow:ellipsis;overflow:hidden;'><input checked id=check{:rownumber} type='checkbox' name='resource'  currvalue={:rownumber} value='{:ID}' disabled>{:ITEM_ORDER}.{:NAME}</span> <input type=text id=text{:rownumber} name='ID{:ID}' currvalue={:rownumber} size=10 defval='{:DEFAULT_NUMBER}' value='{:JNXX_PAGES}' readonly></span>\r\n";
                String str8 = "<span class=jnxxdir><span title='{:NAME}' style='width:240;display:inline-block;white-space:nowrap;text-overflow:ellipsis;overflow:hidden;'><input checked id=check{:rownumber} type='checkbox' name='resource'  currvalue={:rownumber} value='{:ID}'>{:ITEM_ORDER}.{:NAME}</span> <input type=text id=text{:rownumber} name='ID{:ID}' currvalue={:rownumber} size=10 defval='{:DEFAULT_NUMBER}' value='{:JNXX_PAGES}'></span>\r\n";
                String str9 = "<span class=jnxxdir><span title='{:NAME}' style='width:240;display:inline-block;white-space:nowrap;text-overflow:ellipsis;overflow:hidden;'><input id=check{:rownumber} type='checkbox' name='resource'  currvalue={:rownumber} value='{:ID}'>{:ITEM_ORDER}.{:NAME}</span> <input type=text id=text{:rownumber} name='ID{:ID}' currvalue={:rownumber} size=10 defval='{:DEFAULT_NUMBER}' value='{:JNXX_PAGES}'></span>\r\n";
                byte b3 = 0;
                int k = 0;
                Map map2 = null;
                Map map3 = null;
                boolean bool1 = false;
                boolean bool2 = false;
                for (byte b4 = 1; b4 <= treeMap1.size(); b4++) {
                    bool1 = ((map1 = (Map)treeMap1.get(String.valueOf(b4))).size() % 2 != 0) ? false : true;
                    k = map1.size() / 2 + (bool1 ? 0 : 1);
                    for (byte b = 1; b <= k; b++) {
                        b3++;
                        str1 = (String) (map2 = (Map)map1.get(String.valueOf(b))).get("NAME");
                        str2 = (String) map2.get("ID");
                        str3 = (String) map2.get("JNXX_PAGES");
                        str4 = (String) map2.get("DEFAULT_NUMBER");
                        bool2 = BasicUtil.getBoolean((String) map2.get("IS_SHARE"));
                        str5 = (String) map2.get("AJ_DESC");
                        if (b == 1)
                            if (BasicStringUtil.isNotNullString(str5)) {
                                stringBuffer.append("<div CLASS='thmod jnxxtitle'  height='25' >\r\n ");
                                stringBuffer.append(HtmlItemBuild.imageBuild("/images/2sk02.gif", "18", "18"));
                                stringBuffer.append("<b>" + str5 + "</b>");
                                stringBuffer.append("</div>");
                            }
                        map2.put("TEXTID", String.valueOf(b3));
                        if (BasicNumberUtil.getNumber(str3) > 0) {
                            if (bool2) {
                                stringBuffer.append(BasicParamString.getParseString(str7, map2));
                            } else {
                                stringBuffer.append(BasicParamString.getParseString(str8, map2));
                            }
                        } else {
                            stringBuffer.append(BasicParamString.getParseString(str9, map2));
                        }
                        if (b != k || bool1) {
                            b3++;
                            str1 = (String) (map3 = (Map)map1.get(String.valueOf(b + k))).get("NAME");
                            str2 = (String) map3.get("ID");
                            str3 = (String) map3.get("JNXX_PAGES");
                            str4 = (String) map3.get("DEFAULT_NUMBER");
                            bool2 = BasicUtil.getBoolean((String) map3.get("IS_SHARE"));
                            str5 = (String) map3.get("AJ_DESC");
                            map3.put("TEXTID", String.valueOf(b3));
                            if (BasicNumberUtil.getNumber(str3) > 0) {
                                if (bool2) {
                                    stringBuffer.append(BasicParamString.getParseString(str7, map3));
                                } else {
                                    stringBuffer.append(BasicParamString.getParseString(str8, map3));
                                }
                            } else {
                                stringBuffer.append(BasicParamString.getParseString(str9, map3));
                            }
                            if (b != k)
                                stringBuffer.append("<br>");
                        }
                    }
                }
            }
        }
        return stringBuffer.toString();
    }

    public static List getJnxxBatchBuildList(HttpServletRequest paramHttpServletRequest, String paramString) {
        ArrayList arrayList = new ArrayList();
        StringBuffer stringBuffer = new StringBuffer();
        String str1 = null;
        String str2 = null;
        String str3 = null;
        Object object = null;
        String str4 = null;
        String str5 = null;
        int i = 0;
        int j = 0;
        HttpSession httpSession = paramHttpServletRequest.getSession();
        RSMemoryMgr rSMemoryMgr = null;
        if ((rSMemoryMgr = RSMemoryMgr.getRSMemoryMgrfromSession(httpSession, String.valueOf(LoanMainAjxxName.getLoanMainAjxxNameTrim()) + "_BATCH")) != null) {
            boolean bool1 = false;
            TreeMap treeMap1 = new TreeMap();
            TreeMap treeMap2 = new TreeMap();
            boolean bool2 = true;
            Map map = rSMemoryMgr.getBatchQueryResultMap();
            Map map1 = null;
            byte b = 1;
            if (map != null)
                for (byte b1 = 1; b1 < map.size(); b1++) {
                    bool1 = false;
                    str1 = (String) (map1 = (Map)map.get(String.valueOf(b1))).get("NAME");
                    str2 = (String) map1.get("ID");
                    str3 = (String) map1.get("JNXX_PAGES");
                    str4 = (String) map1.get("AJ_DESC");
                    if ("1".equalsIgnoreCase(paramString))
                        if ((i = BasicNumberUtil.getNumber(str3)) > 0) {
                            j += i;
                            map1.put("JNXX_PAGES", String.valueOf(j));
                        }
                    if (BasicStringUtil.isNotNullString(str4) && !str4.equals(str5)) {
                        str5 = str4;
                        treeMap1.put(String.valueOf(b++), treeMap2);
                        bool2 = true;
                        bool1 = true;
                    }
                    arrayList.add(map1);
                }
        }
        return arrayList;
    }
}
