package com.smart.disposal_usage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.smart.disposal_usage.model.entity.DisposalInventoryTag;

import java.util.Collection;
import java.util.List;


@Repository
public interface DisposalInventoryTagRepository extends JpaRepository<DisposalInventoryTag, Integer>,
        JpaSpecificationExecutor<DisposalInventoryTag> {
    List<DisposalInventoryTag> findAllByTagInAndStatusAndDeleted(List<String> tag,
                                                                 Integer status, Integer deleted);
    List<DisposalInventoryTag> findAllByInventoryIDInAndStatusAndDeleted(List<Integer> inventoryID, Integer status, Integer deleted);
}

