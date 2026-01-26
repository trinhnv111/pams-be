package com.smart.transfer.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.transfer.entity.TransferTransferDetail;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TransferDetailDTO {
    private Integer id;
    private Integer quantityOrder;
    private String code;
    private String name;
    private String idTransferDetailSaveInTag;

    public TransferDetailDTO(TransferTransferDetail transferDetail) {
        this.id = transferDetail.getTransferDetailsId();
        this.quantityOrder = transferDetail.getQuantityOrder();
//        this.code = transferDetail.getCommodityTypeCategoryId().getCode();
//        this.name = transferDetail.getCommodityTypeCategoryId().getName();
    }
    public TransferDetailDTO(TransferTransferDetail transferDetail, String idTransferDetailSaveInTag) {
        this.id = transferDetail.getTransferDetailsId();
        this.quantityOrder = transferDetail.getQuantityOrder();
//        this.code = transferDetail.getCommodityTypeCategoryId().getCode();
//        this.name = transferDetail.getCommodityTypeCategoryId().getName();
        this.idTransferDetailSaveInTag = idTransferDetailSaveInTag;
    }
}
