package com.smart.transfer.model.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryImportResponse {
    Integer id;
    String commodityNameL2;
    String commodityCodeL2;

}
