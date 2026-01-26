package com.smart.common.approval_process.model.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailTemplateRequestDTO {
    private String code;
    private String name;
    private Integer templateType;
    private Integer status;
    private String subject;
    private String description;
    private String content;
}
