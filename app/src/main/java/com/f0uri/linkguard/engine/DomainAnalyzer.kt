package com.f0uri.linkguard.engine

import com.f0uri.linkguard.engine.model.DomainInfo
import com.f0uri.linkguard.engine.model.Finding
import com.f0uri.linkguard.engine.model.Severity

/** Purely structural view of a host: registrable domain, brand proximity, decoys. */
object DomainAnalyzer {

    data class BrandMatch(
        val brand: String,
        val kind: MatchKind,
        val detail: String,
        val severity: Severity,
    )

    enum class MatchKind { EXACT_TRUSTED, CONTAINS_BRAND, TYPO_OF_BRAND, HOMOGLYPH_OF_BRAND, BAIT_PREFIXED }

    /** example.co.uk -> example.co.uk ; a.b.example.com -> example.com */
    fun registrableDomain(host: String): String {
        val clean = host.lowercase().trimEnd('.')
        if (clean.isEmpty()) return ""
        if (ParsedUrl.isIpv4(clean) || clean.contains(':')) return clean
        val labels = clean.split('.').filter { it.isNotEmpty() }
        if (labels.size <= 2) return labels.joinToString(".")
        val lastTwo = labels.takeLast(2).joinToString(".")
        return if (lastTwo in Heuristics.TWO_LEVEL_SUFFIXES) {
            labels.takeLast(3).joinToString(".")
        } else {
            lastTwo
        }
    }

    fun tld(host: String): String {
        val labels = host.lowercase().trimEnd('.').split('.').filter { it.isNotEmpty() }
        if (labels.size < 2) return ""
        val lastTwo = labels.takeLast(2).joinToString(".")
        return if (lastTwo in Heuristics.TWO_LEVEL_SUFFIXES) lastTwo else labels.last()
    }

    fun subdomainCount(host: String): Int {
        val labels = host.lowercase().split('.').filter { it.isNotEmpty() }
        val registrable = registrableDomain(host)
        if (registrable.isEmpty()) return 0
        val regLabels = registrable.split('.').size
        return (labels.size - regLabels).coerceAtLeast(0)
    }

    fun isShortener(domain: String): Boolean = domain.lowercase() in Heuristics.URL_SHORTENERS

    fun isFreeHosting(domain: String): Boolean {
        val d = domain.lowercase()
        return Heuristics.FREE_HOSTING_SUFFIXES.any { d == it || d.endsWith(".$it") }
    }

    /**
     * Finds brands that appear in the host, either on their real domain
     * or as a decoy on somebody else's domain.
     */
    fun brandMatches(host: String): List<BrandMatch> {
        val domain = registrableDomain(host)
        if (domain.isEmpty() || ParsedUrl.isIpv4(domain)) return emptyList()
        val matches = mutableListOf<BrandMatch>()
        val foldedDomain = TextNorm.foldHomoglyphs(domain.lowercase())
        val foldedLabels = foldedDomain.split('.').filter { it.isNotEmpty() }

        for ((brand, trusted) in Heuristics.TRUSTED_DOMAINS) {
            if (domain in trusted) {
                matches += BrandMatch(brand, MatchKind.EXACT_TRUSTED, domain, Severity.INFO)
                continue
            }
            // The domain is not the real one but renders identically once look-alikes are folded.
            if (foldedDomain in trusted) {
                matches += BrandMatch(
                    brand,
                    MatchKind.HOMOGLYPH_OF_BRAND,
                    "النطاق «$domain» يبدو كالنطاق الرسمي «${trusted.first()}» بعد توحيد الأحرف المتشابهة",
                    Severity.CRITICAL,
                )
                continue
            }
            for (label in foldedLabels) {
                val labelNoPunct = label.replace('-', ' ').replace('_', ' ').trim()
                if (labelNoPunct == brand || labelNoPunct.split(' ').contains(brand)) {
                    matches += BrandMatch(
                        brand,
                        MatchKind.CONTAINS_BRAND,
                        "النطاق «$domain» يحمل اسم «$brand» لكنه ليس النطاق الرسمي (${trusted.first()})",
                        Severity.CRITICAL,
                    )
                    break
                }
                if (labelNoPunct.replace(" ", "").contains(brand) && brand.length >= 4) {
                    matches += BrandMatch(
                        brand,
                        MatchKind.CONTAINS_BRAND,
                        "اسم «$brand» مدسوس داخل النطاق «$domain» (${trusted.first()})",
                        Severity.HIGH,
                    )
                    break
                }
                if (label in Heuristics.BAIT_PREFIXES && brand.length >= 4 && label !in trusted) {
                    // bait prefix alone is reported by URL layer; brand typo check below
                }
                if (brand.length >= 4 && isTypoOf(label, brand)) {
                    matches += BrandMatch(
                        brand,
                        MatchKind.TYPO_OF_BRAND,
                        "الاسم «$label» يشبه «$brand» بحرف واحد مغيّر — نطاق مقلّد محتمل",
                        Severity.CRITICAL,
                    )
                    break
                }
                if (brand.length >= 4 && isHomoglyphOf(label, brand)) {
                    matches += BrandMatch(
                        brand,
                        MatchKind.HOMOGLYPH_OF_BRAND,
                        "الاسم «$label» يستخدم أحرفًا شبيهة لتمثيل «$brand» (تصيّد بالحروف المتشابهة)",
                        Severity.CRITICAL,
                    )
                    break
                }
            }
        }
        return matches
    }

