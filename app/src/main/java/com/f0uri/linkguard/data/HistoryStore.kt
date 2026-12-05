package com.f0uri.linkguard.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.f0uri.linkguard.engine.ParsedUrl
import com.f0uri.linkguard.engine.model.DomainInfo
import com.f0uri.linkguard.engine.model.Finding
import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.LayerResult
import com.f0uri.linkguard.engine.model.LayerStatus
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.engine.model.Severity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * On-device scan history: SQLite through the platform API, no external dependency,
 * no analytics, no cloud. Rows are stored as compact JSON payloads.
 */
class HistoryStore(context: Context) {

    private val helper = Db(context.applicationContext)
    private val _scans = MutableStateFlow<List<ScanReport>>(emptyList())
    val scans: StateFlow<List<ScanReport>> = _scans

    suspend fun refresh() = withContext(Dispatchers.IO) {
        val list = mutableListOf<ScanReport>()
        helper.readableDatabase.rawQuery(
            "SELECT payload FROM ${Db.TABLE} ORDER BY scanned_at DESC LIMIT ${Db.MAX_ROWS}",
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val json = cursor.getString(0)
                ReportCodec.decode(json)?.let { list += it }
            }
        }
        _scans.value = list
    }

    suspend fun save(report: ScanReport) = withContext(Dispatchers.IO) {
        val values = android.content.ContentValues().apply {
            put("id", report.id)
            put("url", report.url)
            put("host", report.domainInfo.host)
            put("risk_level", report.riskLevel.name)
            put("risk_score", report.riskScore)
            put("confidence", report.confidence)
            put("scanned_at", report.scannedAt)
            put("payload", ReportCodec.encode(report))
        }
        helper.writableDatabase.insertWithOnConflict(Db.TABLE, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        // Trim old rows so the history never grows without bound.
        helper.writableDatabase.execSQL(
            "DELETE FROM ${Db.TABLE} WHERE id NOT IN (SELECT id FROM ${Db.TABLE} ORDER BY scanned_at DESC LIMIT ${Db.MAX_ROWS})",
        )
        val updated = listOf(report) + _scans.value.filterNot { it.id == report.id }
        _scans.value = updated.sortedByDescending { it.scannedAt }.take(Db.MAX_ROWS)
    }

    suspend fun delete(id: String) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete(Db.TABLE, "id = ?", arrayOf(id))
        _scans.value = _scans.value.filterNot { it.id == id }
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete(Db.TABLE, null, null)
        _scans.value = emptyList()
    }

    fun findByUrl(url: String): ScanReport? = _scans.value.firstOrNull { it.url == url }

    private class Db(context: Context) : SQLiteOpenHelper(context, NAME, null, VERSION) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE $TABLE (
                    id TEXT PRIMARY KEY,
                    url TEXT NOT NULL,
                    host TEXT,
                    risk_level TEXT,
                    risk_score INTEGER,
                    confidence INTEGER,
                    scanned_at INTEGER,
                    payload TEXT NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX idx_scanned_at ON $TABLE(scanned_at DESC)")
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS $TABLE")
            onCreate(db)
        }

        companion object {
            const val NAME = "linkguard.db"
            const val VERSION = 1
            const val TABLE = "scans"
            const val MAX_ROWS = 300
        }
    }
}

/** JSON codec so the history survives app restarts without extra dependencies. */
object ReportCodec {

