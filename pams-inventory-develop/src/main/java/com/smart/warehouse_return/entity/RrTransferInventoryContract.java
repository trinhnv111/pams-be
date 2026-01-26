package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "wh_TransferInventoryContract")
public class RrTransferInventoryContract extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TransferInventoryContractID", nullable = false)
    private Integer id;

    @NotNull
    @Column(name = "TransferDetailsID", nullable = false)
    private Integer transferDetailsID;

    @NotNull
    @Column(name = "InventoryID", nullable = false)
    private Integer inventoryID;

    @Size(max = 128)
    @Nationalized
    @Column(name = "ContractNo", length = 128)
    private String contractNo;

    @Size(max = 50)
    @Nationalized
    @Column(name = "AssignmentCode", length = 50)
    private String assignmentCode;

    @Column(name = "TransferQuantity")
    private Integer transferQuantity;


}