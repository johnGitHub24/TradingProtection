package com.trading.protection.repository;

import com.trading.protection.domain.ProtectedCustomer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 【職責】受保護客戶資料存取（僅 Token／密文查詢）。
 */
public interface ProtectedCustomerRepository extends JpaRepository<ProtectedCustomer, Long> {

    Optional<ProtectedCustomer> findByEmailTokenAndTenantId(String emailToken, String tenantId);

    Optional<ProtectedCustomer> findByNationalIdTokenAndTenantId(String nationalIdToken, String tenantId);
}
