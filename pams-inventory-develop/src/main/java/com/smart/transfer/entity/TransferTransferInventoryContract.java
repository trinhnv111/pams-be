package com.smart.transfer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_TransferInventoryContract")
public class TransferTransferInventoryContract extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TransferInventoryContractID")
    private Integer transferInventoryContractId;

    @Column(name = "TransferDetailsID")
    private Integer transferDetailsId;

    @Column(name = "InventoryID")
    private Integer inventoryId;

    @Size(max = 128)
    @Column(name = "ContractNo", length = 128)
    private String contractNo;

    @Size(max = 50)
    @Column(name = "AssignmentCode", length = 50)
    private String assignmentCode;

    @Column(name = "TransferQuantity")
    private Integer transferQuantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TransferDetailsID", insertable = false, updatable = false)
    private TransferTransferDetail transferDetails;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "InventoryID", insertable = false, updatable = false)
    private TransferInventory inventory;
}
