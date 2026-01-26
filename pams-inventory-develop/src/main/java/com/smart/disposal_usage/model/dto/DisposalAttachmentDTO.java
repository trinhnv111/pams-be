package com.smart.disposal_usage.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.BaseDTO;
import com.smart.common.enums.Status;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DisposalAttachmentDTO extends BaseDTO implements Serializable {
    Integer attachmentId;
    Integer admAttachmentId;
    Integer refId;
    AttachmentType type;
    String fileName;
    String fileNameECM;
    String mimeType;
    Status status;
    LocalDateTime createdDTGUTC;
    LocalDateTime updatedDTGUTC;
    String fullName;
    String approverBy;
    String approverFullName;
}
