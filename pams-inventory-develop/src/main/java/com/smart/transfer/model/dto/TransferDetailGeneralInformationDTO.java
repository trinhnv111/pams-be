package com.smart.transfer.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransferDetailGeneralInformationDTO  implements Serializable {
    String breadCrumbCode;
    String name;
    Integer quantityOrder;
    List<String> inventoryTag;
    Integer quantityInventory;
    Integer commodityTypeCategoryId;
    Integer transferDetailsId;
    String inventoryParentId;
}
