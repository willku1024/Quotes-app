package com.shalenmathew.quotesapp.presentation.widget.layouts

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.shalenmathew.quotesapp.R
import com.shalenmathew.quotesapp.presentation.MainActivity
import com.shalenmathew.quotesapp.presentation.widget.WidgetTheme
import kotlin.math.abs

@Composable
fun ClassicPrismWidgetLayout(savedQuote: String, quoteId: Int, theme: WidgetTheme) {
    val radius = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        android.R.dimen.system_app_widget_background_radius
    } else {
        null
    }

    val backgroundModifier = if (theme.backgroundResource != null) {
        GlanceModifier.background(ImageProvider(theme.backgroundResource))
    } else {
        GlanceModifier.background(ImageProvider(R.drawable.widget_prism_bg))
    }

    val size = LocalSize.current
    val context = LocalContext.current
    val isCompact = size.height.value.isFinite() && size.height.value > 0f && size.height < 155.dp

    val horizontalPadDp = if (isCompact) 14f else 18f
    val verticalPadDp = if (isCompact) 12f else 16f
    val prismSizeDp = if (isCompact) 28f else 34f
    val headerGapDp = if (isCompact) 6f else 8f
    val headerHeightDp = prismSizeDp + headerGapDp
    val refreshClearanceDp = 20f

    val availableWidthDp = if (size.width.value.isFinite() && size.width.value > 0f) {
        size.width.value - horizontalPadDp * 2f
    } else {
        Float.NaN
    }
    val availableHeightDp = if (size.height.value.isFinite() && size.height.value > 0f) {
        size.height.value - verticalPadDp * 2f - headerHeightDp - refreshClearanceDp
    } else {
        Float.NaN
    }

    val fit = computeWidgetTextFit(
        context = context,
        text = savedQuote,
        availableWidthDp = availableWidthDp,
        availableHeightDp = availableHeightDp,
        maxFontSizeSp = 15f,
        minFontSizeSp = 12.5f
    )

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .then(
                if (radius != null) GlanceModifier.cornerRadius(radius)
                else GlanceModifier.cornerRadius(16.dp)
            )
            .then(backgroundModifier)
            .padding(horizontal = horizontalPadDp.dp, vertical = verticalPadDp.dp),
        verticalAlignment = Alignment.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "A gentle reminder for today",
                maxLines = 1,
                style = TextStyle(
                    fontSize = 12.sp,
                    color = ColorProvider(theme.labelTextColor, theme.labelTextColor),
                    fontWeight = FontWeight.Normal,
                ),
                modifier = GlanceModifier.defaultWeight()
            )

            Spacer(modifier = GlanceModifier.width(8.dp))

            val prismImages = theme.prismImages
            val selectedPrism = if (quoteId != -1) {
                prismImages[abs(quoteId) % prismImages.size]
            } else {
                R.drawable.prism3
            }

            Image(
                provider = ImageProvider(selectedPrism),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = GlanceModifier.size(prismSizeDp.dp)
            )
        }

        Spacer(modifier = GlanceModifier.height(headerGapDp.dp))

        if (!fit.useScrollable) {
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = savedQuote,
                    style = TextStyle(
                        fontSize = fit.fontSizeSp.sp,
                        color = ColorProvider(theme.quoteTextColor, theme.quoteTextColor),
                        fontWeight = FontWeight.Medium,
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
            ) {
                item {
                    Text(
                        text = savedQuote,
                        style = TextStyle(
                            fontSize = fit.fontSizeSp.sp,
                            color = ColorProvider(theme.quoteTextColor, theme.quoteTextColor),
                            fontWeight = FontWeight.Medium,
                        ),
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .clickable(actionStartActivity<MainActivity>())
                    )
                }
                item {
                    Spacer(modifier = GlanceModifier.height(36.dp))
                }
            }
        }
    }
}
