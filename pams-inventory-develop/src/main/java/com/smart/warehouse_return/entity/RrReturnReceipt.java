package com.smart.warehouse_return.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;
import com.smart.warehouse_return.model.dto.ReceiptDetailDTO;

import java.time.Instant;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table(name = "wh_ReturnReceipt")
public class RrReturnReceipt extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ReturnReceiptID", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "WarehouseID")
    private Integer warehouseID;

    @Column(name = "CreatedByID")
    private Integer createdByID;

    @Size(max = 250)
    @Nationalized
    @Column(name = "CreatedFullName", length = 250)
    private String createdFullName;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverBy", length = 256)
    private String approverBy;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Column(name = "ApproverDTG")
    private Instant approverDTG;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "SaveDraft")
    private Integer saveDraft;

    @Column(name = "TypeID")
    private String typeID;

    @Column(name = "ReturnBase", length = 50)
    private String returnBase;

    @Column(name = "ReturnReason")
    @Nationalized
    private String returnReason;

    @Column(name = "CreatorID")
    private String creatorId;

    // ========== Thông tin người ký - Đề nghị hạch toán ==========
    @Nationalized
    @Column(name = "ProposerName", length = 256)
    private String proposerName;           // Người đề nghị (1)

    @Nationalized
    @Column(name = "UnitInChargeApproval", length = 256)
    private String unitHeadName;           // Phụ trách đơn vị (2)

    @Nationalized
    @Column(name = "LeaderApproval", length = 256)
    private String directorName;           // Lãnh đạo (3)

    // ========== Thông tin người ký - Bảng kê hoàn phí ==========
    @Nationalized
    @Column(name = "Creat", length = 256)
    private String feeCreatorName;         // Lập bảng

    @Nationalized
    @Column(name = "DeputyManager", length = 256)
    private String deputyName;             // Phó phòng

    @Transient
    List<ReceiptDetailDTO> receiptDetails;
    @Transient
    String warehouseName;
    @Transient
    String warehouseCode;
    @Transient
    String commonName;
    @Transient
    String commonCode;
}