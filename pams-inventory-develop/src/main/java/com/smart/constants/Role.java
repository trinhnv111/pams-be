package com.smart.constants;

public class Role {
    private Role() {
    }

    public static final String PUBLIC = "/public";
    public static final String V1_GOODS_RECEIPT_NOTE = "/v1.0/goods-receipt-notes";
    public static final String V1_ATTACHMENT = "/v1.0/attachment";
    public static final String V1_TRANSFER = "/v1.0/transfer";
    public static final String V1_INVENTORY = "/v1.0/inventory";
    public static final String V1_PRINT_MATERIAL = "/v1.0/print-material";
    public static final String V1_TRANSFER_RE_IMPORT = "/v1.0/transfer-re-import";
    public static final String V1_COMMODITY_TYPE_CATEGORY = "/v1.0/commodity-type-category";
    public static final String V1_TRANSFER_REQUEST = "/v1.0/transfer-request";
    public static final String V1_WH_INVENTORY_FILE = "/v1.0/wh-inventory-file";

    public static class Scope {
        private Scope() {
        }
        public static final String SCOPE_VIEW = "00_VIEW";
        public static final String SCOPE_CREATE = "01_CREATE";
        public static final String SCOPE_EDIT = "02_EDIT";
        public static final String SCOPE_DELETE = "03_DELETE";
        public static final String SCOPE_APPROVE = "04_APPROVE";
        public static final String SCOPE_IMPORT = "05_IMPORT";
        public static final String SCOPE_UPLOAD = "06_UPLOAD";
        public static final String SCOPE_DOWNLOAD = "07_DOWNLOAD";
        public static final String SCOPE_ADJUSTED = "08_ADJUSTED";
        public static final String SCOPE_CORRECTION= "09_CORRECTION";
        public static final String SCOPE_EXPORT= "11_EXPORT";

    }

    public static class Resource {
        private Resource() {
        }
        public static final String EMPTY = "";

    }
}
