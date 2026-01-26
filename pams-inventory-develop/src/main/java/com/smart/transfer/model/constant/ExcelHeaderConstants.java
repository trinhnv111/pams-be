package com.smart.transfer.model.constant;

import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;
@Getter
@Setter
public final class ExcelHeaderConstants {


    // Header 1: NormalCardHeader
    public static final class NormalCardHeader {
        public static final String STT = "STT";
        public static final String TEN_KHACH_HANG = "Tên khách hàng";
        public static final String ID_MUC_P = "ID Mức P";
        public static final String MA_KH = "Mã KH";
        public static final String TEN_DAP_NOI = "Tên dập nổi";
        public static final String SO_THE = "Số thẻ";
        public static final String LOAI_SAN_PHAM = "Loại sản phẩm";
        public static final String HANG_THE = "Hạng thẻ";
        public static final String HAN_MUC = "Hạn mức";
        public static final String HINH_THUC_PHAT_HANH = "Hình thức phát hành";
        public static final String PHI_PHAT_HANH = "Phí phát hành";
        public static final String PHI_THUONG_NIEN = "Phí thường niên";
        public static final String CNPH = "CNPH";
        public static final String CNYC = "CNYC";
        public static final String NGAY_PHAT_HANH = "Ngày phát hành";
        public static final String NGAY_MA_HOA = "Ngày mã hóa";
        public static final String ID_THE = "ID thẻ";
        public static final String DIA_CHI_GIAO_THE = "Địa chỉ giao thẻ";
        public static final String STATUS = "Status";
        public static final String KENH_PHAT_HANH = "Kênh phát hành";
        public static final String CHUONG_TRINH_UU_DAI = "Chương trình ưu đãi";
        public static final String TRANG_THAI_HO_SO = "Trạng thái hồ sơ";
        public static final String LOAI_THE = "Loại thẻ";
        public static final String MHV_THE_LIEN_KET = "MHV thẻ liên kết";
        public static final String NHL_THE_LIEN_KET = "NHL thẻ liên kết";
        public static final String CASE_ID = "CASE ID";
        public static final String PHOI_THE = "Phôi thẻ";
        public static final String GIA_BAN_THE_GOC = "Giá bán thẻ gốc";
        public static final String GIA_BAN_THE_MOI = "Giá bán thẻ mới";
        public static final String SERIAL_THE = "Serial thẻ";
        public static final String NOI_IN = "Nơi in";
        public static final String LOAI_CHAT_LIEU = "Loại chất liệu";
        public static final String NAME_CARD_PORTAL = "NameCardPortal";

        public static List<String> getHeaders() {
            return Arrays.asList(
                    STT, TEN_KHACH_HANG, ID_MUC_P, MA_KH, TEN_DAP_NOI, SO_THE, LOAI_SAN_PHAM,
                    HANG_THE, HAN_MUC, HINH_THUC_PHAT_HANH, PHI_PHAT_HANH, PHI_THUONG_NIEN,
                    CNPH, CNYC, NGAY_PHAT_HANH, NGAY_MA_HOA, ID_THE, DIA_CHI_GIAO_THE,
                    STATUS, KENH_PHAT_HANH, CHUONG_TRINH_UU_DAI, TRANG_THAI_HO_SO,
                    LOAI_THE, MHV_THE_LIEN_KET, NHL_THE_LIEN_KET, CASE_ID, PHOI_THE,
                    GIA_BAN_THE_GOC, GIA_BAN_THE_MOI, SERIAL_THE, NOI_IN, LOAI_CHAT_LIEU,
                    NAME_CARD_PORTAL
            );
        }
    }

    // Header 2: HiCardHeader
    public static final class HiCardHeader {
        public static final String STT = "STT";
        public static final String ID_THE = "ID Thẻ";
        public static final String MA_DON_HANG = "Mã đơn hàng";
        public static final String KENH_BAN = "Kênh bán";
        public static final String LOAI_PHOI_THE = "Loại phôi thẻ";
        public static final String HANG_THE = "Hạng thẻ";
        public static final String CN_HIEN_TAI = "CN Hiện Tại";
        public static final String CNYC = "CNYC";
        public static final String TRANG_THAI_CU = "Trạng thái cũ";
        public static final String TRANG_THAI_MOI = "Trạng thái mới";
        public static final String NGAY_TAO = "Ngày tạo";
        public static final String LY_DO = "Lý do";
        public static final String TRANG_THAI_XU_LY = "Trạng thái xử lý";
        public static final String MO_TA = "Mô tả";
        public static final String NGUOI_THUC_HIEN = "Người thực hiện";
        public static final String NOI_IN = "Nơi in";

        public static List<String> getHeaders() {
            return Arrays.asList(
                    STT, ID_THE, MA_DON_HANG, KENH_BAN, LOAI_PHOI_THE, HANG_THE,
                    CN_HIEN_TAI, CNYC, TRANG_THAI_CU, TRANG_THAI_MOI, NGAY_TAO,
                    LY_DO, TRANG_THAI_XU_LY, MO_TA, NGUOI_THUC_HIEN, NOI_IN
            );
        }
    }

    // Header 3: SmbCardHeader
    public static final class SmbCardHeader {
        public static final String STT = "STT";
        public static final String MA_HANG_HOA = "Mã hàng hóa";
        public static final String TEN_HANG_HOA = "Tên hàng hóa";
        public static final String NAME_CARD_PORTAL = "NameCardPortal";
        public static final String SO_LUONG = "Số lượng";
        public static final String SO_LUONG_DA_DIEU_CHUYEN = "Số lượng đã điều chuyển";
        public static final String SO_LUONG_CON_LAI = "Số lượng còn lại";

        public static List<String> getHeaders() {
            return Arrays.asList(
                    STT, MA_HANG_HOA, TEN_HANG_HOA, NAME_CARD_PORTAL, SO_LUONG,
                    SO_LUONG_DA_DIEU_CHUYEN, SO_LUONG_CON_LAI
            );
        }
    }
}
