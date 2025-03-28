package ajax.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DataTrackingDto {
    private String field01;
    private String business_code;
    private List<Map> data;

    @Data
    public static class dataDto {
        @JsonProperty()
        private String source_type;
        @JsonProperty()
        private String time;
        @JsonProperty()
        private String origin_data;
        @JsonProperty()
        private String pdf_data;


        @Data
        public static class LH001Dto {
            @JsonProperty()
            private String source_type;
            @JsonProperty()
            private String time;
            @JsonProperty()
            private String origin_data;
            @JsonProperty()
            private String pdf_data;
        }

    }
}
