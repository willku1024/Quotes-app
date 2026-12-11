package com.shalenmathew.quotesapp.presentation.widget.layouts

import android.R
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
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
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.shalenmathew.quotesapp.presentation.MainActivity
import com.shalenmathew.quotesapp.presentation.widget.WidgetTheme

@Composable
fun MinimalWidgetLayout(savedQuote: String, theme: WidgetTheme) {
    val radius = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        R.dimen.system_app_widget_background_radius
    } else {
        null
    }

    val backgroundModifier = if (theme.backgroundResource != null) {
        GlanceModifier.background(ImageProvider(theme.backgroundResource))
    } else if (theme.backgroundColor != null) {
        GlanceModifier.background(theme.backgroundColor)
    } else {
        GlanceModifier.background(Color.Black)
    }

    val size = LocalSize.current
    val context = LocalContext.current
    val isCompact = size.height.value.isFinite() && size.height.value > 0f && size.height < 155.dp
    val padDp = if (isCompact) 14f else 20f
    val refreshClearanceDp = 24f

    val availableWidthDp = if (size.width.value.isFinite() && size.width.value > 0f) {
        size.width.value - padDp * 2f
    } else {
        Float.NaN
    }
    val availableHeightDp = if (size.height.value.isFinite() && size.height.value > 0f) {
        size.height.value - padDp * 2f - refreshClearanceDp
    } else {
        Float.NaN
    }

    val fit = computeWidgetTextFit(
        context = context,
        text = savedQuote,
        availableWidthDp = availableWidthDp,
        availableHeightDp = availableHeightDp,
        maxFontSizeSp = 16f,
        minFontSizeSp = 13f,
        isMediumWeight = true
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
            .padding(padDp.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!fit.useScrollable) {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = savedQuote,
                    style = TextStyle(
                        fontSize = fit.fontSizeSp.sp,
                        color = ColorProvider(theme.quoteTextColor, theme.quoteTextColor),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = GlanceModifier.fillMaxSize()
            ) {
                item {
                    Text(
                        text = savedQuote,
                        style = TextStyle(
                            fontSize = fit.fontSizeSp.sp,
                            color = ColorProvider(theme.quoteTextColor, theme.quoteTextColor),
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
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
