package com.smart.warehouse_return.model.dto;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManualSaveResult {
    private final List<ReturnReceiptDetailsDTO> savedDtos;
    private final Map<Integer, List<String>> rowErrors;

    public ManualSaveResult(List<ReturnReceiptDetailsDTO> savedDtos, Map<Integer, List<String>> rowErrors) {
        this.savedDtos = savedDtos != null ? savedDtos : Collections.emptyList();
        this.rowErrors = rowErrors != null ? rowErrors : new HashMap<>();
    }

    public List<ReturnReceiptDetailsDTO> getSavedDtos() { return savedDtos; }
    public Map<Integer, List<String>> getRowErrors() { return rowErrors; }
    public boolean hasErrors() { return !rowErrors.isEmpty(); }
}
