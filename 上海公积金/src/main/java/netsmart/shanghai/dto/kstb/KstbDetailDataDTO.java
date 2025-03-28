package netsmart.shanghai.dto.kstb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class KstbDetailDataDTO {
    //唯一标识
    @JsonProperty(value = "id")
    private String id;

    //业务编号
    @JsonProperty()
    private String bianhao;

    //管理部
    @JsonProperty()
    private String glb;

    //经办人
    @JsonProperty()
    private String jbr;

    //申请人姓名
    @JsonProperty()
    private String sqrName;

    //证件类型编号
    @JsonProperty()
    private String cardType;

    //证件号码
    @JsonProperty()
    private String cardNum;

    //手机号
    @JsonProperty()
    private String phoneNum;

    //个人公积金账号
    @JsonProperty()
    private String priAccount;

    //现单位名称
    @JsonProperty()
    private String unitName;

    //申请办理事项
    @JsonProperty()
    private String sqblsx;

    //缴存地中心编号
    @JsonProperty()
    private String jcdzxName;

    //申请时间
    @JsonProperty()
    private String sqDate;

    //创建时间
    @JsonProperty()
    private String createTime;

    //管理部办理结果
    @JsonProperty()
    private String glbBljg;

    //属地中心办理结果
    @JsonProperty()
    private String sdzxBljg;

    //退回原因
    @JsonProperty()
    private String thyy;

    //业务状态
    @JsonProperty()
    private String ywStatus;

    //邮件正文
    @JsonProperty(defaultValue = "")
    private String emailZw;

    //邮件主题
    @JsonProperty()
    private String emailZt;

    //业务类型代码
    @JsonProperty()
    private String ywcode;

    //证件类型编号
    @JsonProperty()
    private String idcardType;

    //证件号码
    @JsonProperty()
    private String idcardNumber;

    //手机号码
    @JsonProperty()
    private String phoneNumber;

    //属地中心编号
    @JsonProperty()
    private String sdzxBh;

    //属地中心综合联系人姓名
    @JsonProperty()
    private String sdzxZhxxrName;

    //产权人姓名
    @JsonProperty()
    private String cqrName;

    //产权人证件类型
    @JsonProperty()
    private String cqrIdcardType;

    //产权人证件号码
    @JsonProperty()
    private String cqrIdcardNumber;

    //产权证编号
    @JsonProperty()
    private String cqzbh;

    //购房合同编号
    @JsonProperty()
    private String gfhtbh;

    //收件编号
    @JsonProperty()
    private String sjbh;

    //信息处办理情况
    @JsonProperty()
    private String xxcblqh;

    //监管平台业务编号
    @JsonProperty()
    private String glBianhao;

    //受理中心名称
    @JsonProperty()
    private String sdzxName;

    //业务办结时间
    @JsonProperty()
    private String hsDate;

    //属地中心附件
    @JsonProperty()
    private List<FileList> sdzxFjUrl;

    //受理附件
    @JsonProperty()
    private List<FileList> slFjUrl;

    //信息处核验材料
    @JsonProperty()
    private List<FileList> xxcjyclUrlList;

    //附件材料
    @JsonProperty()
    private List<FileList> fjclFilenameList;

    // 内部类 FileList
    @Data
    public static class FileList {
        //目录名称
        @JsonProperty()
        private String mlmc;
        //目录序号
        @JsonProperty()
        private String mlxh;
        //文件路径
        @JsonProperty()
        private String url;
    }

}
