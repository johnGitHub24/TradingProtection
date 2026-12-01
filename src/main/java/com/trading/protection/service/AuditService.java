package com.trading.protection.service;

import com.trading.protection.domain.DecryptAuditLog;
import com.trading.protection.domain.PrivacyRole;
import com.trading.protection.dto.DecryptAuditDto;
import com.trading.protection.repository.DecryptAuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 【職責】解密行為稽核：持久化＋結構化日誌（禁止寫入原始 PII）。
 * <p>【技巧】日誌只記 customerId／actor／fields。
 * <p>【概念】金融合規：誰在何時解密了哪一筆。
 */
@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final DecryptAuditLogRepository repository;

    public AuditService(DecryptAuditLogRepository repository) {
        this.repository = repository;
    }

    /**
     * 【職責】記錄一次解密事件。
     */
    @Transactional
    public void recordDecrypt(Long customerId, String actor, PrivacyRole role, String fields) {
        DecryptAuditLog row = DecryptAuditLog.of(customerId, actor, role.name(), fields);
        repository.save(row);
        log.info("privacy.decrypt audit customerId={} actor={} role={} fields={}",
                customerId, actor, role, fields);
    }

    /**
     * 【職責】列出最近稽核紀錄。
     */
    @Transactional(readOnly = true)
    public List<DecryptAuditDto> recent() {
        return repository.findTop50ByOrderByOccurredAtDesc().stream()
                .map(r -> new DecryptAuditDto(
                        r.getId(),
                        r.getCustomerId(),
                        r.getActor(),
                        r.getPrivacyRole(),
                        r.getFields(),
                        r.getOccurredAt()
                ))
                .toList();
    }
}