    /** One-edit-distance (insert/delete/substitute/transpose) between a label and a brand. */
    fun isTypoOf(label: String, brand: String): Boolean {
        if (label == brand) return false
        if (kotlin.math.abs(label.length - brand.length) > 1) return false
        if (label.length == brand.length) {
            var diffs = 0
            var swapped = false
            var i = 0
            while (i < label.length) {
                if (label[i] != brand[i]) {
                    val transposed = i + 1 < label.length &&
                        label[i] == brand[i + 1] && label[i + 1] == brand[i]
                    if (transposed) {
                        swapped = true
                        i += 2
                        continue
                    }
                    diffs++
                    if (diffs > 1) return false
                }
                i++
            }
            return diffs == 1 || swapped
        }
        // One insertion or one deletion: the shorter string must appear inside the longer.
        val (shorter, longer) = if (label.length < brand.length) label to brand else brand to label
        var i = 0
        var j = 0
        var skipped = false
        while (i < shorter.length && j < longer.length) {
            if (shorter[i] == longer[j]) {
                i++
                j++
                continue
            }
            if (skipped) return false
            skipped = true
            j++
        }
        return true
    }

    /**
     * Homoglyph check: the label renders like the brand but its code points are mixed
     * scripts (e.g. Latin + Cyrillic). This is the cheapest way to spot IDN spoofing
     * without decoding punycode.
     */
    fun isHomoglyphOf(label: String, brand: String): Boolean {
        val folded = TextNorm.foldHomoglyphs(label)
        if (folded == brand) return true
        if (folded == brand && label != brand) return true
        // Mixed scripts inside one label is already suspicious next to a brand-ish name.
        if (folded != brand) {
            val skel = folded.filter { it.isLetter() }
            val brandSkel = brand.filter { it.isLetter() }
            if (skel.length == brandSkel.length) {
                var same = 0
                for (i in skel.indices) if (skel[i] == brandSkel[i]) same++
                if (same >= skel.length - 1 && same > 2) return true
            }
        }
        return false
    }

    /** True when a label mixes Latin with Cyrillic/Greek characters. */
    fun mixedScripts(label: String): Boolean {
        var latin = 0
        var cyrGreek = 0
        for (ch in label) {
            when {
                ch in 'a'..'z' || ch in 'A'..'Z' -> latin++
                ch in '\u0400'..'\u04FF' -> cyrGreek++
                ch in '\u0370'..'\u03FF' -> cyrGreek++
            }
        }
        return latin > 0 && cyrGreek > 0
    }

    /** Decoy keywords packed into the host (login-paypal-secure.example.com). */
    fun baitWords(host: String): List<String> {
        val labels = registrableDomain(host).lowercase().split('.')
        val hits = mutableListOf<String>()
        for (label in labels) {
            val parts = label.split('-', '_').filter { it.isNotEmpty() }
            for (prefix in Heuristics.BAIT_PREFIXES) {
                if (parts.any { it == prefix }) hits += label
            }
        }
        return hits.distinct()
    }

    fun buildDomainInfo(parsed: ParsedUrl, schemeHint: String = ""): DomainInfo {
        val host = parsed.hostLower
        val domain = registrableDomain(host)
        return DomainInfo(
            host = host,
            registrableDomain = domain,
            tld = tld(host),
            scheme = parsed.scheme.ifEmpty { schemeHint },
            port = parsed.port,
            isIpLiteral = ParsedUrl.isIpv4(host) || host.startsWith("["),
            isPunycode = host.contains("xn--"),
            subdomainCount = subdomainCount(host),
            urlLength = parsed.raw.length,
            pathDepth = parsed.pathSegments.size,
            queryParamCount = parsed.queryParams.size,
            usesHttps = parsed.usesHttps,
            isShortener = isShortener(domain),
        )
    }

