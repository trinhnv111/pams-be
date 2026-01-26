package com.smart.common.approval_process.service;

import com.smart.common.approval_process.model.dto.MOfficeResultDTO;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;
import jakarta.servlet.http.HttpServletRequest;

public interface ApprovalService {
    Object approveStart(BaseMoRequest request, Integer refType, HttpServletRequest httpRequest);
    Object updateStatusForMo(MOfficeResultDTO mOfficeResultDTO, Integer refType, HttpServletRequest httpRequest);
    Object updateStatusForExternal(Long refId, Integer refType);


}
