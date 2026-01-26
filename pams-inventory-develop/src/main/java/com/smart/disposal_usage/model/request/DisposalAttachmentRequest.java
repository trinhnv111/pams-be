package com.smart.disposal_usage.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;
import com.smart.common.enums.AttachmentType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DisposalAttachmentRequest {
    Long refId;
    MultipartFile file;
    AttachmentType type;
    String description;
    String code;
}