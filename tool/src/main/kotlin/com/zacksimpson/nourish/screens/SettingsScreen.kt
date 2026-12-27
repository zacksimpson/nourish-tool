package com.zacksimpson.nourish.screens

import android.Manifest
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.rememberPermissionRequestLauncher
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.designVerticalPxToSp
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable
import com.zacksimpson.nourish.DataState
import com.zacksimpson.nourish.R
import com.zacksimpson.nourish.ReminderSync
import com.zacksimpson.nourish.data.AppDataStore
import com.zacksimpson.nourish.data.NourishRepository
import com.zacksimpson.nourish.data.ReminderPrefs
import com.zacksimpson.nourish.data.ReminderSettings
import com.zacksimpson.nourish.data.formatTime
import com.zacksimpson.nourish.ui.NourishTheme
import com.zacksimpson.nourish.ui.ToggleRow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val MAX_SIGNALS = 3

/** settings pages are modes of one screen, so switching doesn't reload data. */
sealed interface SettingsMode {
    data object Home : SettingsMode
    data object Signals : SettingsMode
    data object Reminder : SettingsMode
    data object Export : SettingsMode
    data object Attribution : SettingsMode
}

class SettingsViewModel(
    private val nourishRepo: NourishRepository,
    val nourishState: StateFlow<DataState>,
    private val reminderPrefs: ReminderPrefs,
) : LightViewModel<Unit>() {
    val mode = MutableStateFlow<SettingsMode>(SettingsMode.Home)
    val reminder = reminderPrefs.settings.stateIn(viewModelScope, SharingStarted.Eagerly, ReminderSettings())

    fun openSignals() {
        mode.value = SettingsMode.Signals
    }

    fun openReminder() {
        mode.value = SettingsMode.Reminder
    }

    fun setReminderEnabled(value: Boolean) {
        viewModelScope.launch {
            reminderPrefs.setEnabled(value)
            ReminderSync.requestNow()
        }
    }

    fun setReminderTime(value: String) {
        viewModelScope.launch {
            reminderPrefs.setTime(value)
            ReminderSync.requestNow()
        }
    }

    fun openExport() {
        mode.value = SettingsMode.Export
    }

    fun openAttribution() {
        mode.value = SettingsMode.Attribution
    }

    fun backToHome() {
        mode.value = SettingsMode.Home
    }

    fun toggleSignal(id: String) {
        val current = (nourishState.value as? DataState.Ready)?.data?.signals ?: return
        if (id !in current && current.size >= MAX_SIGNALS) return
        val next = if (id in current) current - id else current + id
        viewModelScope.launch { nourishRepo.saveSignals(next) }
    }
}

class SettingsScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, SettingsViewModel>(sealedActivity) {

    override val viewModelClass: Class<SettingsViewModel>
        get() = SettingsViewModel::class.java

    override fun createViewModel() = SettingsViewModel(
        AppDataStore.nourishRepository(lightContext.dataStore),
        AppDataStore.nourishState(lightContext.dataStore),
        ReminderPrefs(lightContext.dataStore),
    )

    // bumped on every return so the permission is checked again after it's granted
    private var resumeCount by mutableIntStateOf(0)

    override fun willShow() {
        super.willShow()
        resumeCount++
        ReminderSync.requestNow()
    }

