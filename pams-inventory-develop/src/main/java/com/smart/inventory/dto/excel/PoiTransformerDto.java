package com.smart.inventory.dto.excel;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class PoiTransformerDto {
    private String relativeTemplatePath;
    private Map<String, Object> mapBeanParams;
    private String outPath;
    private String fileName;
    private Map<String, String> template2ResultSheets;
    private Map<String, String> hideSheets;

    public Map<String, String> getTemplate2ResultSheets() {
        if (template2ResultSheets == null) {
            template2ResultSheets = new HashMap<>();
        }
        return template2ResultSheets;
    }

    public Map<String, String> getHideSheets() {
        if (hideSheets == null) {
            hideSheets = new HashMap<>();
        }
        return hideSheets;
    }
}


