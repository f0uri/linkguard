package com.f0uri.linkguard.engine

/**
 * Static knowledge used by the heuristics engine.
 * All lists are small and readable on purpose: a security verdict the user cannot
 * understand is a verdict the user cannot trust.
 */
object Heuristics {

    /** Public suffixes that take two labels (example.co.uk). */
    val TWO_LEVEL_SUFFIXES: Set<String> = setOf(
        "co.uk", "org.uk", "gov.uk", "ac.uk", "me.uk", "net.uk", "ltd.uk", "plc.uk",
        "com.au", "net.au", "org.au", "edu.au", "gov.au",
        "co.jp", "or.jp", "ne.jp", "ac.jp", "go.jp",
        "com.br", "net.br", "org.br", "gov.br",
        "co.za", "org.za", "gov.za",
        "com.tr", "gov.tr", "org.tr",
        "co.in", "net.in", "org.in", "gov.in",
        "com.sa", "gov.sa", "org.sa", "net.sa",
        "com.eg", "gov.eg", "org.eg",
        "co.ae", "gov.ae", "ac.ae",
        "com.ma", "gov.ma", "org.ma", "net.ma",
        "co.kr", "or.kr", "go.kr",
        "com.mx", "org.mx", "gob.mx",
        "com.sg", "gov.sg", "edu.sg",
        "com.hk", "gov.hk", "org.hk",
        "co.nz", "govt.nz", "org.nz",
        "com.pk", "gov.pk", "org.pk",
        "co.id", "go.id", "or.id",
        "com.my", "gov.my", "org.my",
        "com.ng", "gov.ng", "org.ng",
        "com.ua", "gov.ua", "org.ua",
    )

    /** Brands commonly impersonated in the region + globally. */
    val BRANDS: List<String> = listOf(
        "google", "gmail", "youtube", "facebook", "instagram", "whatsapp", "telegram",
        "apple", "icloud", "microsoft", "outlook", "office365", "onedrive", "windows",
        "amazon", "netflix", "paypal", "binance", "coinbase", "metamask", "blockchain",
        "stripe", "visa", "mastercard", "bankofamerica", "wellsfargo", "chase", "hsbc",
        "attijariwafa", "attijari", "banquepopulaire", "bmce", "bankofafrica", "cih",
        "poste", "wafacash", "inwi", "orange", "maroctelecom", "iam",
        "dhl", "fedex", "aramex", "emiratespost", "laposte",
        "steam", "discord", "twitter", "linkedin", "tiktok", "snapchat",
        "dhlparcel", "shein", "aliexpress", "alibaba", "booking",
        "gov", "impots", "taxes", "douane", "cnss", "cnie",
    )

    /**
     * Arabic + Latin lure vocabulary. Phishing pages aimed at Arabic speakers
     * lean on these words far more than on any technical trick.
     */
    val SUSPICIOUS_KEYWORDS: List<String> = listOf(
        // English
        "login", "log-in", "signin", "sign-in", "verify", "verification", "validate",
        "secure", "security", "update", "account", "accounts", "confirm", "confirmation",
        "password", "passwd", "credential", "wallet", "recovery", "recover", "unlock",
        "suspend", "suspended", "limited", "restricted", "blocked", "alert", "warning",
        "billing", "invoice", "payment", "pay", "refund", "free", "bonus", "prize",
        "winner", "gift", "claim", "reward", "giveaway", "lottery", "cash", "crypto",
        "support", "helpdesk", "customs", "delivery", "parcel", "shipping", "tracking",
        "reset", "expired", "expire", "urgent", "immediately", "click", "webscr",
        // Arabic (transliterated keywords are matched after normalisation)
        "تحديث", "تأكيد", "تاكيد", "تحقق", "التحقق", "تسجيل", "الدخول", "دخول",
        "حساب", "حسابك", "الحساب", "كلمة", "كلمه", "السر", "المرور", "بطاقة",
        "بطاقتك", "البنك", "بنكي", "رصيد", "دفع", "الدفع", "فواتير", "فاتورة",
        "شحن", "جوائز", "جائزة", "هدية", "مجاني", "مجانا", "اربح", "ربح",
        "عاجل", "فوري", "تسليم", "الشحنة", "الشحنه", "طرد", "تتبع", "الغاء",
        "إلغاء", "موقوف", "محظور", "انتهت", "صلاحية", "استرداد", "مكافأة",
        "محفظة", "عملات", "استثمار", "ارباح", "الجمارك", "الضرائب", "هوية",
        "هويتك", "الهوية", "الرمز", "رمز", "رمزك", "رسوم", "غرامة",
    )

