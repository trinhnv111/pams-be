package com.smart.transfer.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

public interface TransferBackgroundService {

    void importNormalCard(byte[] file, Integer transferOrderId,String currentUser, String fileName,
                          String token , String resourceCode, String resourceId,
                          String clientMessageId);

}
