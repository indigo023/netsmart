package netsmart.shanghai.dto.yewu;

import lombok.Data;


@Data
public class YewuDetailDTO {
    private String code;
    private String message;
    private String tag;
    private String data;
    private String isError;
    private String isSuccess;
    private String path;
    private String timestamp;
}