package com.smart.transfer.model.request;

import lombok.*;
import com.smart.transfer.model.dto.DetailActionDTO;

import java.util.List;
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateDetailsRequest {
    private List<DetailActionDTO> details;
    private String type; // CONFIRM hoặc CANCEL
}
