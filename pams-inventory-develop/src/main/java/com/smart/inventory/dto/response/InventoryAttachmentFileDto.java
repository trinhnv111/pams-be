package com.smart.inventory.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryAttachmentFileDto {

    private Long id;
    private String fileName;
    private String uploadDate;
    private String uploadUser;
    private Integer status;
    private Integer admAttachmentId;
    private Integer type;

}