    /** Findings for the domain layer. */
    fun analyze(parsed: ParsedUrl): Pair<List<Finding>, Int> {
        val findings = mutableListOf<Finding>()
        var risk = 0
        val host = parsed.hostLower
        val domain = registrableDomain(host)
        val tldValue = tld(host)

        if (host.isBlank()) {
            return listOf(Finding("لا يوجد نطاق", "تعذّر استخراج اسم النطاق من الرابط.", Severity.HIGH)) to 30
        }

        if (ParsedUrl.isIpv4(host)) {
            findings += Finding(
                "عنوان IP صريح",
                "الروابط الرسمية تستخدم أسماء نطاقات، وليس عنوان IP مباشرًا.",
                Severity.HIGH,
            )
            risk += 26
        }

        if (host.contains("xn--")) {
            findings += Finding(
                "نطاق بترميز Punycode",
                "يستخدم النطاق أحرفًا دولية يمكن أن تُشبه نطاقًا شهيرًا (هجوم homograph).",
                Severity.HIGH,
            )
            risk += 24
        }

        if (DomainAnalyzer.mixedScripts(host)) {
            findings += Finding(
                "خلط أبجديات في النطاق",
                "النطاق يمزج حروفًا لاتينية بأخرى سيريلية/يونانية لخداع العين.",
                Severity.CRITICAL,
            )
            risk += 30
        }

        val brands = brandMatches(host)
        for (match in brands) {
            if (match.kind == MatchKind.EXACT_TRUSTED) continue
            findings += Finding(
                title = when (match.kind) {
                    MatchKind.TYPO_OF_BRAND -> "نطاق مقلّد لعلامة «${match.brand}»"
                    MatchKind.HOMOGLYPH_OF_BRAND -> "نطاق شبيه بصريًا لعلامة «${match.brand}»"
                    else -> "اسم علامة داخل نطاق غير رسمي"
                },
                detail = match.detail,
                severity = match.severity,
            )
            risk += when (match.kind) {
                MatchKind.TYPO_OF_BRAND, MatchKind.HOMOGLYPH_OF_BRAND -> 34
                MatchKind.CONTAINS_BRAND -> 28
                else -> 0
            }
        }

        val bait = baitWords(host)
        if (bait.isNotEmpty()) {
            findings += Finding(
                "كلمات إغراء داخل النطاق",
                "النطاق يحتوي على «${bait.joinToString("، ")}» وهي كلمات تُستعمل لاستدراج المستخدم.",
                Severity.MEDIUM,
            )
            risk += 16
        }

        val subs = subdomainCount(host)
        if (subs >= 4) {
            findings += Finding(
                "عدد كبير من النطاقات الفرعية",
                "الرابط يخفي النطاق الحقيقي تحت $subs مستويات فرعية.",
                Severity.MEDIUM,
            )
            risk += 14
        } else if (subs == 3) {
            findings += Finding(
                "نطاقات فرعية متعددة",
                "ثلاثة مستويات فرعية قد تُستخدم لإخفاء الوجهة الحقيقية.",
                Severity.LOW,
            )
            risk += 6
        }

        if (domain.isNotEmpty() && domain in Heuristics.HIGH_ABUSE_TLDS) {
            findings += Finding(
                "امتداد نطاق كثير الإساءة",
                "الامتداد «.$domain» مجاني أو رخيص ويُستعمل بكثافة في حملات التصيد.",
                Severity.MEDIUM,
            )
            risk += 12
        } else if (tldValue in Heuristics.HIGH_ABUSE_TLDS) {
            findings += Finding(
                "امتداد نطاق مشبوه",
                "الامتداد «.$tldValue» شائع في مواقع التصيد منخفضة التكلفة.",
                Severity.LOW,
            )
            risk += 8
        }

        if (DomainAnalyzer.isFreeHosting(domain)) {
            findings += Finding(
                "استضافة مجانية",
                "النطاق على منصة استضافة مجانية؛ نادرًا ما تُستضاف هنا صفحات دخول رسمية.",
                Severity.MEDIUM,
            )
            risk += 14
        }

        val digits = domain.count { it.isDigit() }
        if (digits >= 3) {
            findings += Finding(
                "أرقام مكثفة في النطاق",
                "النطاقات التي تُنشأ آليًا تعتمد على سلاسل رقمية.",
                Severity.LOW,
            )
            risk += 6
        }

        if (domain.contains('-') && domain.length <= 20) {
            findings += Finding(
                "شرطات داخل النطاق",
                "البادئات الموصولة بشرطة («login-bank…») تُستعمل لتقليد صفحات رسمية.",
                Severity.LOW,
            )
            risk += 5
        }

        if (host.startsWith("www.") && subdomainCount(host) > 0) {
            // no risk, but keeps the domain card readable
        }

        val clean = findings.isEmpty()
        if (clean) {
            findings += Finding(
                "بنية نطاق سليمة",
                "لا توجد مؤشرات بنيوية مقلقة في النطاق «$domain».",
                Severity.INFO,
            )
        }
        return findings to risk
    }
}
