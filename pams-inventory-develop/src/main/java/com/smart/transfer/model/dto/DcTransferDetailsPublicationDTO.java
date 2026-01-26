package com.smart.transfer.model.dto;

import com.smart.common.BaseEntity;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class DcTransferDetailsPublicationDTO {

    private Integer id;
    private Integer dcTransferDetailsId;
    private Integer idPublication;
    private Integer toIdPublication;
    private String commondityCode52;
    private String commondityName52;
    private BigDecimal price;
    private BigDecimal ratio;
    private Integer deleted;
    private String keyMapping;

}