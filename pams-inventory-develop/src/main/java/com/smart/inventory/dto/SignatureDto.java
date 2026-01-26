package com.smart.inventory.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SignatureDto {

    private String signer;
    private String position;
    private Integer cellIndex;

}

