package com.f0uri.linkguard.engine

import com.f0uri.linkguard.engine.model.Finding
import com.f0uri.linkguard.engine.model.Severity

/** Layer 1 — structural analysis of the URL string itself. */
object UrlAnalyzer {

    data class Result(val findings: List<Finding>, val risk: Int, val fatal: Boolean = false)

    fun analyze(parsed: ParsedUrl): Result {
        val findings = mutableListOf<Finding>()
        var risk = 0
        var fatal = false
        val raw = parsed.raw

        if (raw.isBlank()) {
            return Result(listOf(Finding("رابط فارغ", "لم يتم إدخال أي رابط.", Severity.HIGH)), 40, true)
        }

        if (raw.length > 2000) {
            findings += Finding(
                "رابط طويل جدًا",
                "طول الرابط ${raw.length} حرفًا؛ الروابط الطويلة تُستخدم لإخفاء الوجهة الحقيقية.",
                Severity.HIGH,
            )
            risk += 26
        } else if (raw.length > 120) {
            findings += Finding(
                "رابط أطول من المعتاد",
                "طول الرابط ${raw.length} حرفًا، وهو أكثر من المعتاد للروابط التجارية.",
                Severity.LOW,
            )
            risk += 8
        }

        if (parsed.scheme.isNotEmpty() && parsed.scheme in Heuristics.DANGEROUS_PROTOCOLS) {
            findings += Finding(
                "بروتوكول خطير",
                "البروتوكول «${parsed.scheme}:» يمكن أن ينفّذ شيفرة داخل المتصفح أو على الجهاز.",
                Severity.CRITICAL,
            )
            risk += 45
            fatal = true
        }

        if (!parsed.isWebScheme && parsed.scheme.isNotEmpty() && parsed.scheme !in Heuristics.DANGEROUS_PROTOCOLS) {
            findings += Finding(
                "بروتوكول غير ويب",
                "البروتوكول «${parsed.scheme}:» ليس بروتوكول تصفح معتادًا.",
                Severity.MEDIUM,
            )
            risk += 12
        }

        if (parsed.scheme.isEmpty()) {
            findings += Finding(
                "لا يوجد بروتوكول",
                "أُضيف https افتراضيًا للفحص؛ الرابط الأصلي لم يحدد البروتوكول.",
                Severity.INFO,
            )
        }

        if (parsed.userInfo != null) {
            val userInfo = parsed.userInfo
            findings += Finding(
                "معلومات مستخدم مضمّنة في الرابط",
                "الرابط يضم «$userInfo@» قبل النطاق، وهي طريقة كلاسيكية لإخفاء النطاق الحقيقي.",
                Severity.HIGH,
            )
            risk += 28
        }

        val atCount = raw.count { it == '@' }
        if (atCount > 1) {
            findings += Finding(
                "علامات @ متعددة",
                "تكرار «@» مؤشر على محاولة تمويه الوجهة.",
                Severity.HIGH,
            )
            risk += 16
        }

        if (raw.contains('\\')) {
            findings += Finding(
                "شرطة خلفية",
                "المتصفحات تتعامل مع «\\» بشكل متباين، ما يسمح بخداع تحليل الرابط.",
                Severity.HIGH,
            )
            risk += 18
        }

        if (raw.any { it in Heuristics.HOSTILE_PATH_CHARS }) {
            findings += Finding(
                "رموز غير معتادة",
                "الرابط يحتوي رموزًا تُستخدم في هجمات الحقن.",
                Severity.MEDIUM,
            )
            risk += 12
        }

        if (parsed.normalized.contains("%25") || parsed.normalized.contains("%2f") || parsed.normalized.contains("%2e%2e")) {
            findings += Finding(
                "ترميز مزدوج مشبوه",
                "وجود «%25» أو «%2f» يدل على محاولة تجاوز فلاتر الترميز.",
                Severity.HIGH,
            )
            risk += 22
        }

        val encodedRuns = Regex("(%[0-9a-fA-F]{2}){4,}").findAll(raw).count()
        if (encodedRuns > 0) {
            findings += Finding(
                "سلاسل مُرمّزة",
                "يحتوي الرابط على تسلسلات ترميز متتالية تخفي المحتوى الحقيقي.",
                Severity.MEDIUM,
            )
            risk += 14
        }

        val decodedB64Route = parsed.pathSegments.firstNotNullOfOrNull { seg ->
            TextNorm.decodeBase64Route(seg)?.let { seg to it }
        }
        if (decodedB64Route != null) {
            val (_, hiddenRoute) = decodedB64Route
            findings += Finding(
                "مسار مموّه بترميز Base64",
                "مقطع المسار يخفي مسار التوجيه «${hiddenRoute.take(48)}» بترميز Base64، وهو أسلوب شائع في حملات الإعلانات الاحتيالية.",
                Severity.HIGH,
            )
            risk += 28
        }

        val decodedUrl = TextNorm.decoded(raw)
        if (TextNorm.containsArabic(decodedUrl)) {
            findings += Finding(
                "أحرف عربية داخل الرابط",
                "نادرًا ما تحتوي روابط الخدمات العالمية على نص عربي في المسار؛ يُستخدم للاستدراج.",
                Severity.LOW,
            )
            risk += 6
        }

        val extension = parsed.path.substringAfterLast('/', "").substringAfterLast('.', "").lowercase()
        if (extension.isNotEmpty() && extension in Heuristics.EXECUTABLE_EXTENSIONS) {
            findings += Finding(
                "ملف تنفيذي",
                "الرابط ينتهي بملف تنفيذي «.$extension» — تنزيل برمجية خبيثة محتمل.",
                Severity.CRITICAL,
            )
            risk += 40
        } else if (extension.isNotEmpty() && extension in Heuristics.DOCUMENT_EXTENSIONS && extension in setOf("zip", "rar", "7z", "html", "htm")) {
            findings += Finding(
                "ملف مضغوط أو صفحة مرفوعة",
                "الملفات المضغوطة وصفحات HTML المرفوعة تُستخدم لنشر صفحات تصيّد خارج الاستضافة الأصلية.",
                Severity.MEDIUM,
            )
            risk += 10
        }

        if (parsed.pathSegments.size > 8) {
            findings += Finding(
                "مسار عميق",
                "المسار يحتوي ${parsed.pathSegments.size} مقاطع، وهو نمط شائع في صفحات التصيّد المولّدة.",
                Severity.LOW,
            )
            risk += 7
        }

        if (parsed.queryParams.size > 8) {
            findings += Finding(
                "معاملات كثيرة",
                "${parsed.queryParams.size} معاملات في الاستعلام — قد تكون تهريب بيانات.",
                Severity.LOW,
            )
            risk += 5
        }

        val redirectParam = parsed.queryParams.keys.firstOrNull {
            it.lowercase() in setOf("url", "redirect", "redirect_uri", "next", "target", "dest", "continue", "return", "returnurl", "u", "goto")
        }
        if (redirectParam != null && parsed.queryParams[redirectParam]?.startsWith("http") == true) {
            findings += Finding(
                "تحويل مفتوح عبر معامل",
                "المعامل «$redirectParam» يحمل رابطًا آخر، ما يسمح بتحويل المستخدم من موقع موثوق إلى موقع خبيث.",
                Severity.HIGH,
            )
            risk += 24
        }

        if (raw.count { it == '.' } >= 6) {
            findings += Finding(
                "نقاط كثيرة",
                "تكرار النقاط يُستخدم لمحاكاة نطاق رسمي داخل نطاق فرعي.",
                Severity.MEDIUM,
            )
            risk += 10
        }

        if (parsed.port != -1 && parsed.port !in setOf(80, 443) && parsed.isWebScheme) {
            findings += Finding(
                "منفذ غير قياسي",
                "المنفذ ${parsed.port} غير معتاد للمواقع العامة.",
                Severity.MEDIUM,
            )
            risk += 12
        }

        val hyphensInHost = parsed.host.count { it == '-' }
        if (hyphensInHost >= 3) {
            findings += Finding(
                "شرطات متعددة في النطاق",
                "الاسم يحتوي $hyphensInHost شرطات — نمط «secure-login-bank-verify» الشائع في التصيّد.",
                Severity.MEDIUM,
            )
            risk += 14
        }

        if (parsed.isWebScheme && !parsed.usesHttps) {
            findings += Finding(
                "اتصال غير مشفر",
                "الرابط يستخدم http فقط؛ أي بيانات تُرسل عبره يمكن اعتراضها.",
                Severity.MEDIUM,
            )
            risk += 14
        }

        val suspiciousWords = mutableListOf<String>()
        val searchSpace = listOf(parsed.path, parsed.query, parsed.host).joinToString(" ")
        val decodedSearch = TextNorm.decoded(searchSpace)
        for (word in Heuristics.SUSPICIOUS_KEYWORDS) {
            if (suspiciousWords.size >= 6) break
            if (TextNorm.hasWord(decodedSearch, word)) suspiciousWords += word
        }
        if (suspiciousWords.isNotEmpty()) {
            val severity = if (suspiciousWords.size >= 3) Severity.HIGH else Severity.MEDIUM
            findings += Finding(
                "كلمات استدراج في الرابط",
                "تم رصد: ${suspiciousWords.joinToString("، ")}",
                severity,
            )
            risk += if (suspiciousWords.size >= 3) 26 else 14
        }

        if (findings.none { it.severity != Severity.INFO }) {
            findings += Finding(
                "بنية رابط سليمة",
                "لا توجد مؤشرات بنيوية مقلقة في بنية الرابط.",
                Severity.INFO,
            )
        }

        return Result(findings, risk.coerceAtMost(100), fatal)
    }
}
