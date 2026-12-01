/**
 * 【職責】TradingProtection 操作手冊劇本（自動截圖＋紅框標註）。
 * 【概念】EOS 機制 5；真開埠後 .\docs\run-manual.ps1 重產（佔位 HTML 不算完成）。
 */

export const meta = {
  title: 'TradingProtection 操作手冊',
  subtitle: '去識別化／HMAC 假名化／AES-GCM 加密／遮罩／OFFICER 解密稽核（自動截圖）',
  prereq: [
    { item: '網址', value: 'http://localhost:8098/', note: 'Gradle bootRun（勿對 *Application 綠箭頭）' },
    { item: '角色標頭', value: 'X-Privacy-Role', note: 'VIEWER／OPERATOR／OFFICER' },
    { item: '驗證', value: 'check.ps1', note: '單元＋整合不進本手冊' }
  ]
};

export const chapters = [
  { id: 'start', title: '開始：Demo 入口' },
  { id: 'protect', title: '建立與遮罩視圖' },
  { id: 'reveal', title: 'Lookup／解密與 Audit' },
  { id: 'trace', title: 'Hover 呼叫鏈' }
];

export const outcomes = [
  { key: 'created', label: '建立成功（遮罩）', step: 'create', tone: 'ok' },
  { key: 'revealed', label: 'OFFICER 解密＋Audit', step: 'reveal', tone: 'ok' }
];

