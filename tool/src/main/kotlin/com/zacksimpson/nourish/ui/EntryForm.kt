package com.zacksimpson.nourish.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.thelightphone.sdk.ui.lightClickable
import com.zacksimpson.nourish.data.SIGNAL_OPTIONS
import com.zacksimpson.nourish.data.SignalRating
import com.zacksimpson.nourish.data.getTagLabel

private val RATING_ORDER = listOf(SignalRating.ON_TRACK, SignalRating.ROUGHLY, SignalRating.OFF_TRACK)

fun ratingLabel(rating: SignalRating): String = when (rating) {
    SignalRating.ON_TRACK -> "on track"
    SignalRating.ROUGHLY -> "roughly"
    SignalRating.OFF_TRACK -> "off track"
}

private const val FORM_TOP_PADDING = 0.75f
private const val BOTTOM_PAD = 2.5f
private const val SIGNAL_LABEL_GAP = 0.65f
private const val SIGNAL_OPTION_GAP = 1.5f
private const val FIELD_HORIZONTAL_PADDING = 1.75f
private const val FIELD_VERTICAL_PADDING = 0.8f
private const val RATING_UNDERLINE_PX = 4f
private const val RATING_UNDERLINE_GAP = 0.1f

/** meal entry form, shared by the log tab and entry edit mode. */
@Composable
fun EntryForm(
    breakfast: String,
    lunch: String,
    dinner: String,
    snacks: String,
    note: String,
    enabledSignals: List<String>,
    signalRatings: Map<String, SignalRating>,
    tags: List<String>,
    onEditBreakfast: () -> Unit,
    onEditLunch: () -> Unit,
    onEditDinner: () -> Unit,
    onEditSnacks: () -> Unit,
    onEditNote: () -> Unit,
    onToggleSignal: (String, SignalRating) -> Unit,
    onEditContext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().padding(top = FORM_TOP_PADDING.gridUnitsAsDp())) {
        UnderlinedField(label = "Breakfast:", value = breakfast, placeholder = "Add breakfast", onClick = onEditBreakfast)
        UnderlinedField(label = "Lunch:", value = lunch, placeholder = "Add lunch", onClick = onEditLunch)
        UnderlinedField(label = "Dinner:", value = dinner, placeholder = "Add dinner", onClick = onEditDinner)
        UnderlinedField(label = "Snacks:", value = snacks, placeholder = "Add snacks", onClick = onEditSnacks)

        enabledSignals.forEach { signalId ->
            val label = SIGNAL_OPTIONS.firstOrNull { it.id == signalId }?.label ?: signalId
            SignalRow(
                label = label,
                current = signalRatings[signalId],
                onSelect = { rating -> onToggleSignal(signalId, rating) },
            )
        }

        UnderlinedField(
            label = "Context:",
            value = tags.joinToString(", ") { getTagLabel(it) },
            placeholder = "Add context tags",
            onClick = onEditContext,
        )

        UnderlinedField(label = "Notes:", value = note, placeholder = "Add notes", onClick = onEditNote)

        Spacer(modifier = Modifier.height(BOTTOM_PAD.gridUnitsAsDp()))
    }
}

@Composable
private fun SignalRow(label: String, current: SignalRating?, onSelect: (SignalRating) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = FIELD_HORIZONTAL_PADDING.gridUnitsAsDp(),
                vertical = FIELD_VERTICAL_PADDING.gridUnitsAsDp(),
            ),
    ) {
        LightText(text = "${label.replaceFirstChar { it.uppercase() }}:", variant = LightTextVariant.Detail)
        Spacer(modifier = Modifier.height(SIGNAL_LABEL_GAP.gridUnitsAsDp()))
        Row(horizontalArrangement = Arrangement.spacedBy(SIGNAL_OPTION_GAP.gridUnitsAsDp())) {
            RATING_ORDER.forEach { rating ->
                // the bar is always laid out so selecting doesn't shift anything
                Column(
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .lightClickable(onClick = { onSelect(rating) }),
                ) {
                    // tight line height keeps the bar close under the letters
                    LightText(
                        text = ratingLabel(rating),
                        variant = LightTextVariant.Paragraph,
                        lineHeight = (LightThemeTokens.typography.paragraph.fontSize.value * 1.15f).designVerticalPxToSp(),
                    )
                    Spacer(modifier = Modifier.height(RATING_UNDERLINE_GAP.gridUnitsAsDp()))
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(RATING_UNDERLINE_PX.designVerticalPxToDp())
                            .background(
                                if (current == rating) LightThemeTokens.colors.content else Color.Transparent,
                            ),
                    )
                }
            }
        }
    }
}
