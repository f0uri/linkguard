package com.f0uri.linkguard.engine

import com.f0uri.linkguard.engine.model.Finding
import com.f0uri.linkguard.engine.model.Severity

/** Layer 3 — brand impersonation, look-alike letters and social-engineering language. */
object PhishingDetector {

    data class Result(val findings: List<Finding>, val risk: Int)

    fun analyze(parsed: ParsedUrl): Result {
        val findings = mutableListOf<Finding>()
        var risk = 0
        val host = parsed.hostLower
        val domain = DomainAnalyzer.registrableDomain(host)
        val decoded = TextNorm.decoded("${parsed.path}?${parsed.query}")

        val brands = DomainAnalyzer.brandMatches(host)
        val trustedHit = brands.firstOrNull { it.kind == DomainAnalyzer.MatchKind.EXACT_TRUSTED }
        val impersonations = brands.filter { it.kind != DomainAnalyzer.MatchKind.EXACT_TRUSTED }

        if (impersonations.isNotEmpty()) {
            risk += 40
            for (match in impersonations) {
                findings += Finding(
                    title = "انتحال علامة «${match.brand}»",
                    detail = match.detail,
                    severity = Severity.CRITICAL,
                )
            }
            val subdomains = parsed.hostLower.split('.')
            if (subdomains.size >= 3) {
                findings += Finding(
                    "اسم العلامة في النطاق الفرعي",
                    "العنوان يبدأ بـ«${subdomains.first()}» لإيهام الزائر أنه داخل «${matchBrandName(impersonations)}»، بينما النطاق الحقيقي هو «$domain».",
                    Severity.HIGH,
                )
                risk += 10
            }
        }

        if (trustedHit != null && impersonations.isEmpty()) {
            findings += Finding(
                "نطاق رسمي معروف",
                "النطاق «$domain» مسجّل في قائمة العلامات الموثوقة لدى التطبيق، ولا يُعد ذلك ضمانًا مطلقًا.",
                Severity.INFO,
            )
            risk -= 8
        }

        // Look-alike letters anywhere in the host: fold and compare with the punycode-less form.
        val folded = TextNorm.foldHomoglyphs(host)
        if (folded != host && domain.isNotEmpty()) {
            val foldedDomain = TextNorm.foldHomoglyphs(domain)
            if (foldedDomain != domain) {
                findings += Finding(
                    "أحرف متشابهة في النطاق",
                    "بعد توحيد الأحرف المتشابهة يصبح النطاق «$foldedDomain» بينما هو فعليًا «$domain».",
                    Severity.CRITICAL,
                )
                risk += 30
            }
        }

        val bait = DomainAnalyzer.baitWords(host)
        if (bait.isNotEmpty() && impersonations.isEmpty()) {
            findings += Finding(
                "اسم مضلّل",
                "النطاق يحمل كلمات إغراء (${bait.joinToString("، ")}) دون أن يكون الجهة الرسمية.",
                Severity.MEDIUM,
            )
            risk += 12
        }

        if (trustedHit == null) {
            val credentialWords = listOf("login", "signin", "password", "verify", "wallet", "تسجيل", "كلمة", "السر", "تحقق", "الرمز")
            val hits = credentialWords.filter { TextNorm.hasWord(decoded, it) }
            if (hits.isNotEmpty()) {
                findings += Finding(
                    "طلب بيانات اعتماد",
                    "مسار الرابط يطلب إجراءً يتعلق ببيانات الدخول (${hits.joinToString("، ")}).",
                    Severity.HIGH,
                )
                risk += 22
            }
        }

        val urgency = listOf("urgent", "immediately", "24h", "48h", "expire", "suspend", "blocked", "عاجل", "فوري", "موقوف", "محظور", "خلال")
        val urgencyHits = urgency.filter { TextNorm.hasWord(decoded, it) }
        if (urgencyHits.isNotEmpty()) {
            findings += Finding(
                "لغة ضغط نفسي",
                "الرابط يستخدم عبارات استعجال (${urgencyHits.joinToString("، ")}) لدفع المستخدم لاتخاذ قرار سريع.",
                Severity.MEDIUM,
            )
            risk += 12
        }

        val money = listOf("prize", "gift", "bonus", "bitcoin", "crypto", "usdt", "visa", "mastercard", "jackpot", "جائزة", "هدية", "ربح", "محفظة")
        val moneyHits = money.filter { TextNorm.hasWord(decoded, it) }
        if (moneyHits.isNotEmpty()) {
            findings += Finding(
                "طُعم مالي",
                "كلمات مالية أو ترويجية (${moneyHits.joinToString("، ")}) تُستخدم بكثافة في صفحات النصب.",
                Severity.HIGH,
            )
            risk += 18
        }

        // Mixed-script brand clone inside the registrable domain.
        for (label in domain.split('.')) {
            if (label.contains("xn--")) {
                findings += Finding(
                    "نطاق مشفّر Punycode",
                    "الجزء «$label» يعرض أحرفًا قد تبدو مطابقة لنطاق معروف لكنها مختلفة فعليًا.",
                    Severity.HIGH,
                )
                risk += 20
            }
        }

        if (trustedHit == null) {
            val sld = domain.substringBefore('.')
            val shellSuffix = Heuristics.SHELL_COMPANY_SUFFIXES.firstOrNull { suffix ->
                sld.length > suffix.length + 2 && sld.endsWith(suffix)
            }
            val decodedRoute = parsed.pathSegments.firstNotNullOfOrNull { TextNorm.decodeBase64Route(it) }
            if (decodedRoute != null && shellSuffix != null) {
                findings += Finding(
                    "حملة توظيف أو عروض وهمية مموّهة",
                    "النطاق ينتهي بلاحقة شركة صورية («$shellSuffix») مع مسار إعلاني مشفّر («${decodedRoute.take(36)}») يُستخدم في إعلانات الوظائف الوهمية لسرقة الحسابات.",
                    Severity.CRITICAL,
                )
                risk += 48
            } else if (decodedRoute != null) {
                val routeLower = decodedRoute.lowercase()
                val localeRouted = Regex("^[a-z]{2}/[a-z0-9_-]{4,}", RegexOption.IGNORE_CASE).containsMatchIn(decodedRoute)
                if (localeRouted || routeLower.contains("login") || routeLower.contains("offer") || routeLower.contains("auth")) {
                    findings += Finding(
                        "توجيه تصيّد مشفّر",
                        "يفكّ المسار المشفّر إلى «${decodedRoute.take(40)}» لإخفاء صفحة استدراج عن فلاتر الفحص التقليدية.",
                        Severity.HIGH,
                    )
                    risk += 36
                }
            }
        }

        if (findings.isEmpty()) {
            findings += Finding(
                "لا مؤشرات تصيّد ظاهرة",
                "لم يُرصد انتحال علامة أو أحرف مموّهة أو لغة استدراج.",
                Severity.INFO,
            )
        }

        return Result(findings, risk.coerceIn(0, 100))
    }

    private fun matchBrandName(matches: List<DomainAnalyzer.BrandMatch>): String =
        matches.joinToString("، ") { it.brand }.take(60)
}
