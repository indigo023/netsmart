import basic.BasicDateUtil;
import database.DBExecuteTranMgr;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.TreeMap;

@Controller
@RequestMapping({"/netsmart/hx"})
public class Pt {
    @RequestMapping(value = {"/xx"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public static String hx(HttpServletRequest request) {
        System.out.println("进入数据加密测试---");
        System.out.println(request.getQueryString());
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr();
        return String.valueOf(dbExecuteTranMgr.getFirstSQLFieldValue("select sysdate from dual"));
    }


    public static void main(String[] args) {
        Map<String, String> guidangMap = new TreeMap<>();

        String a="{\n" +
                "  \"code\": \"200\",\n" +
                "  \"data\": {\n" +
                "    \"xxghList\": [\n" +
                "      {\n" +
                "        \"xxghsjbh\": \"20230101TQGL1120230101137004421\",\n" +
                "        \"xxghsjlxdm\": \"DA_002\",\n" +
                "        \"xxghsjlxmc\": \"长三角购房申请信息\",\n" +
                "        \"info\": \"{\\n    \\\"applyId\\\": \\\"4dbc3487-adb5-4e6d-8a6e-330b8dba5488\\\",\\n    \\\"invoiceInfo\\\":\\n    [\\n        {\\n            \\\"invoiceCheckResult\\\": \\\"1\\\",\\n            \\\"invoiceAmount\\\": 135000,\\n            \\\"invoiceDate\\\": \\\"2024-07-23\\\",\\n            \\\"invoiceCode\\\": \\\"032002200805\\\",\\n            \\\"invoiceNum\\\": \\\"01724137\\\"\\n        }\\n    ],\\n    \\\"personList\\\":\\n    [\\n        {\\n            \\\"depositProvinceCode\\\": \\\"310000\\\",\\n            \\\"spouseIdentityType\\\": \\\"\\\",\\n            \\\"depositProvinceName\\\": \\\"上海市\\\",\\n            \\\"isPropertyOwner\\\": \\\"1\\\",\\n            \\\"depositName\\\": \\\"上海市公积金管理中心\\\",\\n            \\\"extractAccount\\\": \\\"6217850800016684704\\\",\\n            \\\"spouseIdentityNo\\\": \\\"\\\",\\n            \\\"identityNo\\\": \\\"320981198105094970\\\",\\n            \\\"accountStatus\\\": \\\"\\\",\\n            \\\"extractBankName\\\": \\\"中国银行\\\",\\n            \\\"isExtract\\\": \\\"1\\\",\\n            \\\"householdRegisterName\\\": \\\"常州市\\\",\\n            \\\"identityType\\\": \\\"111\\\",\\n            \\\"phone\\\": \\\"13370075910\\\",\\n            \\\"depositCode\\\": \\\"310000000000000\\\",\\n            \\\"marriage\\\": \\\"10\\\",\\n            \\\"householdRegisterCode\\\": \\\"320400\\\",\\n            \\\"providentFundAccountList\\\":\\n            [\\n                {\\n                    \\\"providentFundAccount\\\": \\\"140332601205\\\",\\n                    \\\"extractPwd\\\": \\\"\\\",\\n                    \\\"extractAmount\\\": 25000.0\\n                },\\n                {\\n                    \\\"providentFundAccount\\\": \\\"209140332602\\\",\\n                    \\\"extractPwd\\\": \\\"\\\",\\n                    \\\"extractAmount\\\": 110000.0\\n                }\\n            ],\\n            \\\"name\\\": \\\"王政\\\",\\n            \\\"spouseName\\\": \\\"\\\",\\n            \\\"relationship\\\": \\\"1\\\",\\n            \\\"extractBankCode\\\": \\\"104100000004\\\"\\n        }\\n    ],\\n    \\\"contractInfo\\\":\\n    {\\n        \\\"housingPrice\\\": 135000.0,\\n        \\\"onlineContractDate\\\": \\\"2024-07-23\\\",\\n        \\\"buyerInfo\\\":\\n        [\\n            {\\n                \\\"identityNo\\\": \\\"320981198105094970\\\",\\n                \\\"name\\\": \\\"王政\\\"\\n            }\\n        ],\\n        \\\"address\\\": \\\"丁蜀镇潘家居委扇子港第二幢319室\\\",\\n        \\\"contractType\\\": \\\"2\\\",\\n        \\\"downPayment\\\": 0.0,\\n        \\\"housingUse\\\": \\\"住宅\\\",\\n        \\\"contractNum\\\": \\\"FC202407231006\\\",\\n        \\\"sellerInfo\\\":\\n        [\\n            {\\n                \\\"identityNo\\\": \\\"320204196508010313\\\",\\n                \\\"name\\\": \\\"张建新\\\"\\n            }\\n        ]\\n    },\\n    \\\"houseInfo\\\":\\n    {\\n        \\\"amount\\\": 13.0,\\n        \\\"districtCode\\\": \\\"320282\\\",\\n        \\\"address\\\": \\\"丁蜀镇潘家居委扇子港第二幢319室\\\",\\n        \\\"propertyCertificateDate\\\": \\\"2024-07-23\\\",\\n        \\\"propertyOwner\\\":\\n        [\\n            {\\n                \\\"identityNo\\\": \\\"320981198105094970\\\",\\n                \\\"name\\\": \\\"王政\\\"\\n            }\\n        ],\\n        \\\"propertyUnitNum\\\": \\\"320282117041GB00082F00020319\\\",\\n        \\\"districtName\\\": \\\"宜兴市\\\",\\n        \\\"receivingNum\\\": \\\"\\\",\\n        \\\"provinceCode\\\": \\\"320000\\\",\\n        \\\"cityCode\\\": \\\"320200\\\",\\n        \\\"natureOfHousing\\\": \\\"市场化商品房\\\",\\n        \\\"houseType\\\": \\\"1\\\",\\n        \\\"housingUse\\\": \\\"住宅\\\",\\n        \\\"cityName\\\": \\\"无锡市\\\",\\n        \\\"propertyCertificateNum\\\": \\\"苏（2024）宜兴市不动产权第0037162号\\\",\\n        \\\"builddingArea\\\": \\\"18.31\\\",\\n        \\\"provinceName\\\": \\\"江苏省\\\",\\n        \\\"coownershipsituation\\\": \\\"单独所有\\\"\\n    },\\n    \\\"csjApplyNo\\\": \\\"CSJ002400000694542\\\",\\n    \\\"forwardDepositName\\\": \\\"上海市公积金管理中心\\\",\\n    \\\"callerName\\\": \\\"大数据中心\\\",\\n    \\\"forwardDepositCode\\\": \\\"310000000000000\\\"\\n}\"\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  \"tag\": \"TQGL\",\n" +
                "  \"message\": \"成功\"\n" +
                "}";
        System.out.println(a);
        guidangMap.put("ID          ", "id");
        guidangMap.put("YWLSH          ", "dataDTO.getId()");
        guidangMap.put("YWLXDM            ", "ywlxdm");
        guidangMap.put(" ", "123");
        guidangMap.put("  ", "123");
        System.out.println("guidangMap = " + guidangMap);


        System.out.println("guidangMap.get(\"ID\") = " + guidangMap.get("ID"));

        System.out.println( BasicDateUtil.getCurrentDateString());

    }
}
