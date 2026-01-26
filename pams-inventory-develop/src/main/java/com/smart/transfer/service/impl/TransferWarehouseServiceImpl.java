package com.smart.transfer.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.transfer.entity.TransferWarehouse;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.TransferWarehouseService;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
public class TransferWarehouseServiceImpl implements TransferWarehouseService {

    private final TransferWarehouseRepository transferWarehouseRepository;


    @Override
    public List<TransferWarehouse> getListWarehouse() {
        return transferWarehouseRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);
    }
}
