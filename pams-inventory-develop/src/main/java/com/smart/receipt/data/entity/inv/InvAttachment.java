package com.smart.receipt.data.entity.inv;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "wh_Attachment")
public class InvAttachment {
    @Id
    @Column(name = "AttachmentID", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "Adm_AttachmentID")
    private Integer admAttachmentid;

    @Column(name = "RefID")
    private Integer refID;

    @Column(name = "Type")
    private Integer type;

    @Size(max = 256)
    @Nationalized
    @Column(name = "FileName", length = 256)
    private String fileName;

    @Size(max = 256)
    @Nationalized
    @Column(name = "FileNameECM", length = 256)
    private String fileNameECM;

    @Size(max = 256)
    @Nationalized
    @Column(name = "MimeType", length = 256)
    private String mimeType;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "Version")
    private Integer version;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CreatedBy", length = 256)
    private String createdBy;

    @Column(name = "CreatedDTG")
    private Instant createdDTG;

    @Size(max = 256)
    @Nationalized
    @Column(name = "UpdatedBy", length = 256)
    private String updatedBy;

    @Column(name = "UpdatedDTG")
    private Instant updatedDTG;

    @Column(name = "CreatedDTGUTC")
    private Instant createdDTGUTC;

    @Column(name = "UpdatedDTGUTC")
    private Instant updatedDTGUTC;

    @Size(max = 256)
    @Nationalized
    @Column(name = "FullName", length = 256)
    private String fullName;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverBy", length = 256)
    private String approverBy;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Column(name = "FileError")
    private Integer fileError; // 0: Không phải file log lỗi, 1: Là file log lỗi

    @Column(name = "Code", length = 50)
    private String code;

}