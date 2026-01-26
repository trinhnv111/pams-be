package com.smart.client.utils;

public class Const {
    public static final String CHARACTER_PERCENT = "%";
    public static final char DEFAULT_ESCAPE_CHAR = '&';
    public static final String FILE_PATH = "file";
    public static final String MESSAGE_DEFAULT_PATH = "classpath:messages";
    public static final String SCHEDULED_TASKS = "scheduledTasks";
    public static final String DEFAULT_COLON = ":";
    public static final String DOT = ".";
    public static final String COMMA = ",";
    public static final String SINGLE_QUOTE = "'";
    public static final String GL_HO = "001";
    public static final int PAGE_DEFAULT = 0;
    public static final int SIZE_DEFAULT = 15;
    public static final int SIZE_MAX = 200;
    public static final String API_BEARER = "Bearer %s";
    public static final String CONTENT_LENGTH = "Content-Length";
    public static final String MARK = "******";
    public static final String LANGUAGE_VI = "vi";
    public static final String ATT_SCOPE = "scope";

    private Const() {
    }

    public static class HttpMonitoringInterceptor {
        public static final String START_TIME = "startTime";
        public static final String SERVICE_HEADER = "serviceHeader";
        public static final String AUTHORIZATION = "Authorization";
        public static final String BEARER = "Bearer %s";
        public static final String BASIC = "Basic %s";
        public static final String SERVICE_MESSAGE_ID = "serviceMessageId";
        public static final String LOG_TYPE = "logType";
        public static final String DURATION = "duration";
        public static final String HTTP_REQUEST = "http-request";
        public static final String HTTP_RESPONSE = "http-response";
        public static final String RESPONSE_CODE = "responseCode";
        public static final String APP_ID = "SourceAppId";
        public static final String CLIENT_MESSAGE_ID = "clientMessageId";
        public static final String X_FORWARDED_FOR = "x-forwarded-for";
        public static final String TRANSACTION_ID = "transactionId";
        public static final String RESOURCE_CODE = "resourceCode";
        public static final String SERVER_ID = "serverId";
        public static final String STATUS = "status";
        public static final String CODE = "code";
        public static final String URL = "url";
        public static final String SERVICE_PATH = "servicePath";
        public static final String KEYWORD = "keyword";
        private HttpMonitoringInterceptor() {
        }
    }
    public static class Topic {
        public static final String USER_ACTIVITY_LOG_0 = "userActivityLog-out-0";

        private Topic() {
        }
    }

    public static class StatusEntity {
        public static final Integer OFF_RECORD = 1;
        public static final Integer DELETE = 0;
        private StatusEntity() {
        }
    }

    public static class TypeSize {
        public static final String APPLICATION_ZIP = "ZIP";
        public static final String APPLICATION_PDF = "application/pdf";
        public static final String APPLICATION_JPG = "JPG";
        public static final String APPLICATION_JPEG = "JPEG";
        public static final String APPLICATION_PNG = "PNG";
        public static final String APPLICATION_XLSX = "application/xlsx";
        public static final String APPLICATION_XLS = "application/xls";
        public static final String APPLICATION_DOCX = "application/docx";
        public static final String APPLICATION_DOC = "application/doc";
        private TypeSize() {
        }
    }

    public static class SheetNumber {
        public static final int EXCEL_SHEET_FIRST = 0;
        public static final int EXCEL_SHEET_SECOND = 1;
        public static final int EXCEL_SHEET_THIRD = 2;
        private SheetNumber() {
        }
    }

}
