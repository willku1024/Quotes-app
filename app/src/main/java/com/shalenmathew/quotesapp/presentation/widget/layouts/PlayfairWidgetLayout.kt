package com.shalenmathew.quotesapp.presentation.widget.layouts

import android.graphics.Typeface
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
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
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.shalenmathew.quotesapp.presentation.MainActivity
import com.shalenmathew.quotesapp.presentation.widget.WidgetTheme

@Composable
fun PlayfairWidgetLayout(savedQuote: String, theme: WidgetTheme) {
    val radius = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        android.R.dimen.system_app_widget_background_radius
    } else {
        null
    }

    val size = LocalSize.current
    val context = LocalContext.current
    val isCompact = size.height.value.isFinite() && size.height.value > 0f && size.height < 155.dp
    val padDp = if (isCompact) 16f else 24f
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
        maxFontSizeSp = 18f,
        minFontSizeSp = 13f,
        typeface = Typeface.SERIF,
        isMediumWeight = false
    )

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .then(
                if (radius != null) GlanceModifier.cornerRadius(radius)
                else GlanceModifier.cornerRadius(16.dp)
            )
            .background(theme.backgroundColor ?: Color(0xFFF1EFE9))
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
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.Serif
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
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Serif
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
