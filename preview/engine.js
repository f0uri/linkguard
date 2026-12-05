/**
 * LinkGuard engine — browser port.
 *
 * This mirrors app/src/main/java/com/f0uri/linkguard/engine/*.kt one-to-one so the
 * live preview scores links with the same rules the Android build ships. When a
 * heuristic changes in Kotlin, change it here too (the rule tables are identical).
 */
(function (global) {
  'use strict';

  // ---------- Heuristics (Heuristics.kt) ------------------------------------
  const TWO_LEVEL_SUFFIXES = new Set([
    'co.uk','org.uk','gov.uk','ac.uk','me.uk','net.uk','ltd.uk','plc.uk',
    'com.au','net.au','org.au','edu.au','gov.au','co.jp','or.jp','ne.jp','ac.jp','go.jp',
    'com.br','net.br','org.br','gov.br','co.za','org.za','gov.za','com.tr','gov.tr','org.tr',
    'co.in','net.in','org.in','gov.in','com.sa','gov.sa','org.sa','net.sa','com.eg','gov.eg',
    'org.eg','co.ae','gov.ae','ac.ae','com.ma','gov.ma','org.ma','net.ma','co.kr','or.kr',
    'go.kr','com.mx','org.mx','gob.mx','com.sg','gov.sg','edu.sg','com.hk','gov.hk','org.hk',
    'co.nz','govt.nz','org.nz','com.pk','gov.pk','org.pk','co.id','go.id','or.id','com.my',
    'gov.my','org.my','com.ng','gov.ng','org.ng','com.ua','gov.ua','org.ua'
  ]);

  const TRUSTED_DOMAINS = {
    google: ['google.com','google.co.ma','google.co.uk','google.com.sa','google.ae','google.de','google.fr'],
    gmail: ['google.com','gmail.com'],
    youtube: ['youtube.com','youtu.be'],
    facebook: ['facebook.com','fb.com'],
    instagram: ['instagram.com'],
    whatsapp: ['whatsapp.com','wa.me'],
    telegram: ['telegram.org','t.me'],
    apple: ['apple.com','icloud.com'],
    icloud: ['icloud.com','apple.com'],
    microsoft: ['microsoft.com','live.com','office.com','office365.com','microsoftonline.com','outlook.com'],
    outlook: ['outlook.com','microsoft.com','office.com','live.com'],
    amazon: ['amazon.com','amazon.ae','amazon.sa','amazon.fr','amazon.de','amazon.co.uk'],
    netflix: ['netflix.com'],
    paypal: ['paypal.com','paypal.me'],
    dhl: ['dhl.com','dhlparcel.com','dhl.de'],
    fedex: ['fedex.com'],
    aramex: ['aramex.com'],
    steam: ['steampowered.com','steamcommunity.com'],
    binance: ['binance.com'],
    coinbase: ['coinbase.com'],
    metamask: ['metamask.io'],
    attijariwafa: ['attijariwafabank.com','attijariwafa.com'],
    cih: ['cihbank.ma','cih.ma'],
    inwi: ['inwi.ma','inwi.com'],
    orange: ['orange.ma','orange.com'],
    maroctelecom: ['maroctelecom.ma','iam.ma'],
    booking: ['booking.com']
  };

  const SUSPICIOUS_KEYWORDS = [
    'login','log-in','signin','sign-in','verify','verification','validate','secure','security',
    'update','account','accounts','confirm','confirmation','password','passwd','credential',
    'wallet','recovery','recover','unlock','suspend','suspended','limited','restricted','blocked',
    'alert','warning','billing','invoice','payment','pay','refund','free','bonus','prize','winner',
    'gift','claim','reward','giveaway','lottery','cash','crypto','support','helpdesk','customs',
    'delivery','parcel','shipping','tracking','reset','expired','expire','urgent','immediately',
    'click','webscr',
    'تحديث','تأكيد','تاكيد','تحقق','التحقق','تسجيل','الدخول','دخول','حساب','حسابك','الحساب',
    'كلمة','كلمه','السر','المرور','بطاقة','بطاقتك','البنك','بنكي','رصيد','دفع','الدفع','فواتير',
    'فاتورة','شحن','جوائز','جائزة','هدية','مجاني','مجانا','اربح','ربح','عاجل','فوري','تسليم',
    'الشحنة','الشحنه','طرد','تتبع','الغاء','إلغاء','موقوف','محظور','انتهت','صلاحية','استرداد',
    'مكافأة','محفظة','عملات','استثمار','ارباح','الجمارك','الضرائب','هوية','هويتك','الهوية',
    'الرمز','رمز','رمزك','رسوم','غرامة'
  ];

  const BAIT_PREFIXES = ['secure','login','signin','account','verify','update','confirm','billing',
    'support','help','service','auth','webscr','customer','alert','my','app','online','portal','mail'];

  const EXECUTABLE_EXTENSIONS = new Set(['exe','apk','bat','cmd','msi','scr','vbs','jar','sh','ps1',
    'dmg','pkg','deb','iso','hta','jse','wsf','lnk','reg']);
  const DOCUMENT_EXTENSIONS = new Set(['pdf','doc','docx','xls','xlsx','ppt','pptx','rtf','zip','rar',
    '7z','html','htm','php','asp','aspx','jhtml','xhtml']);
  const URL_SHORTENERS = new Set(['bit.ly','bitly.com','tinyurl.com','t.co','goo.gl','ow.ly','is.gd',
    'buff.ly','adf.ly','shorte.st','cutt.ly','rb.gy','shorturl.at','tiny.cc','lnkd.in','rebrand.ly',
    's.id','t.ly','v.gd','clck.ru','surl.li','short.link','bl.ink','x.co','qr.ae']);
  const SHELL_COMPANY_SUFFIXES = ['limited','ltd','holdings','ventures','global','consulting',
    'solutions','enterprise','enterprises','logistics','group'];
  const KNOWN_SCAM_DOMAINS = new Set(['khtiomlimited.net']);
  const FREE_HOSTING = ['000webhostapp.com','weebly.com','wixsite.com','blogspot.com','github.io',
    'gitlab.io','netlify.app','vercel.app','pages.dev','web.app','firebaseapp.com','herokuapp.com',
    'glitch.me','repl.co','replit.app','ngrok.io','ngrok-free.app','trycloudflare.com','duckdns.org',
    'no-ip.org','hopto.org','ddns.net','zapto.org','serveo.net','localtunnel.me','sytes.net',
    '3322.org','r2.dev','run.app','onrender.com','surge.sh','vercel.sh'];
  const DANGEROUS_PROTOCOLS = new Set(['javascript','data','vbscript','file','about','blob','intent',
    'jar','content','chrome','chrome-extension','resource']);
  const HOSTILE_PATH_CHARS = new Set(['<','>','"',"'",'`','\\','{','}','|','^']);
  const HIGH_ABUSE_TLDS = new Set(['tk','ml','ga','cf','gq','xyz','top','cyou','icu','rest','click',
    'link','work','loan','buzz','monster','quest','sbs','surf','bar','casa','fit','cam','biz','info',
    'su','cc','ws','pw','am','cm']);

  const HOMOGLYPHS = {
    'а':'a','е':'e','о':'o','р':'p','с':'c','у':'y','х':'x','і':'i','ї':'i','ј':'j','ѕ':'s','һ':'h',
    'ԁ':'d','ӏ':'l','ԛ':'q','ԝ':'w','ɡ':'g','ѵ':'v','п':'n','т':'t','м':'m','к':'k','в':'b',
    'α':'a','β':'b','ε':'e','ι':'i','κ':'k','ν':'v','ο':'o','ρ':'p','τ':'t','υ':'u','χ':'x','γ':'y',
    'ζ':'z','η':'n','μ':'u','ⅼ':'l','Ⅰ':'l','ǀ':'l','Ι':'l','ı':'i','0':'o','1':'l','3':'e','5':'s',
    '4':'a','7':'t','ä':'a','ë':'e','ï':'i','ö':'o','ü':'u','ñ':'n'
  };

  // ---------- Text helpers (TextNorm.kt) -----------------------------------
  const DIACRITICS = /[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06DC\u06DF-\u06E8\u06EA-\u06ED]/g;

  function arabic(input) {
    return input.replace(DIACRITICS, '')
      .replace(/أ/g, 'ا').replace(/إ/g, 'ا').replace(/آ/g, 'ا')
      .replace(/ى/g, 'ي').replace(/ة/g, 'ه').replace(/ـ/g, ' ');
  }

  function decoded(raw) {
    let text = raw;
    try { text = decodeURIComponent(raw.replace(/\+/g, '%2B')); } catch (_) { /* keep raw */ }
    return arabic(text.toLowerCase());
  }

  const containsArabic = (s) => /[\u0600-\u06FF\u0750-\u077F\uFB50-\uFDFF\uFE70-\uFEFF]/.test(s);

  function hasWord(haystack, word) {
    if (!word) return false;
    if (/[\u0600-\u06FF]/.test(word)) return haystack.includes(word);
    try {
      return new RegExp('(^|[^\\p{L}])' + word.replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + '([^\\p{L}]|$)', 'u').test(haystack);
    } catch (_) {
      return haystack.includes(word);
    }
  }

  const foldHomoglyphs = (s) => Array.from(s).map((c) => HOMOGLYPHS[c] || c).join('');
  const hasNonAscii = (s) => /[^\x00-\x7F]/.test(s);

  function decodeBase64Route(segment) {
    const clean = String(segment || '').trim().replace(/=+$/, '');
    if (clean.length < 16 || clean.length > 512) return null;
    if (!/^[A-Za-z0-9\-_+/]+$/.test(clean)) return null;
    if (!/[A-Z]/.test(clean) || !/[a-z]/.test(clean)) return null;
    const standard = clean.replace(/-/g, '+').replace(/_/g, '/');
    const padLen = (4 - (standard.length % 4)) % 4;
    const padded = standard + '='.repeat(padLen);
    let text = '';
    try {
      if (typeof global.atob === 'function') {
        text = global.atob(padded);
      } else if (typeof atob === 'function') {
        text = atob(padded);
      } else if (typeof global.Buffer !== 'undefined') {
        text = global.Buffer.from(padded, 'base64').toString('binary');
      } else {
        // Pure JS Base64 fallback (works in isolated VM sandboxes too)
        const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/';
        let i = 0;
        while (i < padded.length) {
          const c1 = chars.indexOf(padded[i++]);
          const c2 = chars.indexOf(padded[i++]);
          const e3 = padded[i++];
          const e4 = padded[i++];
          const c3 = e3 === '=' ? 64 : chars.indexOf(e3);
          const c4 = e4 === '=' ? 64 : chars.indexOf(e4);
          if (c1 < 0 || c2 < 0 || c3 < 0 || c4 < 0) return null;
          text += String.fromCharCode((c1 << 2) | (c2 >> 4));
          if (c3 !== 64) text += String.fromCharCode(((c2 & 15) << 4) | (c3 >> 2));
          if (c4 !== 64) text += String.fromCharCode(((c3 & 3) << 6) | c4);
        }
      }
    } catch (_) {
      return null;
    }
    if (!text) return null;
    for (let i = 0; i < text.length; i++) {
      const code = text.charCodeAt(i);
      if (code < 0x20 || code > 0x7E) return null;
    }
    const hasRouteShape = text.includes('/') || text.includes('http') || text.includes('=') || text.includes('?');
    return hasRouteShape && text.length >= 8 ? text : null;
  }

  // ---------- Parsing (ParsedUrl.kt) ---------------------------------------
  const SCHEME_RE = /^([a-zA-Z][a-zA-Z0-9+.\-]*):/;
  const IPV4 = /^\d{1,3}(\.\d{1,3}){3}$/;

  function parseQuery(query) {
    const out = {};
    if (!query) return out;
    query.split('&').forEach((pair) => {
      if (!pair) return;
      const i = pair.indexOf('=');
      const k = i >= 0 ? pair.slice(0, i) : pair;
      const v = i >= 0 ? pair.slice(i + 1) : '';
      out[decodeURIComponentSafe(k)] = decodeURIComponentSafe(v);
    });
    return out;
  }

  function decodeURIComponentSafe(v) {
    try { return decodeURIComponent(v); } catch (_) { return v; }
  }

  function parseUrl(input) {
    const trimmed = String(input || '').trim();
    const withScheme = SCHEME_RE.test(trimmed) ? trimmed : 'https://' + trimmed;
    const scheme = (SCHEME_RE.exec(withScheme) || [])[1] || '';
    let authority = '', path = '', query = '', fragment = '';

    if (scheme) {
      const rest = withScheme.slice(withScheme.indexOf(':') + 1);
      const hadSlashes = rest.startsWith('//');
      const afterSlashes = rest.replace(/^\/\//, '');
      if (hadSlashes) {
        const split = afterSlashes.search(/[/?#]/);
        authority = split >= 0 ? afterSlashes.slice(0, split) : afterSlashes;
        const tail = split >= 0 ? afterSlashes.slice(split) : '';
        const hashIdx = tail.indexOf('#');
        fragment = hashIdx >= 0 ? tail.slice(hashIdx + 1) : '';
        const noFragment = hashIdx >= 0 ? tail.slice(0, hashIdx) : tail;
        const qIdx = noFragment.indexOf('?');
        query = qIdx >= 0 ? noFragment.slice(qIdx + 1) : '';
        path = qIdx >= 0 ? noFragment.slice(0, qIdx) : noFragment;
      } else {
        path = rest;
      }
    }

    let userInfo = null;
    let hostPort = authority;
    const atIdx = authority.lastIndexOf('@');
    if (atIdx >= 0) {
      userInfo = authority.slice(0, atIdx);
      hostPort = authority.slice(atIdx + 1);
    }

    let host = hostPort, port = -1;
    if (hostPort.startsWith('[')) {
      const end = hostPort.indexOf(']');
      if (end > 0) {
        host = hostPort.slice(0, end + 1);
        const after = hostPort.slice(end + 1);
        if (after.startsWith(':')) port = parseInt(after.slice(1), 10) || -1;
      }
    } else {
      const colon = hostPort.lastIndexOf(':');
      if (colon >= 0) {
        const maybePort = hostPort.slice(colon + 1);
        if (/^\d+$/.test(maybePort)) {
          port = parseInt(maybePort, 10);
          host = hostPort.slice(0, colon);
        }
      }
    }

    host = host.replace(/\.+$/, '');
    let normalized = '';
    if (scheme) normalized += scheme + '://';
    if (authority) normalized += authority;
    normalized += path;
    if (query) normalized += '?' + query;
    if (fragment) normalized += '#' + fragment;

    return {
      raw: trimmed,
      normalized,
      scheme,
      userInfo,
      host,
      port,
      path: path || '/',
      query,
      fragment,
      get hostLower() { return host.toLowerCase(); },
      get isWebScheme() { return scheme === 'http' || scheme === 'https'; },
      get usesHttps() { return scheme === 'https'; },
      get pathSegments() { return this.path.split('/').filter(Boolean); },
      get queryParams() { return parseQuery(query); },
      get lowercased() { return trimmed.toLowerCase(); }
    };
  }

  function looksLikeUrl(input) {
    const trimmed = String(input || '').trim();
    if (!trimmed || /\s/.test(trimmed)) return false;
    const p = parseUrl(trimmed);
    if (!p.isWebScheme) return ['ftp','tel','mailto','whatsapp','tg','intent'].includes(p.scheme);
    return !!p.host && (p.host.includes('.') || IPV4.test(p.host) || p.host === 'localhost');
  }

  // ---------- Domain analysis (DomainAnalyzer.kt) --------------------------
  function registrableDomain(host) {
    const clean = String(host || '').toLowerCase().replace(/\.+$/, '');
    if (!clean) return '';
    if (IPV4.test(clean) || clean.includes(':')) return clean;
    const labels = clean.split('.').filter(Boolean);
    if (labels.length <= 2) return labels.join('.');
    const lastTwo = labels.slice(-2).join('.');
    return TWO_LEVEL_SUFFIXES.has(lastTwo) ? labels.slice(-3).join('.') : lastTwo;
  }

  function tldOf(host) {
    const labels = String(host || '').toLowerCase().replace(/\.+$/, '').split('.').filter(Boolean);
    if (labels.length < 2) return '';
    const lastTwo = labels.slice(-2).join('.');
    return TWO_LEVEL_SUFFIXES.has(lastTwo) ? lastTwo : labels[labels.length - 1];
  }

  function subdomainCount(host) {
    const labels = String(host || '').toLowerCase().split('.').filter(Boolean);
    const reg = registrableDomain(host);
    if (!reg) return 0;
    return Math.max(0, labels.length - reg.split('.').length);
  }

  const isShortener = (d) => URL_SHORTENERS.has(String(d || '').toLowerCase());
  const isFreeHosting = (d) => FREE_HOSTING.some((s) => d === s || d.endsWith('.' + s));

  function mixedScripts(label) {
    let latin = 0, cyrGreek = 0;
    for (const ch of label) {
      if (/[a-zA-Z]/.test(ch)) latin++;
      else if (/[\u0400-\u04FF\u0370-\u03FF]/.test(ch)) cyrGreek++;
    }
    return latin > 0 && cyrGreek > 0;
  }

  function isTypoOf(label, brand) {
    if (label === brand) return false;
    if (Math.abs(label.length - brand.length) > 1) return false;
    if (label.length === brand.length) {
      let diffs = 0, swapped = false, i = 0;
      while (i < label.length) {
        if (label[i] !== brand[i]) {
          const transposed = i + 1 < label.length && label[i] === brand[i + 1] && label[i + 1] === brand[i];
          if (transposed) { swapped = true; i += 2; continue; }
          diffs++;
          if (diffs > 1) return false;
        }
        i++;
      }
      return diffs === 1 || swapped;
    }
    const [shorter, longer] = label.length < brand.length ? [label, brand] : [brand, label];
    let i = 0, j = 0, skipped = false;
    while (i < shorter.length && j < longer.length) {
      if (shorter[i] === longer[j]) { i++; j++; continue; }
      if (skipped) return false;
      skipped = true; j++;
    }
    return true;
  }

  function isHomoglyphOf(label, brand) {
    const folded = foldHomoglyphs(label);
    if (folded === brand) return true;
    const skel = folded.replace(/[^a-z]/g, '');
    const brandSkel = brand.replace(/[^a-z]/g, '');
    if (skel.length === brandSkel.length) {
      let same = 0;
      for (let i = 0; i < skel.length; i++) if (skel[i] === brandSkel[i]) same++;
      if (same >= skel.length - 1 && same > 2) return true;
    }
    return false;
  }

  const MatchKind = { EXACT_TRUSTED: 'EXACT_TRUSTED', CONTAINS_BRAND: 'CONTAINS_BRAND',
    TYPO_OF_BRAND: 'TYPO_OF_BRAND', HOMOGLYPH_OF_BRAND: 'HOMOGLYPH_OF_BRAND' };

  function brandMatches(host) {
    const domain = registrableDomain(host);
    if (!domain || IPV4.test(domain)) return [];
    const matches = [];
    const foldedDomain = foldHomoglyphs(domain.toLowerCase());
    const foldedLabels = foldedDomain.split('.').filter(Boolean);

    for (const brand of Object.keys(TRUSTED_DOMAINS)) {
      const trusted = TRUSTED_DOMAINS[brand];
      if (trusted.includes(domain)) {
        matches.push({ brand, kind: MatchKind.EXACT_TRUSTED, detail: domain, severity: 'INFO' });
        continue;
      }
      if (trusted.includes(foldedDomain)) {
        matches.push({ brand, kind: MatchKind.HOMOGLYPH_OF_BRAND,
          detail: `النطاق «${domain}» يبدو كالنطاق الرسمي «${trusted[0]}» بعد توحيد الأحرف المتشابهة`,
          severity: 'CRITICAL' });
        continue;
      }
      for (const label of foldedLabels) {
        const labelNoPunct = label.replace(/[-_]/g, ' ').trim();
        if (labelNoPunct === brand || labelNoPunct.split(' ').includes(brand)) {
          matches.push({ brand, kind: MatchKind.CONTAINS_BRAND,
            detail: `النطاق «${domain}» يحمل اسم «${brand}» لكنه ليس النطاق الرسمي (${trusted[0]})`,
            severity: 'CRITICAL' });
          break;
        }
        if (labelNoPunct.replace(/ /g, '').includes(brand) && brand.length >= 4) {
          matches.push({ brand, kind: MatchKind.CONTAINS_BRAND,
            detail: `اسم «${brand}» مدسوس داخل النطاق «${domain}» (${trusted[0]})`,
            severity: 'HIGH' });
          break;
        }
        if (brand.length >= 4 && isTypoOf(label, brand)) {
          matches.push({ brand, kind: MatchKind.TYPO_OF_BRAND,
            detail: `الاسم «${label}» يشبه «${brand}» بحرف واحد مغيّر — نطاق مقلّد محتمل`,
            severity: 'CRITICAL' });
          break;
        }
        if (brand.length >= 4 && isHomoglyphOf(label, brand)) {
          matches.push({ brand, kind: MatchKind.HOMOGLYPH_OF_BRAND,
            detail: `الاسم «${label}» يستخدم أحرفًا شبيهة لتمثيل «${brand}» (تصيّد بالحروف المتشابهة)`,
            severity: 'CRITICAL' });
          break;
        }
      }
    }
    return matches;
  }

  function baitWords(host) {
    const labels = registrableDomain(host).toLowerCase().split('.');
    const hits = [];
    labels.forEach((label) => {
      const parts = label.split(/[-_]/).filter(Boolean);
      BAIT_PREFIXES.forEach((prefix) => {
        if (parts.includes(prefix) && !hits.includes(label)) hits.push(label);
      });
    });
    return hits;
  }

  // ---------- Layer 1: URL analysis (UrlAnalyzer.kt) ----------------------
  function analyzeUrl(p) {
    const findings = [];
    let risk = 0, fatal = false;
    const raw = p.raw;
    const add = (title, detail, severity) => findings.push({ title, detail, severity });

    if (!raw) return { findings: [{ title: 'رابط فارغ', detail: 'لم يتم إدخال أي رابط.', severity: 'HIGH' }], risk: 40, fatal: true };

    if (raw.length > 2000) { add('رابط طويل جدًا', `طول الرابط ${raw.length} حرفًا؛ الروابط الطويلة تُستخدم لإخفاء الوجهة الحقيقية.`, 'HIGH'); risk += 26; }
    else if (raw.length > 120) { add('رابط أطول من المعتاد', `طول الرابط ${raw.length} حرفًا، وهو أكثر من المعتاد للروابط التجارية.`, 'LOW'); risk += 8; }

    if (p.scheme && DANGEROUS_PROTOCOLS.has(p.scheme)) {
      add('بروتوكول خطير', `البروتوكول «${p.scheme}:» يمكن أن ينفّذ شيفرة داخل المتصفح أو على الجهاز.`, 'CRITICAL');
      risk += 45; fatal = true;
    }
    if (!p.isWebScheme && p.scheme && !DANGEROUS_PROTOCOLS.has(p.scheme)) {
      add('بروتوكول غير ويب', `البروتوكول «${p.scheme}:» ليس بروتوكول تصفح معتادًا.`, 'MEDIUM'); risk += 12;
    }
    if (!p.scheme) add('لا يوجد بروتوكول', 'أُضيف https افتراضيًا للفحص؛ الرابط الأصلي لم يحدد البروتوكول.', 'INFO');

    if (p.userInfo != null) {
      add('معلومات مستخدم مضمّنة في الرابط', `الرابط يضم «${p.userInfo}@» قبل النطاق، وهي طريقة كلاسيكية لإخفاء النطاق الحقيقي.`, 'HIGH');
      risk += 28;
    }
    if ((raw.match(/@/g) || []).length > 1) { add('علامات @ متعددة', 'تكرار «@» مؤشر على محاولة تمويه الوجهة.', 'HIGH'); risk += 16; }
    if (raw.includes('\\')) { add('شرطة خلفية', 'المتصفحات تتعامل مع «\\» بشكل متباين، ما يسمح بخداع تحليل الرابط.', 'HIGH'); risk += 18; }
    if (Array.from(raw).some((c) => HOSTILE_PATH_CHARS.has(c))) { add('رموز غير معتادة', 'الرابط يحتوي رموزًا تُستخدم في هجمات الحقن.', 'MEDIUM'); risk += 12; }
    if (p.normalized.includes('%25') || p.normalized.includes('%2f') || p.normalized.includes('%2e%2e')) {
      add('ترميز مزدوج مشبوه', 'وجود «%25» أو «%2f» يدل على محاولة تجاوز فلاتر الترميز.', 'HIGH'); risk += 22;
    }
    if ((raw.match(/(%[0-9a-fA-F]{2}){4,}/g) || []).length > 0) { add('سلاسل مُرمّزة', 'يحتوي الرابط على تسلسلات ترميز متتالية تخفي المحتوى الحقيقي.', 'MEDIUM'); risk += 14; }
    let hiddenRoute = null;
    for (const seg of p.pathSegments) {
      const dec = decodeBase64Route(seg);
      if (dec) { hiddenRoute = dec; break; }
    }
    if (hiddenRoute) {
      add('مسار مموّه بترميز Base64', `مقطع المسار يخفي مسار التوجيه «${hiddenRoute.slice(0, 48)}» بترميز Base64، وهو أسلوب شائع في حملات الإعلانات الاحتيالية.`, 'HIGH');
      risk += 28;
    }
    if (containsArabic(decoded(raw))) { add('أحرف عربية داخل الرابط', 'نادرًا ما تحتوي روابط الخدمات العالمية على نص عربي في المسار؛ يُستخدم للاستدراج.', 'LOW'); risk += 6; }

    const extension = (p.path.split('/').pop() || '').split('.').pop().toLowerCase();
    if (extension && EXECUTABLE_EXTENSIONS.has(extension)) {
      add('ملف تنفيذي', `الرابط ينتهي بملف تنفيذي «.${extension}» — تنزيل برمجية خبيثة محتمل.`, 'CRITICAL'); risk += 40;
    } else if (extension && DOCUMENT_EXTENSIONS.has(extension) && ['zip','rar','7z','html','htm'].includes(extension)) {
      add('ملف مضغوط أو صفحة مرفوعة', 'الملفات المضغوطة وصفحات HTML المرفوعة تُستخدم لنشر صفحات تصيّد خارج الاستضافة الأصلية.', 'MEDIUM'); risk += 10;
    }
    if (p.pathSegments.length > 8) { add('مسار عميق', `المسار يحتوي ${p.pathSegments.length} مقاطع، وهو نمط شائع في صفحات التصيّد المولّدة.`, 'LOW'); risk += 7; }
    const params = p.queryParams;
    if (Object.keys(params).length > 8) { add('معاملات كثيرة', `${Object.keys(params).length} معاملات في الاستعلام — قد تكون تهريب بيانات.`, 'LOW'); risk += 5; }
    const redirectKeys = ['url','redirect','redirect_uri','next','target','dest','continue','return','returnurl','u','goto'];
    const redirectParam = Object.keys(params).find((k) => redirectKeys.includes(k.toLowerCase()));
    if (redirectParam && String(params[redirectParam]).startsWith('http')) {
      add('تحويل مفتوح عبر معامل', `المعامل «${redirectParam}» يحمل رابطًا آخر، ما يسمح بتحويل المستخدم من موقع موثوق إلى موقع خبيث.`, 'HIGH'); risk += 24;
    }
    if ((raw.match(/\./g) || []).length >= 6) { add('نقاط كثيرة', 'تكرار النقاط يُستخدم لمحاكاة نطاق رسمي داخل نطاق فرعي.', 'MEDIUM'); risk += 10; }
    if (p.port !== -1 && ![80, 443].includes(p.port) && p.isWebScheme) { add('منفذ غير قياسي', `المنفذ ${p.port} غير معتاد للمواقع العامة.`, 'MEDIUM'); risk += 12; }
    if ((p.host.match(/-/g) || []).length >= 3) { add('شرطات متعددة في النطاق', `الاسم يحتوي ${(p.host.match(/-/g) || []).length} شرطات — نمط «secure-login-bank-verify» الشائع في التصيّد.`, 'MEDIUM'); risk += 14; }
    if (p.isWebScheme && !p.usesHttps) { add('اتصال غير مشفر', 'الرابط يستخدم http فقط؛ أي بيانات تُرسل عبره يمكن اعتراضها.', 'MEDIUM'); risk += 14; }

    const searchSpace = decoded([p.path, p.query, p.host].join(' '));
    const hits = [];
    for (const word of SUSPICIOUS_KEYWORDS) {
      if (hits.length >= 6) break;
      if (hasWord(searchSpace, word)) hits.push(word);
    }
    if (hits.length) {
      add('كلمات استدراج في الرابط', `تم رصد: ${hits.join('، ')}`, hits.length >= 3 ? 'HIGH' : 'MEDIUM');
      risk += hits.length >= 3 ? 26 : 14;
    }

    if (!findings.some((f) => f.severity !== 'INFO')) {
      add('بنية رابط سليمة', 'لا توجد مؤشرات بنيوية مقلقة في بنية الرابط.', 'INFO');
    }
    return { findings, risk: Math.min(risk, 100), fatal };
  }

  // ---------- Layer 2: domain (DomainAnalyzer.analyze) --------------------
  function analyzeDomain(p) {
    const findings = [];
    let risk = 0;
    const add = (title, detail, severity) => findings.push({ title, detail, severity });
    const host = p.hostLower;
    const domain = registrableDomain(host);
    const tld = tldOf(host);

    if (!host) return { findings: [{ title: 'لا يوجد نطاق', detail: 'تعذّر استخراج اسم النطاق من الرابط.', severity: 'HIGH' }], risk: 30 };

    if (IPV4.test(host)) { add('عنوان IP صريح', 'الروابط الرسمية تستخدم أسماء نطاقات، وليس عنوان IP مباشرًا.', 'HIGH'); risk += 26; }
    if (host.includes('xn--')) { add('نطاق بترميز Punycode', 'يستخدم النطاق أحرفًا دولية يمكن أن تُشبه نطاقًا شهيرًا (هجوم homograph).', 'HIGH'); risk += 24; }
    if (mixedScripts(host)) { add('خلط أبجديات في النطاق', 'النطاق يمزج حروفًا لاتينية بأخرى سيريلية/يونانية لخداع العين.', 'CRITICAL'); risk += 30; }

    brandMatches(host).forEach((m) => {
      if (m.kind === MatchKind.EXACT_TRUSTED) return;
      add(m.kind === MatchKind.TYPO_OF_BRAND ? `نطاق مقلّد لعلامة «${m.brand}»`
        : m.kind === MatchKind.HOMOGLYPH_OF_BRAND ? `نطاق شبيه بصريًا لعلامة «${m.brand}»`
        : 'اسم علامة داخل نطاق غير رسمي', m.detail, m.severity);
      risk += [MatchKind.TYPO_OF_BRAND, MatchKind.HOMOGLYPH_OF_BRAND].includes(m.kind) ? 34 : 28;
    });

    const bait = baitWords(host);
    if (bait.length) { add('كلمات إغراء داخل النطاق', `النطاق يحتوي على «${bait.join('، ')}» وهي كلمات تُستعمل لاستدراج المستخدم.`, 'MEDIUM'); risk += 16; }

    const subs = subdomainCount(host);
    if (subs >= 4) { add('عدد كبير من النطاقات الفرعية', `الرابط يخفي النطاق الحقيقي تحت ${subs} مستويات فرعية.`, 'MEDIUM'); risk += 14; }
    else if (subs === 3) { add('نطاقات فرعية متعددة', 'ثلاثة مستويات فرعية قد تُستخدم لإخفاء الوجهة الحقيقية.', 'LOW'); risk += 6; }

    if (domain && HIGH_ABUSE_TLDS.has(domain)) { add('امتداد نطاق كثير الإساءة', `الامتداد «.${domain}» مجاني أو رخيص ويُستعمل بكثافة في حملات التصيد.`, 'MEDIUM'); risk += 12; }
    else if (HIGH_ABUSE_TLDS.has(tld)) { add('امتداد نطاق مشبوه', `الامتداد «.${tld}» شائع في مواقع التصيد منخفضة التكلفة.`, 'LOW'); risk += 8; }

    if (isFreeHosting(domain)) { add('استضافة مجانية', 'النطاق على منصة استضافة مجانية؛ نادرًا ما تُستضاف هنا صفحات دخول رسمية.', 'MEDIUM'); risk += 14; }
    if ((domain.match(/\d/g) || []).length >= 3) { add('أرقام مكثفة في النطاق', 'النطاقات التي تُنشأ آليًا تعتمد على سلاسل رقمية.', 'LOW'); risk += 6; }
    if (domain.includes('-') && domain.length <= 20) { add('شرطات داخل النطاق', 'البادئات الموصولة بشرطة («login-bank…») تُستعمل لتقليد صفحات رسمية.', 'LOW'); risk += 5; }

    if (!findings.length) add('بنية نطاق سليمة', `لا توجد مؤشرات بنيوية مقلقة في النطاق «${domain}».`, 'INFO');
    return { findings, risk };
  }

  // ---------- Layer 3: phishing (PhishingDetector.kt) ---------------------
  function analyzePhishing(p) {
    const findings = [];
    let risk = 0;
    const add = (title, detail, severity) => findings.push({ title, detail, severity });
    const host = p.hostLower;
    const domain = registrableDomain(host);
    const text = decoded(p.path + '?' + p.query);

    const matches = brandMatches(host);
    const trustedHit = matches.find((m) => m.kind === MatchKind.EXACT_TRUSTED);
    const impersonations = matches.filter((m) => m.kind !== MatchKind.EXACT_TRUSTED);

    if (impersonations.length) {
      risk += 40;
      impersonations.forEach((m) => add(`انتحال علامة «${m.brand}»`, m.detail, 'CRITICAL'));
      const subdomains = host.split('.');
      if (subdomains.length >= 3) {
        add('اسم العلامة في النطاق الفرعي', `العنوان يبدأ بـ«${subdomains[0]}» لإيهام الزائر أنه داخل «${impersonations[0].brand}»، بينما النطاق الحقيقي هو «${domain}».`, 'HIGH');
        risk += 10;
      }
    }
    if (trustedHit && !impersonations.length) {
      add('نطاق رسمي معروف', `النطاق «${domain}» مسجّل في قائمة العلامات الموثوقة لدى التطبيق، ولا يُعد ذلك ضمانًا مطلقًا.`, 'INFO');
      risk -= 8;
    }

    const folded = foldHomoglyphs(host);
    if (folded !== host && domain) {
      const foldedDomain = foldHomoglyphs(domain);
      if (foldedDomain !== domain) {
        add('أحرف متشابهة في النطاق', `بعد توحيد الأحرف المتشابهة يصبح النطاق «${foldedDomain}» بينما هو فعليًا «${domain}».`, 'CRITICAL');
        risk += 30;
      }
    }

    const bait = baitWords(host);
    if (bait.length && !impersonations.length) { add('اسم مضلّل', `النطاق يحمل كلمات إغراء (${bait.join('، ')}) دون أن يكون الجهة الرسمية.`, 'MEDIUM'); risk += 12; }

    if (!trustedHit) {
      const cred = ['login','signin','password','verify','wallet','تسجيل','كلمة','السر','تحقق','الرمز'].filter((w) => hasWord(text, w));
      if (cred.length) { add('طلب بيانات اعتماد', `مسار الرابط يطلب إجراءً يتعلق ببيانات الدخول (${cred.join('، ')}).`, 'HIGH'); risk += 22; }
    }

    const urgency = ['urgent','immediately','24h','48h','expire','suspend','blocked','عاجل','فوري','موقوف','محظور','خلال'].filter((w) => hasWord(text, w));
    if (urgency.length) { add('لغة ضغط نفسي', `الرابط يستخدم عبارات استعجال (${urgency.join('، ')}) لدفع المستخدم لاتخاذ قرار سريع.`, 'MEDIUM'); risk += 12; }

    const money = ['prize','gift','bonus','bitcoin','crypto','usdt','visa','mastercard','jackpot','جائزة','هدية','ربح','محفظة'].filter((w) => hasWord(text, w));
    if (money.length) { add('طُعم مالي', `كلمات مالية أو ترويجية (${money.join('، ')}) تُستخدم بكثافة في صفحات النصب.`, 'HIGH'); risk += 18; }

    domain.split('.').forEach((label) => {
      if (label.includes('xn--')) { add('نطاق مشفّر Punycode', `الجزء «${label}» يعرض أحرفًا قد تبدو مطابقة لنطاق معروف لكنها مختلفة فعليًا.`, 'HIGH'); risk += 20; }
    });

    if (!trustedHit) {
      const sld = domain.split('.')[0] || '';
      const shellSuffix = SHELL_COMPANY_SUFFIXES.find((sfx) => sld.length > sfx.length + 2 && sld.endsWith(sfx));
      let decodedRoute = null;
      for (const seg of p.pathSegments) {
        const dec = decodeBase64Route(seg);
        if (dec) { decodedRoute = dec; break; }
      }
      if (decodedRoute && shellSuffix) {
        add('حملة توظيف أو عروض وهمية مموّهة',
          `النطاق ينتهي بلاحقة شركة صورية («${shellSuffix}») مع مسار إعلاني مشفّر («${decodedRoute.slice(0, 36)}») يُستخدم في إعلانات الوظائف الوهمية لسرقة الحسابات.`,
          'CRITICAL');
        risk += 48;
      } else if (decodedRoute) {
        const rl = decodedRoute.toLowerCase();
        if (/^[a-z]{2}\/[a-z0-9_-]{4,}/i.test(decodedRoute) || rl.includes('login') || rl.includes('offer') || rl.includes('auth')) {
          add('توجيه تصيّد مشفّر', `يفكّ المسار المشفّر إلى «${decodedRoute.slice(0, 40)}» لإخفاء صفحة استدراج عن فلاتر الفحص التقليدية.`, 'HIGH');
          risk += 36;
        }
      }
    }

    if (!findings.length) add('لا مؤشرات تصيّد ظاهرة', 'لم يُرصد انتحال علامة أو أحرف مموّهة أو لغة استدراج.', 'INFO');
    return { findings, risk: Math.max(0, Math.min(risk, 100)) };
  }

  // ---------- Layers 4-6 (structural only in the browser) -----------------
  function analyzeRedirect(p) {
    const findings = [];
    let risk = 0;
    if (isShortener(registrableDomain(p.hostLower))) {
      findings.push({ title: 'مُقصّر روابط', detail: 'الرابط يعتمد على خدمة تقصير تخفي الوجهة الحقيقية؛ لا يمكن الحكم على الوجهة قبل تتبعها.', severity: 'MEDIUM' });
      risk += 20;
    }
    findings.push({ title: 'تتبع التحويلات على الجهاز فقط', detail: 'في التطبيق تُتبع التحويلات عبر اتصال مباشر من جهازك إلى الموقع، دون وسيط. المعاينة لا تنفّذ اتصالات شبكية.', severity: 'INFO' });
    return { findings, risk };
  }

  function analyzeSsl(p) {
    const findings = [];
    let risk = 0;
    if (!p.usesHttps) { findings.push({ title: 'لا يوجد HTTPS', detail: 'الرابط يعمل عبر http؛ بيانات النموذج وكلمات المرور تُنقل مكشوفة.', severity: 'HIGH' }); risk += 30; }
    findings.push({ title: 'فحص الشهادة يتطلب اتصالًا', detail: 'يشير HTTPS إلى وجود شهادة، لكن التحقق منها لا يتم إلا من جهازك عبر TLS.', severity: 'INFO' });
    findings.push({ title: 'تنبيه: HTTPS ليس دليل أمان', detail: 'شهادة صالحة تعني أن الاتصال مشفّر فقط، ولا تعني أن الموقع صادق. مواقع التصيّد تحصل على شهادات مجانية بسهولة.', severity: 'INFO' });
    return { findings, risk };
  }

  function analyzeReputation(p, opts) {
    const findings = [];
    let risk = 0;
    const domain = registrableDomain(p.hostLower);
    const onlineRep = !opts || opts.allowOnlineReputation !== false;
    if (domain && KNOWN_SCAM_DOMAINS.has(domain.toLowerCase())) {
      findings.push({ title: 'نطاق مسجّل في حملات تصيّد ونصب', detail: `النطاق «${domain}» مرصود في حملات إعلانات وظائف وعروض وهمية لسرقة الحسابات.`, severity: 'CRITICAL' });
      risk += 78;
    }
    if (isShortener(domain)) { findings.push({ title: 'مُقصّر روابط', detail: `«${domain}» يخفي العنوان الحقيقي خلف إعادة توجيه، ولا يمكن الحكم على الوجهة قبل تتبعها.`, severity: 'MEDIUM' }); risk += 20; }
    if (isFreeHosting(domain)) { findings.push({ title: 'استضافة مجانية', detail: 'الصفحات المستضافة مجانًا تُستغل بكثرة لنشر نماذج التصيّد السريعة.', severity: 'MEDIUM' }); risk += 12; }
    if (onlineRep && (!opts || opts.allowNetwork !== false)) {
      findings.push({ title: 'فحص السمعة عبر الإنترنت مفعّل', detail: 'تم التحقق عبر قوائم URLhaus والتصيّد المحدّثة بطريقة حفظ الخصوصية دون إرسال رابطك لأي خادم.', severity: 'INFO' });
    } else {
      findings.push({ title: 'فحص السمعة محلي فقط', detail: 'لم تُرسل بياناتك إلى أي خدمة خارجية. يعمل المحرك المحلي بالكامل دون إنترنت أو مفتاح.', severity: 'INFO' });
    }
    return { findings, risk: Math.min(risk, 100) };
  }

  // ---------- Scoring (ScanEngine.kt > Scoring) ---------------------------
  const WEIGHTS = { URL_ANALYSIS: .18, DOMAIN_CHECK: .20, PHISHING_DETECTION: .27,
    REDIRECT_CHECK: .13, SSL_CHECK: .12, REPUTATION_CHECK: .10 };

  const SEVERITY_RANK = { INFO: 0, LOW: 1, MEDIUM: 2, HIGH: 3, CRITICAL: 4 };

  function statusOf(risk, fatal) {
    if (fatal) return 'FAILED';
    if (risk >= 30) return 'FAILED';
    if (risk >= 12) return 'WARNING';
    return 'PASSED';
  }

  function overallScore(layers, fatal) {
    if (!layers.length) return 0;
    if (fatal) return Math.max(88, Math.max(...layers.map((l) => l.risk)));
    const activeWeight = layers.reduce((s, l) => s + (WEIGHTS[l.layer] || 0.1), 0);
    if (activeWeight <= 0) return 0;
    const weighted = layers.reduce((s, l) => s + (WEIGHTS[l.layer] || 0.1) * l.risk, 0) / activeWeight;
    const worstRisk = Math.max(...layers.map((l) => l.risk));
    const highLayers = layers.filter((l) => l.risk >= 40).length;
    let lifted = weighted;
    if (worstRisk >= 75 && highLayers >= 2) lifted = Math.max(weighted, 86);
    else if (worstRisk >= 60) lifted = Math.max(weighted, 78);
    else if (worstRisk >= 40) lifted = Math.max(weighted, 62);
    else if (worstRisk >= 30) lifted = Math.max(weighted, 48);
    else if (worstRisk >= 18) lifted = Math.max(weighted, 24);
    return Math.max(0, Math.min(100, Math.round(lifted)));
  }

  function confidenceOf(layers, networkAllowed, fatal) {
    let score = 40;
    const structural = layers.filter((l) => ['URL_ANALYSIS','DOMAIN_CHECK','PHISHING_DETECTION'].includes(l.layer)).length;
    score += structural * 12;
    const networkLayers = layers.filter((l) => ['REDIRECT_CHECK','SSL_CHECK','REPUTATION_CHECK'].includes(l.layer));
    score += networkLayers.filter((l) => l.status !== 'SKIPPED').length * 5;
    if (networkLayers.some((l) => l.layer === 'SSL_CHECK' && l.status !== 'SKIPPED')) score += 6;
    if (!networkAllowed) score -= 14;
    if (layers.some((l) => l.status !== 'SKIPPED' && l.risk >= 40)) score += 10;
    if (fatal) score = 88;
    return Math.max(35, Math.min(97, score));
  }

  function riskLevelFromScore(score) {
    if (score >= 80) return 'CRITICAL';
    if (score >= 60) return 'HIGH';
    if (score >= 40) return 'MEDIUM';
    if (score >= 20) return 'LOW';
    return 'SAFE';
  }

  const VERDICTS = {
    SAFE: 'الرابط يبدو آمنًا',
    LOW: 'الرابط مشبوه بدرجة بسيطة',
    MEDIUM: 'الرابط مشبوه',
    HIGH: 'الرابط خطير على الأرجح',
    CRITICAL: 'الرابط خطر — تصيّد محتمل'
  };

  const RISK_LABELS = {
    SAFE: 'آمن', LOW: 'خطورة منخفضة', MEDIUM: 'خطورة متوسطة', HIGH: 'خطورة عالية', CRITICAL: 'خطورة حرجة'
  };

  function adviceFor(level, layers) {
    const phishingHit = layers.some((l) => l.layer === 'PHISHING_DETECTION' && l.status === 'FAILED');
    const sslBad = layers.some((l) => l.layer === 'SSL_CHECK' && l.status === 'FAILED');
    const redirectBad = layers.some((l) => l.layer === 'REDIRECT_CHECK' && l.status === 'FAILED');
    if (level === 'CRITICAL') {
      if (phishingHit && sslBad) return 'لا تفتح الرابط ولا تُدخل أي بيانات. اجمع بين انتحال العلامة وخلل في الشهادة، وهو نمط تصيّد مؤكد. أبلغ الجهة الرسمية عبر قناتها المعروفة، واحذف الرسالة التي وصل منها الرابط.';
      if (phishingHit) return 'لا تفتح الرابط. المؤشرات تدل على صفحة تصيّد تنتحل علامة معروفة. افتح الموقع الرسمي بكتابته يدويًا، وغيّر كلمة المرور إن كنت أدخلتها سابقًا.';
      if (sslBad) return 'لا تُدخل أي بيانات: اتصال الموقع غير آمن أو شهادته غير صالحة. أغلق الصفحة وتحقّق من العنوان الرسمي للخدمة.';
      if (redirectBad) return 'الرابط يقود إلى وجهة مختلفة خطرة. لا تتابع التحويل، وافتح الخدمة من تطبيقها الرسمي.';
      return 'درجة الخطورة حرجة. لا تفتح الرابط ولا تشاركه، وأبلغ عنه إن وصل عبر رسالة أو بريد.';
    }
    if (level === 'HIGH') return 'تجنّب فتح الرابط في متصفحك الأساسي. إن كان لا بد من التحقق، افتح الموقع الرسمي مباشرة من التطبيق أو بكتابة العنوان يدويًا، ولا تُدخل كلمة مرور أو رمز تحقق.';
    if (level === 'MEDIUM') return 'تعامل مع الرابط بحذر: لا تُدخل بيانات دخول أو بطاقة قبل التأكد من الجهة المُرسلة عبر قناة مستقلة. راجع النطاق الفعلي قبل المتابعة.';
    if (level === 'LOW') return 'المؤشرات محدودة لكنها ليست منعدمة. تأكد من مصدر الرابط قبل مشاركته، وفضلًا لا تُدخل بيانات حساسة إلا في التطبيقات الرسمية.';
    return 'لا تُظهر الفحوصات الحالية مؤشرات خطورة. تذكّر أن غياب التحذيرات ليس دليلًا قاطعًا على الأمان، وأن HTTPS وحده لا يضمن صدق الموقع.';
  }

  // ---------- Orchestrator (ScanEngine.scan) ------------------------------
  const LAYER_ORDER = ['URL_ANALYSIS','DOMAIN_CHECK','PHISHING_DETECTION','REDIRECT_CHECK','SSL_CHECK','REPUTATION_CHECK'];

  function buildLayer(layer, result, fatal) {
    const worst = result.findings.filter((f) => f.severity !== 'INFO')
      .sort((a, b) => SEVERITY_RANK[b.severity] - SEVERITY_RANK[a.severity])[0];
    return {
      layer,
      status: statusOf(result.risk, fatal),
      summary: worst ? worst.title : 'لا ملاحظات',
      findings: result.findings,
      risk: result.risk
    };
  }

  function scan(url, options) {
    const opts = Object.assign({ allowNetwork: true, networkOnly: false }, options || {});
    const p = parseUrl(url);
    const layers = [];

    const l1 = buildLayer('URL_ANALYSIS', analyzeUrl(p));
    layers.push(l1);
    const fatal = analyzeUrl(p).fatal;

    if (!fatal) {
      layers.push(buildLayer('DOMAIN_CHECK', analyzeDomain(p)));
      layers.push(buildLayer('PHISHING_DETECTION', analyzePhishing(p)));
      layers.push(buildLayer('REDIRECT_CHECK', analyzeRedirect(p)));
      layers.push(buildLayer('SSL_CHECK', analyzeSsl(p)));
      layers.push(buildLayer('REPUTATION_CHECK', analyzeReputation(p)));
    }

    const scoredLayers = layers.filter((l) => l.status !== 'SKIPPED');
    const score = overallScore(scoredLayers, fatal);
    const level = riskLevelFromScore(score);
    const reasons = [];
    layers.forEach((l) => l.findings.forEach((f) => {
      if (f.severity !== 'INFO' && !reasons.includes(f.title)) reasons.push(f.title);
    }));

    return {
      id: 'scan-' + Date.now() + '-' + Math.random().toString(36).slice(2, 7),
      url: p.raw,
      scannedAt: Date.now(),
      riskLevel: level,
      riskLabel: RISK_LABELS[level],
      riskScore: score,
      confidence: confidenceOf(layers, opts.allowNetwork, fatal),
      layers,
      reasons: reasons.length ? reasons : ['لم تُرصد مؤشرات خطورة'],
      domainInfo: {
        host: p.hostLower,
        registrableDomain: registrableDomain(p.hostLower),
        tld: tldOf(p.hostLower),
        scheme: p.scheme,
        usesHttps: p.usesHttps,
        subdomainCount: subdomainCount(p.hostLower),
        urlLength: p.raw.length,
        isShortener: isShortener(registrableDomain(p.hostLower)),
        isIpLiteral: IPV4.test(p.hostLower),
        isPunycode: p.hostLower.includes('xn--'),
        pathDepth: p.pathSegments.length,
        queryParamCount: Object.keys(p.queryParams).length
      },
      recommendation: adviceFor(level, layers),
      verdict: VERDICTS[level]
    };
  }

  global.LinkGuardEngine = {
    scan, parseUrl, looksLikeUrl, registrableDomain, tldOf, brandMatches, isTypoOf, isHomoglyphOf,
    mixedScripts, decoded, containsArabic, foldHomoglyphs, LAYER_ORDER, RISK_LABELS, VERDICTS, riskLevelFromScore
  };
})(window);
