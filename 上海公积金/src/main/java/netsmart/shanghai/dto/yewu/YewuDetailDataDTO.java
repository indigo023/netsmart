package netsmart.shanghai.dto.yewu;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class YewuDetailDataDTO {
    @JsonProperty()
    private String ajtm;
    @JsonProperty()
    private String businessNo;
    @JsonProperty()
    private String czgyzh;
    @JsonProperty()
    private String blqd;
    @JsonProperty()
    private String dwmc;
    @JsonProperty()
    private String dwzh;
    @JsonProperty()
    private List<FileList> fileList;
    @JsonProperty()
    private String grxm;
    @JsonProperty()
    private String grzh;
    @JsonProperty()
    private String tqje;
    @JsonProperty()
    private String jcje;
    @JsonProperty()
    private String dkje;
    @JsonProperty()
    private String dkqx;
    @JsonProperty()
    private String xmmc;
    @JsonProperty()
    private String yhhbdm;
    @JsonProperty()
    private String dkzh;
    @JsonProperty()
    private String jklx;
    @JsonProperty()
    private String jkhtbh;
    @JsonProperty()
    private String swtyhmc;
    @JsonProperty()
    private String swtyhzhmc;
    @JsonProperty()
    private String ywbljgdm;
    //    @JsonProperty()
//    private String ywcsjgdm;
    @JsonProperty()
    private String ywlsh;
    @JsonProperty()
    private String ywlxdm;
    //    @JsonProperty()
//    private String zgbszt;
    @JsonProperty()
    private String zjhm;
    @JsonProperty()
    private String zjlx;
    @JsonProperty()
    private String sfbhgh;
    @JsonProperty()
    private String yxxtywbh;
    @JsonProperty()
    private Gdysj gdysj;
    @JsonProperty()
    private List<XxghList> xxghList;
    @JsonProperty()
    private List<GhList> ghList;


    @JsonProperty()
    private String accountNumber;
    @JsonProperty()
    private String channels;
    @JsonProperty()
    private String companyName;

    @JsonProperty()
    private String idCardNumber;
    @JsonProperty()
    private String idCardTypeId;
    @JsonProperty()
    private String monthPay;
    @JsonProperty()
    private String name;
    @JsonProperty()
    private String operatorId;
    @JsonProperty()
    private String siteId;
    @JsonProperty()
    private String ywrq;
    //20241129新增审核日期
    @JsonProperty()
    private String shrq;

    @Data
    public static class FileList {
        @JsonProperty()
        private int cjys;
        @JsonProperty()
        private String mlbh;
        @JsonProperty()
        private String mlmc;
        @JsonProperty()
        private int mlxh;
        @JsonProperty()
        private List<WjxxList> wjxxList;

        @Data
        public static class WjxxList {
            @JsonProperty()
            private long wjid;
            @JsonProperty()
            private String wjlj;
            @JsonProperty()
            private int wjxh;
            @JsonProperty()
            private int sfbs;

        }
    }

    @Data
    public static class Gdysj {

        @JsonProperty()
        private Gdsxjbxx gdsxjbxx;
        @JsonProperty()
        private List<LcxxList> lcxxList;

        @Data
        public static class Gdsxjbxx {
            @JsonProperty()
            private String itemType;

            @JsonProperty()
            private String itemCode;

            @JsonProperty()
            private String applyNumber;

            @JsonProperty()
            private String itemName;

            @JsonProperty()
            private String targetType;

            @JsonProperty()
            private String targetName;

            @JsonProperty()
            private String targetLicenseType;

            @JsonProperty()
            private String targetLicenseNumber;

            @JsonProperty()
            private String userId;

            @JsonProperty()
            private String userName;

            @JsonProperty()
            private String licenseType;

            @JsonProperty()
            private String licenseNumber;

            @JsonProperty()
            private String mobileNumber;

            @JsonProperty()
            private String applyTime;

            @JsonProperty()
            private String receiveTime;

            @JsonProperty()
            private String operateDepartmentCode;

            @JsonProperty()
            private String operateDepartmentName;

            @JsonProperty()
            private String operateuserId;

            @JsonProperty()
            private String operateUsername;

            @JsonProperty()
            private String result;

            @JsonProperty()
            private String endTime;

        }

        @Data
        public static class LcxxList {
            @JsonProperty()
            private String nodeName;

            @JsonProperty()
            private String suggestion;

            @JsonProperty()
            private String operationdepartmentCode;

            @JsonProperty()
            private String operationdepartmentName;

            @JsonProperty()
            private String operationUserName;

            @JsonProperty()
            private String operationUserId;

            @JsonProperty()
            private String operationTime;

        }
    }

    @Data
    public static class XxghList {
        @JsonProperty()
        private String xxghsjbh;

        @JsonProperty()
        private String xxghsjlxdm;

        @JsonProperty()
        private String xxghsjlxmc;
    }

    @Data
    public static class GhList {
        @JsonProperty()
        private String xxghsjbh;

    }

}
