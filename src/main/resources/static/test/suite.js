/**
 * TradingProtection UI Smoke cases — 對齊 docs/testing.md
 */
export const cases = [
  {
    id: 'PRIV-001',
    name: '建立客戶回傳遮罩視圖',
    async run(ctx) {
      const body = {
        name: '測試用戶',
        nationalId: 'B987654321',
        phone: '0987654321',
        email: 'ui.smoke@example.com',
        address: '新北市板橋區中山路1號',
        birthDate: '1985-06-15'
      };
      const res = await fetch('/api/v1/customers', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'X-Privacy-Role': 'VIEWER' },
        body: JSON.stringify(body)
      });
      if (!res.ok) throw new Error('create HTTP ' + res.status);
      const json = await res.json();
      if (json.revealed) throw new Error('should not reveal');
      if (json.name === '測試用戶') throw new Error('name must be masked');
      if (json.addressGeneralized !== '新北市') throw new Error('address generalized expected 新北市');
      ctx.customerId = json.id;
      return 'created id=' + json.id;
    }
  },
  {
    id: 'PRIV-002',
    name: 'OFFICER 解密並可查 Audit',
    async run(ctx) {
      if (!ctx.customerId) throw new Error('need PRIV-001 first');
      const res = await fetch('/api/v1/customers/' + ctx.customerId + '?reveal=true', {
        headers: { 'X-Privacy-Role': 'OFFICER', 'X-Actor': 'ui-smoke' }
      });
      if (!res.ok) throw new Error('reveal HTTP ' + res.status);
      const json = await res.json();
      if (!json.revealed || json.name !== '測試用戶') throw new Error('reveal failed');
      const audit = await fetch('/api/v1/audit/decrypts');
      const list = await audit.json();
      if (!Array.isArray(list) || !list.some(a => a.customerId === ctx.customerId)) {
        throw new Error('audit missing');
      }
      return 'revealed + audited';
    }
  },
  {
    id: 'PRIV-003',
    name: 'VIEWER reveal 被拒',
    async run(ctx) {
      if (!ctx.customerId) throw new Error('need PRIV-001 first');
      const res = await fetch('/api/v1/customers/' + ctx.customerId + '?reveal=true', {
        headers: { 'X-Privacy-Role': 'VIEWER' }
      });
      if (res.status !== 403) throw new Error('expected 403 got ' + res.status);
      return 'forbidden ok';
    }
  },
  {
    id: 'DASH-001',
    name: 'hover 呼叫鏈：建立按鈕顯示 Controller／Service 中文',
    async run() {
      const map = await fetch('/code-trace.json', { cache: 'no-store' }).then((r) => r.json());
      if (!map.traces?.['action:create']) throw new Error('missing action:create');
      const btn = document.querySelector('[data-testid="btn-create"][data-trace="action:create"]');
      if (!btn) throw new Error('btn-create data-trace missing');
      const keys = [...document.querySelectorAll('[data-trace]')].map((el) => el.getAttribute('data-trace'));
      for (const k of ['action:create', 'action:get', 'action:reveal', 'action:lookup', 'action:audit']) {
        if (!keys.includes(k)) throw new Error('page missing data-trace ' + k);
      }
      btn.dispatchEvent(new MouseEvent('mouseover', { bubbles: true }));
      await new Promise((r) => setTimeout(r, 120));
      const tip = document.querySelector('[data-testid="trace-tip"][data-trace-key="action:create"]');
      if (!tip || tip.hidden) throw new Error('trace-tip not visible for action:create');
      const text = tip.textContent || '';
      if (!text.includes('CustomerPrivacyController')) throw new Error('tip missing Controller');
      if (!text.includes('CustomerPrivacyService')) throw new Error('tip missing Service');
      const entryZh = map.entries?.['HTTP POST /api/v1/customers'] || '';
      if (entryZh && !text.includes(entryZh.slice(0, 8))) throw new Error('tip missing entry 中文');
      btn.dispatchEvent(new MouseEvent('mouseout', { bubbles: true }));
      return 'hover tip ok';
    }
  }
];
