package com.smart.constants;

import com.alibaba.excel.util.StringUtils;
import com.smart.client.exceptions.ApplicationException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

@Slf4j
public class Constant {

    public static final String LOG_TYPE = "logType";
    public static final String START_TIME = "startTime";
    public static final String DURATION = "duration";
    public static final String LOG_TYPE_KAFKA_CONSUME = "kafka-consume";
    public static final String LOG_TYPE_KAFKA_PRODUCE = "kafka-produce";
    public static final String NAME = "name";
    public static final String CODE = "code";
    public static final String IS_ACTIVE = "isActive";
    public static final String CUSTOMER_TYPE = "customerType";
    public static final String HRS_CODE = "hrsCode";
    public static final String RM_CODE = "rmCode";
    public static final String BRANCH = "listBranch";
    public static final String ID = "id";
    public static final String ALL = "all";
    public static final String ALL_CURRENCY = "ALL";
    public static final String CLIENT_MESSAGE_ID = "clientMessageId";
    public static final String TRANSACTION_ID = "transactionId";
    public static final String AUTHORIZATION = "Authorization";
    public static final String SERVICE_HEADER = "serviceHeader";
    public static final String PAGE_NUMBER = "pageNumber";
    public static final String PAGE_SIZE = "pageSize";
    public static final String FORMAT_DATE_YYYY_MM_DD = "yyyy-MM-dd";
    public static final String FORMAT_DATE_SLASH_YYYY_MM_DD = "yyyy/MM/dd";
    public static final String FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_SSSSSS = "yyyy-MM-dd HH:mm:ss.SSSSSS";
    public static final String FORMART_DATE_YYYY_MM_DD_T_HH_MM_SS = "yyyy-MM-dd'T'HH:mm:ss";

    public static final String FORMAT_DATE_HH_MM_DD_MM_YYYY = "HH:mm dd/MM/yyyy";
    public static final String FORMAT_DATE_YY_MM_DD_HH_MM = "yyMMddHHmm";
    public static final String FORMAT_DATE_YYYY_MM_DD_NO_CHAR = "yyyyMMdd";
    public static final String CURRENCY_USD_VND = "USD/VND";
    public static final String GSON_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String GSON_DATE_FORMAT_TIME_ZONE_7_PLUS = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
    // cấu hình danh mục dùng chung: nhóm tiền tệ
    public static final String COMMON_CATEGORY_CURRENCY_CONFIG = "CURRENCY_CONFIG";
    public static final String COMMON_CATEGORY_CURRENCY_CONFIG_SME = "CURRENCY_CONFIG_SME";
    public static final String RATE_CASH = "10";
    public static final String RATE_TRANSFER = "1";
    public static final int NUMBER_ZERO = 0;
    public static final int NUMBER_ONE = 1;
    public static final String CHARACTER_PERCENT = "%";
    public static final char DEFAULT_ESCAPE_CHAR = '&';
    public static final Long FLAG_STATUS_ACTIVE = 1L;
    public static final Long FLAG_STATUS_NO_ACTIVE = 0L;
    public static final Long FLAG_STATUS_NO_EXITS = -1L;
    public static final String BATCH_SIZE = "30";
    public static final String IS_VALID_SELECT = "SELECT";
    public static final String APPLICATION_NAME = "HcmReport";
    public static final int PAGE_DEFAULT = 0;
    public static final int SIZE_DEFAULT = 20;
    public static final int SIZE_MAX = 2000;
    public static final String API_BEARER = "Bearer %s";
    public static final String CHARACTER_HASH = "#";
    public static final String RESPONSE_MODE_DECISION = "decision";
    public static final String AUDIENCE = "audience";
    public static final String RESPONSE_MODE = "response_mode";
    public static final String GRANT_TYPE = "grant_type";
    public static final String GRANT_TYPE_CENTRALIZED_EMAIL = "client_credentials";
    public static final String VALUE = "urn:ietf:params:oauth:grant-type:uma-ticket";
    public static final String ATT_PERMISSION = "permission";
    public static final String BEARER = "Bearer %s";
    public static final Long OBJ_ALL = -1L;
    public static final String CHANNEL_CODE = "pams";

    public static final Long WARE_HOUSE_ID_DEFAULT = 1L;
    public static final Integer NO_DELETE = 0;
    public static final String zoneId = "Asia/Ho_Chi_Minh";

    @Getter
    @AllArgsConstructor
    public enum InventoryFileStatus {
        NEW(1, "Tạo mới"),
        WAITING_APPROVE(2, "Chờ phê duyệt"),
        APPROVED(3, "Đã phê duyệt"),
        REJECT(4, "Đơn vị từ chối");

