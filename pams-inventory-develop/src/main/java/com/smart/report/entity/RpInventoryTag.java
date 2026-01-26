package com.smart.report.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.smart.common.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "wh_InventoryTags")
public class RpInventoryTag extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TagID", nullable = false)
    private Integer id;

    @Column(name = "InventoryID")
    private Integer inventoryID;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transferDetailsId")
    private RpTransferDetail transferDetails;

    @Column(name = "Tag")
    private Integer tag;
}