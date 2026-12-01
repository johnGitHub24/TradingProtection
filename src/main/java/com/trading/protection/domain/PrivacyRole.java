package com.trading.protection.domain;

/**
 * 【職責】Privacy 存取角色（Demo RBAC）。
 * <p>【概念】VIEWER 僅遮罩；OPERATOR 可比對 Token；OFFICER 可解密（寫 Audit）。
 */
public enum PrivacyRole {
    VIEWER,
    OPERATOR,
    OFFICER;

    /**
     * 【職責】解析標頭字串；未知則降級為 VIEWER。
     */
    public static PrivacyRole fromHeader(String raw) {
        if (raw == null || raw.isBlank()) {
            return VIEWER;
        }
        try {
            return PrivacyRole.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return VIEWER;
        }
    }

    public boolean canLookupByToken() {
        return this == OPERATOR || this == OFFICER;
    }

    public boolean canReveal() {
        return this == OFFICER;
    }
}
