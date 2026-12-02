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
        nationalId: 'B' + String(100000000 + Math.floor(Math.random() * 900000000)),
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
      // 注意：本 Case 在 runner.html 執行，主頁 DOM 不在本文件內 → 以隱藏 iframe 載入 / 再檢查（與真實使用者看到的頁面一致）
      const map = await fetch('/code-trace.json', { cache: 'no-store' }).then((r) => r.json());
      if (!map.traces?.['action:create']) throw new Error('missing action:create');
      const frame = document.createElement('iframe');
      frame.style.cssText = 'position:fixed;width:1280px;height:900px;left:-20000px;top:0;';
      frame.src = '/';
      document.body.appendChild(frame);
      try {
        await new Promise((res, rej) => {
          const t = setTimeout(() => rej(new Error('index.html load timeout')), 15000);
          frame.onload = () => { clearTimeout(t); res(); };
        });
        const doc = frame.contentDocument;
        const win = frame.contentWindow;
        const waitFor = async (fn, ms = 8000) => {
          const end = Date.now() + ms;
          for (;;) {
            const v = fn();
            if (v) return v;
            if (Date.now() > end) throw new Error('timeout waiting for DOM');
            await new Promise((r) => setTimeout(r, 100));
          }
        };
        const btn = await waitFor(() => doc.querySelector('[data-testid="btn-create"][data-trace="action:create"]'));
        const keys = [...doc.querySelectorAll('[data-trace]')].map((el) => el.getAttribute('data-trace'));
        for (const k of ['action:create', 'action:get', 'action:reveal', 'action:lookup', 'action:audit']) {
          if (!keys.includes(k)) throw new Error('page missing data-trace ' + k);
        }
        // code-trace.json 非同步載入後 mouseover 監聽器才註冊；故重複觸發直到 tip 顯示（最多約 8 秒）
        const tipSel = '[data-testid="trace-tip"][data-trace-key="action:create"]';
        let tip = null;
        for (let k = 0; k < 40 && !tip; k++) {
          btn.dispatchEvent(new win.MouseEvent('mouseover', { bubbles: true }));
          await new Promise((r) => setTimeout(r, 200));
          const el = doc.querySelector(tipSel);
          if (el && !el.hidden) tip = el;
        }
        if (!tip || tip.hidden) throw new Error('trace-tip not visible for action:create');
        const text = tip.textContent || '';
        if (!text.includes('CustomerPrivacyController')) throw new Error('tip missing Controller');
        if (!text.includes('CustomerPrivacyService')) throw new Error('tip missing Service');
        const entryZh = map.entries?.['HTTP POST /api/v1/customers'] || '';
        if (entryZh && !text.includes(entryZh.slice(0, 8))) throw new Error('tip missing entry 中文');
        btn.dispatchEvent(new win.MouseEvent('mouseout', { bubbles: true }));
        return 'hover tip ok';
      } finally {
        frame.remove();
      }
    }
  }
];
