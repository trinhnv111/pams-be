package com.smart.transfer.model.dto;

import java.util.List;
import java.util.Map;

public class ImportResult<T> {
    private final List<T> results;
    private final Map<Integer, List<String>> rowErrors;

    public ImportResult(List<T> results, Map<Integer, List<String>> rowErrors) {
        this.results = results;
        this.rowErrors = rowErrors;
    }

    public List<T> getResults() {
        return results;
    }

    public Map<Integer, List<String>> getRowErrors() {
        return rowErrors;
    }

    public boolean hasErrors() {
        return !rowErrors.isEmpty();
    }
}