# TradingProtection — API 規格書

Base：`http://localhost:8098`  
共用標頭：`X-Privacy-Role`（VIEWER｜OPERATOR｜OFFICER）、`X-Actor`（解密稽核用）

## POST /api/v1/customers

建立受保護客戶。

Request：
```json
{
  "name": "王小明",
  "nationalId": "A123456789",
  "phone": "0912-345-678",
  "email": "Ming@Example.com",
  "address": "台北市大安區仁愛路一段1號",
  "birthDate": "1990-01-01"
}
```

Response `201`：`ProtectedCustomerDto`（`revealed=false`，姓名／電話／Email 為遮罩；含 `emailToken`／`nationalIdToken`／`addressGeneralized`／`ageBand`／`keyVersion`）。

## GET /api/v1/customers/{id}

- 預設遮罩視圖  
- `?reveal=true`：需 `OFFICER`，否則 `403`；成功寫入 decrypt audit

## GET /api/v1/customers/lookup

Query：`email` 或 `nationalId`（擇一）  
需 `OPERATOR` 或 `OFFICER`，否則 `403`  
內部轉 HMAC Token 比對；回傳遮罩視圖

## GET /api/v1/audit/decrypts

最近解密稽核（無明文 PII）：`customerId`、`actor`、`privacyRole`、`fields`、`occurredAt`
