package com.smart.transfer.model.dto;


import lombok.*;
import org.springframework.data.domain.Page;
import com.smart.transfer.entity.TransferDCTransferDetail;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@AllArgsConstructor
public class DcTransferDetailsV2DTO {

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class getListNccRequest {
        private String commodityCodeL2;
        private Integer wareHouseID;
        private String transferBase;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class getListNccResponse {
        private String supplierName;
        private Integer quantity;
        private Integer supplierID;
        private String commodityCodeL2;
    }


    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class getByTag {
        private String tag;
        private Integer fromWareHouseId;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class getByTagResponse {
        private Integer dcOrderStatus;
        private Integer fromWareHouseId;
        private TransferDCTransferDetail detail;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class saveListResponse {
        private List<DcTransferDetailDTO> listError = new ArrayList<>();
        private Page<TransferDCTransferDetail> data;
    }


    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class reportBGLoiHangThang {
        private String commodityCode;
        private String commodityName;
        private String nameCardPortal;
        private Long quantityPrintError; // CM002.005
        private Long quantityPrintFail;  // CM002.006
        private Long quantityPrintTest; // CM002.007
    }


    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class publicationForDetail {
        private Integer id;
        private String commodityCode;
        private String commodityCode52;
        private BigDecimal ratio;
        private String commonGroupCode;
        private String commondityConfigCode;
        private String printLocation;
        private BigDecimal unitPrice;

    }



}