export const steps = [
  {
    id: 'overview',
    chapter: 'start',
    title: '首頁全貌：Demo 入口與 Privacy 表單',
    shot: 'full',
    async run({ ui }) {
      await ui.open();
    },
    callouts: [
      { sel: '[data-eos-demo-entry="true"]', text: 'Demo 入口：藍圖／手冊／Runner／Swagger' },
      { sel: '[data-testid="nav-manual"]', text: '操作手冊：本截圖教學（新分頁）' },
      { sel: '#eos-svp-mount', text: '系統檢測 Panel（manifest）' },
      { sel: '[data-testid="btn-create"]', text: '建立客戶 → 密文＋Token＋遮罩回傳' }
    ],
    purpose: '一頁看懂入口與 Privacy Layer 操作區。',
    ops: ['開啟 http://localhost:8098/', '確認 health UP', '需要對照時點「操作手冊」'],
    expect: '首頁載入；Demo 入口與建立／查詢卡片可見。',
    cases: ['DASH-001'],
    api: 'GET /actuator/health',
    traceKey: null
  },
  {
    id: 'create',
    chapter: 'protect',
    title: '建立客戶：回傳遮罩視圖',
    shot: 'full',
    async run({ ui, state }) {
      state.created = await ui.createCustomer();
    },
    callouts: [
      { sel: '[data-testid="btn-create"]', text: '建立（PII → 密文＋HMAC Token）' },
      { sel: '[data-testid="out"]', text: '回應：revealed=false；姓名／電話／Email 遮罩' },
      { sel: '[data-testid="customer-id"]', text: 'Customer ID 自動填入' }
    ],
    purpose: '明文 PII 只在記憶體短暫存在；API 預設回傳去識別化視圖。',
    ops: ['確認表單已填', '按「建立（遮罩回傳）」', '讀右側／下方 JSON'],
    expect: (s) => `id=${s.created?.id ?? '?'}；revealed=false；name 含 *。`,
    cases: ['PRIV-001'],
    api: 'POST /api/v1/customers → 201（遮罩）',
    traceKey: 'action:create'
  },
  {
    id: 'lookup',
    chapter: 'reveal',
    title: 'OPERATOR：Email Lookup（HMAC Token）',
    shot: 'full',
    async run({ ui, state }) {
      state.looked = await ui.lookupByEmail();
    },
    callouts: [
      { sel: '[data-testid="role-select"]', text: '角色改為 OPERATOR' },
      { sel: '[data-testid="btn-lookup"]', text: 'Lookup Email → 內部轉 HMAC Token' },
      { sel: '[data-testid="out"]', text: '找到同一客戶；仍為遮罩視圖' }
    ],
    purpose: '假名化 Token 可比對；Lookup 預設不解密。',
    ops: ['角色選 OPERATOR', '按 Lookup Email', '確認 id 一致且未 reveal'],
    expect: (s) => `lookup id=${s.looked?.id ?? '?'}；revealed=false。`,
    cases: ['PRIV-001'],
    api: 'GET /api/v1/customers/lookup?email=…（OPERATOR＋）',
    traceKey: 'action:lookup'
  },
  {
    id: 'reveal',
    chapter: 'reveal',
    title: 'OFFICER：Reveal 解密並寫 Audit',
    shot: 'full',
    async run({ ui, state }) {
      state.revealed = await ui.revealCustomer();
    },
    callouts: [
      { sel: '[data-testid="role-select"]', text: '角色 OFFICER' },
      { sel: '[data-testid="btn-reveal"]', text: 'Reveal → AES-GCM 解密（寫 Audit）' },
      { sel: '[data-testid="out"]', text: 'revealed=true；可見明文姓名／Email' }
    ],
    purpose: '解密是特權操作；必須留下誰在何時解密的稽核。',
    ops: ['角色選 OFFICER', '按 Reveal（Audit）', '確認 JSON revealed=true'],
    expect: (s) => `revealed=${s.revealed?.revealed === true}；name 為明文。`,
    cases: ['PRIV-002'],
    api: 'GET /api/v1/customers/{id}?reveal=true（OFFICER）',
    traceKey: 'action:reveal'
  },
  {
    id: 'audit',
    chapter: 'reveal',
    title: '查看解密稽核（無明文 PII）',
    shot: 'full',
    async run({ ui, state }) {
      state.audit = await ui.loadAudit();
    },
    callouts: [
      { sel: '[data-testid="btn-audit"]', text: '查看解密稽核' },
      { sel: '[data-testid="out"]', text: 'audit：customerId／actor／role／fields（無明文）' }
    ],
    purpose: '稽核與日誌禁止寫入原始 PII。',
    ops: ['按「查看解密稽核」', '確認有剛才的 OFFICER 紀錄'],
    expect: (s) => `audit 筆數≥1；含 actor=demo-ui。`,
    cases: ['PRIV-002'],
    api: 'GET /api/v1/audit/decrypts',
    traceKey: 'action:audit'
  },
  {
    id: 'hover',
    chapter: 'trace',
    title: 'Hover「建立」：入口 → Controller → Service 中文',
    shot: 'viewport',
    keepScroll: true,
    async run({ ui }) {
      // keepScroll：截圖前不捲頂、不移開滑鼠（tip 一捲就收）
      await ui.page.waitForSelector('[data-testid="btn-create"][data-trace="action:create"]', { visible: true });
      await ui.page.$eval('[data-testid="btn-create"]', (el) => el.scrollIntoView({ block: 'center' }));
      await new Promise((r) => setTimeout(r, 200));
      // dispatch 比 page.hover 穩（同 UI Smoke DASH-001）
      await ui.page.evaluate(() => {
        document.querySelector('[data-testid="btn-create"]')
          .dispatchEvent(new MouseEvent('mouseover', { bubbles: true }));
      });
      await ui.page.waitForSelector('[data-testid="trace-tip"][data-trace-key="action:create"]:not([hidden])', {
        timeout: 8000
      });
      await new Promise((r) => setTimeout(r, 300));
    },
    callouts: [
      { sel: '[data-testid="btn-create"]', text: '滑過此鈕 → 浮出呼叫鏈 tip' },
      { sel: '[data-testid="trace-tip"]', text: 'HTTP 入口＋Controller／Service／Crypto 中文' }
    ],
    purpose: '對齊 FinTechDemo：一動作一 data-trace；tip 顯示程式進入點與逐格中文。',
    ops: ['滑鼠移到「建立（遮罩回傳）」', '確認 tip 含 CustomerPrivacyController／Service'],
    expect: 'trace-tip data-trace-key=action:create 可見；含入口中文。',
    cases: ['DASH-001'],
    api: '（前端）/code-trace.json → action:create',
    traceKey: 'action:create'
  }
];
