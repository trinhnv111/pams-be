package com.smart.transfer.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.transfer.entity.TransferCommon;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InvCommonDto {
    private Integer id;
    private String name;

    public InvCommonDto(TransferCommon input) {
        this.id = input.getId();
        this.name = input.getCommonName();
    }
}
