package com.f0uri.linkguard

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Exercises the installed Android app and its actual ScanViewModel and engine offline. */
class ScamVerdictUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Before fun forceOffline() {
        compose.runOnIdle {
            LinkGuardApp.instance.settings.update {
                it.copy(allowNetwork = false, allowOnlineReputation = false, allowExternalReputation = false)
            }
        }
    }

    @Test fun fullCampaignUrlIsDangerous() = assertDangerous(
        "http://khtiomlimited.net/YXIvU3hic0dlay80dDhKN2w4azB6NGg3bA"
    )

    @Test fun campaignDomainIsDangerous() = assertDangerous("http://khtiomlimited.net")

    @Test fun campaignDomainWithOnlineReputationEnabledIsDangerous() {
        compose.runOnIdle {
            LinkGuardApp.instance.settings.update { it.copy(allowOnlineReputation = true) }
        }
        assertDangerous("http://khtiomlimited.net", timeoutMillis = 90_000)
    }

    private fun assertDangerous(url: String, timeoutMillis: Long = 15_000) {
        compose.onNodeWithTag("scan-url").performTextInput(url)
        compose.onNodeWithText("افحص الرابط الآن").performClick()
        compose.waitUntil(timeoutMillis = timeoutMillis) {
            compose.onAllNodes(androidx.compose.ui.test.hasText("تحذير: فتح الرابط على مسؤوليتك"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("تحذير: فتح الرابط على مسؤوليتك").assertIsDisplayed()
    }
}
