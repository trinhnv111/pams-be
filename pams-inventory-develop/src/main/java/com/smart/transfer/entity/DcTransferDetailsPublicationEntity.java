package com.smart.transfer.entity;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import com.smart.common.BaseEntity;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "wh_DcTransferDetailsPublication")
@SQLDelete(sql = "update card.wh_DcTransferDetailsPublication SET deleted = 1 WHERE id = ?")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class DcTransferDetailsPublicationEntity extends BaseEntity {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "DCTransferDetailsId", nullable = false)
    @EqualsAndHashCode.Include
    private Integer dcTransferDetailsId;

    @Column(name = "IdPublication", nullable = false)
    @EqualsAndHashCode.Include
    private Integer idPublication;

    @Column(name = "ToIdPublication")
    private Integer toIdPublication;

    @Column(name = "CommondityCode52", length = 1024)
    private String commondityCode52;

    @Column(name = "CommondityName52", length = 1024)
    private String commondityName52;

    @Column(name = "Price", precision = 18, scale = 4)
    private BigDecimal price;

    @Column(name = "Ratio", precision = 20, scale = 7)
    private BigDecimal ratio;


    //// them cot luu de biet duoc la phong bi hay ruy bang
//    @Column(name = "CommonGroupCode", length = 205)
//    private String commonGroupCode;

    
    @Transient
    private String keyMapping;

}