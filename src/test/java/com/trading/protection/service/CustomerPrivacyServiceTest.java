package com.trading.protection.service;

import com.trading.protection.crypto.KeyManagementService;
import com.trading.protection.domain.PrivacyRole;
import com.trading.protection.domain.ProtectedCustomer;
import com.trading.protection.dto.CreateCustomerRequest;
import com.trading.protection.dto.ProtectedCustomerDto;
import com.trading.protection.repository.ProtectedCustomerRepository;
import com.trading.protection.service.DeIdentificationService.RevealedView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * PRIV-002 — 角色控管：reveal 需 OFFICER 且寫 Audit。
 */
@ExtendWith(MockitoExtension.class)
class CustomerPrivacyServiceTest {

    @Mock
    private ProtectedCustomerRepository repository;
    @Mock
    private DeIdentificationService deIdentification;
    @Mock
    private AuditService auditService;
    @Mock
    private KeyManagementService keys;

    @InjectMocks
    private CustomerPrivacyService service;

    @Test
    void getById_revealAsOfficer_audits() {
        ProtectedCustomer row = ProtectedCustomer.create(
                "c1", "c2", "c3", null, "nid", "em", "台北市", "30-39", "v1", "demo-tenant"
        );
        // id via reflection-free: save path sets id — use mock find
        when(repository.findById(1L)).thenReturn(Optional.of(row));
        // force id for audit
        row.setId(1L);
        when(deIdentification.toView(row, true)).thenReturn(
                new RevealedView("王小明", "886912345678", "ming@example.com", "REVEALED", true)
        );

        ProtectedCustomerDto dto = service.getById(1L, true, PrivacyRole.OFFICER, "alice");
        assertTrue(dto.revealed());
        assertEquals("王小明", dto.name());
        verify(auditService).recordDecrypt(eq(1L), eq("alice"), eq(PrivacyRole.OFFICER), eq("name,phone,email"));
    }

    @Test
    void getById_revealAsViewer_forbidden() {
        ProtectedCustomer row = ProtectedCustomer.create(
                "c1", "c2", "c3", null, "nid", "em", "台北市", "30-39", "v1", "demo-tenant"
        );
        row.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(row));

        assertThrows(ResponseStatusException.class,
                () -> service.getById(1L, true, PrivacyRole.VIEWER, "bob"));
        verify(auditService, never()).recordDecrypt(any(), any(), any(), any());
    }

    @Test
    void create_returnsMaskedView() {
        CreateCustomerRequest req = new CreateCustomerRequest(
                "王小明", "A123456789", "0912345678", "a@b.com", "台北市中正區", LocalDate.of(1990, 1, 1)
        );
        ProtectedCustomer row = ProtectedCustomer.create(
                "nc", "pc", "ec", null, "nidTok", "emTok", "台北市", "30-39", "v1", "demo-tenant"
        );
        when(deIdentification.protect(req)).thenReturn(row);
        when(repository.save(row)).thenAnswer(inv -> {
            row.setId(9L);
            return row;
        });
        when(deIdentification.toView(row, false)).thenReturn(
                new RevealedView("王***", "091****678", "a***@b.com", "****", false)
        );

        ProtectedCustomerDto dto = service.create(req, PrivacyRole.VIEWER);
        assertEquals(9L, dto.id());
        assertEquals("王***", dto.name());
    }
}
