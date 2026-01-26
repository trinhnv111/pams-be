package com.smart.disposal_usage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.smart.disposal_usage.model.entity.DisposalWhPublicationDetail;

import java.util.List;

public interface DisposalWhPublicationDetailRepository
        extends JpaRepository<DisposalWhPublicationDetail, Long>, JpaSpecificationExecutor<DisposalWhPublicationDetail> {

    DisposalWhPublicationDetail findAllByIdAndDeleted(Integer id, Integer deleted);
    List<DisposalWhPublicationDetail> findAllByIdIn(List<Integer> id);

    List<DisposalWhPublicationDetail> findAllByCodeAndDeleted(String code, int notDelete);

    List<DisposalWhPublicationDetail> findAllByCodeAndDeletedAndInventoryId(String code, Integer deleted, Integer inventoryId);//HoanNNT - SSV - 12/05


}
