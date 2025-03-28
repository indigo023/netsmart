package netsmart.shanghai.dto.yewu.xxgh;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class DA002 {
    @JsonProperty("xxghList")
    private List<XxghListDTO> xxghList;

    @NoArgsConstructor
    @Data
    public static class XxghListDTO {
        @JsonProperty("xxghsjbh")
        private String xxghsjbh;
        @JsonProperty("xxghsjlxdm")
        private String xxghsjlxdm;
        @JsonProperty("xxghsjlxmc")
        private String xxghsjlxmc;
        @JsonProperty("info")
        private InfoDTO info;

        @NoArgsConstructor
        @Data
        public static class InfoDTO {
            @JsonProperty("applyId")
            private String applyId;
            @JsonProperty("invoiceInfo")
            private List<InvoiceInfoDTO> invoiceInfo;
            @JsonProperty("personList")
            private List<PersonListDTO> personList;
            @JsonProperty("contractInfo")
            private ContractInfoDTO contractInfo;
            @JsonProperty("houseInfo")
            private HouseInfoDTO houseInfo;
            @JsonProperty("csjApplyNo")
            private String csjApplyNo;
            @JsonProperty("forwardDepositName")
            private String forwardDepositName;
            @JsonProperty("callerName")
            private String callerName;
            @JsonProperty("forwardDepositCode")
            private String forwardDepositCode;

            @NoArgsConstructor
            @Data
            public static class ContractInfoDTO {
                @JsonProperty("housingPrice")
                private Double housingPrice;
                @JsonProperty("onlineContractDate")
                private String onlineContractDate;
                @JsonProperty("buyerInfo")
                private List<BuyerInfoDTO> buyerInfo;
                @JsonProperty("address")
                private String address;
                @JsonProperty("contractType")
                private String contractType;
                @JsonProperty("downPayment")
                private Double downPayment;
                @JsonProperty("housingUse")
                private String housingUse;
                @JsonProperty("contractNum")
                private String contractNum;
                @JsonProperty("sellerInfo")
                private List<SellerInfoDTO> sellerInfo;

                @NoArgsConstructor
                @Data
                public static class BuyerInfoDTO {
                    @JsonProperty("identityNo")
                    private String identityNo;
                    @JsonProperty("name")
                    private String name;
                }

                @NoArgsConstructor
                @Data
                public static class SellerInfoDTO {
                    @JsonProperty("identityNo")
                    private String identityNo;
                    @JsonProperty("name")
                    private String name;
                }
            }

            @NoArgsConstructor
            @Data
            public static class HouseInfoDTO {
                @JsonProperty("amount")
                private Double amount;
                @JsonProperty("districtCode")
                private String districtCode;
                @JsonProperty("address")
                private String address;
                @JsonProperty("propertyCertificateDate")
                private String propertyCertificateDate;
                @JsonProperty("propertyOwner")
                private List<PropertyOwnerDTO> propertyOwner;
                @JsonProperty("propertyUnitNum")
                private String propertyUnitNum;
                @JsonProperty("districtName")
                private String districtName;
                @JsonProperty("receivingNum")
                private String receivingNum;
                @JsonProperty("provinceCode")
                private String provinceCode;
                @JsonProperty("cityCode")
                private String cityCode;
                @JsonProperty("natureOfHousing")
                private String natureOfHousing;
                @JsonProperty("houseType")
                private String houseType;
                @JsonProperty("housingUse")
                private String housingUse;
                @JsonProperty("cityName")
                private String cityName;
                @JsonProperty("propertyCertificateNum")
                private String propertyCertificateNum;
                @JsonProperty("builddingArea")
                private String builddingArea;
                @JsonProperty("provinceName")
                private String provinceName;
                @JsonProperty("coownershipsituation")
                private String coownershipsituation;

                @NoArgsConstructor
                @Data
                public static class PropertyOwnerDTO {
                    @JsonProperty("identityNo")
                    private String identityNo;
                    @JsonProperty("name")
                    private String name;
                }
            }

            @NoArgsConstructor
            @Data
            public static class InvoiceInfoDTO {
                @JsonProperty("invoiceCheckResult")
                private String invoiceCheckResult;
                @JsonProperty("invoiceAmount")
                private Integer invoiceAmount;
                @JsonProperty("invoiceDate")
                private String invoiceDate;
                @JsonProperty("invoiceCode")
                private String invoiceCode;
                @JsonProperty("invoiceNum")
                private String invoiceNum;
            }

            @NoArgsConstructor
            @Data
            public static class PersonListDTO {
                @JsonProperty("depositProvinceCode")
                private String depositProvinceCode;
                @JsonProperty("spouseIdentityType")
                private String spouseIdentityType;
                @JsonProperty("depositProvinceName")
                private String depositProvinceName;
                @JsonProperty("isPropertyOwner")
                private String isPropertyOwner;
                @JsonProperty("depositName")
                private String depositName;
                @JsonProperty("extractAccount")
                private String extractAccount;
                @JsonProperty("spouseIdentityNo")
                private String spouseIdentityNo;
                @JsonProperty("identityNo")
                private String identityNo;
                @JsonProperty("accountStatus")
                private String accountStatus;
                @JsonProperty("extractBankName")
                private String extractBankName;
                @JsonProperty("isExtract")
                private String isExtract;
                @JsonProperty("householdRegisterName")
                private String householdRegisterName;
                @JsonProperty("identityType")
                private String identityType;
                @JsonProperty("phone")
                private String phone;
                @JsonProperty("depositCode")
                private String depositCode;
                @JsonProperty("marriage")
                private String marriage;
                @JsonProperty("householdRegisterCode")
                private String householdRegisterCode;
                @JsonProperty("providentFundAccountList")
                private List<ProvidentFundAccountListDTO> providentFundAccountList;
                @JsonProperty("name")
                private String name;
                @JsonProperty("spouseName")
                private String spouseName;
                @JsonProperty("relationship")
                private String relationship;
                @JsonProperty("extractBankCode")
                private String extractBankCode;

                @NoArgsConstructor
                @Data
                public static class ProvidentFundAccountListDTO {
                    @JsonProperty("providentFundAccount")
                    private String providentFundAccount;
                    @JsonProperty("extractPwd")
                    private String extractPwd;
                    @JsonProperty("extractAmount")
                    private Double extractAmount;
                }
            }
        }
    }
}
