package com.smart.inventory.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.constants.Constant;
import com.smart.common.approval_process.model.request.BaseRequest;
import com.smart.inventory.utils.DeserializeDateHandler;
import com.smart.inventory.utils.SerializeDateHandler;

import java.time.LocalDateTime;

@Getter
@Setter
public class SearchWhInventoryFileRequest extends BaseRequest {

    private String warehouseCode;

    private String checkLead;

    @DateTimeFormat(pattern = Constant.FORMART_DATE_YYYY_MM_DD_T_HH_MM_SS)
    @JsonFormat(pattern = Constant.FORMART_DATE_YYYY_MM_DD_T_HH_MM_SS, shape = JsonFormat.Shape.STRING)
    @JsonSerialize(using = SerializeDateHandler.class)
    @JsonDeserialize(using = DeserializeDateHandler.class)
    private LocalDateTime checkDate;

    @DateTimeFormat(pattern = Constant.FORMART_DATE_YYYY_MM_DD_T_HH_MM_SS)
    @JsonFormat(pattern = Constant.FORMART_DATE_YYYY_MM_DD_T_HH_MM_SS, shape = JsonFormat.Shape.STRING)
    @JsonSerialize(using = SerializeDateHandler.class)
    @JsonDeserialize(using = DeserializeDateHandler.class)
    private LocalDateTime closeDate;

    private Integer status;

    @NotNull(message = "Loại kiểm kê không được để trống")
    private Integer type;
}