        final Integer id;
        final String name;
    }

    @Getter
    @AllArgsConstructor
    public enum InventoryFileType {
        KIEM_KE_KHO(1, 316),
        KIEM_KE_HO(2, 317),
        KIEM_KE_CHI_NHANH_PGD(3, 318),
        KIEM_KE_TUNG_LOAI(4, 319);

        final Integer type;
        final Integer refType;

        public static InventoryFileType findByType(Integer type) {
            for (InventoryFileType value : InventoryFileType.values()) {
                if (value.type.equals(type)) {
                    return value; // Trả về enum tương ứng
                }
            }
            throw new ApplicationException("Không tìm thấy InventoryFileType với type = " + type);
        }
    }
    @Getter
    @AllArgsConstructor
    public enum CategoryInventoryInHo {
        SHEET1_1("51"),
        SHEET2("52"),
        SHEET1_2("53");

        final String id;
    }

    public static final class ExcelPath {
        ExcelPath() {
        }
        public static final String EXPORT_WAREHOUSE_INVENTORY = "template/export/inventory/export-kiem-ke-kho.xlsx";
        public static final String EXPORT_INVENTORY_IN_HO = "template/export/inventory/export-kiem-ke-tai-HO.xlsx";
        public static final String EXPORT_INVENTORY_TUNG_LOAI = "template/export/inventory/export-kiem-ke-tung-loai.xlsx";
        public static final String EXPORT_INVENTORY_IN_CN_PGD = "template/export/inventory/export-kiem-ke-tai-CN-PGD.docx";
    }
    public enum STATUS {

        ACTIVE(1), NOT_ACTIVE(0);

        STATUS(Integer value) {
            this.value = value;
        }

        private final Integer value;

        public Integer getValue() {
            return value;
        }
    }

    public static final String DOWNLOAD_FILE = "DOWNLOAD_FILE";


    public static class MOResponseStatus {
        private MOResponseStatus() {
        }

        public static final Long GUI_PHE_DUYET = 1L;
        public static final Long TU_CHOI = 2L;
        public static final Long DA_PHE_DUYET = 3L;
        public static final Long DA_BAN_HANH = 4L;
        public static final Long DA_HUY_LUONG = 6L;
    }

    public static class MOKafkaStatus {
        private MOKafkaStatus() {
        }

        public static final Long ERROR_CONVERT = 0L;
        public static final Long TU_CHOI = 2L;
        public static final Long DA_PHE_DUYET = 3L;
        public static final Long DA_BAN_HANH = 4L;
        public static final Long DA_HUY_LUONG = 6L;
    }

    public static class ApproveType {
        private ApproveType() {
        }

        public static final String MO = "MO";
        public static final String EX = "EX";
    }

    public static class AttachmentType {
        private AttachmentType() {
        }

        public static final String OTHER = "OTHER";
    }

    public static class GeneralSettings {
        private GeneralSettings() {
        }

        public static final String MOffice_AccessKey = "MOffice_AccessKey";
    }
    @Getter
    @AllArgsConstructor
    public enum TransferStatus {
        NO_DATA(-1, StringUtils.EMPTY),
        NEW(1, "Tạo mới"),
        IN_PROGRESS(2, "Đang điều chuyển"),
        COMPLETED(3, "Đã hoàn thành"),
        REJECTED(4, "Từ chối"),
        WAIT_FOR_HO_APPROVAL(5, "Chờ HO phê duyệt"),
        WAIT_FOR_ACCOUNTING(6, "Chờ hạch toán"),
        REJECTED_APPLICATION(7, "Từ chối hồ sơ"),
        CREATED_JOURNAL_ENTRY(8, "Đã tạo bút toán"),
        WAIT_FOR_KSV_APPROVAL(9, "Chờ KSV phê duyệt"),
        KSV_IS_APPROVING(10, "KSV đang phê duyệt"),
        KSV_IS_REJECTED(11, "KSV từ chối"),
        CLOSE_PROFILE(12, "Đóng hồ sơ"),
        CANCEL_PROFILE(13, "Hủy hồ sơ"),
        TRANSFERRING(14, "Đang điều chuyển"),
        RECEIVE_TRANSFER(15, "Tiếp nhận điều chuyển"),
        WAITING_FOR_LEADER_APPROVAL(16, "Chờ lãnh đạo phê duyệt"),
        UNIT_REFUSED(17, "Đơn vị từ chối"),
        REQUEST_ADD_DOC(18, "Yêu cầu bổ sung hồ sơ"),
        REFUSE_TRANSFER(19, "Từ chối điều chuyển");


        private final Integer id;
        private final String name;

