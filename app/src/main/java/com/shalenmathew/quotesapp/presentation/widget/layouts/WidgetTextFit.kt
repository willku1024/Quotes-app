package com.shalenmathew.quotesapp.presentation.widget.layouts

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.TypedValue
import kotlin.math.roundToInt

internal data class WidgetTextFitResult(
    val fontSizeSp: Float,
    val useScrollable: Boolean
)

/**
 * Measures [text] against [availableWidthDp] x [availableHeightDp] using [StaticLayout]
 * (accounting for system fontScale and density) and picks the largest font size between
 * [maxFontSizeSp] and [minFontSizeSp] that fits with conservative safety margins.
 * Switches to scrollable mode whenever even [minFontSizeSp] does not fit comfortably,
 * avoiding any `...` truncation.
 */
internal fun computeWidgetTextFit(
    context: Context,
    text: String,
    availableWidthDp: Float,
    availableHeightDp: Float,
    maxFontSizeSp: Float,
    minFontSizeSp: Float,
    stepSp: Float = 0.5f,
    typeface: Typeface = Typeface.DEFAULT,
    isMediumWeight: Boolean = true
): WidgetTextFitResult {
    if (text.isBlank()) {
        return WidgetTextFitResult(
            fontSizeSp = maxFontSizeSp,
            useScrollable = false
        )
    }

    if (
        !availableWidthDp.isFinite() ||
        !availableHeightDp.isFinite() ||
        availableWidthDp <= 24f ||
        availableHeightDp <= 24f
    ) {
        return estimateFallbackFit(
            text = text,
            maxFontSizeSp = maxFontSizeSp,
            minFontSizeSp = minFontSizeSp
        )
    }

    return try {
        val dm = context.resources.displayMetrics
        val widthPx = (availableWidthDp * dm.density * 0.86f).roundToInt().coerceAtLeast(1)
        val heightPx = (availableHeightDp * dm.density * 0.80f).roundToInt().coerceAtLeast(1)

        val resolvedTypeface = if (isMediumWeight && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Typeface.create(typeface, 500, false)
        } else {
            typeface
        }

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = resolvedTypeface
        }

        val safeStep = if (stepSp > 0f) stepSp else 0.5f
        var candidateSp = maxFontSizeSp
        while (candidateSp >= minFontSizeSp - 0.001f) {
            val clampedSp = candidateSp.coerceAtLeast(minFontSizeSp)
            paint.textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                clampedSp,
                dm
            )

            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, widthPx)
                .setIncludePad(true)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.0f)
                .build()

            if (layout.height <= heightPx) {
                return WidgetTextFitResult(
                    fontSizeSp = clampedSp,
                    useScrollable = false
                )
            }

            if (clampedSp <= minFontSizeSp) break
            candidateSp -= safeStep
        }

        WidgetTextFitResult(
            fontSizeSp = minFontSizeSp,
            useScrollable = true
        )
    } catch (_: Throwable) {
        estimateFallbackFit(
            text = text,
            maxFontSizeSp = maxFontSizeSp,
            minFontSizeSp = minFontSizeSp
        )
    }
}

/**
 * Pure Kotlin fallback used when widget dimensions are not yet measured or StaticLayout fails.
 */
internal fun estimateFallbackFit(
    text: String,
    maxFontSizeSp: Float,
    minFontSizeSp: Float
): WidgetTextFitResult {
    if (text.isBlank()) {
        return WidgetTextFitResult(
            fontSizeSp = maxFontSizeSp,
            useScrollable = false
        )
    }

    var weightedLength = 0
    for (ch in text) {
        weightedLength += when {
            ch == '\n' -> 18
            ch.code > 0x2E80 -> 2
            else -> 1
        }
    }

    val range = (maxFontSizeSp - minFontSizeSp).coerceAtLeast(0f)
    val fontSizeSp = when {
        weightedLength <= 50 -> maxFontSizeSp
        weightedLength <= 75 -> (maxFontSizeSp - range * 0.45f).coerceAtLeast(minFontSizeSp)
        else -> minFontSizeSp
    }

    return WidgetTextFitResult(
        fontSizeSp = fontSizeSp,
        useScrollable = weightedLength > 95
    )
}
