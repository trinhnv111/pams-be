package com.smart.warehouse_return.services;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.warehouse_return.entity.RrCommodityTypeCategory;
import com.smart.warehouse_return.entity.RrReturnReceipt;
import com.smart.warehouse_return.model.dto.*;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;
import com.smart.warehouse_return.model.request.ReturnReceiptRequest;
import com.smart.warehouse_return.model.response.ReturnReceiptResponse;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface RrReturnReceiptService {

    List<RrCommodityTypeCategory> findAllByLevel(Integer warehouseId);

    Page<ReturnReceiptDto> search(ReturnReceiptRequest req);

    ReturnReceiptGeneralInformationProjection getGeneralInformationById(Integer id);

    Page<ReturnReceiptDetailDto> searchDetail(ReturnReceiptDetailSearchRequest request);

    void updateStatus(Long Id, int Status);

    ReturnReceiptSaveDTO findGeneraInformation();

    RrReturnReceipt create(ReturnReceiptRequest request);

    InputStream importFileExcel(Integer id, boolean idImport, MultipartFile file) throws IOException, ApplicationException;

    void createStep2(List<ReceiptDetailDTO> request);

    ReturnReceiptResponse.TransferOrderQuantity getQuantityByTransferOrder(String code);

    void softDelete(Integer id);

    byte[] exportToExcelBinary(ReturnReceiptRequest returnReceiptRequest);

    RrReturnReceipt findById(Integer id);

    RrReturnReceipt updateStep1(Integer id, ReturnReceiptRequest request);
    RrReturnReceipt updateDeleted(Long Id);
}