        public static String getNameById(Integer id) {
            return Arrays.stream(TransferStatus.values()).filter(status -> status.getId().equals(id)).findFirst().orElse(NO_DATA).getName();
        }
    }

    @Getter
    @AllArgsConstructor
    public enum TransferStatusDetail {
        NO_DATA(-1, StringUtils.EMPTY),
        NEW(1, "Tạo mới"),
        UNIT_REJECTED(2, "Đơn vị từ chối"),
        WAITING_UNIT_APPROVAL(3, "Chờ lãnh đạo đơn vị phê duyệt"),
        UNIT_LEADER_REJECTED(4, "Lãnh đạo đơn vị từ chối"),
        WAITING_HO_APPROVAL(5, "Chờ HO phê duyệt"),
        HO_REJECTED(6, "HO từ chối"),
        WAITING_HO_LEADER_APPROVAL(7, "Chờ lãnh đạo HO phê duyệt"),
        HO_LEADER_REJECTED(8, "Lãnh đạo HO từ chối"),
        WAITING_ACCOUNTING(9, "Chờ hạch toán"),
        WAITING_DOCUMENT_SUPPLEMENT(10, "Chờ bổ sung hồ sơ"),
        COMPLETED(11, "Hoàn thành"),
        WAITING_UNIT_ACCEPTANCE(12, "Chờ đầu mối tiếp nhận");

        private final Integer id;
        private final String name;

        public static String getNameById(Integer id) {
            return Arrays.stream(TransferStatusDetail.values()).filter(status -> status.getId().equals(id)).findFirst().orElse(NO_DATA).getName();
        }
    }

    @Getter
    @AllArgsConstructor
    public enum TransferType {
        INTERNAL_TRANSFER(1, "Điều chuyển nội bộ"),
        EXTERNAL_TRANSFER(2, "Điều chuyển ngoài đơn vị");

        private final Integer id;
        private final String name;
    }

    @Getter
    @AllArgsConstructor
    public enum TransferOrganizationType {
        TRANSFER_UNIT(1, "Đầu mối đơn vị điều chuyển"), ReceivingUnit(2, "Đầu mối đơn vị nhận");

        private final Integer id;
        private final String name;
    }

    @Getter
    @AllArgsConstructor
    public enum AssetAccountingStatus {
        NO_DATA(-1, StringUtils.EMPTY),PENDING_ACCOUNTING(2, "Chờ hạch toán"), ACCOUNTED(3, "Đã hạch toán"), SUPPLEMENTING_DOCUMENTS(5, "Bổ sung hồ sơ");

        private final Integer id;
        private final String name;

        public static String getNameById(Integer id) {
            return Arrays.stream(AssetAccountingStatus.values()).filter(status -> status.getId().equals(id)).findFirst().orElse(NO_DATA).getName();
        }
    }

    @Getter
    public enum UserRole {
        PAMS_QLTSDV("PAMS_QLTSDV"), // Quyền đầu mối quản lý tài sản đơn vị
        PAMS_QLTSHO("PAMS_QLTSHO"); // Quyền đầu mới quản lý tài sản HO

        private final String value;

        UserRole(String value) {
            this.value = value;
        }

    }
    @Getter
    @RequiredArgsConstructor
    public enum InvGoodsReceiptStatus {
        INV_STATUS_1_NEW(1, "Tạo mới"),
        INV_STATUS_2_WAITING_APPROVE(2, "Chờ ký duyệt"),
        INV_STATUS_3_REJECT(3, "Từ chối phê duyệt"),
        INV_STATUS_4_WAITING_ACCOUNTANT(4, "Chờ KTHO xử lý"),
        INV_STATUS_5_WAITING_ACCOUNTING(5, "Chờ hạch toán"),
        INV_STATUS_6_ACCOUNTANT_REJECT(6, "KTV từ chối"),
        INV_STATUS_7_ENTRY_CREATED(7, "Đã tạo bút toán"),
        INV_STATUS_8_WAITING_CONTROLLER_APPROVE(8, "Chờ KSV phê duyệt"),
        INV_STATUS_9_CONTROLLER_APPROVING(9, "KSV đang phê duyệt"),
        INV_STATUS_10_CONTROLLER_REJECT(10, "KSV từ chối"),
        INV_STATUS_11_RECEIPT_SUCCESS(11, "Hoàn thành nhập kho"),
        INV_STATUS_12_RECEIPT_CANCEL(12, "Hủy nhập kho");

        private final Integer status;
        private final String statusName;
    }
    @Getter
    @AllArgsConstructor
    public enum EnvCallApi {
        SSV("SSV"),
        MB("MB");

        final String env;
    }

}