    /** Words that should never appear in front of a real brand. */
    val BAIT_PREFIXES: List<String> = listOf(
        "secure", "login", "signin", "account", "verify", "update", "confirm",
        "billing", "support", "help", "service", "auth", "webscr", "customer",
        "alert", "my", "app", "online", "portal", "mail",
    )

    /** Shell commands, editor files and the like that are never a real destination. */
    val EXECUTABLE_EXTENSIONS: Set<String> = setOf(
        "exe", "apk", "bat", "cmd", "msi", "scr", "vbs", "jar", "sh", "ps1", "dmg",
        "pkg", "deb", "iso", "hta", "jse", "wsf", "lnk", "reg",
    )

    /** Documents that get abused as lures ("invoice.pdf.exe" style attacks). */
    val DOCUMENT_EXTENSIONS: Set<String> = setOf(
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "rtf", "zip", "rar", "7z",
        "html", "htm", "php", "asp", "aspx", "jhtml", "xhtml",
    )

    /** URL shorteners hide the real destination until the server redirects. */
    val URL_SHORTENERS: Set<String> = setOf(
        "bit.ly", "bitly.com", "tinyurl.com", "t.co", "goo.gl", "ow.ly", "is.gd",
        "buff.ly", "adf.ly", "shorte.st", "cutt.ly", "rb.gy", "shorturl.at",
        "tiny.cc", "lnkd.in", "rebrand.ly", "s.id", "t.ly", "v.gd",
        "clck.ru", "surl.li", "short.link", "bl.ink", "x.co", "qr.ae",
    )

    /** Corporate shell suffixes routinely registered in bulk for ad-phishing campaigns. */
    val SHELL_COMPANY_SUFFIXES: List<String> = listOf(
        "limited", "ltd", "holdings", "ventures", "global", "consulting",
        "solutions", "enterprise", "enterprises", "logistics", "group",
    )

    /** Confirmed ad-phishing & fake-offer campaign domains. */
    val KNOWN_SCAM_DOMAINS: Set<String> = setOf(
        "khtiomlimited.net",
    )

    /** Free hosts: fine to publish a page, bad to receive credentials. */
    val FREE_HOSTING_SUFFIXES: List<String> = listOf(
        "000webhostapp.com", "weebly.com", "wixsite.com", "blogspot.com",
        "github.io", "gitlab.io", "netlify.app", "vercel.app", "pages.dev",
        "web.app", "firebaseapp.com", "herokuapp.com", "glitch.me", "repl.co",
        "replit.app", "ngrok.io", "ngrok-free.app", "trycloudflare.com",
        "duckdns.org", "no-ip.org", "hopto.org", "ddns.net", "zapto.org",
        "serveo.net", "localtunnel.me", "sytes.net", "3322.org",
        "r2.dev", "run.app", "onrender.com", "surge.sh", "vercel.sh",
    )

    /** Terms that turn a path into a payload rather than a page. */
    val DANGEROUS_PROTOCOLS: Set<String> = setOf(
        "javascript", "data", "vbscript", "file", "about", "blob", "intent", "jar",
        "content", "chrome", "chrome-extension", "resource",
    )

    /** Characters a real registrar will not put in a domain label. */
    val HOSTILE_PATH_CHARS: Set<Char> = setOf('<', '>', '"', '\'', '`', '\\', '{', '}', '|', '^')

    /** Very common Top Level Domains used for cheap throw-away phishing sites. */
    val HIGH_ABUSE_TLDS: Set<String> = setOf(
        "tk", "ml", "ga", "cf", "gq", "xyz", "top", "cyou", "icu", "rest", "click",
        "link", "work", "loan", "buzz", "monster", "quest", "sbs", "surf", "bar",
        "casa", "fit", "cam", "biz", "info", "su", "cc", "ws", "pw", "am", "cm",
    )

