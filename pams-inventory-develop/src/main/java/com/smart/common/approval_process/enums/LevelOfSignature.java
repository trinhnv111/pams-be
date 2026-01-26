package com.smart.common.approval_process.enums;

import lombok.Getter;
import lombok.Setter;

@Getter
public enum LevelOfSignature {
    LAP_BANG("LAP_BANG", "Lập bảng"),
    TRUONG_PHONG("TRUONG_PHONG", "Trưởng phòng\n Nền tảng thẻ & MC"),
    BAN_GIAM_DOC("BAN_GIAM_DOC", "Ban giám đốc");

    final String value;
    final String jobTitle;

    @Setter
    String name;

    LevelOfSignature(String value, String jobTitle) {
        this.value = value;
        this.jobTitle = jobTitle;
    }

}
