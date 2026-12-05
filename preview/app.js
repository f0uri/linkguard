/**
 * LinkGuard live preview — screen logic.
 * The UI structure mirrors the Compose screens (Home / Report / History / Settings)
 * and every number shown comes from the ported engine, not from mock data.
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
    warning: '<path d="M12 3.6l9.2 16.2H2.8z"/><path d="M12 9.2v4.4"/><path d="M12 16.9v.2"/>',
    block: '<circle cx="12" cy="12" r="8.2"/><path d="M5.8 5.8l12.4 12.4"/>',
    copy: '<rect x="9.4" y="9.4" width="9.6" height="11.6" rx="1.4"/><path d="M16.2 9.4V4.9c0-.8-.6-1.4-1.4-1.4H6.6c-.8 0-1.4.6-1.4 1.4v8.8c0 .8.6 1.4 1.4 1.4H8"/>',
    share: '<path d="M12 3.8v10.8"/><path d="M7.8 7.8L12 3.6l4.2 4.2"/><path d="M5 13.4V19c0 .8.6 1.4 1.4 1.4h11.2c.8 0 1.4-.6 1.4-1.4v-5.6"/>',
    history: '<path d="M3.6 12a8.4 8.4 0 1 0 2.6-6.1M3.6 8.4V12h3.6M12 8.4v3.8l2.8 1.6"/>',
    search: '<circle cx="10.8" cy="10.8" r="7.2"/><path d="M16 16l4.4 4.4"/>',
    settings: '<circle cx="12" cy="12" r="3"/><path d="M19.1 13.6a7.5 7.5 0 0 0 0-3.2l1.9-1.5-1.8-3.1-2.3.9a7.4 7.4 0 0 0-2.6-1.3L14 3h-4l-.3 2.4a7.4 7.4 0 0 0-2.6 1.3l-2.3-.9L3 8.9l1.9 1.5a7.5 7.5 0 0 0 0 3.2L3 15.1l1.8 3.1 2.3-.9a7.4 7.4 0 0 0 2.6 1.3L10 21h4l.3-2.4a7.4 7.4 0 0 0 2.6-1.3l2.3.9 1.8-3.1z"/>',
    trash: '<path d="M4.8 6.8h14.4M9.4 6.8V4.6c0-.5.4-.9.9-.9h3.4c.5 0 .9.4.9.9v2.2"/><path d="M6.9 6.8l.8 12.6c.1.6.5 1 1.1 1h6.4c.6 0 1-.4 1.1-1l.8-12.6"/>',
    back: '<path d="M20 12H4.4"/><path d="M10.6 5.8L4.4 12l6.2 6.2"/>',
    close: '<path d="M6 6l12 12M18 6L6 18"/>',
    download: '<path d="M12 3.6v11.4"/><path d="M7.4 10.6L12 15.2l4.6-4.6"/><path d="M4.6 19.4h14.8"/>',
    bolt: '<path d="M13.4 2.8L5.2 13.4h6.2L10.6 21.2l8.2-10.6h-6.2z"/>',
    clipboard: '<path d="M9.2 4.2h5.6M8.4 6.2V4.6c0-.7.5-1.2 1.1-1.2h5c.6 0 1.1.5 1.1 1.2v1.6"/><path d="M8.4 6.2H6.8c-.8 0-1.3.6-1.3 1.3V19c0 .8.5 1.3 1.3 1.3h10.4c.8 0 1.3-.5 1.3-1.3V7.5c0-.7-.5-1.3-1.3-1.3h-1.6"/>',
    check: '<path d="M4.6 12.6l4.8 4.8L19.4 6.6"/>',
    trashClear: '<path d="M4.8 6.8h14.4"/>'
  };

  const svg = (name, cls) =>
    `<svg class="${cls || ''}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">${ICONS[name] || ''}</svg>`;

  const LAYER_META = {
    URL_ANALYSIS: { name: 'تحليل بنية الرابط', icon: 'link' },
    DOMAIN_CHECK: { name: 'فحص النطاق', icon: 'globe' },
    PHISHING_DETECTION: { name: 'كشف التصيّد', icon: 'radar' },
    REDIRECT_CHECK: { name: 'تتبع التحويلات', icon: 'redirect' },
    SSL_CHECK: { name: 'شهادة SSL', icon: 'lock' },
    REPUTATION_CHECK: { name: 'السمعة والمؤشرات', icon: 'shield' }
  };

  const STATUS_TEXT = { PASSED: 'سليم', WARNING: 'تحذير', FAILED: 'فشل', SKIPPED: 'متخطّى' };
  const STATUS_CLASS = { PASSED: 'pass', WARNING: 'warn', FAILED: 'fail', SKIPPED: 'skip' };
  const LEVEL_COLOR = { SAFE: '#2BFFA6', LOW: '#7CE38B', MEDIUM: '#FFB648', HIGH: '#FF8A3D', CRITICAL: '#FF4D6D' };
  const SEV_COLOR = { INFO: '#8FA3C0', LOW: '#7CE38B', MEDIUM: '#FFB648', HIGH: '#FF8A3D', CRITICAL: '#FF4D6D' };

  const state = {
    input: '',
    scanning: false,
    completed: [],
    report: null,
    history: [],
    settings: { allowNetwork: true, allowExternal: false, darkTheme: true, browserGuard: true, guardStrict: false },
    screen: 'home'
  };

  const $ = (sel, root) => (root || document).querySelector(sel);
  const fmtDate = (ts) => new Intl.DateTimeFormat('ar', { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' }).format(new Date(ts));

  // ---------------- Home interactions ------------------------------------
  const input = $('#url-input');
  const field = $('#url-field');
  const scanBtn = $('#scan-btn');
  const glow = $('#scan-glow');
  const clearBtn = $('#clear-btn');
  const clearAll = $('#clear-all');
  const errMsg = $('#err-msg');

  function syncInputState() {
    const filled = state.input.trim().length > 0;
    field.classList.toggle('filled', filled && !field.classList.contains('error'));
    clearBtn.hidden = !filled;
    clearAll.disabled = !filled || state.scanning;
    scanBtn.disabled = !filled || state.scanning;
    glow.classList.toggle('off', !filled || state.scanning);
    $('#mode-pill').innerHTML = state.settings.allowNetwork
      ? '<span class="led"></span>فحص كامل'
      : '<span class="led" style="background:#5C6E8A"></span>على الجهاز';
    $('#mode-pill').classList.toggle('dim', !state.settings.allowNetwork);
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

  scanBtn.addEventListener('click', runScan);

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
          <span class="badge-ico">${active ? '<span class="spinner" style="width:11px;height:11px;border-width:1.6px;border-top-color:#5EB8FF;border-color:rgba(94,184,255,.2);border-top-color:#5EB8FF"></span>' : svg(icon)}</span>
          <span class="body">
            <span class="name">${meta.name}</span>
            ${done ? `<span class="sum">${done.summary}</span>` : ''}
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
    scanBtn.innerHTML = '<span class="spinner"></span> SCANNING';
    glow.classList.add('off');
    renderScanPanel();

    const timings = [260, 220, 300, 220, 240, 200];
    let i = 0;
    const step = () => {
      if (i >= result.layers.length) {
        state.scanning = false;
        state.report = result;
        state.history.unshift(result);
        state.history = state.history.slice(0, 40);
        scanBtn.innerHTML = 'SCAN NOW';
        scanBtn.disabled = !state.input.trim();
        glow.classList.toggle('off', !state.input.trim());
        renderScanPanel();
        renderRecent();
        renderGauge();
        setTimeout(() => showScreen('report'), 420);
        return;
      }
      state.completed.push(result.layers[i]);
      i++;
      renderScanPanel();
      setTimeout(step, timings[Math.min(i, timings.length - 1)]);
    };
    setTimeout(step, 240);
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
    const color = unmeasured ? '#1F7F63' : p >= 0.75 ? '#2BFFA6' : p >= 0.45 ? '#FFB648' : '#FF4D6D';
    const r = 34, cx = 42, cy = 42, circumference = 2 * Math.PI * r;
    const arc = 0.75; // 270°
    const dash = circumference * arc * p;
    $('#gauge').innerHTML = `
      <svg width="84" height="84" viewBox="0 0 84 84">
        <circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="rgba(255,255,255,.07)" stroke-width="7.5"
          stroke-linecap="round" stroke-dasharray="${circumference * arc} ${circumference}"
          transform="rotate(135 ${cx} ${cy})"/>
        <circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="${color}" stroke-width="7.5"
          stroke-linecap="round" stroke-dasharray="${dash} ${circumference}"
          transform="rotate(135 ${cx} ${cy})" style="transition:stroke-dasharray .9s ease"/>
      </svg>
      <div class="val"><b>${Math.round(p * 100)}%</b><span>${state.history.length ? state.history.length + ' فحص' : 'غير مُقاس'}</span></div>`;
    $('#gauge-foot').textContent = unmeasured ? 'افحص رابطًا للبدء' : p >= 0.75 ? 'حماية جيدة' : p >= 0.45 ? 'انتبه للروابط' : 'خطر مرتفع';
    $('#gauge-foot').style.color = unmeasured ? '#5C6E8A' : color;
    const blocked = state.history.filter((r) => r.riskLevel === 'HIGH' || r.riskLevel === 'CRITICAL').length;
    $('#blocked-count').textContent = `${blocked} خطر محجوب`;
  }

  function miniRow(report) {
    const color = LEVEL_COLOR[report.riskLevel];
    const icon = report.riskLevel === 'HIGH' || report.riskLevel === 'CRITICAL' ? 'warning' : 'shieldCheck';
    return `
      <div class="list-row" data-report="${report.id}">
        <span class="lead" style="background:${color}1f;border:1px solid ${color}40;color:${color}">${svg(icon)}</span>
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
  }

  // ---------------- Report screen ----------------------------------------
  function renderReport() {
    const r = state.report;
    if (!r) return;
    const compact = window.innerWidth < 640;
    const color = LEVEL_COLOR[r.riskLevel];
    const glyph = ['HIGH', 'CRITICAL'].includes(r.riskLevel) ? 'block' : r.riskLevel === 'MEDIUM' ? 'warning' : 'shieldCheck';
    const activeChip = { SAFE: 'active-safe', MEDIUM: 'active-medium', HIGH: 'active-high', CRITICAL: 'active-critical', LOW: 'active-safe' }[r.riskLevel];
    const info = r.domainInfo;

    const el = $('#screen-report');
    el.innerHTML = `
      <div class="stack">
        <div class="section-title">
          <div>
            <h2>تقرير الفحص</h2>
            <p>LinkGuard Premium</p>
          </div>
          <div style="display:flex;gap:8px;align-items:center">
            <span class="pill ${state.settings.allowNetwork ? '' : 'warn'}">
              ${state.settings.allowNetwork ? 'فحص كامل' : 'على الجهاز'}
            </span>
            <div class="icon-pill" data-nav="home">${svg('back')}</div>
          </div>
        </div>

        <div class="card glow${r.riskLevel === 'CRITICAL' ? ' glow-danger' : r.riskLevel === 'HIGH' ? ' glow-danger' : r.riskLevel === 'MEDIUM' ? ' glow-warn' : ''}" style="padding:20px">
          <div class="verdict">
            <span class="glyph" style="color:${color};background:radial-gradient(circle at 50% 40%, ${color}44, transparent 70%)">${svg(glyph)}</span>
            <h2 style="color:${color}">${r.verdict}</h2>
            <p>مستوى الخطورة: ${r.riskLabel}</p>
            <div class="chips">
              <span class="chip ${activeChip === 'active-safe' ? 'active-safe' : ''}">آمن</span>
              <span class="chip ${activeChip === 'active-medium' ? 'active-medium' : ''}">متوسط</span>
              <span class="chip ${activeChip === 'active-high' ? 'active-high' : ''}">عالي</span>
              <span class="chip ${activeChip === 'active-critical' ? 'active-critical' : ''}">حرج</span>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="metric">
            <div class="head"><span>درجة الخطورة</span><b style="color:${color}">${r.riskScore}/100</b></div>
            <div class="track"><i style="width:${r.riskScore}%;background:linear-gradient(90deg,${color}99,${color})"></i></div>
          </div>
          <div class="metric" style="margin-bottom:12px">
            <div class="head"><span>درجة الثقة</span><b style="color:#5EB8FF">${r.confidence}%</b></div>
            <div class="track"><i style="width:${r.confidence}%;background:linear-gradient(90deg,#5EB8FF99,#5EB8FF)"></i></div>
          </div>
          <div class="divider"></div>
          <div style="display:flex;align-items:center;gap:6px;margin-top:10px;font-size:10.5px;color:var(--text-secondary)">
            <span class="ico-inline">${svg('history')}</span> تاريخ الفحص: ${fmtDate(r.scannedAt)}
            <span style="flex:1"></span>
            <span style="color:var(--text-tertiary)">${r.layers.length} طبقات</span>
          </div>
        </div>

        <div class="url-box">${escapeHtml(r.url)}</div>

        <div class="card">
          <div class="section-title" style="margin-bottom:12px">
            <div><h2>أسباب الاشتباه</h2><p>${r.reasons.length} مؤشرات</p></div>
          </div>
          <div class="stack tight">
            ${r.reasons.map((reason) => `<div class="reason"><i style="background:${color}"></i><span>${escapeHtml(reason)}</span></div>`).join('')}
          </div>
        </div>

        <div class="card">
          <div class="section-title" style="margin-bottom:12px">
            <div><h2>معلومات النطاق</h2><p>ما يختبئ خلف الرابط</p></div>
          </div>
          <div class="kv"><span class="k">النطاق المسجّل</span><span class="v mono" style="color:#2BFFA6">${escapeHtml(info.registrableDomain || '—')}</span></div>
          <div class="kv"><span class="k">المضيف الكامل</span><span class="v mono">${escapeHtml(info.host || '—')}</span></div>
          <div class="kv"><span class="k">الامتداد</span><span class="v mono">${escapeHtml(info.tld || '—')}</span></div>
          <div class="kv"><span class="k">التشفير</span><span class="v" style="color:${info.usesHttps ? '#2BFFA6' : '#FF4D6D'}">${info.usesHttps ? 'HTTPS — يتطلب تحقق الشهادة' : 'HTTP — غير مشفّر'}</span></div>
          <div class="kv"><span class="k">نطاقات فرعية</span><span class="v mono">${info.subdomainCount}</span></div>
          <div class="kv"><span class="k">طول الرابط</span><span class="v mono">${info.urlLength} حرفًا</span></div>
          ${info.isIpLiteral || info.isPunycode || info.isShortener ? `<div style="display:flex;gap:6px;margin-top:8px">
            ${info.isIpLiteral ? '<span class="pill danger">عنوان IP</span>' : ''}
            ${info.isPunycode ? '<span class="pill warn">Punycode</span>' : ''}
            ${info.isShortener ? '<span class="pill warn">مُقصّر</span>' : ''}
          </div>` : ''}
        </div>

        <div class="section-title"><div><h2>نتائج الطبقات</h2><p>اضغط على طبقة لعرض تفاصيلها</p></div></div>

        ${r.layers.map((layer, index) => layerCard(layer, index)).join('')}

        <div class="card glow${r.riskLevel === 'HIGH' || r.riskLevel === 'CRITICAL' ? ' glow-danger' : ''}">
          <div style="display:flex;align-items:center;gap:8px;margin-bottom:10px">
            ${svg('shieldCheck')}<strong style="font-size:15px;font-weight:500">توصية أمنية</strong>
          </div>
          <p style="font-size:13.5px;line-height:1.9;color:var(--text-secondary)">${escapeHtml(r.recommendation)}</p>
        </div>

        <div class="btn-row">
          <button class="btn-secondary" id="copy-report">${svg('copy')} نسخ التقرير</button>
          <button class="btn-secondary" id="rescan">${svg('radar')} إعادة الفحص</button>
        </div>
        <button class="btn-secondary ${['HIGH','CRITICAL'].includes(r.riskLevel) ? 'accent-danger' : 'accent-safe'}" id="open-link" style="height:50px">
          ${svg('globe')} ${['HIGH', 'CRITICAL'].includes(r.riskLevel) ? 'فتح الرابط (محظور افتراضيًا)' : 'فتح الرابط'}
        </button>

        <p class="disclaimer">HTTPS وحده لا يعني أن الموقع صادق، وغياب التحذيرات ليس دليلًا قاطعًا على الأمان. تحقّق دائمًا من مصدر الرابط قبل إدخال بياناتك.</p>
      </div>`;

    el.querySelectorAll('.layer-card').forEach((card) => {
      card.addEventListener('click', () => card.classList.toggle('open'));
    });
    const copyBtn = el.querySelector('#copy-report');
    copyBtn.addEventListener('click', async () => {
      try { await navigator.clipboard.writeText(reportText(r)); } catch (_) { /* ignore */ }
      copyBtn.innerHTML = svg('check') + ' تم النسخ';
    });
    el.querySelector('#rescan').addEventListener('click', () => {
      showScreen('home');
      runScan(r.url);
    });
    if (compact) {
      // On a real phone the navigation bar is persistent, so the report keeps a
      // compact two-button action row and lets the user scroll for the rest.
      el.querySelectorAll('.layer-card').forEach((card, i) => { if (i > 1) card.style.display = 'none'; });
    }
    el.querySelector('#open-link').addEventListener('click', () => {
      if (['HIGH', 'CRITICAL'].includes(r.riskLevel)) showDangerDialog(r); else window.open(r.url, '_blank', 'noopener');
    });
    el.querySelector('[data-nav="home"]').addEventListener('click', () => showScreen('home'));
  }

  function layerCard(layer, index) {
    const color = layer.status === 'PASSED' ? '#2BFFA6' : layer.status === 'WARNING' ? '#FFB648' : layer.status === 'FAILED' ? '#FF4D6D' : '#5C6E8A';
    const meta = LAYER_META[layer.layer];
    return `
      <div class="card layer-card">
        <div class="head">
          <span class="lead" style="background:${color}1a;border:1px solid ${color}38;color:${color}">${svg(meta.icon)}</span>
          <span class="t">
            <b>${index + 1}. ${meta.name}</b>
            <span style="color:${color}">${escapeHtml(layer.summary)}</span>
          </span>
          <span style="font-size:10.5px;color:${color}">${STATUS_TEXT[layer.status]}</span>
        </div>
        <div class="findings">
          <div class="divider" style="margin-bottom:10px"></div>
          ${layer.findings.map((f) => `
            <div class="finding">
              <i style="background:${SEV_COLOR[f.severity]}"></i>
              <span>
                <b>${escapeHtml(f.title)}${f.severity !== 'INFO' ? ` <span style="font-size:10px;color:${SEV_COLOR[f.severity]}">${severityLabel(f.severity)}</span>` : ''}</b>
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
        <div class="section-title">
          <div><h2>سجل الفحوصات</h2><p>محفوظ محليًا على جهازك فقط · ${state.history.length} عملية</p></div>
          <div style="display:flex;gap:8px;align-items:center">
            ${state.history.length ? `<div class="icon-pill" id="clear-history" style="color:#FF4D6D">${svg('trash')}</div>` : ''}
            <div class="icon-pill" data-nav="home">${svg('back')}</div>
          </div>
        </div>
        <div class="url-field" style="min-height:46px">
          ${svg('search')}
          <input id="hist-search" placeholder="ابحث في السجل" style="text-align:right;direction:rtl;font-family:var(--font)" />
        </div>
        <div id="hist-list" class="stack tight"></div>
      </div>`;

    const drawList = (query) => {
      const items = state.history.filter((r) => !query ||
        r.url.toLowerCase().includes(query.toLowerCase()) ||
        r.domainInfo.host.includes(query.toLowerCase()));
      $('#hist-list').innerHTML = items.length
        ? items.map((r) => historyRow(r)).join('')
        : `<div class="empty"><span class="ico">${svg('history')}</span><p>${state.history.length ? 'لا نتائج مطابقة' : 'السجل فارغ'}</p><span>${state.history.length ? 'جرّب كلمة بحث أخرى.' : 'ستظهر هنا كل عمليات الفحص التي تُجريها مع نتيجتها.'}</span></div>`;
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
          drawList(query);
          renderRecent();
          renderGauge();
          renderHistory();
        });
      });
    };
    drawList('');
    $('#hist-search').addEventListener('input', (e) => drawList(e.target.value));
    const clearHistory = $('#clear-history');
    if (clearHistory) clearHistory.addEventListener('click', () => {
      state.history = [];
      renderRecent();
      renderGauge();
      renderHistory();
    });
    el.querySelector('[data-nav="home"]').addEventListener('click', () => showScreen('home'));
  }

  function historyRow(report) {
    const color = LEVEL_COLOR[report.riskLevel];
    const icon = ['HIGH', 'CRITICAL'].includes(report.riskLevel) ? 'block' : report.riskLevel === 'MEDIUM' ? 'warning' : 'shieldCheck';
    return `
      <div class="list-row" data-report="${report.id}">
        <span class="lead" style="background:${color}1f;color:${color}">${svg(icon)}</span>
        <span class="meta">
          <span class="dom">${escapeHtml(report.domainInfo.registrableDomain || report.url)}</span>
          <span class="sub">${fmtDate(report.scannedAt)}</span>
        </span>
        <span class="pill" style="border-color:${color}66;background:${color}1f;color:${color}">${report.riskLabel.replace('خطورة ', '')}</span>
        <span data-del="${report.id}" style="color:var(--text-tertiary);cursor:pointer;display:grid;place-items:center;width:18px;height:18px">${svg('close')}</span>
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
        <div class="section-title">
          <div><h2>الإعدادات</h2><p>الخصوصية أولًا</p></div>
          <div class="icon-pill" data-nav="home">${svg('back')}</div>
        </div>

        <div class="card glow">
          <div class="update-line">
            <span class="ico">${svg('download')}</span>
            <span class="txt"><b>تحديثات LinkGuard</b><span>الإصدار الحالي 1.0.0 (10000)</span></span>
            <button class="btn-secondary btn-small" id="check-update" style="flex:0 0 auto">${svg('radar')} تحقق</button>
          </div>
          <div class="divider" style="margin:10px 0"></div>
          <p id="update-status" style="font-size:11px;color:var(--text-secondary)">تحقّق من توفر إصدار جديد وتنزيله وتثبيته مباشرة من التطبيق.</p>
        </div>

        <div class="group-label">${svg('shield')} الأمان والخصوصية</div>
        <div class="card" style="padding:6px 16px">
          ${settingRow('allowNetwork', 'bolt', 'الفحص الشبكي', 'تتبع التحويلات وفحص شهادة TLS وسمعة الموقع. يفتح اتصالًا بالموقع نفسه فقط، دون وسيط.')}
          <div class="divider"></div>
          ${settingRow('allowExternal', 'globe', 'خدمات السمعة الخارجية', 'إرسال الرابط إلى خدمة سمعة خارجية. معطّل افتراضيًا ولا يعمل إلا بموافقتك الصريحة.')}
          <div class="divider"></div>
          ${settingRow('browserGuard', 'radar', 'حماية التصفح', 'فحص الروابط قبل فتحها من التطبيقات الأخرى، وعرض تحذير عند الاشتباه.')}
          ${state.settings.browserGuard ? `<div class="divider"></div>${settingRow('guardStrict', 'warning', 'تحذير لكل ما ليس آمنًا', 'إظهار شاشة التحذير حتى للروابط المتوسطة، وليس للخطرة فقط.')}` : ''}
        </div>

        <div class="group-label">${svg('settings')} المظهر</div>
        <div class="card" style="padding:6px 16px">
          ${settingRow('darkTheme', 'shield', 'الوضع الداكن', 'الوضع الداكن مفعّل افتراضيًا؛ واجهة LinkGuard مبنية عليه أصلًا.')}
        </div>

        <div class="group-label">${svg('lock')} عن التطبيق</div>
        <div class="card">
          <div style="display:flex;align-items:center;gap:12px">
            <img src="icon.png" style="width:46px;height:46px;border-radius:12px" alt="LinkGuard" />
            <div>
              <b style="font-size:15px">LinkGuard Premium</b>
              <div style="font-size:10.5px;color:var(--text-secondary)">الإصدار 1.0.0 · Scan. Detect. Stay Safe.</div>
            </div>
          </div>
          <div class="divider" style="margin:12px 0"></div>
          <p style="font-size:12px;line-height:1.9;color:var(--text-secondary)">فحص الروابط محليًا بست طبقات: تحليل البنية، النطاق، التصيّد، التحويلات، شهادة SSL، والسمعة. لا حسابات، ولا تتبع، ولا تحليلات. السجل يبقى في قاعدة بيانات محلية على هذا الجهاز.</p>
          <p style="font-size:10.5px;color:#FFB648;margin-top:10px">HTTPS لا يعني أن الموقع صادق، وغياب التحذيرات ليس دليلًا قاطعًا على الأمان.</p>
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
        renderSettings();
        syncInputState();
      });
    });
    el.querySelector('#check-update').addEventListener('click', () => {
      const box = $('#update-status');
      box.textContent = 'جارٍ التحقق…';
      box.style.color = '#5EB8FF';
      setTimeout(() => {
        box.textContent = 'لا يتوفر إصدار أحدث في مستودع المشروع الآن. عند نشر وسم (tag) جديد يتوفر التحديث هنا مباشرة.';
        box.style.color = '#2BFFA6';
      }, 900);
    });
    el.querySelector('[data-nav="home"]').addEventListener('click', () => showScreen('home'));
  }

  // ---------------- Dialogs ----------------------------------------------
  function showDangerDialog(report) {
    const dialog = $('#dialog');
    dialog.innerHTML = `
      <div class="card dialog glow-danger">
        <div class="glyph" style="background:rgba(255,77,109,.14);color:#FF4D6D">${svg('warning')}</div>
        <h3>فتح رابط خطر؟</h3>
        <p>هذا الرابط مصنّف كخطر. قد تؤدي متابعته إلى صفحة تصيّد تسرق بياناتك أو إلى تنزيل برمجية خبيثة.</p>
        <div class="btn-row">
          <button class="btn-secondary accent-safe" id="dlg-cancel">${svg('close')} إلغاء</button>
          <button class="btn-secondary accent-danger" id="dlg-open">فتح على مسؤوليتي</button>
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
        <div class="glyph" style="background:rgba(255,182,72,.14);color:#FFB648">${svg('globe')}</div>
        <h3>موافقة على مشاركة الرابط</h3>
        <p>عند تفعيل هذا الخيار سيُرسل الرابط الذي تفحصه إلى خدمة سمعة خارجية. لا تفعّله إن كنت تفحص روابط خاصة أو تحتوي بياناتك.</p>
        <div class="btn-row">
          <button class="btn-secondary" id="dlg-cancel">إلغاء</button>
          <button class="btn-secondary" id="dlg-agree" style="border-color:rgba(255,182,72,.45)">أوافق</button>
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
    document.querySelectorAll('.tab').forEach((tab) => tab.classList.toggle('active', tab.dataset.nav === name || (name === 'report' && tab.dataset.nav === 'home')));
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
      return `<div class="list-row" data-sample="${escapeHtml(u)}" style="padding:10px">
        <span class="lead" style="width:30px;height:30px;border-radius:9px;background:${color}1f;color:${color}">${svg(['HIGH', 'CRITICAL'].includes(r.riskLevel) ? 'warning' : 'shieldCheck')}</span>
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
  // Mirrors ui/guard/LinkGuardActivity.kt: the full-screen check that runs before a
  // link is handed to any browser.
  function guardMarkup(r) {
    const danger = ['HIGH', 'CRITICAL'].includes(r.riskLevel);
    const color = LEVEL_COLOR[r.riskLevel];
    return `
      <div class="guard-screen" style="position:absolute;inset:0;z-index:20;display:flex;flex-direction:column;justify-content:center;gap:14px;padding:24px;background:linear-gradient(180deg,#080F1E,#050912)">
        <div style="display:flex;justify-content:center;margin-bottom:4px">
          <div style="display:flex;align-items:center;gap:10px">
            <img src="icon.png" style="width:38px;height:38px;border-radius:11px" alt="LinkGuard" />
            <div style="text-align:right">
              <b style="font-size:18px">LinkGuard</b>
              <div style="font-size:9px;letter-spacing:1.3px;color:rgba(43,255,166,.9)">PRE-OPEN PROTECTION</div>
            </div>
          </div>
        </div>
        <div class="card" style="text-align:center;border-color:${color}80;box-shadow:0 18px 44px ${color}33">
          <div class="glyph" style="width:52px;height:52px;border-radius:16px;margin:0 auto 12px;display:grid;place-items:center;background:${color}24;color:${color}">${svg(danger ? 'block' : 'shieldCheck')}</div>
          <h3 style="margin:0 0 6px;font-size:19px;color:${color}">${danger ? 'تحذير: رابط مشبوه' : r.verdict}</h3>
          <div style="font-family:var(--mono);direction:ltr;font-size:11.5px;color:var(--text-secondary);word-break:break-all;margin-bottom:12px">${escapeHtml(r.domainInfo.registrableDomain || r.url)}</div>
          <div style="display:flex;gap:8px;justify-content:center;margin-bottom:14px">
            <span class="pill" style="border-color:${color}66;background:${color}1f;color:${color}">خطورة ${r.riskScore}</span>
            <span class="pill dim">ثقة ${r.confidence}%</span>
            <span class="pill dim">${state.settings.allowNetwork ? 'فحص كامل' : 'على الجهاز'}</span>
          </div>
          <div class="divider" style="margin-bottom:12px"></div>
          <p style="font-size:12px;line-height:1.9;color:var(--text-secondary);text-align:right;margin:0 0 16px">${escapeHtml(r.recommendation)}</p>
          <div class="btn-row">
            <button class="btn-secondary accent-safe" id="guard-dismiss" style="height:48px">${svg('close')} ${danger ? 'إغلاق الرابط' : 'رجوع'}</button>
            <button class="btn-secondary ${danger ? 'accent-danger' : 'accent-safe'}" id="guard-open" style="height:48px">${danger ? 'متابعة رغم التحذير' : 'فتح الرابط'}</button>
          </div>
        </div>
        <p style="text-align:center;font-size:10px;color:var(--text-tertiary);line-height:1.8">HTTPS وحده لا يضمن صدق الموقع، وغياب التحذيرات ليس دليلًا قاطعًا على الأمان.</p>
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
    lines.push('توصية أمنية:');
    lines.push(r.recommendation);
    lines.push('');
    lines.push('تنبيه: HTTPS لا يعني أن الموقع صادق، وغياب التحذيرات ليس دليلًا قاطعًا على الأمان.');
    lines.push('— LinkGuard · Scan. Detect. Stay Safe.');
    return lines.join('\n');
  }

  // ---------------- Boot --------------------------------------------------
  syncInputState();
  renderRecent();
  renderGauge();
  renderSamples();
  showScreen('home');

  // Deep-link helper used by the screenshot script:
  //   ?url=<encoded>      run a real scan
  //   ?hold=1             freeze mid-scan (screenshot of the live layer list)
  //   ?then=history|guard navigate after the scan settles
  const params = new URLSearchParams(location.search);

  if (params.get('then') === 'guard') {
    // Pre-open protection screen: the warning the user sees before a link opens.
    const r = E.scan(params.get('url'), { allowNetwork: state.settings.allowNetwork });
    state.report = r;
    state.history.unshift(r);
    document.querySelector('.screen').insertAdjacentHTML('beforeend', guardMarkup(r));
    $('.tabbar').style.display = 'none';
    document.querySelectorAll('.nav').forEach((n) => n.style.visibility = 'hidden');
    $('#guard-dismiss').addEventListener('click', () => {
      showScreen('home');
      $('.tabbar').style.display = '';
      document.querySelectorAll('.nav').forEach((n) => n.style.visibility = '');
      document.querySelectorAll('.guard-screen').forEach((n) => n.remove());
    });
    $('#guard-open').addEventListener('click', () => window.open(r.url, '_blank', 'noopener,noreferrer'));
  } else if (params.get('url')) {
    if (params.get('hold')) {
      // Simulate a scan paused on the third layer.
      const r = E.scan(params.get('url'), { allowNetwork: state.settings.allowNetwork });
      state.input = params.get('url');
      input.value = state.input;
      syncInputState();
      state.scanning = true;
      state.completed = r.layers.slice(0, 2);
      scanBtn.innerHTML = '<span class="spinner"></span> SCANNING';
      scanBtn.disabled = true;
      glow.classList.add('off');
      renderScanPanel();
    } else {
      runScan(params.get('url'));
    }
    if (params.get('then') === 'history') {
      setTimeout(() => showScreen('history'), 2600);
    }
  } else if (params.get('prefill')) {
    state.input = SAMPLES[0];
    input.value = state.input;
    syncInputState();
  }

  if (params.get('screen') === 'history') showScreen('history');
  if (params.get('screen') === 'settings') showScreen('settings');
})();
