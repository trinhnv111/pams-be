package com.smart.common.print_material.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "wh_Common_Card")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrintMaterialCommon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CommonID", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Column(name = "CommonType", length = 50)
    private String commonType;

    @Size(max = 50)
    @Column(name = "CommonCode", length = 50)
    private String commonCode;

    @Size(max = 200)
    @Column(name = "CommonName", length = 200)
    private String commonName;

    @Size(max = 500)
    @Column(name = "Description", length = 500)
    private String description;

    @Size(max = 250)
    @Column(name = "CreatedBy", length = 250)
    private String createdBy;

    @Column(name = "CreatedDTG")
    private LocalDateTime createdDTG;

    @Size(max = 250)
    @Column(name = "UpdatedBy", length = 250)
    private String updatedBy;

    @Column(name = "UpdatedDTG")
    private LocalDateTime updatedDTG;

}