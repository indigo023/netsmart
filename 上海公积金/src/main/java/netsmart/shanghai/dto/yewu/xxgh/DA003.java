package netsmart.shanghai.dto.yewu.xxgh;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class DA003 {
    @JsonProperty("xxghList")
    private List<XxghListDTO> xxghList;

    @NoArgsConstructor
    @Data
    public static class XxghListDTO {
        @JsonProperty("info")
        private InfoDTO info;
        @JsonProperty("xxghsjbh")
        private String xxghsjbh;
        @JsonProperty("xxghsjlxdm")
        private String xxghsjlxdm;
        @JsonProperty("xxghsjlxmc")
        private String xxghsjlxmc;

        @NoArgsConstructor
        @Data
        public static class InfoDTO {
            @JsonProperty("bltxrq")
            private String bltxrq;
            @JsonProperty("cxsj")
            private String cxsj;
            @JsonProperty("lqyljrq")
            private String lqyljrq;
            @JsonProperty("lyqd")
            private String lyqd;
            @JsonProperty("sjtgf")
            private String sjtgf;
            @JsonProperty("xingMing")
            private String xingMing;
            @JsonProperty("ywbh")
            private String ywbh;
            @JsonProperty("zjhm")
            private String zjhm;
            @JsonProperty("zjlxCn")
            private String zjlxCn;
        }
    }
}
