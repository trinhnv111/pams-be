package com.smart.transfer.model.dto;

import java.util.List;
import java.util.Map;

public class ImportResultWithFile {
    private final String resultMessage;
    private final byte[] errorFile;
    private final Map<Integer, List<String>> rowErrors;

    private final InvTransferOrderDTO order;

    public ImportResultWithFile(String resultMessage, byte[] errorFile, Map<Integer, List<String>> rowErrors) {
        this.resultMessage = resultMessage;
        this.errorFile = errorFile;
        this.rowErrors = rowErrors;
        this.order=new InvTransferOrderDTO();
    }

    public ImportResultWithFile(String resultMessage, byte[] errorFile, Map<Integer, List<String>> rowErrors,
                                InvTransferOrderDTO order) {
        this.resultMessage = resultMessage;
        this.errorFile = errorFile;
        this.rowErrors = rowErrors;
        this.order = order;
    }

    public String getResultMessage() {
        return resultMessage;
    }

    public byte[] getErrorFile() {
        return errorFile;
    }

    public Map<Integer, List<String>> getRowErrors() {
        return rowErrors;
    }

    public InvTransferOrderDTO getOrder() {
        return order;
    }
}
