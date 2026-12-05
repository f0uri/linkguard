#!/usr/bin/env node
/**
 * High-DPI screenshot generator for LinkGuard Premium (Golden & Dark Glass design).
 * Uses the real LinkGuardEngine (preview/engine.js) + IBM Plex Sans Arabic fonts
 * and renders crisp 2x (800x1648) PNGs via @resvg/resvg-js.
 */
import fs from 'node:fs';
import path from 'node:path';
import vm from 'node:vm';
import { createRequire } from 'node:module';
const require = createRequire(import.meta.url);
let Resvg;
try {
  ({ Resvg } = require('@resvg/resvg-js'));
} catch {
  ({ Resvg } = require('/tmp/shot-gen/node_modules/@resvg/resvg-js'));
}

const ROOT = '/home/user/linkguard';
const OUT_DIR = path.join(ROOT, 'docs/screenshots');
const ICON_B64 = fs.readFileSync(path.join(ROOT, 'preview/icon.png')).toString('base64');

// Load real LinkGuardEngine
const sandbox = { window: {} };
vm.createContext(sandbox);
vm.runInContext(fs.readFileSync(path.join(ROOT, 'preview/engine.js'), 'utf8'), sandbox);
const E = sandbox.window.LinkGuardEngine;

const W = 400;
const H = 824;

// Force RTL base direction via U+200F (RLM) + U+202B (RLE) ... U+202C (PDF)
// so mixed Latin/numbers/punctuation inside Arabic lines shape in authentic RTL order.
function rtl(s) {
  return `\u200F\u202B${s}\u202C\u200F`;
}

