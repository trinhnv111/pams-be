package com.smart.disposal_usage.model.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

public class Excel {
     Excel() {
    }

    @Getter
    @AllArgsConstructor
    public enum ImportTransferAsset {
        USER(0, "Người nhận bàn giao"), ASSET_CODE(1, "Mã tài sản");

         final Integer rowNumber;
         final String description;

    }

    @Getter
    @AllArgsConstructor
    public enum ImportTransferAssetExt {
        ASSET_CODE(0, "Mã tài sản");

         final Integer rowNumber;
         final String description;

    }

    @Getter
    @AllArgsConstructor
    public enum ImportReicept {
        STT(0, "STT"), ASSET_CODE(1, "Mã tài sản"), ASSET_NAME(2, "Tên tài sản"), SERIAL_NUMBER(3, "Số serial"), USER(4, "Người sử dụng");

         final Integer rowNumber;
         final String description;

    }

    @Getter
    @AllArgsConstructor
    public enum ReturnReiceptEnum {
        STT(0, "STT"),
        CODE(1, "Số đề nghị"),
        CREATED_FULL_NAME(2, "Người đề nghị"),
        CREATED_DTG(3, "Ngày đề nghị"),
        TYPE_ID(4, "Loại hàng hóa"),
        STATUS_NAME(5, "Trạng thái")
        ;
         final Integer rowNumber;
         final String description;
    }

    @Getter
    @AllArgsConstructor
    public enum DisposalUsageOrdersEnum {
        STT(0, "STT"),
        CODE(1, "Số đề nghị"),
        REQUESTING_UNIT(2, "Đơn vị đề nghị"),
        WAREHOUSE_TYPE(3, "Phân loại kho"),
        RECOMMENDATION_SOURCE(4, "Cơ sở xuất dùng"),
        CREATED_DTG(5, "Ngày tạo"),
        CREATED_FULLNAME(6, "Người tạo"),
        STATUS_NAME(7,"Trạng thái")

        ;
         final Integer rowNumber;
         final String description;
    }

    @Getter
    @AllArgsConstructor
    public enum CommodityCodeL2Enum {
        STT(0, "STT"),
        CODE(1, "Mã cấp 2"),
        NAME(2, "Tên cấp 2 đầy đủ"),
        ;
         final Integer rowNumber;
         final String description;
    }
}
