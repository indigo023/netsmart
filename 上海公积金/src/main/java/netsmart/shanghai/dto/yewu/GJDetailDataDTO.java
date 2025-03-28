package netsmart.shanghai.dto.yewu;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class GJDetailDataDTO {
    @JsonProperty()
    private String grzh;
    @JsonProperty()
    private String jklx;
    @JsonProperty()
    private String ywbljgdm;
    @JsonProperty()
    private String dwmc;
    @JsonProperty()
    private String dwzh;
    @JsonProperty()
    private String zjhm;
    @JsonProperty()
    private String jcje;
    @JsonProperty()
    private String ajtm;
    @JsonProperty()
    private String czgyzh;
    @JsonProperty()
    private String yhhbdm;
    @JsonProperty()
    private String ywlsh;
    @JsonProperty()
    private String ywlxdm;
    @JsonProperty()
    private String ywrq;
    //20241129新增审核日期
    @JsonProperty()
    private String shrq;

    @JsonProperty()
    private String blqd;
    @JsonProperty()
    private String zzjgdm;
    @JsonProperty()
    private String grxm;
    @JsonProperty()
    private List<FileList> fileList;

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
        }
    }


}
