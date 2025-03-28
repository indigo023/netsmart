package netsmart.shanghai.dto.yewu;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class HSDetailDataDTO {
    @JsonProperty()
    private String businessSource;
    @JsonProperty()
    private String businessNo;
    @JsonProperty()
    private String czgyzh;
    @JsonProperty()
    private String ywlsh;
    @JsonProperty()
    private String ywrq;
    @JsonProperty()
    private String ywlxdm;
    @JsonProperty()
    private String skzhmc;
    @JsonProperty()
    private String ajtm;
    @JsonProperty()
    private String jklx;
    @JsonProperty()
    private String ywbljgdm;

    @JsonProperty()
    private List<JzpzList> jzpzList;
    private List<DzxxList> dzxxList;

    @Data
    public static class JzpzList {
        @JsonProperty()
        private String jzpzh;
        @JsonProperty()
        private String flxh;
        @JsonProperty()
        private double dffse;
        @JsonProperty()
        private String zhaiyao;
        @JsonProperty()
        private String hsdw;
        @JsonProperty()
        private String ywlx;
        @JsonProperty()
        private double jffse;
        @JsonProperty()
        private String kmbh;
        @JsonProperty()
        private String kmmc;
        @JsonProperty()
        private String id;
        @JsonProperty()
        private List<FzpzList> fzpzList;

        @Data
        public static class FzpzList {
            @JsonProperty()
            private String hslx;
            @JsonProperty()
            private String flxh;
            @JsonProperty()
            private String hslxmc;
            @JsonProperty()
            private String fzkm;
            @JsonProperty()
            private double dffse;
            @JsonProperty()
            private String hsxmbm;
            @JsonProperty()
            private String hsxmmc;
            @JsonProperty()
            private double jffse;
            @JsonProperty()
            private String uuid;
            @JsonProperty()
            private String id;
        }
    }

    @Data
    public static class DzxxList {
        @JsonProperty()
        private double fse;
        @JsonProperty()
        private String jydm;
        @JsonProperty()
        private String yhzhhm;
        @JsonProperty()
        private String skzhhm;
        @JsonProperty()
        private String skzhmc;
        @JsonProperty()
        private String zhaiyao;
        @JsonProperty()
        private String yhjslsh;
        @JsonProperty()
        private String remark;
    }

}
