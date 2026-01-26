package com.smart.common.approval_process.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
@RequiredArgsConstructor
public enum CommonTypeEnum {
    CM001("CM001", "Loại điều chuyển"),
    CM010("CM010", "Hình thức nhập"),
    CM002("CM002", "Loại nhu cầu"),
    CM003("CM003", "Loại thẻ"),
    CM004("CM004", "Loại sản phẩm"),
    CM005("CM005", ""),
    CM006("CM006", ""),
    CM007("CM007", "Chất liệu"),
    P_OTHER("", "Khác");

    private static final Map<String, CommonTypeEnum> mapIds =
            Arrays.stream(values())
                    .collect(Collectors.toMap(CommonTypeEnum::getType, Function.identity()));
    private final String type;

    private final String typeName;

    public static CommonTypeEnum get(String type) {
        return mapIds.get(type);
    }

    public static CommonTypeEnum getOrDefault(String type) {
        return mapIds.getOrDefault(type, P_OTHER);
    }
}
