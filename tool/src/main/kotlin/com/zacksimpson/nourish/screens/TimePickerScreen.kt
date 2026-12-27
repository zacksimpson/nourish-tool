package com.zacksimpson.nourish.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightIcon
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable
import com.zacksimpson.nourish.data.TimePickerLogic
import com.zacksimpson.nourish.data.digitsToTime
import com.zacksimpson.nourish.data.timeToDigits
import com.zacksimpson.nourish.ui.NourishTheme

/** number pad for a time. SAVE returns "HH:MM", the X (only shown before typing) returns null. */
class TimePickerScreen(
    sealedActivity: SealedLightActivity,
    private val initialValue: String,
) : SimpleLightScreen<String?>(sealedActivity) {

    @Composable
    override fun Content() {
        NourishTheme {
            val seed = remember { timeToDigits(initialValue) }
            var digits by remember { mutableStateOf(seed.first) }
            var ampm by remember { mutableStateOf(seed.second) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 0.75f.gridUnitsAsDp(),
                            bottom = 0.5f.gridUnitsAsDp(),
                            start = 1.5f.gridUnitsAsDp(),
                            end = 1.5f.gridUnitsAsDp(),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AmPm("AM", ampm) { ampm = "AM" }
                        AmPm("PM", ampm) { ampm = "PM" }
                    }
                    LightText(
                        text = TimePickerLogic.display(digits),
                        variant = LightTextVariant.Title,
                        align = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 3f.gridUnitsAsDp(), end = 3f.gridUnitsAsDp(), bottom = 1f.gridUnitsAsDp()),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    listOf("123", "456", "789").forEach { row ->
                        NumRow {
                            row.forEach { d ->
                                Key(d.toString()) {
                                    if (TimePickerLogic.isValidNextDigit(digits, d)) digits += d
                                }
                            }
                        }
                    }
                    NumRow {
                        Slot {
                            when {
                                TimePickerLogic.isComplete(digits) -> LightText(
                                    text = "SAVE",
                                    variant = LightTextVariant.Paragraph,
                                    modifier = Modifier.lightClickable { goBack(digitsToTime(digits, ampm)) },
                                )
                                digits.isNotEmpty() -> Unit
                                else -> LightIcon(
                                    icon = LightIcons.CLOSE,
                                    size = 2.2f,
                                    modifier = Modifier.lightClickable { goBack(null) },
                                )
                            }
                        }
                        Key("0") {
                            if (TimePickerLogic.isValidNextDigit(digits, '0')) digits += '0'
                        }
                        Slot {
                            if (digits.isNotEmpty()) {
                                LightIcon(
                                    icon = LightIcons.BACK,
                                    size = 2.4f,
                                    modifier = Modifier.lightClickable { digits = digits.dropLast(1) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumRow(content: @Composable RowScope.() -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, content = content)
}

@Composable
private fun RowScope.Key(digit: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .lightClickable(onClick = onClick)
            .padding(vertical = 0.2f.gridUnitsAsDp()),
        contentAlignment = Alignment.Center,
    ) {
        LightText(text = digit, variant = LightTextVariant.Subtitle)
    }
}

@Composable
private fun RowScope.Slot(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .padding(vertical = 0.2f.gridUnitsAsDp()),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun AmPm(value: String, selected: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(60.dp)
            .lightClickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LightText(text = value, variant = LightTextVariant.Copy)
            Box(
                modifier = Modifier
                    .padding(top = 0.15f.gridUnitsAsDp())
                    .width(32.dp)
                    .height(3.dp)
                    .background(if (selected == value) LightThemeTokens.colors.content else Color.Transparent),
            )
        }
    }
}
