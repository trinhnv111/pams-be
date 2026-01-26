package com.smart.common.rest_client.model.moffice;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.smart.client.validate.constraint.TrimToNullString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MOFileCommonUploadRequest {
    @JsonDeserialize(using = TrimToNullString.class)
    private String fileName;
    @JsonDeserialize(using = TrimToNullString.class)
    private String savedPath;
    @JsonDeserialize(using = TrimToNullString.class)
    private String storage;
    private Long fileType;
    @JsonDeserialize(using = TrimToNullString.class)
    private String ecmDocId;
    @JsonDeserialize(using = TrimToNullString.class)
    private String uploadedPath;
    private Long fileEntryId;
    private Boolean isMarkedAsDeleted;
    private Integer attachmentId;
    private Boolean isSaveNewFile;
    private String contentType;
}
