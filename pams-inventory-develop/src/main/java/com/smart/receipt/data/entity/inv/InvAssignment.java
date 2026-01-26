package com.smart.receipt.data.entity.inv;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Nationalized;
import com.smart.receipt.data.dto.AttachmentBBBGDTO;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "wh_Assignment")
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvAssignment {
    @Id
    @Column(name = "Id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "AssignmentID", nullable = false)
    private Long assignmentId;

    @Size(max = 128)
    @Nationalized
    @Column(name = "AssignmentCode", length = 128)
    private String assignmentCode;

    @Column(name = "ContractID")
    private Long contractID;

    @Size(max = 128)
    @Nationalized
    @Column(name = "ContractNo", length = 128)
    private String contractNo;

    @Column(name = "ContractForm")
    private Integer contractForm;

    @Column(name = "SupplierID")
    private Integer supplierID;

    @Size(max = 512)
    @Nationalized
    @Column(name = "SupplierName", length = 512)
    private String supplierName;

    @Size(max = 128)
    @Nationalized
    @Column(name = "SupplierCode", length = 128)
    private String supplierCode;

    @Column(name = "SupplierType")
    private Integer supplierType;

    @Size(max = 512)
    @Nationalized
    @Column(name = "ReportNumber", length = 512)
    private String reportNumber;

    @Column(name = "SignDTG")
    private Instant signDTGInstant;

    @Size(max = 256)
    @Nationalized
    @Column(name = "Receiver", length = 256)
    private String receiver;

    @Size(max = 256)
    @Nationalized
    @Column(name = "Approver", length = 256)
    private String approver;

    @Column(name = "Type")
    private Integer type;

    @Column(name = "EligibleGenCode")
    private Integer eligibleGenCode;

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
    private Instant createdDTGInstant;

    @Size(max = 256)
    @Nationalized
    @Column(name = "UpdatedBy", length = 256)
    private String updatedBy;

    @Column(name = "UpdatedDTG")
    private Instant updatedDTG;

    @Nationalized
    @Lob
    @Column(name = "RoleList")
    private String roleList;

    @Column(name = "OrganizationID")
    private Integer organizationID;

    @Column(name = "DonViID")
    private Integer donViID;

    @Column(name = "KhoiID")
    private Integer khoiID;

    @Column(name = "RepresentativeOrganizationID")
    private Integer representativeOrganizationID;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ParentList", length = 256)
    private String parentList;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CreatedFullName", length = 256)
    private String createdFullName;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ReceiverFullName", length = 256)
    private String receiverFullName;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Size(max = 255)
    @Nationalized
    @Column(name = "SendApproveBy")
    private String sendApproveBy;

    @Size(max = 255)
    @Nationalized
    @Column(name = "ApproveBy")
    private String approveBy;

    @Size(max = 255)
    @Nationalized
    @Column(name = "SendApproveDTG")
    private String sendApproveDTG;

    @Column(name = "ApproveDTG")
    private Instant approveDTG;

    @Column(name = "IsAutoGenerateRN")
    private Integer isAutoGenerateRN;

    @Size(max = 50)
    @Nationalized
    @Column(name = "GoodsReceiptNoteCode", length = 50)
    private String goodsReceiptNoteCode;

    // Trường này sẽ không ánh xạ với database

    @Transient
    private Long assignmentType;

    @Transient
    @JsonProperty("signDtg")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate signDtg;

    @Transient
    private String note; ///CR_005

    @Transient
    private List<AttachmentBBBGDTO> attachments; ///CR_002


}