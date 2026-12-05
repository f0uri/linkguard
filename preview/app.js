/**
 * LinkGuard Premium live preview — screen logic.
 * Mirrors the redesigned Golden & Dark Glass Compose screens (Home / Report / History / Settings / Guard)
 * with strictly zero blue and zero AI mentions. Every score comes from the real 6-layer engine.
 */
(function () {
  'use strict';

  const E = window.LinkGuardEngine;

  const ICONS = {
    link: '<path d="M9.6 14.4l4.8-4.8"/><path d="M10.9 6.7l1.7-1.7a3.6 3.6 0 0 1 5.4 4.9l-1.7 1.7"/><path d="M13.1 17.3l-1.7 1.7a3.6 3.6 0 0 1-5.4-4.9l1.7-1.7"/>',
    globe: '<circle cx="12" cy="12" r="8.2"/><path d="M3.9 12h16.2"/><path d="M12 3.9c2.6 2.5 3.9 5.3 3.9 8.1s-1.3 5.6-3.9 8.1c-2.6-2.5-3.9-5.3-3.9-8.1S9.4 6.4 12 3.9z"/>',
    radar: '<circle cx="12" cy="12" r="8.2"/><circle cx="12" cy="12" r="3.6"/><path d="M12 12l5.2-5.2"/>',
    redirect: '<path d="M4 9.5h11a4.4 4.4 0 0 1 0 8.8H7"/><path d="M15 9.5l-2.8-2.8M15 9.5l-2.8 2.8"/>',
    lock: '<rect x="6.4" y="10.4" width="13.2" height="10.4" rx="1.4"/><path d="M8.4 10.4V7.6a3.6 3.6 0 0 1 7.2 0v2.8"/>',
    shield: '<path d="M12 2.8l7.2 2.9v5.7c0 4.8-3.2 8.8-7.2 10-4-1.2-7.2-5.2-7.2-10V5.7z"/>',
    shieldCheck: '<path d="M12 2.8l7.2 2.9v5.7c0 4.8-3.2 8.8-7.2 10-4-1.2-7.2-5.2-7.2-10V5.7z"/><path d="M8.8 11.9l2.3 2.3 4.3-4.8"/>',
    report: '<path d="M7 3.6h7.2L18.6 8v11.2c0 .8-.6 1.4-1.4 1.4H7c-.8 0-1.4-.6-1.4-1.4V5c0-.8.6-1.4 1.4-1.4z"/><path d="M14 3.8v4.4h4.4M8.8 12.4h6.6M8.8 16.2h4.6"/>',
    moon: '<path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z"/>',
    sun: '<circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41"/>',
    warning: '<path d="M12 3.6l9.2 16.2H2.8z"/><path d="M12 9.2v4.4"/><path d="M12 16.9v.2"/>',
    block: '<circle cx="12" cy="12" r="8.2"/><path d="M5.8 5.8l12.4 12.4"/>',
    copy: '<rect x="9.4" y="9.4" width="9.6" height="11.6" rx="1.4"/><path d="M16.2 9.4V4.9c0-.8-.6-1.4-1.4-1.4H6.6c-.8 0-1.4.6-1.4 1.4v8.8c0 .8.6 1.4 1.4 1.4H8"/>',
    share: '<path d="M12 3.8v10.8"/><path d="M7.8 7.8L12 3.6l4.2 4.2"/><path d="M5 13.4V19c0 .8.6 1.4 1.4 1.4h11.2c.8 0 1.4-.6 1.4-1.4v-5.6"/>',
    history: '<path d="M3.6 12a8.4 8.4 0 1 0 2.6-6.1M3.6 8.4V12h3.6M12 8.4v3.8l2.8 1.6"/>',
    search: '<circle cx="10.8" cy="10.8" r="7.2"/><path d="M16 16l4.4 4.4"/>',
    settings: '<circle cx="12" cy="12" r="3"/><path d="M19.1 13.6a7.5 7.5 0 0 0 0-3.2l1.9-1.5-1.8-3.1-2.3.9a7.4 7.4 0 0 0-2.6-1.3L14 3h-4l-.3 2.4a7.4 7.4 0 0 0-2.6 1.3l-2.3-.9L3 8.9l1.9 1.5a7.5 7.5 0 0 0 0 3.2L3 15.1l1.8 3.1 2.3-.9a7.4 7.4 0 0 0 2.6 1.3L10 21h4l.3-2.4a7.4 7.4 0 0 0 2.6-1.3l2.3.9 1.8-3.1z"/>',
    trash: '<path d="M4.8 6.8h14.4M9.4 6.8V4.6c0-.5.4-.9.9-.9h3.4c.5 0 .9.4.9.9v2.2"/><path d="M6.9 6.8l.8 12.6c.1.6.5 1 1.1 1h6.4c.6 0 1-.4 1.1-1l.8-12.6"/>',
    back: '<path d="M4.4 12H19.6"/><path d="M13.4 5.8L19.6 12l-6.2 6.2"/>',
    close: '<path d="M6 6l12 12M18 6L6 18"/>',
    download: '<path d="M12 3.6v11.4"/><path d="M7.4 10.6L12 15.2l4.6-4.6"/><path d="M4.6 19.4h14.8"/>',
    bolt: '<path d="M13.4 2.8L5.2 13.4h6.2L10.6 21.2l8.2-10.6h-6.2z"/>',
    clipboard: '<path d="M9.2 4.2h5.6M8.4 6.2V4.6c0-.7.5-1.2 1.1-1.2h5c.6 0 1.1.5 1.1 1.2v1.6"/><path d="M8.4 6.2H6.8c-.8 0-1.3.6-1.3 1.3V19c0 .8.5 1.3 1.3 1.3h10.4c.8 0 1.3-.5 1.3-1.3V7.5c0-.7-.5-1.3-1.3-1.3h-1.6"/>',
    check: '<path d="M4.6 12.6l4.8 4.8L19.4 6.6"/>'
  };

  const svg = (name, cls) =>
    `<svg class="${cls || ''}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">${ICONS[name] || ''}</svg>`;

  const LAYER_META = {
    URL_ANALYSIS: { name: 'تحليل الرابط', icon: 'link' },
    DOMAIN_CHECK: { name: 'فحص النطاق', icon: 'globe' },
    PHISHING_DETECTION: { name: 'كشف التصيّد', icon: 'radar' },
    REDIRECT_CHECK: { name: 'فحص إعادة التوجيه', icon: 'redirect' },
    SSL_CHECK: { name: 'فحص SSL', icon: 'lock' },
    REPUTATION_CHECK: { name: 'فحص السمعة', icon: 'shield' }
  };

  const STATUS_TEXT = { PASSED: 'سليم', WARNING: 'تحذير', FAILED: 'فشل', SKIPPED: 'متخطّى' };
  const STATUS_CLASS = { PASSED: 'pass', WARNING: 'warn', FAILED: 'fail', SKIPPED: 'skip' };
  const LEVEL_COLOR = { SAFE: '#2ECC71', LOW: '#7AD98A', MEDIUM: '#E9BE5A', HIGH: '#FF8A3D', CRITICAL: '#FF4D6D' };
  const SEV_COLOR = { INFO: '#B3A68E', LOW: '#7AD98A', MEDIUM: '#E9BE5A', HIGH: '#FF8A3D', CRITICAL: '#FF4D6D' };

  const state = {
    input: '',
    scanning: false,
    completed: [],
    report: null,
    history: [],
    histFilter: 'ALL',
    settings: { allowNetwork: true, allowExternal: false, darkTheme: true, browserGuard: true, guardOnlyDangerous: true },
    screen: 'home'
  };

  const $ = (sel, root) => (root || document).querySelector(sel);
  const fmtDate = (ts) => new Intl.DateTimeFormat('ar', { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' }).format(new Date(ts));

  // Clock update
  function updateClock() {
    const now = new Date();
    const hh = String(now.getHours()).padStart(2, '0');
    const mm = String(now.getMinutes()).padStart(2, '0');
    const clockEl = $('#clock');
    if (clockEl) clockEl.textContent = `${hh}:${mm}`;
  }
  updateClock();

  // Theme sync (Dark #0D1117 default, Warm Ivory optional)
  function syncTheme() {
    const screenEl = $('#phone-screen');
    screenEl.classList.toggle('light', !state.settings.darkTheme);
    document.body.classList.toggle('outer-light', !state.settings.darkTheme);
    const btn = $('#btnQuickTheme');
    if (btn) {
      btn.innerHTML = svg(state.settings.darkTheme ? 'moon' : 'sun');
    }
  }

  $('#btnQuickTheme').addEventListener('click', () => {
    state.settings.darkTheme = !state.settings.darkTheme;
    syncTheme();
    if (state.screen === 'settings') renderSettings();
  });

  // ---------------- Home interactions ------------------------------------
  const input = $('#url-input');
  const field = $('#url-field');
  const scanBtn = $('#scan-btn');
  const glow = $('#scan-glow');
  const clearBtn = $('#clear-btn');
  const clearAll = $('#clear-all');
  const errMsg = $('#err-msg');

  function setScanBtnIdle() {
    scanBtn.innerHTML = `${svg('shieldCheck')} فحص الآن`;
  }

  function setScanBtnRunning() {
    scanBtn.innerHTML = `<span class="spinner"></span> جارٍ الفحص…`;
  }

  function syncInputState() {
    const filled = state.input.trim().length > 0;
    field.classList.toggle('filled', filled && !field.classList.contains('error'));
    clearBtn.hidden = !filled;
    clearAll.disabled = !filled || state.scanning;
    scanBtn.disabled = !filled || state.scanning;
    glow.classList.toggle('off', !filled || state.scanning);
    const modePill = $('#mode-pill');
    modePill.innerHTML = state.settings.allowNetwork
      ? '<span class="led"></span>فحص كامل'
      : '<span class="led" style="background:#837863;box-shadow:none"></span>على الجهاز';
    modePill.classList.toggle('dim', !state.settings.allowNetwork);
  }

  input.addEventListener('input', () => {
    state.input = input.value;
    field.classList.remove('error');
    errMsg.hidden = true;
    syncInputState();
  });
  input.addEventListener('keydown', (e) => { if (e.key === 'Enter') runScan(); });

  clearBtn.addEventListener('click', () => {
    state.input = '';
    input.value = '';
    field.classList.remove('error');
    errMsg.hidden = true;
    syncInputState();
    input.focus();
  });

  clearAll.addEventListener('click', () => clearBtn.click());

  $('#paste-btn').addEventListener('click', async () => {
    let text = '';
    try { text = await navigator.clipboard.readText(); } catch (_) { text = ''; }
    if (!text) {
      showError('الحافظة فارغة أو لا يمكن الوصول إليها في المتصفح — اكتب الرابط أو اختر مثالًا من اللوحة الجانبية.');
      return;
    }
    const match = text.match(/https?:\/\/[^\s<>"']+/) || text.match(/(?:^|\s)((?:[a-z0-9-]+\.)+[a-z]{2,24}(?:\/[^\s]*)?)/i);
    const url = (match ? (match[1] || match[0]) : text).trim();
    state.input = url;
    input.value = url;
    field.classList.remove('error');
    errMsg.hidden = true;
    syncInputState();
  });

  function showError(message) {
    field.classList.add('error');
    field.classList.remove('filled');
    errMsg.textContent = message;
    errMsg.hidden = false;
  }

  scanBtn.addEventListener('click', () => runScan());

  // ---------------- Scan animation ---------------------------------------
  function renderScanPanel() {
    const panel = $('#scan-panel');
    panel.hidden = state.completed.length === 0 && !state.scanning;
    $('#scan-title').textContent = state.scanning ? 'جارٍ تنفيذ الطبقات الست' : 'اكتملت الطبقات الست';
    $('#scan-counter').textContent = `${state.completed.length}/${E.LAYER_ORDER.length}`;
    $('#layer-rows').innerHTML = E.LAYER_ORDER.map((id) => {
      const meta = LAYER_META[id];
      const done = state.completed.find((l) => l.layer === id);
      const active = state.scanning && !done && state.completed.length === E.LAYER_ORDER.indexOf(id);
      const cls = done ? STATUS_CLASS[done.status] : active ? 'active' : '';
      const icon = done && done.status === 'PASSED' ? 'check' : meta.icon;
      return `
        <div class="layer-row ${cls} ${done || active ? 'done' : ''}">
          <span class="badge-ico">${active ? '<span class="spinner gold" style="width:12px;height:12px;border-width:1.8px"></span>' : svg(icon)}</span>
          <span class="body">
            <span class="name">${meta.name}</span>
            ${done ? `<span class="sum">${escapeHtml(done.summary)}</span>` : ''}
          </span>
          <span class="st">${active ? '…' : done ? STATUS_TEXT[done.status] : '—'}</span>
        </div>`;
    }).join('');
  }

  function runScan(urlOverride) {
    const target = (urlOverride || state.input).trim();
    if (!target) { showError('الرجاء إدخال رابط صالح للفحص'); return; }
    if (!E.looksLikeUrl(target)) { showError('الرجاء إدخال رابط صالح للفحص'); return; }
    if (urlOverride) { state.input = target; input.value = target; }
    field.classList.remove('error');
    errMsg.hidden = true;

    const result = E.scan(target, { allowNetwork: state.settings.allowNetwork });
    state.scanning = true;
    state.completed = [];
    state.report = null;
    scanBtn.disabled = true;
    setScanBtnRunning();
    glow.classList.add('off');
    renderScanPanel();

    const timings = [240, 210, 280, 210, 230, 190];
    let i = 0;
    const step = () => {
      if (i >= result.layers.length) {
        state.scanning = false;
        state.report = result;
        state.history.unshift(result);
        state.history = state.history.slice(0, 40);
        setScanBtnIdle();
        scanBtn.disabled = !state.input.trim();
        glow.classList.toggle('off', !state.input.trim());
        renderScanPanel();
        renderRecent();
        renderGauge();
        setTimeout(() => showScreen('report'), 380);
        return;
      }
      state.completed.push(result.layers[i]);
      i++;
      renderScanPanel();
      setTimeout(step, timings[Math.min(i, timings.length - 1)]);
    };
    setTimeout(step, 220);
  }

  // ---------------- Gauge / recent ---------------------------------------
  function protection() {
    if (!state.history.length) return 0.55;
    const dangerous = state.history.filter((r) => r.riskLevel === 'HIGH' || r.riskLevel === 'CRITICAL').length;
    return Math.max(0.1, Math.min(1, 1 - (dangerous / state.history.length) * 0.8));
  }

  function renderGauge() {
    const p = protection();
    const unmeasured = state.history.length === 0;
    const color = unmeasured ? '#C9962E' : p >= 0.75 ? '#2ECC71' : p >= 0.45 ? '#E9BE5A' : '#FF4D6D';
    const r = 34, cx = 43, cy = 43, circumference = 2 * Math.PI * r;
    const arc = 0.75; // 270°
    const dash = circumference * arc * p;
    $('#gauge').innerHTML = `
      <svg width="86" height="86" viewBox="0 0 86 86">
        <defs>
          <linearGradient id="goldArcGrad" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stop-color="#E9BE5A"/>
            <stop offset="100%" stop-color="${color}"/>
          </linearGradient>
        </defs>
        <circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="rgba(233,190,90,.16)" stroke-width="7.5"
          stroke-linecap="round" stroke-dasharray="${circumference * arc} ${circumference}"
          transform="rotate(135 ${cx} ${cy})"/>
        <circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="url(#goldArcGrad)" stroke-width="7.5"
          stroke-linecap="round" stroke-dasharray="${dash} ${circumference}"
          transform="rotate(135 ${cx} ${cy})" style="transition:stroke-dasharray .9s ease"/>
      </svg>
      <div class="val"><b>${Math.round(p * 100)}%</b><span>${state.history.length ? state.history.length + ' فحص' : 'غير مُقاس'}</span></div>`;
    $('#gauge-foot').textContent = unmeasured ? 'افحص رابطًا للبدء' : p >= 0.75 ? 'حماية جيدة' : p >= 0.45 ? 'انتبه للروابط' : 'خطر مرتفع';
    $('#gauge-foot').style.color = unmeasured ? 'var(--gold-txt)' : color;
    const blocked = state.history.filter((r) => r.riskLevel === 'HIGH' || r.riskLevel === 'CRITICAL').length;
    $('#blocked-count').textContent = `${blocked} خطر محجوب`;
  }

  function miniRow(report) {
    const color = LEVEL_COLOR[report.riskLevel];
    const icon = report.riskLevel === 'HIGH' || report.riskLevel === 'CRITICAL' ? 'warning' : 'shieldCheck';
    return `
      <div class="list-row" data-report="${report.id}">
        <span class="lead" style="background:${color}22;border:1px solid ${color}4d;color:${color}">${svg(icon)}</span>
        <span class="meta">
          <span class="dom">${escapeHtml(report.domainInfo.registrableDomain || report.url)}</span>
          <span class="sub">${report.riskLabel} · ${fmtDate(report.scannedAt)}</span>
        </span>
        <span class="pill" style="border-color:${color}66;background:${color}1f;color:${color}">${report.riskScore}</span>
      </div>`;
  }

  function renderRecent() {
    const list = $('#recent-list');
    if (!state.history.length) {
      list.innerHTML = `<div class="empty">
        <span class="ico">${svg('radar')}</span>
        <p>لا توجد عمليات فحص بعد</p>
        <span>ستظهر هنا كل عملية فحص تُجريها مع نتيجتها.</span>
      </div>`;
      return;
    }
    list.innerHTML = state.history.slice(0, 3).map(miniRow).join('');
    list.querySelectorAll('[data-report]').forEach((row) => {
      row.addEventListener('click', () => {
        state.report = state.history.find((r) => r.id === row.dataset.report);
        showScreen('report');
      });
    });
  }

  // ---------------- Report screen ----------------------------------------
  function renderReport() {
    const el = $('#screen-report');
    const r = state.report || state.history[0] || null;
    if (!r) {
      el.innerHTML = `
        <div class="stack">
          <div class="page-head">
            <div><h2>تقرير الفحص</h2><p>تفاصيل آخر رابط تم فحصه</p></div>
          </div>
          <div class="empty" style="padding:36px 22px">
            <span class="ico">${svg('report')}</span>
            <p>لا يوجد تقرير معروض حاليًا</p>
            <span>انتقل إلى الرئيسية وأدخل رابطًا لعرض مستوى الخطورة، درجة الثقة، أسباب الاشتباه، ومعلومات النطاق.</span>
            <button class="scan-btn" id="empty-go-home" type="button" style="margin-top:14px">${svg('shieldCheck')} بدء فحص رابط جديد</button>
          </div>
        </div>`;
      el.querySelector('#empty-go-home').addEventListener('click', () => showScreen('home'));
      return;
    }

    const color = LEVEL_COLOR[r.riskLevel];
    const glyph = ['HIGH', 'CRITICAL'].includes(r.riskLevel) ? 'block' : r.riskLevel === 'MEDIUM' ? 'warning' : 'shieldCheck';
    const activeChip = { SAFE: 'active-safe', LOW: 'active-safe', MEDIUM: 'active-medium', HIGH: 'active-high', CRITICAL: 'active-critical' }[r.riskLevel];
    const info = r.domainInfo;
    const cardGlow = ['HIGH', 'CRITICAL'].includes(r.riskLevel) ? 'glow-danger' : r.riskLevel === 'MEDIUM' ? 'glow-warn' : 'glow-safe';

    el.innerHTML = `
      <div class="stack">
        <div class="page-head">
          <div style="display:flex;align-items:center;gap:11px">
            <button class="iconbtn" type="button" data-back="home" aria-label="رجوع">${svg('back')}</button>
            <div>
              <h2>تقرير الفحص</h2>
              <p>تحليل مفصّل للرابط · ست طبقات</p>
            </div>
          </div>
          <span class="pill">
            <span class="led"></span>${state.settings.allowNetwork ? 'فحص كامل' : 'على الجهاز'}
          </span>
        </div>

        <div class="card ${cardGlow}" style="padding:20px">
          <div class="verdict">
            <span class="glyph" style="color:${color};background:radial-gradient(circle at 50% 40%, ${color}40, transparent 72%)">${svg(glyph)}</span>
            <h2 style="color:${color}">${escapeHtml(r.verdict)}</h2>
            <p>مستوى الخطورة: ${escapeHtml(r.riskLabel)}</p>
            <div class="chips">
              <span class="chip ${activeChip === 'active-safe' ? 'active-safe' : ''}">آمن</span>
              <span class="chip ${activeChip === 'active-medium' ? 'active-medium' : ''}">متوسط</span>
              <span class="chip ${activeChip === 'active-high' ? 'active-high' : ''}">عالٍ</span>
              <span class="chip ${activeChip === 'active-critical' ? 'active-critical' : ''}">حرج</span>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="metric">
            <div class="head"><span>درجة الخطورة</span><b style="color:${color}">${r.riskScore}/100</b></div>
            <div class="track"><i style="width:${r.riskScore}%;background:linear-gradient(90deg,${color}aa,${color})"></i></div>
          </div>
          <div class="metric" style="margin-bottom:12px">
            <div class="head"><span>درجة الثقة</span><b style="color:var(--gold-txt)">${r.confidence}%</b></div>
            <div class="track"><i style="width:${r.confidence}%;background:linear-gradient(90deg,#C9962E,#E9BE5A)"></i></div>
          </div>
          <div class="divider"></div>
          <div style="display:flex;align-items:center;gap:6px;margin-top:10px;font-size:11px;color:var(--ink-2)">
            <span class="ico-inline">${svg('history')}</span> تاريخ الفحص: ${fmtDate(r.scannedAt)}
            <span style="flex:1"></span>
            <span style="color:var(--ink-3)">${r.layers.length} طبقات</span>
          </div>
        </div>

        <div class="url-box">${escapeHtml(r.url)}</div>

        <div class="card">
          <div class="section-title" style="margin-bottom:12px">
            <div><h2>أسباب الاشتباه</h2><p>${r.reasons.length ? r.reasons.length + ' مؤشرات مرصودة' : 'لا توجد مؤشرات'}</p></div>
          </div>
          <div class="stack tight">
            ${r.reasons.length
              ? r.reasons.map((reason) => `<div class="reason"><i style="background:${color}"></i><span>${escapeHtml(reason)}</span></div>`).join('')
              : `<div style="font-size:13px;color:var(--ink-2)">لم تُرصد مؤشرات اشتباه في هذا الرابط.</div>`}
          </div>
        </div>

        <div class="card">
          <div class="section-title" style="margin-bottom:12px">
            <div><h2>معلومات النطاق</h2><p>الهوية الفعلية للنطاق والرابط</p></div>
          </div>
          <div class="kv"><span class="k">النطاق المسجّل</span><span class="v mono" style="color:var(--gold-txt);font-weight:700">${escapeHtml(info.registrableDomain || '—')}</span></div>
          <div class="kv"><span class="k">المضيف الكامل</span><span class="v mono">${escapeHtml(info.host || '—')}</span></div>
          <div class="kv"><span class="k">الامتداد</span><span class="v mono">${escapeHtml(info.tld || '—')}</span></div>
          <div class="kv"><span class="k">التشفير</span><span class="v" style="color:${info.usesHttps ? '#2ECC71' : '#FF4D6D'}">${info.usesHttps ? 'HTTPS — يتطلب تحقق الشهادة' : 'HTTP — غير مشفّر'}</span></div>
          <div class="kv"><span class="k">نطاقات فرعية</span><span class="v mono">${info.subdomainCount}</span></div>
          <div class="kv"><span class="k">طول الرابط</span><span class="v mono">${info.urlLength} حرفًا</span></div>
          ${info.isIpLiteral || info.isPunycode || info.isShortener ? `<div style="display:flex;gap:6px;margin-top:8px;flex-wrap:wrap">
            ${info.isIpLiteral ? '<span class="pill danger">عنوان IP</span>' : ''}
            ${info.isPunycode ? '<span class="pill warn">Punycode</span>' : ''}
            ${info.isShortener ? '<span class="pill warn">رابط مُختصر</span>' : ''}
          </div>` : ''}
        </div>

        <div class="section-title"><div><h2>نتائج الطبقات الست</h2><p>اضغط على أي طبقة لعرض تفاصيل الفحص</p></div></div>

        ${r.layers.map((layer, index) => layerCard(layer, index)).join('')}

        <div class="card ${['HIGH', 'CRITICAL'].includes(r.riskLevel) ? 'glow-danger' : 'glow'}">
          <div style="display:flex;align-items:center;gap:8px;margin-bottom:10px;color:${['HIGH', 'CRITICAL'].includes(r.riskLevel) ? '#FF4D6D' : 'var(--gold-ic)'}">
            <span style="width:18px;height:18px;display:inline-flex">${svg('shieldCheck')}</span>
            <strong style="font-size:15.5px;font-weight:700;color:var(--ink)">التوصية الأمنية</strong>
          </div>
          <p style="margin:0;font-size:13.5px;line-height:1.85;color:var(--ink-2)">${escapeHtml(r.recommendation)}</p>
        </div>

        <div class="btn-row">
          <button class="btn-secondary" type="button" id="copy-report">${svg('copy')} نسخ التقرير</button>
          <button class="btn-secondary" type="button" id="share-report">${svg('share')} مشاركة</button>
          <button class="btn-secondary" type="button" id="rescan">${svg('radar')} إعادة الفحص</button>
        </div>

        ${['HIGH', 'CRITICAL'].includes(r.riskLevel)
          ? `<button class="btn-secondary accent-danger" type="button" id="open-link" style="min-height:52px">${svg('globe')} فتح الرابط (محظور افتراضيًا)</button>`
          : `<button class="scan-btn" type="button" id="open-link">${svg('globe')} فتح الرابط في المتصفح</button>`}

        <p class="disclaimer">HTTPS وحده ليس دليل أمان، وغياب التحذيرات ليس دليل أمان قاطعًا. تحقّق دائمًا من مصدر الرابط قبل إدخال بياناتك.</p>
      </div>`;

    el.querySelectorAll('.layer-card').forEach((card) => {
      card.addEventListener('click', () => card.classList.toggle('open'));
    });
    const copyBtn = el.querySelector('#copy-report');
    copyBtn.addEventListener('click', async () => {
      try { await navigator.clipboard.writeText(reportText(r)); } catch (_) { /* ignore */ }
      copyBtn.innerHTML = svg('check') + ' تم النسخ';
    });
    const shareBtn = el.querySelector('#share-report');
    shareBtn.addEventListener('click', async () => {
      const txt = reportText(r);
      if (navigator.share) {
        try { await navigator.share({ title: 'تقرير LinkGuard', text: txt }); return; } catch (_) {}
      }
      try { await navigator.clipboard.writeText(txt); } catch (_) {}
      shareBtn.innerHTML = svg('check') + ' نُسخ للمشاركة';
    });
    el.querySelector('#rescan').addEventListener('click', () => {
      showScreen('home');
      runScan(r.url);
    });
    el.querySelector('#open-link').addEventListener('click', () => {
      if (['HIGH', 'CRITICAL'].includes(r.riskLevel)) showDangerDialog(r);
      else window.open(r.url, '_blank', 'noopener,noreferrer');
    });
    el.querySelector('[data-back="home"]').addEventListener('click', () => showScreen('home'));
  }

  function layerCard(layer, index) {
    const color = layer.status === 'PASSED' ? '#2ECC71' : layer.status === 'WARNING' ? '#E9BE5A' : layer.status === 'FAILED' ? '#FF4D6D' : '#837863';
    const meta = LAYER_META[layer.layer];
    return `
      <div class="card layer-card">
        <div class="head">
          <span class="lead" style="background:${color}1f;border:1px solid ${color}42;color:${color}">${svg(meta.icon)}</span>
          <span class="t">
            <b>${index + 1}. ${meta.name}</b>
            <span style="color:${color}">${escapeHtml(layer.summary)}</span>
          </span>
          <span style="font-size:11px;font-weight:700;color:${color}">${STATUS_TEXT[layer.status]}</span>
        </div>
        <div class="findings">
          <div class="divider" style="margin-bottom:10px"></div>
          ${layer.findings.map((f) => `
            <div class="finding">
              <i style="background:${SEV_COLOR[f.severity]}"></i>
              <span>
                <b>${escapeHtml(f.title)}${f.severity !== 'INFO' ? ` <span style="font-size:10.5px;color:${SEV_COLOR[f.severity]}">${severityLabel(f.severity)}</span>` : ''}</b>
                <span>${escapeHtml(f.detail)}</span>
              </span>
            </div>`).join('')}
        </div>
      </div>`;
  }

  // ---------------- History screen ---------------------------------------
  function renderHistory() {
    const el = $('#screen-history');
    el.innerHTML = `
      <div class="stack">
        <div class="page-head">
          <div><h2>سجل الفحوصات</h2><p>محفوظ محليًا على جهازك فقط · ${state.history.length} عملية</p></div>
          ${state.history.length ? `<button class="iconbtn" type="button" id="clear-history" style="color:#FF4D6D;border-color:rgba(255,77,109,.36)" aria-label="حذف السجل">${svg('trash')}</button>` : ''}
        </div>

        <div class="filter-pills" id="hist-filters" role="tablist" aria-label="تصفية السجل">
          <button type="button" class="${state.histFilter === 'ALL' ? 'sel' : ''}" data-filter="ALL">الكل</button>
          <button type="button" class="${state.histFilter === 'SAFE' ? 'sel' : ''}" data-filter="SAFE">الآمنة</button>
          <button type="button" class="${state.histFilter === 'SUSP' ? 'sel' : ''}" data-filter="SUSP">المشبوهة</button>
        </div>

        <div class="url-field" style="min-height:48px">
          ${svg('search')}
          <input id="hist-search" placeholder="ابحث في السجل…" style="text-align:right;direction:rtl;font-family:var(--font)" />
        </div>

        <div id="hist-list" class="stack tight"></div>
      </div>`;

    const drawList = (query) => {
      const items = state.history.filter((r) => {
        const matchFilter = state.histFilter === 'ALL'
          || (state.histFilter === 'SAFE' && (r.riskLevel === 'SAFE' || r.riskLevel === 'LOW'))
          || (state.histFilter === 'SUSP' && r.riskLevel !== 'SAFE' && r.riskLevel !== 'LOW');
        const matchQuery = !query ||
          r.url.toLowerCase().includes(query.toLowerCase()) ||
          r.domainInfo.host.toLowerCase().includes(query.toLowerCase());
        return matchFilter && matchQuery;
      });
      $('#hist-list').innerHTML = items.length
        ? items.map((r) => historyRow(r)).join('')
        : `<div class="empty"><span class="ico">${svg('history')}</span><p>${state.history.length ? 'لا توجد نتائج مطابقة' : 'السجل فارغ'}</p><span>${state.history.length ? 'جرّب كلمة بحث أخرى أو غيّر التصفية.' : 'ستظهر هنا كل عمليات الفحص التي تُجريها مع نتيجتها.'}</span></div>`;
      $('#hist-list').querySelectorAll('[data-report]').forEach((row) => {
        row.addEventListener('click', () => {
          state.report = state.history.find((r) => r.id === row.dataset.report);
          showScreen('report');
        });
      });
      $('#hist-list').querySelectorAll('[data-del]').forEach((btn) => {
        btn.addEventListener('click', (ev) => {
          ev.stopPropagation();
          state.history = state.history.filter((r) => r.id !== btn.dataset.del);
          renderRecent();
          renderGauge();
          renderHistory();
        });
      });
    };

    drawList('');
    $('#hist-search').addEventListener('input', (e) => drawList(e.target.value));
    el.querySelectorAll('[data-filter]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.histFilter = btn.dataset.filter;
        renderHistory();
      });
    });
    const clearHistory = $('#clear-history');
    if (clearHistory) clearHistory.addEventListener('click', () => {
      state.history = [];
      state.report = null;
      renderRecent();
      renderGauge();
      renderHistory();
    });
  }

  function historyRow(report) {
    const color = LEVEL_COLOR[report.riskLevel];
    const icon = ['HIGH', 'CRITICAL'].includes(report.riskLevel) ? 'block' : report.riskLevel === 'MEDIUM' ? 'warning' : 'shieldCheck';
    return `
      <div class="list-row" data-report="${report.id}">
        <span class="lead" style="background:${color}22;border:1px solid ${color}4d;color:${color}">${svg(icon)}</span>
        <span class="meta">
          <span class="dom">${escapeHtml(report.domainInfo.registrableDomain || report.url)}</span>
          <span class="sub">${fmtDate(report.scannedAt)}</span>
        </span>
        <span class="pill" style="border-color:${color}66;background:${color}1f;color:${color}">${report.riskLabel.replace('خطورة ', '')}</span>
        <button class="del-btn" type="button" data-del="${report.id}" aria-label="حذف">${svg('close')}</button>
      </div>`;
  }

  // ---------------- Settings screen --------------------------------------
  function settingRow(key, icon, title, desc) {
    const on = state.settings[key];
    return `
      <div class="setting ${on ? 'on' : ''}" data-setting="${key}">
        <span class="ico">${svg(icon)}</span>
        <span class="txt"><b>${title}</b><span>${desc}</span></span>
        <span class="switch ${on ? 'on' : ''}"><i></i></span>
      </div>`;
  }

  function renderSettings() {
    const el = $('#screen-settings');
    el.innerHTML = `
      <div class="stack">
        <div class="page-head">
          <div><h2>الإعدادات</h2><p>تخصيص الأمان والخصوصية والمظهر والتحديثات</p></div>
        </div>

        <div class="card glow">
          <div class="update-line">
            <span class="ico">${svg('download')}</span>
            <span class="txt"><b>التحديثات الفورية (OTA)</b><span>الإصدار الحالي 1.0.0 (10000)</span></span>
            <button class="btn-secondary btn-small" type="button" id="check-update" style="flex:0 0 auto">${svg('radar')} تحقق</button>
          </div>
          <div class="divider" style="margin:12px 0"></div>
          <p id="update-status" style="margin:0;font-size:12px;color:var(--ink-2);line-height:1.7">تحقّق من توفر إصدار جديد وتنزيله وتثبيته مباشرة من داخل التطبيق.</p>
        </div>

        <div class="group-label">${svg('shield')} الأمان والخصوصية</div>
        <div class="card" style="padding:4px 16px">
          ${settingRow('allowNetwork', 'bolt', 'الفحص الشبكي', 'تتبع إعادة التوجيه وفحص شهادة SSL وسمعة الموقع. يفتح اتصالًا بالموقع نفسه فقط، دون وسيط.')}
          <div class="divider"></div>
          ${settingRow('allowExternal', 'globe', 'خدمات السمعة الخارجية', 'إرسال الرابط إلى خدمة سمعة خارجية. معطّل افتراضيًا ولا يعمل إلا بموافقتك الصريحة.')}
          <div class="divider"></div>
          ${settingRow('browserGuard', 'radar', 'حماية التصفح', 'فحص الروابط قبل فتحها من التطبيقات الأخرى، وعرض تحذير عند الاشتباه.')}
          ${state.settings.browserGuard ? `<div class="divider"></div>${settingRow('guardOnlyDangerous', 'warning', 'تحذير للروابط الخطرة فقط', 'إظهار شاشة التحذير عند الخطورة العالية أو الحرجة فقط، دون مقاطعة الروابط المتوسطة.')}` : ''}
        </div>

        <div class="group-label">${svg('moon')} المظهر</div>
        <div class="card" style="padding:4px 16px">
          ${settingRow('darkTheme', 'moon', 'الوضع الداكن', state.settings.darkTheme ? 'مفعّل — خلفية داكنة فاخرة (#0D1117) مع لمسات ذهبية' : 'معطّل — مظهر فاتح دافئ مع لمسات ذهبية')}
        </div>

        <div class="group-label">${svg('lock')} عن التطبيق</div>
        <div class="card">
          <div style="display:flex;align-items:center;gap:12px">
            <div class="brand-icon-wrap" style="width:50px;height:50px;border-radius:13px">
              <img src="icon.png" class="brand-icon" alt="أيقونة LinkGuard" />
            </div>
            <div>
              <b style="font-size:15.5px;color:var(--gold-txt)">LinkGuard Premium</b>
              <div style="font-size:11.5px;color:var(--ink-2)">الإصدار 1.0.0 · Scan. Detect. Stay Safe.</div>
            </div>
          </div>
          <div class="divider" style="margin:12px 0"></div>
          <p style="margin:0;font-size:12.5px;line-height:1.85;color:var(--ink-2)">فحص الروابط محليًا بست طبقات: تحليل الرابط، فحص النطاق، كشف التصيّد، فحص إعادة التوجيه، فحص SSL، وفحص السمعة. لا حسابات، ولا تتبع، ولا تحليلات. السجل يبقى في قاعدة بيانات محلية على هذا الجهاز.</p>
          <p style="margin:10px 0 0;font-size:11.5px;font-weight:600;color:var(--gold-txt)">تنبيه أمني: HTTPS وحده ليس دليل أمان، وغياب التحذيرات ليس دليل أمان قاطعًا.</p>
        </div>
      </div>`;

    el.querySelectorAll('[data-setting]').forEach((row) => {
      row.addEventListener('click', () => {
        const key = row.dataset.setting;
        if (key === 'allowExternal' && !state.settings.allowExternal) {
          showConsentDialog();
          return;
        }
        state.settings[key] = !state.settings[key];
        if (key === 'darkTheme') syncTheme();
        renderSettings();
        syncInputState();
      });
    });
    el.querySelector('#check-update').addEventListener('click', () => {
      const box = $('#update-status');
      box.textContent = 'جارٍ التحقق من آخر إصدار…';
      box.style.color = 'var(--gold-txt)';
      setTimeout(() => {
        box.textContent = 'أنت تستخدم أحدث إصدار متاح. عند نشر وسم (tag) جديد يتوفر التحديث الفوري هنا مباشرة.';
        box.style.color = '#2ECC71';
      }, 850);
    });
  }

  // ---------------- Dialogs ----------------------------------------------
  function showDangerDialog(report) {
    const dialog = $('#dialog');
    dialog.innerHTML = `
      <div class="card dialog glow-danger">
        <div class="glyph" style="background:rgba(255,77,109,.15);color:#FF4D6D">${svg('warning')}</div>
        <h3>فتح رابط خطر؟</h3>
        <p>هذا الرابط مصنّف كخطر. قد تؤدي متابعته إلى صفحة تصيّد تسرق بياناتك أو إلى تنزيل برمجية خبيثة.</p>
        <div class="btn-row">
          <button class="btn-secondary" type="button" id="dlg-cancel">${svg('close')} إلغاء</button>
          <button class="btn-secondary accent-danger" type="button" id="dlg-open">فتح على مسؤوليتي</button>
        </div>
      </div>`;
    dialog.classList.add('show');
    $('#dlg-cancel').addEventListener('click', () => dialog.classList.remove('show'));
    $('#dlg-open').addEventListener('click', () => {
      dialog.classList.remove('show');
      window.open(report.url, '_blank', 'noopener,noreferrer');
    });
  }

  function showConsentDialog() {
    const dialog = $('#dialog');
    dialog.innerHTML = `
      <div class="card dialog glow-warn">
        <div class="glyph" style="background:rgba(233,190,90,.16);color:#E9BE5A">${svg('globe')}</div>
        <h3>موافقة على مشاركة الرابط</h3>
        <p>عند تفعيل هذا الخيار سيُرسل الرابط الذي تفحصه إلى خدمة سمعة خارجية. لا تفعّله إن كنت تفحص روابط خاصة أو حساسة أو تحتوي بياناتك.</p>
        <div class="btn-row">
          <button class="btn-secondary muted" type="button" id="dlg-cancel">إلغاء</button>
          <button class="btn-secondary" type="button" id="dlg-agree">أوافق</button>
        </div>
      </div>`;
    dialog.classList.add('show');
    $('#dlg-cancel').addEventListener('click', () => dialog.classList.remove('show'));
    $('#dlg-agree').addEventListener('click', () => {
      state.settings.allowExternal = true;
      dialog.classList.remove('show');
      renderSettings();
    });
  }

  // ---------------- Navigation -------------------------------------------
  function showScreen(name) {
    state.screen = name;
    ['home', 'report', 'history', 'settings'].forEach((screen) => {
      $('#screen-' + screen).classList.toggle('hide', screen !== name);
    });
    if (name === 'report') renderReport();
    if (name === 'history') renderHistory();
    if (name === 'settings') renderSettings();
    document.querySelectorAll('.tab').forEach((tab) => {
      tab.classList.toggle('active', tab.dataset.nav === name);
    });
    $('#screen-' + name).scrollTop = 0;
  }

  document.querySelectorAll('[data-nav]').forEach((el) => {
    el.addEventListener('click', () => showScreen(el.dataset.nav));
  });

  // ---------------- Samples ----------------------------------------------
  const SAMPLES = [
    'https://www.google.com/search?q=linkguard',
    'https://secure-paypal-login.tk/verify/account',
    'https://paypa1.com/login',
    'https://paypal.com@evil-site.co.uk/login',
    'http://example.com',
    'https://bank-verify.top/تحديث/حساب',
    'https://attijariwafa-bank-secure.xyz/login'
  ];

  function renderSamples() {
    $('#samples').innerHTML = SAMPLES.map((u) => {
      const r = E.scan(u, { allowNetwork: state.settings.allowNetwork });
      const color = LEVEL_COLOR[r.riskLevel];
      return `<div class="list-row" data-sample="${escapeHtml(u)}" style="padding:11px 12px">
        <span class="lead" style="width:32px;height:32px;border-radius:10px;background:${color}22;border:1px solid ${color}4d;color:${color}">${svg(['HIGH', 'CRITICAL'].includes(r.riskLevel) ? 'warning' : 'shieldCheck')}</span>
        <span class="meta"><span class="dom" style="font-size:11.5px">${escapeHtml(u.replace(/^https?:\/\//, ''))}</span>
        <span class="sub">${r.riskLabel} · ثقة ${r.confidence}%</span></span>
        <span class="pill" style="border-color:${color}66;background:${color}1f;color:${color}">${r.riskScore}</span>
      </div>`;
    }).join('');
    $('#samples').querySelectorAll('[data-sample]').forEach((row) => {
      row.addEventListener('click', () => {
        showScreen('home');
        runScan(row.dataset.sample);
      });
    });
  }

  // ---------------- Guard (pre-open protection) ---------------------------
  function guardMarkup(r) {
    const danger = ['HIGH', 'CRITICAL'].includes(r.riskLevel);
    const color = LEVEL_COLOR[r.riskLevel];
    return `
      <div class="guard-screen" style="position:absolute;inset:0;z-index:25;display:flex;flex-direction:column;justify-content:center;gap:16px;padding:24px;background:var(--bg-main)">
        <div style="display:flex;justify-content:center">
          <div style="display:flex;align-items:center;gap:11px">
            <div class="brand-icon-wrap" style="width:44px;height:44px;border-radius:12px">
              <img src="icon.png?v=gold2" class="brand-icon" alt="LinkGuard" />
            </div>
            <div style="text-align:right">
              <b style="font-size:19px;color:var(--gold-txt)">LinkGuard</b>
              <div style="font-size:11.5px;color:var(--ink-2)">حماية التصفح قبل الفتح</div>
            </div>
          </div>
        </div>
        <div class="card ${danger ? 'glow-danger' : 'glow'}" style="text-align:center;padding:22px">
          <div style="width:58px;height:58px;border-radius:18px;margin:0 auto 12px;display:grid;place-items:center;background:${color}22;border:1px solid ${color}55;color:${color}">${svg(danger ? 'block' : 'shieldCheck')}</div>
          <h3 style="margin:0 0 6px;font-size:20px;color:${color}">${danger ? 'تحذير: رابط مشبوه' : escapeHtml(r.verdict)}</h3>
          <div style="font-family:var(--mono);direction:ltr;font-size:12px;color:var(--ink-2);word-break:break-all;margin-bottom:14px">${escapeHtml(r.domainInfo.registrableDomain || r.url)}</div>
          <div style="display:flex;gap:8px;justify-content:center;margin-bottom:14px;flex-wrap:wrap">
            <span class="pill" style="border-color:${color}66;background:${color}1f;color:${color}">خطورة ${r.riskScore}</span>
            <span class="pill">ثقة ${r.confidence}%</span>
            <span class="pill dim">${state.settings.allowNetwork ? 'فحص كامل' : 'على الجهاز'}</span>
          </div>
          <div class="divider" style="margin-bottom:12px"></div>
          <p style="font-size:12.5px;line-height:1.85;color:var(--ink-2);text-align:center;margin:0 0 18px">${escapeHtml(r.recommendation)}</p>
          <div class="stack tight">
            ${danger
              ? `<button class="scan-btn" type="button" id="guard-dismiss">${svg('shieldCheck')} إغلاق الرابط وحماية الجهاز</button>
                 <button class="btn-secondary accent-danger" type="button" id="guard-open" style="min-height:46px">متابعة على مسؤوليتي</button>`
              : `<button class="scan-btn" type="button" id="guard-open">${svg('globe')} فتح الرابط</button>
                 <button class="btn-secondary" type="button" id="guard-dismiss" style="min-height:46px">رجوع</button>`}
          </div>
        </div>
        <p class="disclaimer">HTTPS وحده ليس دليل أمان، وغياب التحذيرات ليس دليل أمان قاطعًا.</p>
      </div>`;
  }

  // ---------------- Utilities ---------------------------------------------
  function escapeHtml(value) {
    return String(value == null ? '' : value)
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  }

  function severityLabel(severity) {
    return { INFO: 'معلومة', LOW: 'منخفض', MEDIUM: 'متوسط', HIGH: 'عالٍ', CRITICAL: 'حرج' }[severity] || '';
  }

  function reportText(r) {
    const lines = [];
    lines.push('🛡️ تقرير LinkGuard Premium');
    lines.push('─────────────────────');
    lines.push('الرابط: ' + r.url);
    lines.push('الحكم: ' + r.verdict);
    lines.push(`مستوى الخطورة: ${r.riskLabel} (${r.riskScore}/100)`);
    lines.push(`درجة الثقة: ${r.confidence}%`);
    lines.push('تاريخ الفحص: ' + fmtDate(r.scannedAt));
    lines.push('');
    lines.push('معلومات النطاق:');
    lines.push('• النطاق المسجّل: ' + (r.domainInfo.registrableDomain || '—'));
    lines.push('• الامتداد: ' + (r.domainInfo.tld || '—'));
    lines.push('• التشفير: ' + (r.domainInfo.usesHttps ? 'HTTPS' : 'HTTP غير مشفّر'));
    lines.push('• طول الرابط: ' + r.domainInfo.urlLength + ' حرفًا');
    lines.push('');
    lines.push('أسباب الاشتباه:');
    r.reasons.forEach((reason) => lines.push('• ' + reason));
    lines.push('');
    lines.push('نتائج الطبقات:');
    r.layers.forEach((l) => lines.push(`• ${LAYER_META[l.layer].name}: ${STATUS_TEXT[l.status]} — ${l.summary}`));
    lines.push('');
    lines.push('التوصية الأمنية:');
    lines.push(r.recommendation);
    lines.push('');
    lines.push('تنبيه أمني: HTTPS وحده ليس دليل أمان، وغياب التحذيرات ليس دليل أمان قاطعًا.');
    lines.push('— LinkGuard · Scan. Detect. Stay Safe.');
    return lines.join('\n');
  }

  // ---------------- Boot --------------------------------------------------
  syncTheme();
  setScanBtnIdle();
  syncInputState();
  renderRecent();
  renderGauge();
  renderSamples();
  showScreen('home');

  // Deep-link helper for instant state inspection & screenshots:
  const params = new URLSearchParams(location.search);

  if (params.get('then') === 'guard') {
    const r = E.scan(params.get('url') || SAMPLES[1], { allowNetwork: state.settings.allowNetwork });
    state.report = r;
    state.history.unshift(r);
    $('#phone-screen').insertAdjacentHTML('beforeend', guardMarkup(r));
    $('#app-tabbar').style.display = 'none';
    $('#app-topbar').style.visibility = 'hidden';
    document.querySelectorAll('.nav').forEach((n) => n.style.visibility = 'hidden');
    $('#guard-dismiss').addEventListener('click', () => {
      showScreen('home');
      $('#app-tabbar').style.display = '';
      $('#app-topbar').style.visibility = '';
      document.querySelectorAll('.nav').forEach((n) => n.style.visibility = '');
      document.querySelectorAll('.guard-screen').forEach((n) => n.remove());
    });
    $('#guard-open').addEventListener('click', () => window.open(r.url, '_blank', 'noopener,noreferrer'));
  } else if (params.get('url')) {
    if (params.get('hold')) {
      const r = E.scan(params.get('url'), { allowNetwork: state.settings.allowNetwork });
      state.input = params.get('url');
      input.value = state.input;
      syncInputState();
      state.scanning = true;
      state.completed = r.layers.slice(0, 2);
      setScanBtnRunning();
      scanBtn.disabled = true;
      glow.classList.add('off');
      renderScanPanel();
    } else {
      runScan(params.get('url'));
    }
    if (params.get('then') === 'history') {
      setTimeout(() => showScreen('history'), 2500);
    }
  } else if (params.get('prefill')) {
    state.input = SAMPLES[0];
    input.value = state.input;
    syncInputState();
  }

  if (params.get('screen') === 'history') showScreen('history');
  if (params.get('screen') === 'settings') showScreen('settings');
  if (params.get('screen') === 'report') showScreen('report');
})();