function esc(s) {
  return String(s == null ? '' : s)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function escRtl(s) {
  return esc(rtl(s));
}

const ICONS = {
  shield: `<path d="M12 2.8l7.2 2.9v5.7c0 4.8-3.2 8.8-7.2 10-4-1.2-7.2-5.2-7.2-10V5.7z"/>`,
  shieldCheck: `<path d="M12 2.8l7.2 2.9v5.7c0 4.8-3.2 8.8-7.2 10-4-1.2-7.2-5.2-7.2-10V5.7z"/><path d="M8.8 11.9l2.3 2.3 4.3-4.8"/>`,
  report: `<path d="M7 3.6h7.2L18.6 8v11.2c0 .8-.6 1.4-1.4 1.4H7c-.8 0-1.4-.6-1.4-1.4V5c0-.8.6-1.4 1.4-1.4z"/><path d="M14 3.8v4.4h4.4M8.8 12.4h6.6M8.8 16.2h4.6"/>`,
  history: `<path d="M3.6 12a8.4 8.4 0 1 0 2.6-6.1M3.6 8.4V12h3.6M12 8.4v3.8l2.8 1.6"/>`,
  settings: `<circle cx="12" cy="12" r="3"/><path d="M19.1 13.6a7.5 7.5 0 0 0 0-3.2l1.9-1.5-1.8-3.1-2.3.9a7.4 7.4 0 0 0-2.6-1.3L14 3h-4l-.3 2.4a7.4 7.4 0 0 0-2.6 1.3l-2.3-.9L3 8.9l1.9 1.5a7.5 7.5 0 0 0 0 3.2L3 15.1l1.8 3.1 2.3-.9a7.4 7.4 0 0 0-2.6 1.3L10 21h4l.3-2.4a7.4 7.4 0 0 0 2.6-1.3l2.3.9 1.8-3.1z"/>`,
  moon: `<path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z"/>`,
  link: `<path d="M9.6 14.4l4.8-4.8"/><path d="M10.9 6.7l1.7-1.7a3.6 3.6 0 0 1 5.4 4.9l-1.7 1.7"/><path d="M13.1 17.3l-1.7 1.7a3.6 3.6 0 0 1-5.4-4.9l1.7-1.7"/>`,
  search: `<circle cx="10.8" cy="10.8" r="7.2"/><path d="M16 16l4.4 4.4"/>`,
  close: `<path d="M6 6l12 12M18 6L6 18"/>`,
  clipboard: `<path d="M9.2 4.2h5.6M8.4 6.2V4.6c0-.7.5-1.2 1.1-1.2h5c.6 0 1.1.5 1.1 1.2v1.6"/><path d="M8.4 6.2H6.8c-.8 0-1.3.6-1.3 1.3V19c0 .8.5 1.3 1.3 1.3h10.4c.8 0 1.3-.5 1.3-1.3V7.5c0-.7-.5-1.3-1.3-1.3h-1.6"/>`,
  lock: `<rect x="6.4" y="10.4" width="13.2" height="10.4" rx="1.4"/><path d="M8.4 10.4V7.6a3.6 3.6 0 0 1 7.2 0v2.8"/>`,
  globe: `<circle cx="12" cy="12" r="8.2"/><path d="M3.9 12h16.2"/><path d="M12 3.9c2.6 2.5 3.9 5.3 3.9 8.1s-1.3 5.6-3.9 8.1c-2.6-2.5-3.9-5.3-3.9-8.1S9.4 6.4 12 3.9z"/>`,
  radar: `<circle cx="12" cy="12" r="8.2"/><circle cx="12" cy="12" r="3.6"/><path d="M12 12l5.2-5.2"/>`,
  redirect: `<path d="M4 9.5h11a4.4 4.4 0 0 1 0 8.8H7"/><path d="M15 9.5l-2.8-2.8M15 9.5l-2.8 2.8"/>`,
  check: `<path d="M4.6 12.6l4.8 4.8L19.4 6.6"/>`,
  warning: `<path d="M12 3.6l9.2 16.2H2.8z"/><path d="M12 9.2v4.4"/><path d="M12 16.9v.2"/>`,
  block: `<circle cx="12" cy="12" r="8.2"/><path d="M5.8 5.8l12.4 12.4"/>`,
  back: `<path d="M4.4 12H19.6"/><path d="M13.4 5.8L19.6 12l-6.2 6.2"/>`,
  trash: `<path d="M4.8 6.8h14.4M9.4 6.8V4.6c0-.5.4-.9.9-.9h3.4c.5 0 .9.4.9.9v2.2"/><path d="M6.9 6.8l.8 12.6c.1.6.5 1 1.1 1h6.4c.6 0 1-.4 1.1-1l.8-12.6"/>`,
  download: `<path d="M12 3.6v11.4"/><path d="M7.4 10.6L12 15.2l4.6-4.6"/><path d="M4.6 19.4h14.8"/>`,
  bolt: `<path d="M13.4 2.8L5.2 13.4h6.2L10.6 21.2l8.2-10.6h-6.2z"/>`,
};

function iconSvg(name, x, y, size, color, sw = 1.8) {
  const s = size / 24;
  return `<g transform="translate(${x},${y}) scale(${s})" fill="none" stroke="${color}" stroke-width="${sw}" stroke-linecap="round" stroke-linejoin="round">${ICONS[name]}</g>`;
}

function commonDefs() {
  return `
  <defs>
    <linearGradient id="bezelGrad" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="#3c3528"/>
      <stop offset="32%" stop-color="#1a1711"/>
      <stop offset="70%" stop-color="#28231a"/>
      <stop offset="100%" stop-color="#0f0d09"/>
    </linearGradient>
    <radialGradient id="glowTop" cx="0.95" cy="0.02" r="0.72">
      <stop offset="0%" stop-color="#E9BE5A" stop-opacity="0.20"/>
      <stop offset="100%" stop-color="#0D1117" stop-opacity="0"/>
    </radialGradient>
    <radialGradient id="glowMid" cx="0.05" cy="0.30" r="0.65">
      <stop offset="0%" stop-color="#C9962E" stop-opacity="0.13"/>
      <stop offset="100%" stop-color="#0D1117" stop-opacity="0"/>
    </radialGradient>
    <radialGradient id="glowBot" cx="0.82" cy="0.96" r="0.60">
      <stop offset="0%" stop-color="#C9962E" stop-opacity="0.11"/>
      <stop offset="100%" stop-color="#0D1117" stop-opacity="0"/>
    </radialGradient>
    <linearGradient id="goldBtn" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="#E9BE5A"/>
      <stop offset="100%" stop-color="#C9962E"/>
    </linearGradient>
    <linearGradient id="secBtn" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#E9BE5A" stop-opacity="0.16"/>
      <stop offset="100%" stop-color="#C9962E" stop-opacity="0.08"/>
    </linearGradient>
    <linearGradient id="glassCard" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="#232528" stop-opacity="0.96"/>
      <stop offset="55%" stop-color="#15181E" stop-opacity="0.96"/>
      <stop offset="100%" stop-color="#1B1D20" stop-opacity="0.97"/>
    </linearGradient>
    <linearGradient id="glassShine" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#E9BE5A" stop-opacity="0.10"/>
      <stop offset="45%" stop-color="#E9BE5A" stop-opacity="0"/>
    </linearGradient>
    <linearGradient id="barGlass" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#1C2027" stop-opacity="0.96"/>
      <stop offset="100%" stop-color="#0E1218" stop-opacity="0.98"/>
    </linearGradient>
    <clipPath id="screenClip">
      <rect x="8" y="8" width="${W - 16}" height="${H - 16}" rx="40"/>
    </clipPath>
    <clipPath id="topIconClip">
      <rect x="332" y="50" width="44" height="44" rx="12"/>
    </clipPath>
    <filter id="goldShadow" x="-20%" y="-20%" width="140%" height="150%">
      <feDropShadow dx="0" dy="8" stdDeviation="10" flood-color="#C9962E" flood-opacity="0.45"/>
    </filter>
    <filter id="cardShadow" x="-15%" y="-10%" width="130%" height="130%">
      <feDropShadow dx="0" dy="10" stdDeviation="12" flood-color="#000000" flood-opacity="0.55"/>
    </filter>
  </defs>`;
}

function glassCard(x, y, w, h, rx = 24, border = 'rgba(233,190,90,0.24)', glowColor = null) {
  const glow = glowColor
    ? `<rect x="${x - 1}" y="${y - 1}" width="${w + 2}" height="${h + 2}" rx="${rx + 1}" fill="none" stroke="${glowColor}" stroke-opacity="0.48" stroke-width="1.4"/>`
    : '';
  return `
    <g filter="url(#cardShadow)">
      <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${rx}" fill="url(#glassCard)" stroke="${border}" stroke-width="1"/>
      <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${rx}" fill="url(#glassShine)"/>
      ${glow}
    </g>`;
}

function topChrome(showTopBar = true) {
  const status = `
    <!-- Dynamic Island & Status Bar -->
    <rect x="${W / 2 - 48}" y="16" width="96" height="23" rx="11.5" fill="#080705" stroke="rgba(233,190,90,0.18)" stroke-width="0.8"/>
    <text x="32" y="32" font-family="monospace" font-weight="600" font-size="12" fill="#F5EFE2">12:00</text>
    <g transform="translate(332, 22)" fill="#E9BE5A">
      <rect x="0" y="7" width="2.4" height="4" rx="0.7"/>
      <rect x="3.8" y="5" width="2.4" height="6" rx="0.7"/>
      <rect x="7.6" y="2.8" width="2.4" height="8.2" rx="0.7"/>
      <rect x="11.4" y="0.5" width="2.4" height="10.5" rx="0.7"/>
      <rect x="18" y="1" width="18" height="9.5" rx="2.5" fill="none" stroke="#E9BE5A" stroke-width="1.2"/>
      <rect x="20" y="2.8" width="13.5" height="5.9" rx="1.2"/>
    </g>`;
  if (!showTopBar) return status;
  return status + `
    <!-- Persistent QRMaster-style Top App Bar (Uncropped Icon) -->
    <rect x="332" y="50" width="44" height="44" rx="12" fill="#FFFFFF" stroke="rgba(233,190,90,0.52)" stroke-width="1"/>
    <image href="data:image/png;base64,${ICON_B64}" x="332" y="50" width="44" height="44" preserveAspectRatio="xMidYMid meet" clip-path="url(#topIconClip)"/>
    <text x="320" y="68" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="18" fill="#E9BE5A">LinkGuard</text>
    <text x="320" y="85" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="400" font-size="9.6" fill="#B3A68E">${esc('\u200F\u202Bفاحص الروابط · \u2066Scan. Detect. Stay Safe.\u2069\u202C\u200F')}</text>
    <rect x="24" y="52" width="40" height="40" rx="13" fill="url(#secBtn)" stroke="rgba(233,190,90,0.34)" stroke-width="1"/>
    ${iconSvg('moon', 34.5, 62.5, 19, '#E9BE5A')}
    <line x1="8" y1="104" x2="${W - 8}" y2="104" stroke="rgba(233,190,90,0.15)" stroke-width="1"/>`;
}

function bottomTabBar(activeTab) {
  if (!activeTab) return '';
  const barX = 22, barY = H - 82, barW = W - 44, barH = 62;
  const tabs = [
    { id: 'home', label: 'الرئيسية', icon: 'shield' },
    { id: 'report', label: 'التقرير', icon: 'report' },
    { id: 'history', label: 'السجل', icon: 'history' },
    { id: 'settings', label: 'الإعدادات', icon: 'settings' },
  ];
  const innerPad = 6;
  const gap = 4;
  const itemW = (barW - innerPad * 2 - gap * 3) / 4;
  const itemH = barH - innerPad * 2;

  let itemsSvg = '';
  tabs.forEach((t, idx) => {
    const ix = barX + barW - innerPad - itemW * (idx + 1) - gap * idx;
    const iy = barY + innerPad;
    const sel = t.id === activeTab;
    const fg = sel ? '#221802' : '#E9BE5A';
    if (sel) {
      itemsSvg += `<rect x="${ix}" y="${iy}" width="${itemW}" height="${itemH}" rx="25" fill="url(#goldBtn)" stroke="rgba(255,245,218,0.55)" stroke-width="1" filter="url(#goldShadow)"/>`;
    }
    itemsSvg += iconSvg(t.icon, ix + itemW / 2 - 9.5, iy + 7, 19, fg, sel ? 2.0 : 1.8);
    itemsSvg += `<text x="${ix + itemW / 2}" y="${iy + 42}" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="${sel ? 700 : 600}" font-size="11" fill="${fg}">${escRtl(t.label)}</text>`;
  });

  return `
    <g filter="url(#cardShadow)">
      <rect x="${barX}" y="${barY}" width="${barW}" height="${barH}" rx="31" fill="url(#barGlass)" stroke="rgba(233,190,90,0.34)" stroke-width="1"/>
      ${itemsSvg}
    </g>`;
}

function phoneShell(bodyContent, activeTab = 'home', showTopBar = true) {
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${W * 2}" height="${H * 2}" viewBox="0 0 ${W} ${H}">
    ${commonDefs()}
    <rect x="0" y="0" width="${W}" height="${H}" rx="48" fill="url(#bezelGrad)"/>
    <rect x="0.75" y="0.75" width="${W - 1.5}" height="${H - 1.5}" rx="47.25" fill="none" stroke="rgba(233,190,90,0.32)" stroke-width="1.2"/>
    <g clip-path="url(#screenClip)">
      <rect x="8" y="8" width="${W - 16}" height="${H - 16}" fill="#0D1117"/>
      <rect x="8" y="8" width="${W - 16}" height="${H - 16}" fill="url(#glowTop)"/>
      <rect x="8" y="8" width="${W - 16}" height="${H - 16}" fill="url(#glowMid)"/>
      <rect x="8" y="8" width="${W - 16}" height="${H - 16}" fill="url(#glowBot)"/>
      ${topChrome(showTopBar)}
      ${bodyContent}
      ${bottomTabBar(activeTab)}
    </g>
  </svg>`;
}

function pill(xRight, y, text, color = '#E9BE5A', bgAlpha = 0.15, wOverride = null, isArabic = true) {
  const w = wOverride || Math.max(58, text.length * 6.8 + 22);
  const x = xRight - w;
  const content = isArabic ? escRtl(text) : esc(text);
  return `
    <rect x="${x}" y="${y}" width="${w}" height="24" rx="12" fill="${color}" fill-opacity="${bgAlpha}" stroke="${color}" stroke-opacity="0.40" stroke-width="1"/>
    <text x="${x + w / 2}" y="${y + 16}" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="10.8" fill="${color}">${content}</text>`;
}

// 1. HOME SCREEN
function renderHome() {
  const body = `
    <text x="374" y="136" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="22" fill="#F5EFE2">${escRtl('فحص الرابط')}</text>
    <text x="374" y="156" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="12" fill="#B3A68E">${escRtl('أدخل الرابط أو الصقه لبدء الفحص الأمني بست طبقات')}</text>

    <!-- Main URL Input Card -->
    ${glassCard(22, 170, 356, 256, 26, 'rgba(233,190,90,0.42)', '#E9BE5A')}
    <rect x="332" y="188" width="30" height="30" rx="10" fill="#C9962E" fill-opacity="0.16" stroke="#C9962E" stroke-opacity="0.38"/>
    ${iconSvg('link', 339.5, 195.5, 15, '#E9BE5A')}
    <text x="322" y="208" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="600" font-size="15" fill="#F5EFE2">${escRtl('أدخل الرابط للفحص')}</text>
    <rect x="38" y="191" width="76" height="24" rx="12" fill="#C9962E" fill-opacity="0.16" stroke="#C9962E" stroke-opacity="0.40"/>
    <circle cx="103" cy="203" r="2.6" fill="#E9BE5A"/>
    <text x="71" y="207" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="10.5" fill="#E9BE5A">${escRtl('فحص كامل')}</text>

    <!-- URL Input Field -->
    <rect x="38" y="230" width="324" height="50" rx="15" fill="#FFFFFF" fill-opacity="0.045" stroke="#C9962E" stroke-opacity="0.72" stroke-width="1.2"/>
    ${iconSvg('search', 336, 247, 16, '#E9BE5A')}
    <text x="66" y="259" font-family="monospace" font-size="12.5" fill="#F5EFE2">https://www.google.com/search?q=l</text>
    ${iconSvg('close', 44, 248, 14, '#E9BE5A')}

    <!-- Secondary Buttons Row -->
    <rect x="150" y="293" width="212" height="44" rx="14" fill="url(#secBtn)" stroke="rgba(233,190,90,0.34)"/>
    ${iconSvg('clipboard', 302, 307, 16, '#E9BE5A')}
    <text x="243" y="320" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="13" fill="#E9BE5A">${escRtl('لصق من الحافظة')}</text>

    <rect x="38" y="293" width="102" height="44" rx="14" fill="#FFFFFF" fill-opacity="0.04" stroke="rgba(233,190,90,0.18)"/>
    ${iconSvg('close', 102, 308, 14, '#B3A68E')}
    <text x="77" y="320" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="13" fill="#B3A68E">${escRtl('مسح')}</text>

    <!-- Golden Primary CTA ("فحص الآن") -->
    <rect x="38" y="350" width="324" height="52" rx="18" fill="url(#goldBtn)" stroke="rgba(255,245,218,0.50)" filter="url(#goldShadow)"/>
    ${iconSvg('shieldCheck', 234, 366, 20, '#221802', 2.1)}
    <text x="190" y="382" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="16" fill="#221802">${escRtl('فحص الآن')}</text>

    <text x="200" y="417" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-size="10.5" fill="#837863">${escRtl('لن يُرسل الرابط خارج جهازك دون موافقتك')}</text>

    <!-- 2-Column Stats: Protection Gauge (Right) + 6-Layer Engine (Left — ZERO AI) -->
    ${glassCard(206, 440, 172, 152, 24)}
    <text x="292" y="463" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="500" font-size="12" fill="#B3A68E">${escRtl('مستوى الحماية')}</text>
    <circle cx="292" cy="516" r="32" fill="none" stroke="rgba(233,190,90,0.16)" stroke-width="7" stroke-linecap="round" stroke-dasharray="150.8 201" transform="rotate(135 292 516)"/>
    <circle cx="292" cy="516" r="32" fill="none" stroke="url(#goldBtn)" stroke-width="7" stroke-linecap="round" stroke-dasharray="128 201" transform="rotate(135 292 516)"/>
    <text x="292" y="518" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="19" fill="#F5EFE2">85%</text>
    <text x="292" y="533" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-size="9.8" fill="#B3A68E">${escRtl('3 فحوصات')}</text>
    <text x="292" y="576" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="600" font-size="11" fill="#2ECC71">${escRtl('حماية جيدة')}</text>

    ${glassCard(22, 440, 172, 152, 24)}
    <text x="108" y="463" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="500" font-size="12" fill="#B3A68E">${escRtl('محرك الفحص')}</text>
    <text x="108" y="506" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="34" fill="#E9BE5A">6</text>
    <text x="108" y="527" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-size="11.5" fill="#F5EFE2">${escRtl('طبقات فحص متتابعة')}</text>
    <line x1="42" y1="546" x2="174" y2="546" stroke="rgba(233,190,90,0.18)" stroke-width="1"/>
    ${iconSvg('shieldCheck', 148, 560, 13, '#E9BE5A')}
    <text x="98" y="571" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-size="11" fill="#B3A68E">${escRtl('تهديد واحد محجوب')}</text>

    <!-- Recent Scans Section -->
    <text x="374" y="618" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="16.5" fill="#F5EFE2">${escRtl('آخر عمليات الفحص')}</text>
    <text x="374" y="635" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="11.5" fill="#B3A68E">${escRtl('محفوظة محليًا على جهازك فقط')}</text>
    <text x="28" y="624" text-anchor="start" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="12" fill="#E9BE5A">${escRtl('عرض الكل')}</text>

    <!-- Recent Row -->
    ${glassCard(22, 648, 356, 66, 20)}
    <rect x="326" y="661" width="38" height="38" rx="12" fill="#2ECC71" fill-opacity="0.14" stroke="#2ECC71" stroke-opacity="0.34"/>
    ${iconSvg('shieldCheck', 336, 671, 18, '#2ECC71')}
    <text x="314" y="677" text-anchor="end" font-family="monospace" font-weight="600" font-size="13" fill="#F5EFE2">google.com</text>
    <text x="314" y="696" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="11" fill="#B3A68E">${escRtl('آمن · 5 ديسمبر 2026 — 12:00')}</text>
    ${pill(74, 669, '0', '#2ECC71', 0.16, 40, false)}
  `;
  return phoneShell(body, 'home', true);
}

// 2. SCANNING SCREEN (Live 6-Layer Progress)
function renderScanning() {
  const sampleUrl = 'https://secure-paypal-login.tk/verify/account';
  const r = E.scan(sampleUrl, { allowNetwork: true });
  const layers = [
    { name: 'تحليل الرابط', icon: 'link', done: r.layers[0] },
    { name: 'فحص النطاق', icon: 'globe', done: r.layers[1] },
    { name: 'كشف التصيّد', icon: 'radar', active: true },
    { name: 'فحص إعادة التوجيه', icon: 'redirect' },
    { name: 'فحص شهادة SSL', icon: 'lock' },
    { name: 'فحص السمعة', icon: 'shield' },
  ];

  let rowsSvg = '';
  layers.forEach((l, idx) => {
    const ry = 468 + idx * 42;
    let color = '#837863';
    let stText = '—';
    let iconName = l.icon;
    if (l.done) {
      color = l.done.status === 'PASSED' ? '#2ECC71' : l.done.status === 'WARNING' ? '#E9BE5A' : '#FF4D6D';
      stText = l.done.status === 'PASSED' ? 'سليم' : l.done.status === 'WARNING' ? 'تحذير' : 'فشل';
      if (l.done.status === 'PASSED') iconName = 'check';
    } else if (l.active) {
      color = '#E9BE5A';
      stText = 'قيد الفحص';
    }
    rowsSvg += `
      <rect x="334" y="${ry}" width="28" height="28" rx="9" fill="${color}" fill-opacity="0.14" stroke="${color}" stroke-opacity="0.34"/>
      ${l.active
        ? `<circle cx="348" cy="${ry + 14}" r="6.5" fill="none" stroke="#E9BE5A" stroke-width="2" stroke-dasharray="26 14"/>`
        : iconSvg(iconName, 341, ry + 7, 14, color)}
      <text x="324" y="${ry + (l.done ? 13 : 18)}" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="${l.done || l.active ? 600 : 400}" font-size="13" fill="${l.done || l.active ? '#F5EFE2' : '#B3A68E'}">${escRtl(l.name)}</text>
      ${l.done ? `<text x="324" y="${ry + 28}" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="10.5" fill="${color}">${escRtl(l.done.summary.slice(0, 38))}</text>` : ''}
      <text x="38" y="${ry + 18}" text-anchor="start" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="11" fill="${color}">${escRtl(stText)}</text>
    `;
  });

  const body = `
    <text x="374" y="136" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="22" fill="#F5EFE2">${escRtl('فحص الرابط')}</text>
    <text x="374" y="156" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="12" fill="#B3A68E">${escRtl('أدخل الرابط أو الصقه لبدء الفحص الأمني بست طبقات')}</text>

    ${glassCard(22, 170, 356, 236, 26)}
    <rect x="332" y="188" width="30" height="30" rx="10" fill="#C9962E" fill-opacity="0.16" stroke="#C9962E" stroke-opacity="0.38"/>
    ${iconSvg('link', 339.5, 195.5, 15, '#E9BE5A')}
    <text x="322" y="208" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="600" font-size="15" fill="#F5EFE2">${escRtl('أدخل الرابط للفحص')}</text>
    ${pill(114, 191, 'فحص كامل', '#E9BE5A', 0.16, 76)}

    <rect x="38" y="228" width="324" height="48" rx="15" fill="#FFFFFF" fill-opacity="0.045" stroke="#C9962E" stroke-opacity="0.55"/>
    ${iconSvg('search', 336, 244, 16, '#E9BE5A')}
    <text x="54" y="256" font-family="monospace" font-size="12" fill="#F5EFE2">https://secure-paypal-login.tk/ver</text>

    <rect x="150" y="288" width="212" height="42" rx="14" fill="url(#secBtn)" stroke="rgba(233,190,90,0.30)"/>
    <text x="256" y="314" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="13" fill="#E9BE5A">${escRtl('لصق من الحافظة')}</text>
    <rect x="38" y="288" width="102" height="42" rx="14" fill="#FFFFFF" fill-opacity="0.03" stroke="rgba(233,190,90,0.14)"/>
    <text x="89" y="314" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="13" fill="#837863">${escRtl('مسح')}</text>

    <!-- Active Scanning Button in Formal Arabic -->
    <rect x="38" y="340" width="324" height="50" rx="18" fill="url(#goldBtn)" fill-opacity="0.88" stroke="rgba(255,245,218,0.40)"/>
    <circle cx="246" cy="365" r="8" fill="none" stroke="#221802" stroke-width="2.3" stroke-dasharray="34 16"/>
    <text x="188" y="371" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="15.5" fill="#221802">${escRtl('جارٍ الفحص…')}</text>

    <!-- Live 6-Layer Card -->
    ${glassCard(22, 418, 356, 308, 26, 'rgba(233,190,90,0.34)')}
    <text x="362" y="448" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="15.5" fill="#F5EFE2">${escRtl('جارٍ تنفيذ الطبقات الست')}</text>
    ${pill(84, 431, '2/6', '#E9BE5A', 0.16, 46, false)}
    ${rowsSvg}
  `;
  return phoneShell(body, 'home', true);
}

// 3 & 4. REPORT SCREEN (Critical / Safe)
function renderReportShot(targetUrl) {
  const r = E.scan(targetUrl, { allowNetwork: true });
  const isDanger = r.riskLevel === 'HIGH' || r.riskLevel === 'CRITICAL';
  const color = r.riskLevel === 'SAFE' ? '#2ECC71' : r.riskLevel === 'MEDIUM' ? '#E9BE5A' : r.riskLevel === 'HIGH' ? '#FF8A3D' : '#FF4D6D';
  const glyph = isDanger ? 'block' : r.riskLevel === 'MEDIUM' ? 'warning' : 'shieldCheck';

  const chips = [
    { l: 'آمن', active: r.riskLevel === 'SAFE' || r.riskLevel === 'LOW', c: '#2ECC71' },
    { l: 'متوسط', active: r.riskLevel === 'MEDIUM', c: '#E9BE5A' },
    { l: 'عالٍ', active: r.riskLevel === 'HIGH', c: '#FF8A3D' },
    { l: 'حرج', active: r.riskLevel === 'CRITICAL', c: '#FF4D6D' },
  ];
  let chipsSvg = '';
  const chipW = 58, chipGap = 7;
  const totalChipsW = chips.length * chipW + (chips.length - 1) * chipGap;
  const startRight = 200 + totalChipsW / 2;
  chips.forEach((ch, idx) => {
    const cx = startRight - chipW * (idx + 1) - chipGap * idx;
    chipsSvg += `
      <rect x="${cx}" y="317" width="${chipW}" height="24" rx="12" fill="${ch.active ? ch.c : '#FFFFFF'}" fill-opacity="${ch.active ? 0.18 : 0.04}" stroke="${ch.active ? ch.c : 'rgba(233,190,90,0.18)'}" stroke-opacity="${ch.active ? 0.78 : 1}"/>
      <text x="${cx + chipW / 2}" y="333" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="${ch.active ? 700 : 500}" font-size="11" fill="${ch.active ? ch.c : '#837863'}">${escRtl(ch.l)}</text>`;
  });

  const reasons = r.reasons.slice(0, 3);
  let reasonsSvg = '';
  if (reasons.length === 0) {
    reasonsSvg = `<text x="360" y="616" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="13" fill="#B3A68E">${escRtl('لم تُرصد مؤشرات اشتباه في هذا الرابط')}</text>`;
  } else {
    reasons.forEach((rs, idx) => {
      const ry = 614 + idx * 26;
      reasonsSvg += `
        <circle cx="356" cy="${ry - 4}" r="3" fill="${color}"/>
        <text x="344" y="${ry}" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="12.5" fill="#F5EFE2">${escRtl(rs.slice(0, 46))}</text>`;
    });
  }

  const riskBarW = Math.max(4, (324 * r.riskScore) / 100);
  const confBarW = Math.max(4, (324 * r.confidence) / 100);
  const countLabel = r.reasons.length === 1 ? 'مؤشر واحد' : `${r.reasons.length} مؤشرات`;

  const body = `
    <!-- Header with Back Button -->
    <rect x="336" y="116" width="38" height="38" rx="12" fill="url(#secBtn)" stroke="rgba(233,190,90,0.34)"/>
    ${iconSvg('back', 346, 126, 18, '#E9BE5A')}
    <text x="324" y="134" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="20" fill="#F5EFE2">${escRtl('تقرير الفحص')}</text>
    <text x="324" y="152" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="11.5" fill="#B3A68E">${escRtl('تحليل مفصّل للرابط · ست طبقات')}</text>
    ${pill(98, 123, 'فحص كامل', '#E9BE5A', 0.16, 76)}

    <!-- Verdict Card -->
    ${glassCard(22, 166, 356, 190, 26, color, color)}
    <rect x="170" y="182" width="60" height="60" rx="19" fill="${color}" fill-opacity="0.18" stroke="${color}" stroke-opacity="0.55"/>
    ${iconSvg(glyph, 186, 198, 28, color, 2.0)}
    <text x="200" y="274" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="20.5" fill="${color}">${escRtl(r.verdict)}</text>
    <text x="200" y="298" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-size="12.5" fill="#B3A68E">${escRtl(`مستوى الخطورة: ${r.riskLabel}`)}</text>
    ${chipsSvg}

    <!-- Metrics Card (Risk + Golden Confidence — ZERO BLUE) -->
    ${glassCard(22, 368, 356, 138, 24)}
    <text x="362" y="393" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="12.5" fill="#B3A68E">${escRtl('درجة الخطورة')}</text>
    <text x="38" y="393" text-anchor="start" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="13" fill="${color}">${r.riskScore}/100</text>
    <rect x="38" y="402" width="324" height="7" rx="3.5" fill="rgba(233,190,90,0.16)"/>
    ${r.riskScore > 0 ? `<rect x="${38 + 324 - riskBarW}" y="402" width="${riskBarW}" height="7" rx="3.5" fill="${color}"/>` : ''}

    <text x="362" y="435" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="12.5" fill="#B3A68E">${escRtl('درجة الثقة')}</text>
    <text x="38" y="435" text-anchor="start" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="13" fill="#E9BE5A">${r.confidence}%</text>
    <rect x="38" y="444" width="324" height="7" rx="3.5" fill="rgba(233,190,90,0.16)"/>
    <rect x="${38 + 324 - confBarW}" y="444" width="${confBarW}" height="7" rx="3.5" fill="url(#goldBtn)"/>

    <line x1="38" y1="468" x2="362" y2="468" stroke="rgba(233,190,90,0.18)"/>
    ${iconSvg('history', 349, 479, 13, '#E9BE5A')}
    <text x="342" y="490" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="11" fill="#B3A68E">${escRtl('تاريخ الفحص: 5 ديسمبر 2026 — 12:00')}</text>
    <text x="38" y="490" text-anchor="start" font-family="IBM Plex Sans Arabic" font-size="11" fill="#837863">${escRtl('6 طبقات')}</text>

    <!-- URL Box -->
    <rect x="22" y="516" width="356" height="38" rx="14" fill="#FFFFFF" fill-opacity="0.045" stroke="rgba(233,190,90,0.26)"/>
    <text x="36" y="539" font-family="monospace" font-size="11.5" fill="#F5EFE2">${esc(r.url.slice(0, 44))}</text>

    <!-- Reasons Card -->
    ${glassCard(22, 564, 356, 160, 24)}
    <text x="362" y="590" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="16" fill="#F5EFE2">${escRtl('أسباب الاشتباه')}</text>
    <text x="38" y="590" text-anchor="start" font-family="IBM Plex Sans Arabic" font-size="11.5" fill="#E9BE5A">${escRtl(countLabel)}</text>
    ${reasonsSvg}
  `;
  return phoneShell(body, 'report', true);
}

// 5. HISTORY SCREEN (Golden Filter Pills + Search + Scan Cards)
function renderHistoryShot() {
  const items = [
    E.scan('https://paypa1.com/login', { allowNetwork: true }),
    E.scan('https://www.google.com/search?q=linkguard', { allowNetwork: true }),
    E.scan('https://attijariwafa-bank-secure.xyz/login', { allowNetwork: true }),
  ];

  let listSvg = '';
  items.forEach((it, idx) => {
    const ry = 286 + idx * 96;
    const isD = it.riskLevel === 'HIGH' || it.riskLevel === 'CRITICAL';
    const c = it.riskLevel === 'SAFE' ? '#2ECC71' : isD ? '#FF4D6D' : '#E9BE5A';
    const ic = isD ? 'block' : 'shieldCheck';
    listSvg += `
      ${glassCard(22, ry, 356, 84, 22)}
      <rect x="324" y="${ry + 14}" width="38" height="38" rx="12" fill="${c}" fill-opacity="0.15" stroke="${c}" stroke-opacity="0.36"/>
      ${iconSvg(ic, 334, ry + 24, 18, c)}
      <text x="312" y="${ry + 30}" text-anchor="end" font-family="monospace" font-weight="600" font-size="13" fill="#F5EFE2">${esc(it.domainInfo.registrableDomain)}</text>
      <text x="312" y="${ry + 48}" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="10.8" fill="#B3A68E">${escRtl('5 ديسمبر 2026 — 12:00')}</text>
      ${pill(122, ry + 21, it.riskLabel.replace('خطورة ', ''), c, 0.16, 56)}
      <rect x="34" y="${ry + 19}" width="26" height="26" rx="8" fill="#FFFFFF" fill-opacity="0.045" stroke="rgba(233,190,90,0.20)"/>
      ${iconSvg('close', 41, ry + 26, 12, '#E9BE5A')}
      <line x1="38" y1="${ry + 60}" x2="362" y2="${ry + 60}" stroke="rgba(233,190,90,0.12)"/>
      <text x="362" y="${ry + 75}" text-anchor="end" font-family="monospace" font-size="10.5" fill="#B3A68E">${esc(it.url.slice(0, 38))}</text>
      <text x="38" y="${ry + 75}" text-anchor="start" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="10.5" fill="${c}">${it.riskScore}/100</text>
    `;
  });

  const body = `
    <text x="374" y="136" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="22" fill="#F5EFE2">${escRtl('سجل الفحوصات')}</text>
    <text x="374" y="156" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="12" fill="#B3A68E">${escRtl('محفوظ محليًا على جهازك فقط · 3 عمليات')}</text>
    <rect x="22" y="118" width="40" height="40" rx="13" fill="#FF4D6D" fill-opacity="0.10" stroke="#FF4D6D" stroke-opacity="0.38"/>
    ${iconSvg('trash', 33, 129, 18, '#FF4D6D')}

    <!-- QRMaster Golden Segmented Filter Pills -->
    <rect x="22" y="172" width="356" height="46" rx="23" fill="#E9BE5A" fill-opacity="0.07" stroke="rgba(233,190,90,0.22)"/>
    <rect x="260" y="177" width="113" height="36" rx="18" fill="url(#goldBtn)"/>
    <text x="316.5" y="200" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="13" fill="#221802">${escRtl('الكل')}</text>
    <text x="200" y="200" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="600" font-size="13" fill="#B3A68E">${escRtl('الآمنة')}</text>
    <text x="83" y="200" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="600" font-size="13" fill="#B3A68E">${escRtl('المشبوهة')}</text>

    <!-- Search Bar -->
    <rect x="22" y="228" width="356" height="46" rx="15" fill="#FFFFFF" fill-opacity="0.045" stroke="rgba(233,190,90,0.26)"/>
    ${iconSvg('search', 348, 243, 16, '#E9BE5A')}
    <text x="338" y="256" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="13.5" fill="#837863">${escRtl('ابحث في السجل…')}</text>

    ${listSvg}
  `;
  return phoneShell(body, 'history', true);
}

// 6. SETTINGS SCREEN (OTA + Privacy Switches + Dark Mode)
function goldenSwitch(x, y, on) {
  if (on) {
    return `
      <rect x="${x}" y="${y}" width="50" height="28" rx="14" fill="url(#goldBtn)"/>
      <circle cx="${x + 14}" cy="${y + 14}" r="10.5" fill="#FFFFFF"/>`;
  }
  return `
    <rect x="${x}" y="${y}" width="50" height="28" rx="14" fill="rgba(233,190,90,0.15)" stroke="rgba(201,150,46,0.30)"/>
    <circle cx="${x + 36}" cy="${y + 14}" r="10.5" fill="#FFFFFF"/>`;
}

function renderSettingsShot() {
  const rows = [
    { icon: 'bolt', title: 'الفحص الشبكي', desc: 'تتبع إعادة التوجيه وفحص شهادة SSL وسمعة الموقع', on: true },
    { icon: 'globe', title: 'خدمات السمعة الخارجية', desc: 'معطّل افتراضيًا ولا يعمل إلا بموافقتك الصريحة', on: false },
    { icon: 'radar', title: 'حماية التصفح', desc: 'فحص الروابط قبل فتحها وعرض تحذير عند الاشتباه', on: true },
    { icon: 'warning', title: 'تحذير للروابط الخطرة فقط', desc: 'إظهار التحذير عند الخطورة العالية أو الحرجة فقط', on: true },
  ];

  let rowsSvg = '';
  rows.forEach((r, idx) => {
    const ry = 316 + idx * 66;
    rowsSvg += `
      ${idx > 0 ? `<line x1="38" y1="${ry - 6}" x2="362" y2="${ry - 6}" stroke="rgba(233,190,90,0.14)"/>` : ''}
      <rect x="324" y="${ry + 4}" width="38" height="38" rx="12" fill="#C9962E" fill-opacity="${r.on ? 0.16 : 0.07}" stroke="#C9962E" stroke-opacity="${r.on ? 0.38 : 0.20}"/>
      ${iconSvg(r.icon, 334, ry + 14, 18, r.on ? '#E9BE5A' : '#837863')}
      <text x="312" y="${ry + 20}" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="600" font-size="14" fill="#F5EFE2">${escRtl(r.title)}</text>
      <text x="312" y="${ry + 38}" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="10.3" fill="#B3A68E">${escRtl(r.desc)}</text>
      ${goldenSwitch(38, ry + 9, r.on)}
    `;
  });

  const body = `
    <text x="374" y="136" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="22" fill="#F5EFE2">${escRtl('الإعدادات')}</text>
    <text x="374" y="156" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="12" fill="#B3A68E">${escRtl('تخصيص الأمان والخصوصية والمظهر والتحديثات')}</text>

    <!-- OTA Card -->
    ${glassCard(22, 170, 356, 106, 24, 'rgba(233,190,90,0.40)', '#E9BE5A')}
    <rect x="324" y="186" width="38" height="38" rx="12" fill="#C9962E" fill-opacity="0.16" stroke="#C9962E" stroke-opacity="0.38"/>
    ${iconSvg('download', 334, 196, 18, '#E9BE5A')}
    <text x="312" y="203" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="14.5" fill="#F5EFE2">${escRtl('التحديثات الفورية · OTA')}</text>
    <text x="312" y="220" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="10.8" fill="#837863">${escRtl('الإصدار الحالي 1.0.0 — البناء 10000')}</text>
    <rect x="38" y="187" width="76" height="36" rx="12" fill="url(#secBtn)" stroke="rgba(233,190,90,0.36)"/>
    ${iconSvg('radar', 90, 197.5, 14, '#E9BE5A')}
    <text x="64" y="210" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="12.5" fill="#E9BE5A">${escRtl('تحقق')}</text>
    <line x1="38" y1="236" x2="362" y2="236" stroke="rgba(233,190,90,0.16)"/>
    <text x="362" y="258" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="11.2" fill="#B3A68E">${escRtl('تحقّق من توفر إصدار جديد وتنزيله وتثبيته مباشرة من التطبيق')}</text>

    <!-- Group Label -->
    ${iconSvg('shield', 361, 286, 13, '#E9BE5A')}
    <text x="355" y="297" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="12" fill="#E9BE5A">${escRtl('الأمان والخصوصية')}</text>

    ${glassCard(22, 306, 356, 274, 24)}
    ${rowsSvg}

    <!-- Theme Section -->
    ${iconSvg('moon', 361, 592, 13, '#E9BE5A')}
    <text x="355" y="603" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="12" fill="#E9BE5A">${escRtl('المظهر')}</text>
    ${glassCard(22, 612, 356, 70, 22)}
    <rect x="324" y="628" width="38" height="38" rx="12" fill="#C9962E" fill-opacity="0.16" stroke="#C9962E" stroke-opacity="0.38"/>
    ${iconSvg('moon', 334, 638, 18, '#E9BE5A')}
    <text x="312" y="644" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="600" font-size="14" fill="#F5EFE2">${escRtl('الوضع الداكن')}</text>
    <text x="312" y="662" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="10.2" fill="#B3A68E">${escRtl('مفعّل — خلفية داكنة فاخرة مع لمسات ذهبية')}</text>
    ${goldenSwitch(38, 633, true)}
  `;
  return phoneShell(body, 'settings', true);
}

// 7. BROWSER GUARD PRE-OPEN PROTECTION SCREEN
function renderGuardShot() {
  const r = E.scan('https://secure-paypal-login.tk/verify/account', { allowNetwork: true });
  const body = `
    <defs>
      <clipPath id="guardIconClip">
        <rect x="242" y="148" width="44" height="44" rx="12"/>
      </clipPath>
    </defs>
    <!-- Centered Brand Lockup -->
    <rect x="242" y="148" width="44" height="44" rx="12" fill="#FFFFFF" stroke="rgba(233,190,90,0.52)"/>
    <image href="data:image/png;base64,${ICON_B64}" x="242" y="148" width="44" height="44" preserveAspectRatio="xMidYMid meet" clip-path="url(#guardIconClip)"/>
    <text x="230" y="168" text-anchor="end" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="19" fill="#E9BE5A">LinkGuard</text>
    <text x="230" y="186" text-anchor="end" font-family="IBM Plex Sans Arabic" font-size="11.5" fill="#B3A68E">${escRtl('حماية التصفح قبل الفتح')}</text>

    <!-- Warning Card -->
    ${glassCard(24, 214, 352, 424, 28, '#FF4D6D', '#FF4D6D')}
    <rect x="171" y="238" width="58" height="58" rx="18" fill="#FF4D6D" fill-opacity="0.16" stroke="#FF4D6D" stroke-opacity="0.55"/>
    ${iconSvg('block', 186, 253, 28, '#FF4D6D', 2.0)}

    <text x="200" y="326" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="21" fill="#FF4D6D">${escRtl('تحذير: رابط مشبوه')}</text>
    <text x="200" y="350" text-anchor="middle" font-family="monospace" font-size="12.5" fill="#B3A68E">secure-paypal-login.tk</text>

    ${pill(322, 366, `خطورة ${r.riskScore}`, '#FF4D6D', 0.16, 76)}
    ${pill(238, 366, `ثقة ${r.confidence}٪`, '#E9BE5A', 0.16, 76)}
    ${pill(154, 366, 'فحص كامل', '#B3A68E', 0.10, 76)}

    <line x1="44" y1="406" x2="356" y2="406" stroke="rgba(233,190,90,0.18)"/>

    <text x="200" y="434" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-size="12.5" fill="#B3A68E">${escRtl('تجنّب فتح الرابط في متصفحك الأساسي. إن كان لا بد من')}</text>
    <text x="200" y="456" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-size="12.5" fill="#B3A68E">${escRtl('التحقق، افتح الموقع الرسمي مباشرة من التطبيق أو بكتابة')}</text>
    <text x="200" y="478" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-size="12.5" fill="#B3A68E">${escRtl('العنوان يدويًا، ولا تُدخل كلمة مرور أو رمز تحقق')}</text>

    <!-- Primary Golden Action: Close & Protect -->
    <rect x="42" y="504" width="316" height="52" rx="18" fill="url(#goldBtn)" stroke="rgba(255,245,218,0.50)" filter="url(#goldShadow)"/>
    ${iconSvg('shieldCheck', 284, 520, 20, '#221802', 2.1)}
    <text x="184" y="536" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="15" fill="#221802">${escRtl('إغلاق الرابط وحماية الجهاز')}</text>

    <!-- Secondary Danger Action -->
    <rect x="42" y="568" width="316" height="46" rx="15" fill="#FF4D6D" fill-opacity="0.12" stroke="#FF4D6D" stroke-opacity="0.45"/>
    <text x="200" y="596" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-weight="700" font-size="13.5" fill="#FF4D6D">${escRtl('متابعة على مسؤوليتي')}</text>

    <text x="200" y="672" text-anchor="middle" font-family="IBM Plex Sans Arabic" font-size="11" fill="#837863">${escRtl('بروتوكول HTTPS وحده ليس دليل أمان، وغياب التحذيرات ليس دليل أمان قاطعًا')}</text>
  `;
  return phoneShell(body, null, false);
}

const SHOTS = [
  ['01-home.png', renderHome()],
  ['02-scanning.png', renderScanning()],
  ['03-report-critical.png', renderReportShot('https://secure-paypal-login.tk/verify/account')],
  ['04-report-safe.png', renderReportShot('https://www.google.com/search?q=linkguard')],
  ['05-history.png', renderHistoryShot()],
  ['06-settings.png', renderSettingsShot()],
  ['07-guard.png', renderGuardShot()],
];

fs.mkdirSync(OUT_DIR, { recursive: true });
for (const [name, svgContent] of SHOTS) {
  const resvg = new Resvg(svgContent, {
    font: {
      fontDirs: [path.join(ROOT, 'preview/fonts')],
      loadSystemFonts: true,
      defaultFontFamily: 'IBM Plex Sans Arabic',
    },
  });
  const png = resvg.render().asPng();
  const outPath = path.join(OUT_DIR, name);
  fs.writeFileSync(outPath, png);
  console.log('Wrote', outPath, png.length, 'bytes');
}
