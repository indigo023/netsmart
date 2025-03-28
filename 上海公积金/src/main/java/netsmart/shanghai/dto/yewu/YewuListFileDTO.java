package netsmart.shanghai.dto.yewu;

import lombok.Data;

import java.util.List;

@Data
public class YewuListFileDTO {
    private int ywsl;
    private List<YewuListFileDataDTO> data;
}