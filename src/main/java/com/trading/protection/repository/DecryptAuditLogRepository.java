package com.trading.protection.repository;

import com.trading.protection.domain.DecryptAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 【職責】解密稽核紀錄存取。
 */
public interface DecryptAuditLogRepository extends JpaRepository<DecryptAuditLog, Long> {

    List<DecryptAuditLog> findTop50ByOrderByOccurredAtDesc();
}
