package com.trading.protection.controller;

import com.trading.protection.domain.PrivacyRole;
import com.trading.protection.dto.CreateCustomerRequest;
import com.trading.protection.dto.ProtectedCustomerDto;
import com.trading.protection.service.CustomerPrivacyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 【職責】客戶 Privacy HTTP API（建立／查詢／Token 查找）。
 * <p>【技巧】角色由 {@code X-Privacy-Role} 標頭決定；禁止 Controller 直呼 Repository。
 * <p>【概念】API 預設回傳去識別化視圖；解密為特權操作。
 */
@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customer Privacy")
public class CustomerPrivacyController {

    public static final String ROLE_HEADER = "X-Privacy-Role";
    public static final String ACTOR_HEADER = "X-Actor";

    private final CustomerPrivacyService service;

    public CustomerPrivacyController(CustomerPrivacyService service) {
        this.service = service;
    }

    /**
     * 【職責】建立客戶並寫入受保護資料。
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "建立受保護客戶（PII → 密文＋Token＋泛化）")
    public ProtectedCustomerDto create(
            @Valid @RequestBody CreateCustomerRequest request,
            @RequestHeader(value = ROLE_HEADER, required = false) String roleHeader
    ) {
        return service.create(request, PrivacyRole.fromHeader(roleHeader));
    }

    /**
     * 【職責】依 ID 取得客戶；{@code reveal=true} 需 OFFICER。
     */
    @GetMapping("/{id}")
    @Operation(summary = "取得客戶（預設遮罩；reveal 需 OFFICER）")
    public ProtectedCustomerDto get(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean reveal,
            @RequestHeader(value = ROLE_HEADER, required = false) String roleHeader,
            @RequestHeader(value = ACTOR_HEADER, required = false, defaultValue = "anonymous") String actor
    ) {
        return service.getById(id, reveal, PrivacyRole.fromHeader(roleHeader), actor);
    }

    /**
     * 【職責】以 Email 或身分證查找（HMAC Token 比對）。
     */
    @GetMapping("/lookup")
    @Operation(summary = "以 Email／身分證查找（OPERATOR＋）")
    public ProtectedCustomerDto lookup(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String nationalId,
            @RequestHeader(value = ROLE_HEADER, required = false) String roleHeader
    ) {
        return service.lookup(email, nationalId, PrivacyRole.fromHeader(roleHeader));
    }
}
