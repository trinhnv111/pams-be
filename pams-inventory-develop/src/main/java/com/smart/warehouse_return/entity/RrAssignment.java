package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;
import com.smart.common.enums.Status;
import com.smart.common.enums.StatusConverter;
import com.smart.common.enums.SupplierType;

import java.time.LocalDateTime;

@Entity
@Table(name = "wh_Assignment")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_assignment", allocationSize = 1)
public class RrAssignment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AssignmentID")
    private Integer assignmentId;

    @Column(name = "AssignmentCode", length = 128)
    private String assignmentCode;

    @Column(name = "ContractID")
    private Integer contractId;

    @Column(name = "ContractNo", length = 128)
    private String contractNo;

    @Column(name = "ContractForm")
    private Integer contractForm;

    @Column(name = "SupplierID")
    private Integer supplierId;

    @Column(name = "SupplierName", length = 512)
    private String supplierName;

    @Column(name = "SupplierCode", length = 128)
    private String supplierCode;

    @Column(name = "SupplierType")
    @Convert(converter = StatusConverter.class)
    private SupplierType supplierType;

    @Column(name = "ReportNumber", length = 512)
    private String reportNumber;

    @Column(name = "SignDTG")
    private LocalDateTime signDTG;

    @Column(name = "Receiver", length = 256)
    private String receiver;

    @Column(name = "Approver", length = 256)
    private String approver;

    @Column(name = "Type")
    private Integer type;

    @Column(name = "EligibleGenCode")
    private Integer eligibleGenCode;

    @Column(name = "Status")
    @Convert(converter = StatusConverter.class)
    private Status status;

    @Column(name = "RoleList", columnDefinition = "nvarchar(max)")
    private String roleList;

    @Column(name = "OrganizationID")
    private Integer organizationId;

    @Column(name = "DonViID")
    private Integer donViId;

    @Column(name = "KhoiID")
    private Integer khoiId;

    @Column(name = "RepresentativeOrganizationID")
    private Integer representativeOrganizationId;

    @Column(name = "ParentList", length = 256)
    private String parentList;

    @Column(name = "CreatedFullName", length = 256)
    private String createdFullName;

    @Column(name = "ReceiverFullName", length = 256)
    private String receiverFullName;

    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Column(name = "SendApproveBy", length = 255)
    private String sendApproveBy;

    @Column(name = "ApproveBy", length = 255)
    private String approveBy;

    @Column(name = "SendApproveDTG", length = 255)
    private String sendApproveDTG;

    @Column(name = "ApproveDTG")
    private LocalDateTime approveDTG;

    @Column(name = "IsAutoGenerateRN")
    private Integer isAutoGenerateRN;

}