package com.trading.protection.service;

import com.trading.protection.domain.PrivacyRole;
import com.trading.protection.domain.ProtectedCustomer;
import com.trading.protection.dto.CreateCustomerRequest;
import com.trading.protection.dto.ProtectedCustomerDto;
import com.trading.protection.repository.ProtectedCustomerRepository;
import com.trading.protection.service.DeIdentificationService.RevealedView;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * 【職責】客戶 Privacy 用例：建立、查詢、依 Token 查找、依角色決定是否解密。
 * <p>【技巧】Controller 不直接碰 Repository；解密成功才呼叫 {@link AuditService}。
 * <p>【概念】欄位保護政策集中在此，避免各 API 各自實作加密。
 */
@Service
public class CustomerPrivacyService {

    private final ProtectedCustomerRepository repository;
    private final DeIdentificationService deIdentification;
    private final AuditService auditService;
    private final com.trading.protection.crypto.KeyManagementService keys;

    public CustomerPrivacyService(
            ProtectedCustomerRepository repository,
            DeIdentificationService deIdentification,
            AuditService auditService,
            com.trading.protection.crypto.KeyManagementService keys
    ) {
        this.repository = repository;
        this.deIdentification = deIdentification;
        this.auditService = auditService;
        this.keys = keys;
    }

    /**
     * 【職責】建立受保護客戶。
     */
    @Transactional
    public ProtectedCustomerDto create(CreateCustomerRequest request, PrivacyRole role) {
        ProtectedCustomer row = deIdentification.protect(request);
        ProtectedCustomer saved = repository.save(row);
        return toDto(saved, false, role, "system", false);
    }

    /**
     * 【職責】依 ID 取得客戶視圖；reveal 需 OFFICER。
     */
    @Transactional
    public ProtectedCustomerDto getById(Long id, boolean reveal, PrivacyRole role, String actor) {
        ProtectedCustomer row = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "customer not found"));
        return toDto(row, reveal, role, actor, true);
    }

    /**
     * 【職責】以 Email 或身分證查找（需 OPERATOR／OFFICER）。
     */
    @Transactional(readOnly = true)
    public ProtectedCustomerDto lookup(String email, String nationalId, PrivacyRole role) {
        if (!role.canLookupByToken()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "lookup requires OPERATOR or OFFICER");
        }
        String tenant = keys.tenantId();
        ProtectedCustomer row;
        if (email != null && !email.isBlank()) {
            String token = deIdentification.emailTokenOf(email);
            row = repository.findByEmailTokenAndTenantId(token, tenant)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "customer not found"));
        } else if (nationalId != null && !nationalId.isBlank()) {
            String token = deIdentification.nationalIdTokenOf(nationalId);
            row = repository.findByNationalIdTokenAndTenantId(token, tenant)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "customer not found"));
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email or nationalId required");
        }
        // lookup 預設遮罩；解密走 getById?reveal=true
        RevealedView view = deIdentification.toView(row, false);
        return mapDto(row, view);
    }

    private ProtectedCustomerDto toDto(
            ProtectedCustomer row,
            boolean reveal,
            PrivacyRole role,
            String actor,
            boolean allowAudit
    ) {
        boolean doReveal = reveal && role.canReveal();
        if (reveal && !role.canReveal()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "reveal requires OFFICER");
        }
        RevealedView view = deIdentification.toView(row, doReveal);
        if (doReveal && allowAudit) {
            auditService.recordDecrypt(row.getId(), actor, role, "name,phone,email");
        }
        return mapDto(row, view);
    }

    private static ProtectedCustomerDto mapDto(ProtectedCustomer row, RevealedView view) {
        return new ProtectedCustomerDto(
                row.getId(),
                view.name(),
                view.phone(),
                view.email(),
                view.nationalIdHint(),
                row.getAddressGeneralized(),
                row.getAgeBand(),
                row.getEmailToken(),
                row.getNationalIdToken(),
                row.getKeyVersion(),
                view.revealed()
        );
    }
}
