package com.smart.warehouse_return.model.constant;

import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;

@Getter
@Setter
public final class RrExcelHeaderConstants {


    // Header 1: NormalCardHeader
    public static final class ReturnReceiptHeader {
        public static final String STT = "STT";
        public static final String ID_THE = "ID Thẻ";
        public static final String MA_DV_TN = "Mã đơn vị tái nhập";
        public static final String TEN_HANG_HOA = "Tên hàng hóa";
        public static final String MA_HANG_HOA = "Mã hàng hóa";
        public static final String TEN_HH_DAY_DU = "Tên hàng hóa đầy đủ";
        public static final String NOI_CA_THE_HOA = "Nơi cá thể hóa";
        public static final String PHI_THE = "Phí thẻ";
        public static final String PHI_AN_PHAM = "Phí ấn phẩm";
        public static final String PHI_CA_THE_HOA = "Phí cá thể hóa";
        public static final String TONG_PHI = "Tổng phí";
        public static final String DV_NHAN_CHI_PHI = "Đơn vị nhận chi phí";
        public static final String LI_DO = "Lí do";

        public static List<String> getHeaders() {
            return Arrays.asList(
                    STT, ID_THE, MA_DV_TN, TEN_HANG_HOA, MA_HANG_HOA, TEN_HH_DAY_DU, NOI_CA_THE_HOA,
                    PHI_THE, PHI_AN_PHAM, PHI_CA_THE_HOA, TONG_PHI, DV_NHAN_CHI_PHI,
                    LI_DO
            );
        }
    }

}
