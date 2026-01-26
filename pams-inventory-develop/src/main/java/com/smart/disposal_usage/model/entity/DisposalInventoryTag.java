package com.smart.disposal_usage.model.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.smart.client.utils.DateUtils;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;

@Entity
@Table(name = "wh_InventoryTags")
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class DisposalInventoryTag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TagID", nullable = false)
    @EqualsAndHashCode.Include
    @ToString.Include
    private Integer tagID;

    @Column(name = "InventoryID")
    private Integer inventoryID;

    @Column(name = "Tag")
    private String tag;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "CreatedBy", length = 50, updatable = false)
    @CreatedBy
    private String createdBy;

    @Column(name = "CreatedDTG", updatable = false)
    @CreatedDate
    @JsonFormat(pattern = DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime createdDTG;

    @Column(name = "UpdatedBy", length = 50, insertable = false)
    @LastModifiedBy
    private String updatedBy;

    @Column(name = "UpdatedDTG", insertable = false)
    @LastModifiedDate
    @JsonFormat(pattern = DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime updatedDTG;


    // nơi in
    @Column(name = "PrintLocation", length = 128)
    private String printLocation;

    // phí ấn phẩm
    @Column(name = "UnitPricePublication", precision = 18, scale = 4)
    private BigDecimal unitPricePublication;

    @Column(name = "PersonalizedPrice")
    private BigInteger personalizedPrice;


    @Column(name = "Version")
    private Integer version;

    @Column(name = "customerName")
    private String customerName;

    @Column(name = "customerCode")
    private String customerCode;

}

