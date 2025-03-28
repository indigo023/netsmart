package netsmart.shanghai.dto.kstb;

import lombok.Data;


@Data
public class KstbDetailDTO {
    private String ret_code;
    private String ret_msg;
    private String tag;
    private KstbDetailDataDTO data;

}