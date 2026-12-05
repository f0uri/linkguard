package com.f0uri.linkguard.engine

import com.f0uri.linkguard.engine.model.Finding
import com.f0uri.linkguard.engine.model.Severity
import com.f0uri.linkguard.engine.net.CertificateInfo
import com.f0uri.linkguard.engine.net.HostProbe
import com.f0uri.linkguard.engine.net.RedirectTrace

/** Layer 4 — follows the redirect chain and reports where the link actually lands. */
object RedirectAnalyzer {

    data class Result(val findings: List<Finding>, val risk: Int, val finalUrl: String?)

    fun analyze(parsed: ParsedUrl, trace: RedirectTrace?): Result {
        val findings = mutableListOf<Finding>()
        var risk = 0

        if (trace == null) {
            return Result(
                listOf(
                    Finding(
                        "لم يتم تتبع التحويلات",
                        "تعذّر الاتصال بالخادم أو تم تعطيل الفحص الشبكي، فلم يُتحقق من سلسلة التحويلات.",
                        Severity.INFO,
                    ),
                ),
                0,
                null,
            )
        }

        if (!trace.reached) {
            val reason = trace.errorMessage ?: "لا استجابة"
            if (trace.hops.isEmpty()) {
                findings += Finding(
                    "الخادم لا يستجيب",
                    "لم يستجب النطاق للفحص ($reason). قد يكون معطلًا أو يحجب الفحص الآلي.",
                    Severity.LOW,
                )
                risk += 6
            } else {
                findings += Finding(
                    "توقف التتبع",
                    "توقّف تتبع التحويلات ($reason) بعد ${trace.hops.size} خطوة.",
                    Severity.LOW,
                )
                risk += 5
            }
        }

        val count = trace.redirectCount
        if (count >= 5) {
            findings += Finding(
                "سلسلة تحويلات طويلة",
                "الرابط يمر عبر $count تحويلات قبل الوصول إلى الوجهة النهائية.",
                Severity.HIGH,
            )
            risk += 26
        } else if (count >= 3) {
            findings += Finding(
                "تحويلات متعددة",
                "$count تحويلات متتابعة تُستخدم عادة لإخفاء الوجهة الأصلية.",
                Severity.MEDIUM,
            )
            risk += 16
        } else if (count in 1..2) {
            findings += Finding(
                "تحويل واحد أو اثنان",
                "الرابط يُحوّل إلى عنوان آخر؛ تحقّق من الوجهة النهائية أدناه.",
                Severity.INFO,
            )
        }

        if (trace.httpsToHttp) {
            findings += Finding(
                "تراجع من HTTPS إلى HTTP",
                "سلسلة التحويل تهبط من اتصال مشفّر إلى اتصال غير مشفّر.",
                Severity.HIGH,
            )
            risk += 28
        }

        val finalUrl = trace.finalUrl
        if (finalUrl != null) {
            val finalParsed = ParsedUrl.tryParse(finalUrl)
            if (finalParsed != null && finalParsed.hostLower.isNotEmpty()) {
                val originDomain = DomainAnalyzer.registrableDomain(parsed.hostLower)
                val finalDomain = DomainAnalyzer.registrableDomain(finalParsed.hostLower)
                if (originDomain.isNotEmpty() && finalDomain.isNotEmpty() && originDomain != finalDomain) {
                    val finalBrands = DomainAnalyzer.brandMatches(finalParsed.hostLower)
                        .filter { it.kind != DomainAnalyzer.MatchKind.EXACT_TRUSTED }
                    val severity = if (finalBrands.isNotEmpty()) Severity.CRITICAL else Severity.HIGH
                    findings += Finding(
                        "الوجهة النهائية في نطاق مختلف",
                        "ينتهي الرابط في «$finalDomain» بدلًا من «$originDomain»" +
                            if (finalBrands.isNotEmpty()) " ويحمل اسم «${finalBrands.first().brand}»." else ".",
                        severity,
                    )
                    risk += if (finalBrands.isNotEmpty()) 34 else 22
                }
                if (!finalParsed.usesHttps) {
                    findings += Finding(
                        "الوجهة النهائية بلا تشفير",
                        "الصفحة النهائية تُقدَّم عبر http غير مشفّر.",
                        Severity.MEDIUM,
                    )
                    risk += 12
                }
                if (finalParsed.path.contains("login") || finalParsed.path.contains("signin") ||
                    finalParsed.query.contains("token=") || finalParsed.query.contains("session")
                ) {
                    findings += Finding(
                        "الوجهة صفحة دخول",
                        "المسار النهائي «${finalParsed.path}» يقود إلى صفحة تسجيل دخول.",
                        Severity.MEDIUM,
                    )
                    risk += 10
                }
            }
        }

        if (parsed.pathSegments.isEmpty() && count == 0 && trace.reached) {
            findings += Finding(
                "لا تحويلات",
                "الرابط يستجيب مباشرة دون تحويلات، وهو سلوك طبيعي.",
                Severity.INFO,
            )
        }

        return Result(findings, risk.coerceAtMost(100), finalUrl)
    }
}

