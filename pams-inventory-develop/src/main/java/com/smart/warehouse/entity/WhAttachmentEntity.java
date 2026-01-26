package com.smart.warehouse.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.smart.client.utils.DateUtils;
import com.smart.client.validate.annotation.ExcludeField;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;
import com.smart.common.enums.AttachmentType;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
@Entity
@Table(name = "wh_Attachment")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class WhAttachmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AttachmentID")
    private Integer attachmentId;

    @Column(name = "Adm_AttachmentID")
    private Integer admAttachmentId;

    @Column(name = "RefID")
    private Integer refId;

    @Column(name = "Type")
    @Enumerated(EnumType.ORDINAL)
    private AttachmentType type;

    @Column(name = "FileName", length = 256)
    private String fileName;

    @Column(name = "FileNameECM", length = 256)
    private String fileNameECM;

    @Column(name = "MimeType", length = 256)
    private String mimeType;

    @Column(name = "Status")
    private Integer status;


    @Column(name = "CreatedDTGUTC")
    private LocalDateTime createdDTGUTC;

    @Column(name = "UpdatedDTGUTC")
    private LocalDateTime updatedDTGUTC;

    @Column(name = "FullName", length = 256)
    private String fullName;

    @Column(name = "ApproverBy", length = 256)
    private String approverBy;

    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Size(max = 50)
    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "CreatorID")
    private String creatorId;
    @Column(name = "FileApproval")
    private Integer fileApproval; // 0: không trình ký MO, 1: Trình ký MO

    @Column(name = "ECMItemID", length = 256)
    private String ecmItemId;

    @Column(name = "FileError")
    private Integer fileError; // 0: Không phải file log lỗi, 1: Là file log lỗi

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "Version")
    private Integer version;

    @Column(name = "CreatedBy", length = 50, updatable = false)
    private String createdBy;

    @Column(name = "CreatedDTG", updatable = false)
    @CreatedDate
    @JsonFormat(pattern = DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime createdDTG;

    @Column(name = "UpdatedBy", length = 50, insertable = false)
    private String updatedBy;

    @Column(name = "UpdatedDTG", insertable = false)
    @LastModifiedDate
    @JsonFormat(pattern = DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime updatedDTG;

}