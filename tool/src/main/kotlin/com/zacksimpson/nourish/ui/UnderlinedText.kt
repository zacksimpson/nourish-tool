package com.zacksimpson.nourish.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.designVerticalPxToDp
import com.thelightphone.sdk.ui.designVerticalPxToSp
import com.thelightphone.sdk.ui.gridUnitsAsDp

private const val UNDERLINE_PX = 4f
private const val UNDERLINE_GAP = 0.1f

/**
 * text with a bar under it when selected, as wide as the text. the bar is always
 * laid out so selecting doesn't shift anything.
 */
@Composable
fun UnderlinedText(text: String, variant: LightTextVariant, underlined: Boolean, modifier: Modifier = Modifier) {
    val fontSize = with(LightThemeTokens.typography) {
        if (variant == LightTextVariant.Subheading) subheading.fontSize else paragraph.fontSize
    }
    Column(modifier = modifier.width(IntrinsicSize.Max)) {
        // tight line height keeps the bar close under the letters
        LightText(text = text, variant = variant, lineHeight = (fontSize.value * 1.15f).designVerticalPxToSp())
        Spacer(modifier = Modifier.height(UNDERLINE_GAP.gridUnitsAsDp()))
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(UNDERLINE_PX.designVerticalPxToDp())
                .background(if (underlined) LightThemeTokens.colors.content else Color.Transparent),
        )
    }
}