/** Layer 5 — certificate and transport security. */
object SslAnalyzer {

    data class Result(val findings: List<Finding>, val risk: Int, val certificate: CertificateInfo?)

    fun analyze(parsed: ParsedUrl, certificate: CertificateInfo?): Result {
        val findings = mutableListOf<Finding>()
        var risk = 0

        if (!parsed.usesHttps) {
            findings += Finding(
                "لا يوجد HTTPS",
                "الرابط يعمل عبر http؛ بيانات النموذج وكلمات المرور تُنقل مكشوفة.",
                Severity.HIGH,
            )
            risk += 30
        }

        if (certificate == null) {
            findings += Finding(
                "لم يُفحص شهادة الخادم",
                "لم يتم إجراء فحص TLS (لا اتصال أو الفحص الشبكي غير مفعّل). غياب التحذير ليس دليلًا على الأمان.",
                Severity.INFO,
            )
            return Result(findings, risk.coerceAtMost(100), null)
        }

        if (!certificate.handshakeOk) {
            findings += Finding(
                "شهادة TLS غير صالحة",
                certificate.errorMessage?.let { "فشل التحقق: $it" }
                    ?: "لم يتمكن التطبيق من التحقق من شهادة النطاق.",
                Severity.CRITICAL,
            )
            risk += 44
        } else {
            findings += Finding(
                "شهادة TLS صالحة",
                buildString {
                    append("صادرة عن «${certificate.issuer ?: "جهة غير معروفة"}»")
                    certificate.daysRemaining?.let { days ->
                        append(if (days >= 0) " وتنتهي بعد $days يومًا." else " وقد انتهت صلاحيتها منذ ${-days} يومًا.")
                    }
                },
                Severity.INFO,
            )
            certificate.daysRemaining?.let { days ->
                if (days in 0..14) {
                    findings += Finding(
                        "قرب انتهاء الشهادة",
                        "تنتهي شهادة النطاق بعد $days يومًا فقط.",
                        Severity.LOW,
                    )
                    risk += 6
                }
            }
            if (certificate.selfSignedSuspect) {
                findings += Finding(
                    "شهادة ذاتية التوقيع محتملة",
                    "الجهة المُصدرة لا تطابق نمط جهات الإصدار العامة.",
                    Severity.HIGH,
                )
                risk += 22
            }
        }

        if (certificate.protocol != null && (certificate.protocol == "TLSv1" || certificate.protocol == "TLSv1.1" || certificate.protocol == "SSLv3")) {
            findings += Finding(
                "إصدار TLS قديم",
                "الخادم يدعم «${certificate.protocol}» وهو إصدار غير آمن.",
                Severity.MEDIUM,
            )
            risk += 16
        }

        // Non-negotiable product stance.
        findings += Finding(
            "تنبيه: HTTPS ليس دليل أمان",
            "شهادة صالحة تعني أن الاتصال مشفّر فقط، ولا تعني أن الموقع صادق. مواقع التصيّد تحصل على شهادات مجانية بسهولة.",
            Severity.INFO,
        )

        return Result(findings, risk.coerceAtMost(100), certificate)
    }
}

/** Layer 6 — local + online reputation signals (privacy-preserving feeds/hash-prefix + opt-in full-URL). */
object ReputationAnalyzer {

    /** A pluggable online reputation source. Full URLs are never sent unless [allowFullUrl] is true. */
    interface ReputationSource {
        val name: String
        suspend fun lookup(url: String, allowFullUrl: Boolean = false): ReputationVerdict?
    }

