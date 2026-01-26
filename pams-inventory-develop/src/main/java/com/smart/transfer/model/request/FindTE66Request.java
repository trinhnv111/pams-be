package com.smart.transfer.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FindTE66Request {
    String productType;
    String cardRank;
    String cardBlank;
    String blankType;
}


