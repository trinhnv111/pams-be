package com.smart.receipt.data.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.BaseDTO;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AttachmentBBBGDTO extends BaseDTO implements Serializable {
    Integer attachmentId;
    Long admAttachmentID;
    Integer refId;
    AttachmentType type;
    String fileName;
    String fileNameECM;
    String mimeType;
    Integer status;
    LocalDateTime createdDTGUTC;
    LocalDateTime updatedDTGUTC;
    String fullName;
    String approverBy;
    String approverFullName;
    String ecmItemId;
}
