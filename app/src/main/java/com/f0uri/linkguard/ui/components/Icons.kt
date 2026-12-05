package com.f0uri.linkguard.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.f0uri.linkguard.engine.model.LayerId

/**
 * Minimal luxury icon set — 24dp grid, 1.8dp strokes, rounded caps.
 * Hand-built as ImageVectors so the app does not need the extended icon pack.
 */
object LgIcons {

    private fun strokeIcon(name: String, block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = null,
                pathBuilder = block,
            )
        }.build()

    val Shield: ImageVector = strokeIcon("Shield") {
        moveTo(12f, 2.8f)
        lineTo(4.8f, 5.7f)
        lineTo(4.8f, 11.4f)
        curveTo(4.8f, 16.2f, 8.0f, 20.2f, 12f, 21.4f)
        curveTo(16.0f, 20.2f, 19.2f, 16.2f, 19.2f, 11.4f)
        lineTo(19.2f, 5.7f)
        close()
    }

    val ShieldCheck: ImageVector = ImageVector.Builder(
        name = "ShieldCheck",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(12f, 2.8f)
            lineTo(4.8f, 5.7f)
            lineTo(4.8f, 11.4f)
            curveTo(4.8f, 16.2f, 8.0f, 20.2f, 12f, 21.4f)
            curveTo(16.0f, 20.2f, 19.2f, 16.2f, 19.2f, 11.4f)
            lineTo(19.2f, 5.7f)
            close()
            moveTo(8.8f, 11.9f)
            lineTo(11.1f, 14.2f)
            lineTo(15.4f, 9.4f)
        }
    }.build()

    val Report: ImageVector = strokeIcon("Report") {
        moveTo(7.0f, 3.6f)
        lineTo(14.2f, 3.6f)
        lineTo(18.6f, 8.0f)
        lineTo(18.6f, 19.2f)
        curveTo(18.6f, 20.0f, 18.0f, 20.6f, 17.2f, 20.6f)
        lineTo(7.0f, 20.6f)
        curveTo(6.2f, 20.6f, 5.6f, 20.0f, 5.6f, 19.2f)
        lineTo(5.6f, 5.0f)
        curveTo(5.6f, 4.2f, 6.2f, 3.6f, 7.0f, 3.6f)
        close()
        moveTo(14.0f, 3.8f)
        lineTo(14.0f, 8.2f)
        lineTo(18.4f, 8.2f)
        moveTo(8.8f, 12.4f)
        lineTo(15.4f, 12.4f)
        moveTo(8.8f, 16.2f)
        lineTo(13.4f, 16.2f)
    }

    val Moon: ImageVector = strokeIcon("Moon") {
        moveTo(20.4f, 14.2f)
        curveTo(19.2f, 14.6f, 17.9f, 14.8f, 16.6f, 14.6f)
        curveTo(12.6f, 14.0f, 9.8f, 10.4f, 10.4f, 6.4f)
        curveTo(10.6f, 5.2f, 11.1f, 4.1f, 11.8f, 3.2f)
        curveTo(7.4f, 3.6f, 4.0f, 7.4f, 4.0f, 12.0f)
        curveTo(4.0f, 16.9f, 8.0f, 20.8f, 12.9f, 20.8f)
        curveTo(16.6f, 20.8f, 19.7f, 18.5f, 20.4f, 14.2f)
        close()
    }

    val Link: ImageVector = strokeIcon("Link") {
        moveTo(9.6f, 14.4f)
        lineTo(14.4f, 9.6f)
        moveTo(10.9f, 6.7f)
        lineTo(12.6f, 5.0f)
        curveTo(14.4f, 3.2f, 17.3f, 3.2f, 19.1f, 5.0f)
        curveTo(20.9f, 6.8f, 20.9f, 9.7f, 19.1f, 11.5f)
        lineTo(17.4f, 13.2f)
        moveTo(13.1f, 17.3f)
        lineTo(11.4f, 19.0f)
        curveTo(9.6f, 20.8f, 6.7f, 20.8f, 4.9f, 19.0f)
        curveTo(3.1f, 17.2f, 3.1f, 14.3f, 4.9f, 12.5f)
        lineTo(6.6f, 10.8f)
    }

    val Clipboard: ImageVector = strokeIcon("Clipboard") {
        moveTo(9.2f, 4.2f)
        lineTo(14.8f, 4.2f)
        moveTo(8.4f, 6.2f)
        lineTo(8.4f, 4.6f)
        curveTo(8.4f, 3.9f, 8.9f, 3.4f, 9.5f, 3.4f)
        lineTo(14.5f, 3.4f)
        curveTo(15.1f, 3.4f, 15.6f, 3.9f, 15.6f, 4.6f)
        lineTo(15.6f, 6.2f)
        moveTo(8.4f, 6.2f)
        lineTo(6.8f, 6.2f)
        curveTo(6.0f, 6.2f, 5.5f, 6.8f, 5.5f, 7.5f)
        lineTo(5.5f, 19.0f)
        curveTo(5.5f, 19.8f, 6.0f, 20.3f, 6.8f, 20.3f)
        lineTo(17.2f, 20.3f)
        curveTo(18.0f, 20.3f, 18.5f, 19.8f, 18.5f, 19.0f)
        lineTo(18.5f, 7.5f)
        curveTo(18.5f, 6.8f, 18.0f, 6.2f, 17.2f, 6.2f)
        lineTo(15.6f, 6.2f)
    }

    val Copy: ImageVector = strokeIcon("Copy") {
        moveTo(9.4f, 9.4f)
        lineTo(17.6f, 9.4f)
        curveTo(18.4f, 9.4f, 19.0f, 10.0f, 19.0f, 10.8f)
        lineTo(19.0f, 19.6f)
        curveTo(19.0f, 20.4f, 18.4f, 21.0f, 17.6f, 21.0f)
        lineTo(9.4f, 21.0f)
        curveTo(8.6f, 21.0f, 8.0f, 20.4f, 8.0f, 19.6f)
        lineTo(8.0f, 10.8f)
        curveTo(8.0f, 10.0f, 8.6f, 9.4f, 9.4f, 9.4f)
        close()
        moveTo(16.2f, 9.4f)
        lineTo(16.2f, 4.9f)
        curveTo(16.2f, 4.1f, 15.6f, 3.5f, 14.8f, 3.5f)
        lineTo(6.6f, 3.5f)
        curveTo(5.8f, 3.5f, 5.2f, 4.1f, 5.2f, 4.9f)
        lineTo(5.2f, 13.7f)
        curveTo(5.2f, 14.5f, 5.8f, 15.1f, 6.6f, 15.1f)
        lineTo(8.0f, 15.1f)
    }

    val History: ImageVector = strokeIcon("History") {
        moveTo(3.6f, 12.0f)
        curveTo(3.6f, 7.4f, 7.6f, 3.9f, 12.2f, 4.4f)
        curveTo(16.2f, 4.8f, 19.4f, 8.0f, 19.4f, 12.0f)
        curveTo(19.4f, 16.1f, 16.1f, 19.4f, 12.0f, 19.4f)
        curveTo(9.0f, 19.4f, 6.4f, 17.6f, 5.3f, 15.0f)
        moveTo(3.6f, 8.4f)
        lineTo(3.6f, 12.0f)
        lineTo(7.2f, 12.0f)
        moveTo(12.0f, 8.4f)
        lineTo(12.0f, 12.2f)
        lineTo(14.8f, 13.8f)
    }

    val Settings: ImageVector = strokeIcon("Settings") {
        moveTo(12.0f, 15.0f)
        curveTo(13.7f, 15.0f, 15.0f, 13.7f, 15.0f, 12.0f)
        curveTo(15.0f, 10.3f, 13.7f, 9.0f, 12.0f, 9.0f)
        curveTo(10.3f, 9.0f, 9.0f, 10.3f, 9.0f, 12.0f)
        curveTo(9.0f, 13.7f, 10.3f, 15.0f, 12.0f, 15.0f)
        close()
        moveTo(19.1f, 13.6f)
        curveTo(19.2f, 13.1f, 19.2f, 12.6f, 19.2f, 12.0f)
        curveTo(19.2f, 11.5f, 19.2f, 10.9f, 19.1f, 10.4f)
        lineTo(21.0f, 8.9f)
        lineTo(19.2f, 5.8f)
        lineTo(16.9f, 6.7f)
        curveTo(16.1f, 6.1f, 15.2f, 5.7f, 14.3f, 5.4f)
        lineTo(14.0f, 3.0f)
        lineTo(10.0f, 3.0f)
        lineTo(9.7f, 5.4f)
        curveTo(8.8f, 5.7f, 7.9f, 6.1f, 7.1f, 6.7f)
        lineTo(4.8f, 5.8f)
        lineTo(3.0f, 8.9f)
        lineTo(4.9f, 10.4f)
        curveTo(4.8f, 10.9f, 4.8f, 11.5f, 4.8f, 12.0f)
        curveTo(4.8f, 12.6f, 4.8f, 13.1f, 4.9f, 13.6f)
        lineTo(3.0f, 15.1f)
        lineTo(4.8f, 18.2f)
        lineTo(7.1f, 17.3f)
        curveTo(7.9f, 17.9f, 8.8f, 18.3f, 9.7f, 18.6f)
        lineTo(10.0f, 21.0f)
        lineTo(14.0f, 21.0f)
        lineTo(14.3f, 18.6f)
        curveTo(15.2f, 18.3f, 16.1f, 17.9f, 16.9f, 17.3f)
        lineTo(19.2f, 18.2f)
        lineTo(21.0f, 15.1f)
        close()
    }

    val Warning: ImageVector = strokeIcon("Warning") {
        moveTo(12.0f, 3.6f)
        lineTo(21.2f, 19.8f)
        lineTo(2.8f, 19.8f)
        close()
        moveTo(12.0f, 9.2f)
        lineTo(12.0f, 13.6f)
        moveTo(12.0f, 16.9f)
        lineTo(12.0f, 17.1f)
    }

    val Block: ImageVector = strokeIcon("Block") {
        moveTo(12.0f, 20.2f)
        curveTo(16.5f, 20.2f, 20.2f, 16.5f, 20.2f, 12.0f)
        curveTo(20.2f, 7.5f, 16.5f, 3.8f, 12.0f, 3.8f)
        curveTo(7.5f, 3.8f, 3.8f, 7.5f, 3.8f, 12.0f)
        curveTo(3.8f, 16.5f, 7.5f, 20.2f, 12.0f, 20.2f)
        close()
        moveTo(5.8f, 5.8f)
        lineTo(18.2f, 18.2f)
    }

    val Globe: ImageVector = strokeIcon("Globe") {
        moveTo(12.0f, 20.2f)
        curveTo(16.5f, 20.2f, 20.2f, 16.5f, 20.2f, 12.0f)
        curveTo(20.2f, 7.5f, 16.5f, 3.8f, 12.0f, 3.8f)
        curveTo(7.5f, 3.8f, 3.8f, 7.5f, 3.8f, 12.0f)
        curveTo(3.8f, 16.5f, 7.5f, 20.2f, 12.0f, 20.2f)
        close()
        moveTo(3.9f, 12.0f)
        lineTo(20.1f, 12.0f)
        moveTo(12.0f, 3.9f)
        curveTo(14.6f, 6.4f, 15.9f, 9.2f, 15.9f, 12.0f)
        curveTo(15.9f, 14.8f, 14.6f, 17.6f, 12.0f, 20.1f)
        curveTo(9.4f, 17.6f, 8.1f, 14.8f, 8.1f, 12.0f)
        curveTo(8.1f, 9.2f, 9.4f, 6.4f, 12.0f, 3.9f)
        close()
    }

    val Lock: ImageVector = strokeIcon("Lock") {
        moveTo(6.4f, 10.4f)
        lineTo(17.6f, 10.4f)
        curveTo(18.4f, 10.4f, 19.0f, 11.0f, 19.0f, 11.8f)
        lineTo(19.0f, 19.4f)
        curveTo(19.0f, 20.2f, 18.4f, 20.8f, 17.6f, 20.8f)
        lineTo(6.4f, 20.8f)
        curveTo(5.6f, 20.8f, 5.0f, 20.2f, 5.0f, 19.4f)
        lineTo(5.0f, 11.8f)
        curveTo(5.0f, 11.0f, 5.6f, 10.4f, 6.4f, 10.4f)
        close()
        moveTo(8.4f, 10.4f)
        lineTo(8.4f, 7.6f)
        curveTo(8.4f, 5.6f, 10.0f, 4.0f, 12.0f, 4.0f)
        curveTo(14.0f, 4.0f, 15.6f, 5.6f, 15.6f, 7.6f)
        lineTo(15.6f, 10.4f)
    }

    val Redirect: ImageVector = strokeIcon("Redirect") {
        moveTo(4.0f, 9.5f)
        lineTo(15.0f, 9.5f)
        curveTo(17.5f, 9.5f, 19.4f, 11.4f, 19.4f, 13.9f)
        curveTo(19.4f, 16.4f, 17.5f, 18.3f, 15.0f, 18.3f)
        lineTo(7.0f, 18.3f)
        moveTo(15.0f, 9.5f)
        lineTo(12.2f, 6.7f)
        moveTo(15.0f, 9.5f)
        lineTo(12.2f, 12.3f)
    }

    val Bolt: ImageVector = strokeIcon("Bolt") {
        moveTo(13.4f, 2.8f)
        lineTo(5.2f, 13.4f)
        lineTo(11.4f, 13.4f)
        lineTo(10.6f, 21.2f)
        lineTo(18.8f, 10.6f)
        lineTo(12.6f, 10.6f)
        close()
    }

    val Download: ImageVector = strokeIcon("Download") {
        moveTo(12.0f, 3.6f)
        lineTo(12.0f, 15.0f)
        moveTo(7.4f, 10.6f)
        lineTo(12.0f, 15.2f)
        lineTo(16.6f, 10.6f)
        moveTo(4.6f, 19.4f)
        lineTo(19.4f, 19.4f)
    }

    val Check: ImageVector = strokeIcon("Check") {
        moveTo(4.6f, 12.6f)
        lineTo(9.4f, 17.4f)
        lineTo(19.4f, 6.6f)
    }

    val Close: ImageVector = strokeIcon("Close") {
        moveTo(6.0f, 6.0f)
        lineTo(18.0f, 18.0f)
        moveTo(18.0f, 6.0f)
        lineTo(6.0f, 18.0f)
    }

    val ArrowBack: ImageVector = strokeIcon("ArrowBack") {
        // Points right in RTL ("رجوع")
        moveTo(4.4f, 12.0f)
        lineTo(19.6f, 12.0f)
        moveTo(13.4f, 5.8f)
        lineTo(19.6f, 12.0f)
        lineTo(13.4f, 18.2f)
    }

    val Trash: ImageVector = strokeIcon("Trash") {
        moveTo(4.8f, 6.8f)
        lineTo(19.2f, 6.8f)
        moveTo(9.4f, 6.8f)
        lineTo(9.4f, 4.6f)
        curveTo(9.4f, 4.1f, 9.8f, 3.7f, 10.3f, 3.7f)
        lineTo(13.7f, 3.7f)
        curveTo(14.2f, 3.7f, 14.6f, 4.1f, 14.6f, 4.6f)
        lineTo(14.6f, 6.8f)
        moveTo(6.9f, 6.8f)
        lineTo(7.7f, 19.4f)
        curveTo(7.8f, 20.0f, 8.2f, 20.4f, 8.8f, 20.4f)
        lineTo(15.2f, 20.4f)
        curveTo(15.8f, 20.4f, 16.2f, 20.0f, 16.3f, 19.4f)
        lineTo(17.1f, 6.8f)
    }

    val Share: ImageVector = strokeIcon("Share") {
        moveTo(12.0f, 3.8f)
        lineTo(12.0f, 14.6f)
        moveTo(7.8f, 7.8f)
        lineTo(12.0f, 3.6f)
        lineTo(16.2f, 7.8f)
        moveTo(5.0f, 13.4f)
        lineTo(5.0f, 19.0f)
        curveTo(5.0f, 19.8f, 5.6f, 20.4f, 6.4f, 20.4f)
        lineTo(17.6f, 20.4f)
        curveTo(18.4f, 20.4f, 19.0f, 19.8f, 19.0f, 19.0f)
        lineTo(19.0f, 13.4f)
    }

    val Search: ImageVector = strokeIcon("Search") {
        moveTo(10.8f, 18.0f)
        curveTo(14.8f, 18.0f, 18.0f, 14.8f, 18.0f, 10.8f)
        curveTo(18.0f, 6.8f, 14.8f, 3.6f, 10.8f, 3.6f)
        curveTo(6.8f, 3.6f, 3.6f, 6.8f, 3.6f, 10.8f)
        curveTo(3.6f, 14.8f, 6.8f, 18.0f, 10.8f, 18.0f)
        close()
        moveTo(16.0f, 16.0f)
        lineTo(20.4f, 20.4f)
    }

    val Radar: ImageVector = strokeIcon("Radar") {
        moveTo(12.0f, 20.2f)
        curveTo(16.5f, 20.2f, 20.2f, 16.5f, 20.2f, 12.0f)
        curveTo(20.2f, 7.5f, 16.5f, 3.8f, 12.0f, 3.8f)
        curveTo(7.5f, 3.8f, 3.8f, 7.5f, 3.8f, 12.0f)
        curveTo(3.8f, 16.5f, 7.5f, 20.2f, 12.0f, 20.2f)
        close()
        moveTo(8.4f, 12.0f)
        curveTo(8.4f, 10.0f, 10.0f, 8.4f, 12.0f, 8.4f)
        curveTo(14.0f, 8.4f, 15.6f, 10.0f, 15.6f, 12.0f)
        moveTo(12.0f, 12.0f)
        lineTo(17.2f, 6.8f)
    }

    val Bell: ImageVector = strokeIcon("Bell") {
        moveTo(6.0f, 8.0f)
        curveTo(6.0f, 4.7f, 8.7f, 2.0f, 12.0f, 2.0f)
        curveTo(15.3f, 2.0f, 18.0f, 4.7f, 18.0f, 8.0f)
        curveTo(18.0f, 15.0f, 21.0f, 17.0f, 21.0f, 17.0f)
        lineTo(3.0f, 17.0f)
        curveTo(3.0f, 17.0f, 6.0f, 15.0f, 6.0f, 8.0f)
        close()
        moveTo(10.3f, 20.5f)
        curveTo(10.8f, 21.4f, 11.4f, 21.8f, 12.0f, 21.8f)
        curveTo(12.6f, 21.8f, 13.2f, 21.4f, 13.7f, 20.5f)
    }

    val Key: ImageVector = strokeIcon("Key") {
        moveTo(12.5f, 15.0f)
        curveTo(12.5f, 17.5f, 10.5f, 19.5f, 8.0f, 19.5f)
        curveTo(5.5f, 19.5f, 3.5f, 17.5f, 3.5f, 15.0f)
        curveTo(3.5f, 12.5f, 5.5f, 10.5f, 8.0f, 10.5f)
        curveTo(10.5f, 10.5f, 12.5f, 12.5f, 12.5f, 15.0f)
        close()
        moveTo(11.2f, 11.8f)
        lineTo(19.5f, 3.5f)
        moveTo(16.0f, 5.0f)
        lineTo(19.0f, 8.0f)
    }

    val ChevronLeft: ImageVector = strokeIcon("ChevronLeft") {
        moveTo(15.0f, 6.0f)
        lineTo(9.0f, 12.0f)
        lineTo(15.0f, 18.0f)
    }

    fun forLayer(layer: LayerId): ImageVector = when (layer) {
        LayerId.URL_ANALYSIS -> Link
        LayerId.DOMAIN_CHECK -> Globe
        LayerId.PHISHING_DETECTION -> Radar
        LayerId.REDIRECT_CHECK -> Redirect
        LayerId.SSL_CHECK -> Lock
        LayerId.REPUTATION_CHECK -> Shield
    }
}
