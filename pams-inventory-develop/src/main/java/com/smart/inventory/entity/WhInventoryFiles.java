package com.smart.inventory.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.smart.constants.Constant;
import com.smart.inventory.utils.DeserializeDateHandler;
import com.smart.inventory.utils.SerializeDateHandler;

import java.time.LocalDateTime;

@Entity
@Table(name = "WH_INVENTORY_FILES")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhInventoryFiles {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "CODE", nullable = false, length = 50)
    private String code;

    @Column(name = "WAREHOUSE_CODE", nullable = false, length = 50)
    private String warehouseCode;

    @Column(name = "WAREHOUSE_NAME", nullable = false, length = 255)
    private String warehouseName;

    @Column(name = "CHECK_LEAD", length = 100)
    private String checkLead;

    @Column(name = "CHECK_DATE")
    @JsonFormat(pattern = Constant.FORMART_DATE_YYYY_MM_DD_T_HH_MM_SS, shape = JsonFormat.Shape.STRING)
    @JsonSerialize(using = SerializeDateHandler.class)
    @JsonDeserialize(using = DeserializeDateHandler.class)
    private LocalDateTime checkDate;

    @Column(name = "CLOSE_DATE")
    @JsonFormat(pattern = Constant.FORMART_DATE_YYYY_MM_DD_T_HH_MM_SS, shape = JsonFormat.Shape.STRING)
    @JsonSerialize(using = SerializeDateHandler.class)
    @JsonDeserialize(using = DeserializeDateHandler.class)
    private LocalDateTime closeDate;

    @Column(name = "STATUS")
    private Integer status;

    @Column(name = "TYPE")
    private Integer type;

}