    /** One-character typos produced by hand-rolling a domain. */
    val TYPO_MAP: Map<Char, List<Char>> = mapOf(
        'a' to listOf('s', 'q', 'z'),
        'b' to listOf('v', 'n'),
        'c' to listOf('x', 'v'),
        'd' to listOf('s', 'f'),
        'e' to listOf('w', 'r'),
        'g' to listOf('f', 'h'),
        'i' to listOf('o', 'u', 'l'),
        'l' to listOf('i', 'k', '1'),
        'm' to listOf('n'),
        'n' to listOf('m', 'b'),
        'o' to listOf('i', 'p', '0'),
        'p' to listOf('o'),
        'r' to listOf('e', 't'),
        's' to listOf('a', 'd', '5'),
        't' to listOf('r', 'y'),
        'u' to listOf('i', 'y', 'v'),
        'v' to listOf('u', 'b'),
        'w' to listOf('q', 'e'),
        'y' to listOf('t', 'u'),
        '0' to listOf('o'),
        '1' to listOf('l', 'i'),
        '5' to listOf('s'),
    )

    /**
     * Homoglyph / look-alike characters used to clone a domain.
     * Cyrillic and Greek letters that render almost identically to Latin ones.
     */
    val HOMOGLYPHS: Map<Char, Char> = mapOf(
        // Cyrillic -> Latin
        'а' to 'a', 'е' to 'e', 'о' to 'o', 'р' to 'p', 'с' to 'c', 'у' to 'y',
        'х' to 'x', 'і' to 'i', 'ї' to 'i', 'ј' to 'j', 'ѕ' to 's', 'һ' to 'h',
        'ԁ' to 'd', 'ӏ' to 'l', 'ԛ' to 'q', 'ԝ' to 'w', 'ɡ' to 'g', 'ѵ' to 'v',
        'п' to 'n', 'т' to 't', 'м' to 'm', 'к' to 'k', 'в' to 'b',
        // Greek -> Latin
        'α' to 'a', 'β' to 'b', 'ε' to 'e', 'ι' to 'i', 'κ' to 'k', 'ν' to 'v',
        'ο' to 'o', 'ρ' to 'p', 'τ' to 't', 'υ' to 'u', 'χ' to 'x', 'γ' to 'y',
        'ζ' to 'z', 'η' to 'n', 'μ' to 'u',
        // Look-alike punctuation
        'ⅼ' to 'l', 'Ⅰ' to 'l', 'ǀ' to 'l', 'Ι' to 'l', 'ı' to 'i',
        '0' to 'o', '1' to 'l', '3' to 'e', '5' to 's', '4' to 'a', '7' to 't',
        'ä' to 'a', 'ë' to 'e', 'ï' to 'i', 'ö' to 'o', 'ü' to 'u', 'ñ' to 'n',
    )

    /** Trusted registrable domains: used to detect "brand inside a foreign domain". */
    val TRUSTED_DOMAINS: Map<String, Set<String>> = mapOf(
        "google" to setOf("google.com", "google.co.ma", "google.co.uk", "google.com.sa", "google.ae", "google.de", "google.fr"),
        "gmail" to setOf("google.com", "gmail.com"),
        "youtube" to setOf("youtube.com", "youtu.be"),
        "facebook" to setOf("facebook.com", "fb.com"),
        "instagram" to setOf("instagram.com"),
        "whatsapp" to setOf("whatsapp.com", "wa.me"),
        "telegram" to setOf("telegram.org", "t.me"),
        "apple" to setOf("apple.com", "icloud.com"),
        "icloud" to setOf("icloud.com", "apple.com"),
        "microsoft" to setOf("microsoft.com", "live.com", "office.com", "office365.com", "microsoftonline.com", "outlook.com"),
        "outlook" to setOf("outlook.com", "microsoft.com", "office.com", "live.com"),
        "amazon" to setOf("amazon.com", "amazon.ae", "amazon.sa", "amazon.fr", "amazon.de", "amazon.co.uk"),
        "netflix" to setOf("netflix.com"),
        "paypal" to setOf("paypal.com", "paypal.me"),
        "dhl" to setOf("dhl.com", "dhlparcel.com", "dhl.de"),
        "fedex" to setOf("fedex.com"),
        "aramex" to setOf("aramex.com"),
        "steam" to setOf("steampowered.com", "steamcommunity.com"),
        "binance" to setOf("binance.com"),
        "coinbase" to setOf("coinbase.com"),
        "metamask" to setOf("metamask.io"),
        "attijariwafa" to setOf("attijariwafabank.com", "attijariwafa.com"),
        "cih" to setOf("cihbank.ma", "cih.ma"),
        "inwi" to setOf("inwi.ma", "inwi.com"),
        "orange" to setOf("orange.ma", "orange.com"),
        "maroctelecom" to setOf("maroctelecom.ma", "iam.ma"),
        "booking" to setOf("booking.com"),
    )
}
