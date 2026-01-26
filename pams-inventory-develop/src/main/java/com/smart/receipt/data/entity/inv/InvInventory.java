package com.smart.receipt.data.entity.inv;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "wh_inventory")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InvInventory {

  @Id
  @Column(name = "inventoryId")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long inventoryId;

  @Column(name = "commodityTypeCategoryID")
  private Long commodityTypeCategoryID;

  @Column(name = "wareHouseID")
  private Long wareHouseID;

  @Column(name = "GoodsReceiptNoteDetailID")
  private Long goodsReceiptNoteDetailID;

  @Column(name = "CommodityTypeCategoryIDL1")
  private Long commodityTypeCategoryIDL1;

  @Size(max = 1024)
  @Nationalized
  @Column(name = "CommodityNameL1", length = 1024)
  private String commodityNameL1;

  @Size(max = 256)
  @Nationalized
  @Column(name = "CommodityCodeL1", length = 256)
  private String commodityCodeL1;

  @Column(name = "CommodityTypeCategoryIDL2")
  private Long commodityTypeCategoryIDL2;

  @Size(max = 1024)
  @Nationalized
  @Column(name = "CommodityNameL2", length = 1024)
  private String commodityNameL2;

  @Size(max = 256)
  @Nationalized
  @Column(name = "CommodityCodeL2", length = 256)
  private String commodityCodeL2;

  @Column(name = "Quantity")
  private Integer quantity;

  @Column(name = "UnitPrice", precision = 18, scale = 4)
  private BigDecimal unitPrice;

  @Column(name = "TotalAmount", precision = 18, scale = 4)
  private BigDecimal totalAmount;

  @Size(max = 250)
  @Nationalized
  @Column(name = "CreatedBy", length = 250)
  private String createdBy;

  @Column(name = "CreatedDTG")
  private LocalDateTime createdDTG;

  @Size(max = 250)
  @Nationalized
  @Column(name = "UpdatedBy", length = 250)
  private String updatedBy;

  @Column(name = "UpdatedDTG")
  private LocalDateTime updatedDTG;

  @Column(name = "Deleted")
  private Integer deleted;

  @Column(name = "InventoryParentId")
  private String inventoryParentId;

  @Column(name = "InputCode", length = 256)
  private String inputCode;
}
