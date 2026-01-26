package com.smart.client.security;

import com.smart.client.security.model.GlobalConfigDTO;
import lombok.Data;
import org.springframework.stereotype.Component;

@Component
@Data
public class GlobalConfig {
    private volatile GlobalConfigDTO data;
}
