package com.smart.disposal_usage.model.dto;

import lombok.*;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class IResponseCommodityConfigDc {


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private String code;
        private String printLocationCode;
    }


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String code;
        private String printLocationCode;
        private String printLocationName;
        private List<PMCommodityConfigDetailDto> list;
    }
}