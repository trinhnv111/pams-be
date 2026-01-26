package com.smart.receipt.data.repository.inv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvConSupplier;

@Repository
public interface InvSupplierRepository
    extends JpaRepository<InvConSupplier, Long>, JpaSpecificationExecutor<InvConSupplier> {}
