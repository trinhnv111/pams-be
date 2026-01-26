package com.smart.common.utils;


import com.smart.client.utils.Const;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import com.smart.client.utils.ResponseData;
import com.smart.common.rest_client.MsPamsAdminClient;
import com.smart.common.rest_client.model.response.AdmEmpDTO;

//huydq - SSV - 21/05
@Slf4j
@Service
@RequiredArgsConstructor
public class UserUtils {
    private final MsPamsAdminClient msPamsAdminClient;
    public AdmEmpDTO getUser(String userName) {
        try {
            ResponseData<AdmEmpDTO> response = msPamsAdminClient.getInfoUserByUserName("BAO-CAO-KIEM-KE-KHO-THE", userName);
            return response != null && response.getData() != null ? response.getData() : null;
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Admin Error");
            log.error("Pams_Admin Error: "+ e.getMessage());
            log.error("Error while getting user info for username: {}", userName, e);
            return null;
        }
    }

}