    fun encode(report: ScanReport): String {
        val root = JSONObject()
        root.put("id", report.id)
        root.put("url", report.url)
        root.put("scannedAt", report.scannedAt)
        root.put("riskLevel", report.riskLevel.name)
        root.put("riskScore", report.riskScore)
        root.put("confidence", report.confidence)
        root.put("recommendation", report.recommendation)
        root.put("verdict", report.verdict)
        root.put("networkUsed", report.networkUsed)
        root.put("externalServiceUsed", report.externalServiceUsed)

        val reasons = JSONArray()
        report.reasons.forEach { reasons.put(it) }
        root.put("reasons", reasons)

        val info = JSONObject()
        with(report.domainInfo) {
            info.put("host", host)
            info.put("registrableDomain", registrableDomain)
            info.put("tld", tld)
            info.put("scheme", scheme)
            info.put("port", port)
            info.put("isIpLiteral", isIpLiteral)
            info.put("isPunycode", isPunycode)
            info.put("subdomainCount", subdomainCount)
            info.put("urlLength", urlLength)
            info.put("pathDepth", pathDepth)
            info.put("queryParamCount", queryParamCount)
            info.put("usesHttps", usesHttps)
            info.put("isShortener", isShortener)
            certificateIssuer?.let { info.put("certificateIssuer", it) }
            certificateDaysRemaining?.let { info.put("certificateDaysRemaining", it) }
            certificateValid?.let { info.put("certificateValid", it) }
        }
        root.put("domainInfo", info)

        val layers = JSONArray()
        report.layers.forEach { layer ->
            val lj = JSONObject()
            lj.put("layer", layer.layer.name)
            lj.put("status", layer.status.name)
            lj.put("summary", layer.summary)
            lj.put("risk", layer.risk)
            lj.put("durationMs", layer.durationMs)
            val findings = JSONArray()
            layer.findings.forEach { finding ->
                findings.put(
                    JSONObject()
                        .put("title", finding.title)
                        .put("detail", finding.detail)
                        .put("severity", finding.severity.name),
                )
            }
            lj.put("findings", findings)
            layers.put(lj)
        }
        root.put("layers", layers)
        return root.toString()
    }

    fun decode(json: String): ScanReport? = runCatching {
        val root = JSONObject(json)
        val info = root.getJSONObject("domainInfo")
        val reasons = root.optJSONArray("reasons")?.let { arr ->
            (0 until arr.length()).map { arr.getString(it) }
        } ?: emptyList()

        val layersArr = root.optJSONArray("layers") ?: JSONArray()
        val layers = (0 until layersArr.length()).map { index ->
            val lj = layersArr.getJSONObject(index)
            val fArr = lj.optJSONArray("findings") ?: JSONArray()
            val findings = (0 until fArr.length()).map { i ->
                val fj = fArr.getJSONObject(i)
                Finding(
                    title = fj.getString("title"),
                    detail = fj.optString("detail"),
                    severity = enumOrDefault(fj.optString("severity"), Severity.INFO),
                )
            }
            LayerResult(
                layer = enumOrDefault(lj.optString("layer"), LayerId.URL_ANALYSIS),
                status = enumOrDefault(lj.optString("status"), LayerStatus.PASSED),
                summary = lj.optString("summary"),
                findings = findings,
                risk = lj.optInt("risk"),
                durationMs = lj.optLong("durationMs"),
            )
        }

        ScanReport(
            id = root.getString("id"),
            url = root.getString("url"),
            scannedAt = root.getLong("scannedAt"),
            riskLevel = enumOrDefault(root.optString("riskLevel"), RiskLevel.SAFE),
            riskScore = root.optInt("riskScore"),
            confidence = root.optInt("confidence"),
            layers = layers,
            reasons = reasons,
            domainInfo = DomainInfo(
                host = info.optString("host"),
                registrableDomain = info.optString("registrableDomain"),
                tld = info.optString("tld"),
                scheme = info.optString("scheme"),
                port = info.optInt("port", -1),
                isIpLiteral = info.optBoolean("isIpLiteral"),
                isPunycode = info.optBoolean("isPunycode"),
                subdomainCount = info.optInt("subdomainCount"),
                urlLength = info.optInt("urlLength"),
                pathDepth = info.optInt("pathDepth"),
                queryParamCount = info.optInt("queryParamCount"),
                usesHttps = info.optBoolean("usesHttps"),
                isShortener = info.optBoolean("isShortener"),
                certificateIssuer = info.optString("certificateIssuer").ifBlank { null },
                certificateDaysRemaining = if (info.has("certificateDaysRemaining")) info.optInt("certificateDaysRemaining") else null,
                certificateValid = if (info.has("certificateValid")) info.optBoolean("certificateValid") else null,
            ),
            recommendation = root.optString("recommendation"),
            verdict = root.optString("verdict"),
            networkUsed = root.optBoolean("networkUsed"),
            externalServiceUsed = root.optBoolean("externalServiceUsed"),
        )
    }.getOrNull()

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String, default: T): T =
        enumValues<T>().firstOrNull { it.name == value } ?: default

    /** Convenience used by the URL bar to highlight the real host. */
    fun hostOf(url: String): String = ParsedUrl.parse(url).hostLower
}
