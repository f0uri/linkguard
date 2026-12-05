package com.f0uri.linkguard.ui.guard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

/**
 * Universal entry point for "check this link before opening it".
 *
 * External surfaces (a browser share target, a custom link handler, an OEM assistant)
 * can call `linkguard://guard?url=<encoded>` and the link is routed through the same
 * pre-open screening used by the in-app protection.
 */
class BrowserGuardBridgeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = intent?.getStringExtra("url") ?: intent?.data?.getQueryParameter("url")
        if (target.isNullOrBlank()) {
            finish()
            return
        }
        startActivity(
            Intent(this, LinkGuardActivity::class.java).apply {
                putExtra(LinkGuardActivity.EXTRA_URL, target)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
        finish()
    }

    companion object {
        fun intentFor(context: android.content.Context, url: String): Intent =
            Intent(context, BrowserGuardBridgeActivity::class.java).apply {
                data = android.net.Uri.parse("linkguard://guard?url=" + android.net.Uri.encode(url))
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
    }
}