    data class ReputationVerdict(
        val knownBad: Boolean,
        val score: Int,
        val note: String,
        val privacyPreserved: Boolean = true,
    )

    data class Result(
        val findings: List<Finding>,
        val risk: Int,
        val externalUsed: Boolean,
    )

    fun analyze(
        parsed: ParsedUrl,
        probe: HostProbe?,
        externalVerdict: ReputationVerdict? = null,
    ): Result {
        val findings = mutableListOf<Finding>()
        var risk = 0
        var external = false
        val domain = DomainAnalyzer.registrableDomain(parsed.hostLower)

        if (domain.isNotEmpty() && domain.lowercase() in Heuristics.KNOWN_SCAM_DOMAINS) {
            findings += Finding(
                "نطاق مسجّل في حملات تصيّد ونصب",
                "النطاق «$domain» مرصود في حملات إعلانات وظائف وعروض وهمية لسرقة الحسابات.",
                Severity.CRITICAL,
            )
            risk += 78
        }

        // Local blocklist of hosting patterns that abuse links.
        if (domain.lowercase() in Heuristics.URL_SHORTENERS) {
            findings += Finding(
                "مُقصّر روابط",
                "«$domain» يخفي العنوان الحقيقي خلف إعادة توجيه، ولا يمكن الحكم على الوجهة قبل تتبعها.",
                Severity.MEDIUM,
            )
            risk += 20
        }

        if (DomainAnalyzer.isFreeHosting(domain)) {
            findings += Finding(
                "استضافة مجانية",
                "الصفحات المستضافة مجانًا تُستغل بكثرة لنشر نماذج التصيّد السريعة.",
                Severity.MEDIUM,
            )
            risk += 12
        }

        if (probe != null) {
            if (probe.reachable) {
                val bits = buildList {
                    probe.statusCode?.let { add("رمز الاستجابة $it") }
                    probe.server?.let { add("الخادم $it") }
                    probe.contentType?.let { add("نوع المحتوى $it") }
                }
                findings += Finding(
                    "استجابة الموقع",
                    if (bits.isEmpty()) "الخادم استجاب للفحص." else bits.joinToString("، ") + ".",
                    Severity.INFO,
                )
                if (probe.statusCode != null && probe.statusCode >= 500) {
                    findings += Finding(
                        "خطأ في الخادم",
                        "الخادم أعاد خطأ ${probe.statusCode}؛ قد يكون تعطّلًا متعمدًا لتفادي الفحص.",
                        Severity.LOW,
                    )
                    risk += 5
                }
                if (probe.redirectsToLogin) {
                    findings += Finding(
                        "إعادة توجيه إلى صفحة دخول",
                        "الموقع يوجّه آليًا إلى صفحة تسجيل دخول.",
                        Severity.MEDIUM,
                    )
                    risk += 10
                }
                if (probe.hasCredentialForm && DomainAnalyzer.brandMatches(parsed.hostLower).none { it.kind == DomainAnalyzer.MatchKind.EXACT_TRUSTED }) {
                    findings += Finding(
                        "نموذج سرقة بيانات اعتماد في الصفحة",
                        "تحتوي الصفحة المستهدفة على حقول بريد إلكتروني وكلمة مرور لجمع بيانات الدخول على نطاق غير رسمي.",
                        Severity.CRITICAL,
                    )
                    risk += 52
                }
            } else {
                findings += Finding(
                    "الموقع غير متاح",
                    "لم يستجب النطاق ($domain) أثناء الفحص. قد يكون محظورًا أو قديمًا.",
                    Severity.INFO,
                )
            }
        }

        if (externalVerdict != null) {
            external = !externalVerdict.privacyPreserved
            findings += Finding(
                if (externalVerdict.knownBad) "تهديد مرصود في قواعد السمعة" else "فحص السمعة عبر الإنترنت سليم",
                externalVerdict.note,
                if (externalVerdict.knownBad) Severity.CRITICAL else Severity.INFO,
            )
            risk += externalVerdict.score
        } else {
            findings += Finding(
                "فحص السمعة محلي فقط",
                "لم تُرسل بياناتك إلى أي خدمة خارجية. يعمل المحرك المحلي بالكامل دون إنترنت أو مفتاح.",
                Severity.INFO,
            )
        }

        return Result(findings, risk.coerceAtMost(100), external)
    }
}
