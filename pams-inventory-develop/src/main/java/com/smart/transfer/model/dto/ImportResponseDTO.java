package com.smart.transfer.model.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ImportResponseDTO {
    private boolean success;
    private String message;
    private List<String> errors;
    private InvTransferOrderDTO order;
}