    @Composable
    override fun Content() {
        NourishTheme {
            when (viewModel.mode.collectAsState().value) {
                SettingsMode.Home -> SettingsHomeContent(
                    reminder = viewModel.reminder.collectAsState().value,
                    onBack = { goBack(Unit) },
                    onOpenSignals = { viewModel.openSignals() },
                    onOpenReminder = { viewModel.openReminder() },
                    onOpenExport = { viewModel.openExport() },
                    onOpenAttribution = { viewModel.openAttribution() },
                )

                SettingsMode.Reminder -> {
                    val reminder by viewModel.reminder.collectAsState()
                    val askToPost = rememberPermissionRequestLauncher(Manifest.permission.POST_NOTIFICATIONS)
                    val canPost = remember(resumeCount) { lightContext.notifications.canPostNotifications() }
                    ReminderContent(
                        reminder = reminder,
                        canPost = canPost,
                        onBack = { viewModel.backToHome() },
                        onToggle = { on ->
                            viewModel.setReminderEnabled(on)
                            if (on && !canPost) askToPost?.launch()
                        },
                        onAllow = { askToPost?.launch() },
                        onPickTime = {
                            navigateTo(
                                screenFactory = { TimePickerScreen(it, reminder.time) },
                                resultCallback = { time -> time?.let { viewModel.setReminderTime(it) } },
                            )
                        },
                    )
                }

                SettingsMode.Export -> ExportContent(onDone = { viewModel.backToHome() })

                SettingsMode.Attribution -> AttributionContent(onBack = { viewModel.backToHome() })

                SettingsMode.Signals -> {
                    val state by viewModel.nourishState.collectAsState()
                    val ready = state as? DataState.Ready
                    if (ready != null) {
                        SignalsContent(
                            signals = ready.data.signals,
                            onBack = { viewModel.backToHome() },
                            onToggle = { id -> viewModel.toggleSignal(id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHomeContent(
    reminder: ReminderSettings,
    onBack: () -> Unit,
    onOpenSignals: () -> Unit,
    onOpenReminder: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenAttribution: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightThemeTokens.colors.background),
    ) {
        LightTopBar(
            leftButton = LightBarButton.LightIcon(LightIcons.BACK, onClick = onBack),
            center = LightTopBarCenter.Text("Settings"),
            modifier = Modifier.padding(bottom = 1f.gridUnitsAsDp()),
        )

        LightScrollView(modifier = Modifier.weight(1f).fillMaxWidth()) {
            SettingsRow(label = "Nutrition Focus", description = "Choose up to three", onClick = onOpenSignals)
            SettingsRow(
                label = "Daily Reminder",
                description = if (reminder.enabled) formatTime(reminder.time) else "Off",
                onClick = onOpenReminder,
            )
            SettingsRow(label = "Export Logs", onClick = onOpenExport)
        }

        AttributionFooter(onClick = onOpenAttribution)
    }
}

/** a label row that opens another page, with a small line under it. */
@Composable
private fun SettingsRow(label: String, onClick: () -> Unit, description: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .lightClickable(onClick = onClick)
            .padding(start = 1.5f.gridUnitsAsDp(), top = 1f.gridUnitsAsDp(), bottom = 1f.gridUnitsAsDp()),
    ) {
        LightText(text = label, variant = LightTextVariant.Heading)
        if (description != null) LightText(text = description, variant = LightTextVariant.Detail)
    }
}

@Composable
private fun ReminderContent(
    reminder: ReminderSettings,
    canPost: Boolean,
    onBack: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onAllow: () -> Unit,
    onPickTime: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightThemeTokens.colors.background),
    ) {
        LightTopBar(
            leftButton = LightBarButton.LightIcon(LightIcons.BACK, onClick = onBack),
            center = LightTopBarCenter.Text("Daily Reminder"),
            modifier = Modifier.padding(bottom = 1f.gridUnitsAsDp()),
        )

        ToggleRow(label = "Remind me to log", value = reminder.enabled, onValueChange = onToggle)

        if (reminder.enabled) {
            if (!canPost) {
                SettingsRow(label = "Allow notifications", description = "Not allowed yet", onClick = onAllow)
            }
            SettingsRow(label = formatTime(reminder.time), description = "Reminder time", onClick = onPickTime)
        }
    }
}

@Composable
private fun ExportContent(onDone: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightThemeTokens.colors.background),
    ) {
        LightTopBar(
            center = LightTopBarCenter.Text("Export Logs"),
            modifier = Modifier.padding(bottom = 0.5f.gridUnitsAsDp()),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 1.5f.gridUnitsAsDp()),
        ) {
            ExportParagraph("You can export all your nutrition logs as a CSV file that opens in any spreadsheet.")
            LightText(text = "On your computer, sign in at", variant = LightTextVariant.Paragraph)
            LightText(
                text = "dashboard.thelightphone.com",
                variant = LightTextVariant.Paragraph,
                underline = true,
                modifier = Modifier.padding(bottom = 1f.gridUnitsAsDp()),
            )
            ExportParagraph("Then choose your phone and plug it in with a USB cable.")
            ExportParagraph(
                "Under Toolbox, open Nourish and choose Export nutrition logs.",
                bottomPadding = 0f,
            )
        }
        LightBottomBar(
            items = listOf(LightBarButton.Text(text = "UNDERSTOOD", onClick = onDone)),
        )
    }
}

@Composable
private fun ExportParagraph(text: String, bottomPadding: Float = 1f) {
    LightText(
        text = text,
        variant = LightTextVariant.Paragraph,
        modifier = Modifier.padding(bottom = bottomPadding.gridUnitsAsDp()),
    )
}

@Composable
private fun AttributionFooter(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4f.gridUnitsAsDp())
            .lightClickable(onClick = onClick)
            .padding(horizontal = 1f.gridUnitsAsDp()),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = buildAnnotatedString {
                append("Food data provided by\n")
                withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                    append("Open Food Facts")
                }
                append(".")
            },
            style = compactFineStyle(),
            color = LightThemeTokens.colors.content,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AttributionContent(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        LightTopBar(
            leftButton = LightBarButton.LightIcon(LightIcons.BACK, onClick = onBack),
            center = LightTopBarCenter.Text("Open Food Facts"),
            modifier = Modifier.padding(bottom = 1f.gridUnitsAsDp()),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 2f.gridUnitsAsDp()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.openfoodfacts),
                contentDescription = "Open Food Facts QR code",
                modifier = Modifier
                    .padding(top = 2f.gridUnitsAsDp())
                    .size(12f.gridUnitsAsDp()),
            )
            Text(
                text = "Open Food Facts is an open database of food products\n\n" +
                    "Scan the QR code or visit:\n" +
                    "https://world.openfoodfacts.org to learn more.",
                style = compactFineStyle(),
                color = LightThemeTokens.colors.content,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2f.gridUnitsAsDp()),
            )
        }
    }
}

@Composable
private fun compactFineStyle(): TextStyle {
    val base = LightThemeTokens.typography.fine
    return base.copy(
        fontSize = base.fontSize.value.designVerticalPxToSp(),
        lineHeight = (base.fontSize.value * 1.2f).designVerticalPxToSp(),
    )
}
