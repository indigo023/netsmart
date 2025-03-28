package netsmart.shanghai.dto.kstb;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class KstbListDTO {
    private String ret_code;
    private String ret_msg;
    private String tag;
    private List<Map<String, String>> data;
}