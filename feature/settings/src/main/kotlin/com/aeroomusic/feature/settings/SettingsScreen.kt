package com.aeroomusic.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.aeroomusic.core.designsystem.components.AeroCard
import com.aeroomusic.core.designsystem.components.AeroCoverArt
import com.aeroomusic.core.designsystem.components.AeroGlassSurface
import com.aeroomusic.core.designsystem.components.AeroSkeleton
import com.aeroomusic.core.designsystem.components.AeroSkeletonLine
import com.aeroomusic.core.designsystem.components.AeroTag
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.model.ProviderAccount
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.components.AeroTabHeader
import com.aeroomusic.core.ui.state.EmptyState
import com.aeroomusic.core.ui.state.ErrorState
import com.aeroomusic.core.ui.state.OfflineState
import java.io.File

data class SettingsUiState(
    val provider: ProviderId = ProviderId.YOUTUBE_MUSIC,
    val account: ProviderAccount = ProviderAccount(provider = ProviderId.YOUTUBE_MUSIC, isSignedIn = false),
    val dynamicCoverColors: Boolean = true,
    val autoQueueEnabled: Boolean = true,
    val playbackSpeed: Float = 1.0f,
    val skipSilence: Boolean = false,
    val equalizerPreset: String = "off",
    val audioQuality: String = "high",
    val animationsEnabled: Boolean = true,
    val profileName: String = "",
    val profileAvatarPath: String? = null,
    val sleepTimerMinutes: Int? = null,
    val sleepTimerEndAtMs: Long? = null,
    val appVersion: String = "0.1.0",
    val pendingSwitch: ProviderId? = null,
    val isSwitching: Boolean = false,
    val notice: String? = null,
)

@Composable
fun SettingsScreen(
    state: UiState<SettingsUiState>,
    onDynamicColorsChange: (Boolean) -> Unit,
    onAutoQueueChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onOpenAttribution: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    onSkipSilenceChange: (Boolean) -> Unit = {},
    onCycleSpeed: () -> Unit = {},
    onCycleEqualizer: () -> Unit = {},
    onCycleSleepTimer: () -> Unit = {},
    onCycleQuality: () -> Unit = {},
    onSpeedSelected: (Float) -> Unit = {},
    onEqualizerSelected: (String) -> Unit = {},
    onSleepTimerSelected: (Int?) -> Unit = {},
    onQualitySelected: (String) -> Unit = {},
    onAnimationsChange: (Boolean) -> Unit = {},
    onProfileNameChange: (String) -> Unit = {},
    onProfileAvatarChange: (String?) -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        when (state) {
            is UiState.Content -> {
                SettingsContent(
                    state = state.data,
                    onDynamicColorsChange = onDynamicColorsChange,
                    onAutoQueueChange = onAutoQueueChange,
                    onOpenAttribution = onOpenAttribution,
                    onSkipSilenceChange = onSkipSilenceChange,
                    onCycleSpeed = onCycleSpeed,
                    onCycleEqualizer = onCycleEqualizer,
                    onCycleSleepTimer = onCycleSleepTimer,
                    onCycleQuality = onCycleQuality,
                    onSpeedSelected = onSpeedSelected,
                    onEqualizerSelected = onEqualizerSelected,
                    onSleepTimerSelected = onSleepTimerSelected,
                    onQualitySelected = onQualitySelected,
                    onAnimationsChange = onAnimationsChange,
                    onProfileNameChange = onProfileNameChange,
                    onProfileAvatarChange = onProfileAvatarChange,
                    bottomPadding = contentPadding.calculateBottomPadding(),
                )
            }
            UiState.Loading -> SettingsLoading()
            UiState.Empty -> Column(Modifier.fillMaxSize()) {
                AeroTabHeader(title = "Settings", modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = "Settings unavailable",
                        message = "Your preferences could not be loaded yet.",
                        icon = Icons.Rounded.GraphicEq,
                    )
                }
            }
            UiState.Offline -> Column(Modifier.fillMaxSize()) {
                AeroTabHeader(title = "Settings", modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
                OfflineState(onRetry = onRetry)
            }
            is UiState.Error -> Column(Modifier.fillMaxSize()) {
                AeroTabHeader(title = "Settings", modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
                ErrorState(message = state.message, onRetry = onRetry)
            }
        }
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onDynamicColorsChange: (Boolean) -> Unit,
    onAutoQueueChange: (Boolean) -> Unit,
    onOpenAttribution: (String) -> Unit,
    onSkipSilenceChange: (Boolean) -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleEqualizer: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onCycleQuality: () -> Unit,
    onSpeedSelected: (Float) -> Unit,
    onEqualizerSelected: (String) -> Unit,
    onSleepTimerSelected: (Int?) -> Unit,
    onQualitySelected: (String) -> Unit,
    onAnimationsChange: (Boolean) -> Unit,
    onProfileNameChange: (String) -> Unit,
    onProfileAvatarChange: (String?) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
) {
    var editingProfile by remember { mutableStateOf(false) }
    var nameDraft by remember { mutableStateOf("") }
    var choiceTarget by remember { mutableStateOf<ChoiceTarget?>(null) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onProfileAvatarChange(uri.toString())
    }

    var tab by rememberSaveable { mutableStateOf(SettingsTab.GENERAL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = bottomPadding + 20.dp),
    ) {
        Spacer(Modifier.height(10.dp))
        AeroTabHeader(
            title = "Settings",
            subtitle = "AerooMusic ${state.appVersion} \u00B7 personal build",
        )
        Spacer(Modifier.height(14.dp))
        SettingsTabs(
            selected = tab,
            onSelected = { tab = it },
        )
        Spacer(Modifier.height(16.dp))

        when (tab) {
            SettingsTab.GENERAL -> {
                ProfileCard(
                    name = state.profileName,
                    avatarPath = state.profileAvatarPath,
                    onClick = {
                        nameDraft = state.profileName
                        editingProfile = true
                    },
                )

                state.notice?.let { notice ->
                    Spacer(Modifier.height(12.dp))
                    AeroGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = AeroBrand.White.copy(alpha = 0.12f),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.labelLarge,
                            color = AeroBrand.White,
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
                SectionLabel("Queue", "How AerooMusic picks what plays next.", Icons.AutoMirrored.Rounded.QueueMusic)
                Spacer(Modifier.height(10.dp))
                ToggleRow(
                    title = "Auto queue by genre",
                    subtitle = "Keeps upcoming songs close to the genre of the song you picked.",
                    checked = state.autoQueueEnabled,
                    onCheckedChange = onAutoQueueChange,
                    icon = Icons.Rounded.Autorenew,
                )

                Spacer(Modifier.height(24.dp))
                SectionLabel("Playback", "Sound and timing tweaks for the active player.", Icons.Rounded.GraphicEq)
                Spacer(Modifier.height(10.dp))
                ToggleRow(
                    title = "Skip silence",
                    subtitle = "Jumps over quiet gaps in podcasts and live recordings.",
                    checked = state.skipSilence,
                    onCheckedChange = onSkipSilenceChange,
                    icon = Icons.Rounded.GraphicEq,
                )
                Spacer(Modifier.height(10.dp))
                ChoiceRow(
                    title = "Playback speed",
                    subtitle = "Applies to every track until changed.",
                    value = formatSpeed(state.playbackSpeed),
                    onClick = { choiceTarget = ChoiceTarget.SPEED },
                    icon = Icons.Rounded.Autorenew,
                )
                Spacer(Modifier.height(10.dp))
                ChoiceRow(
                    title = "Equalizer",
                    subtitle = "Applied to the player output. Device EQ support varies by phone.",
                    value = equalizerLabel(state.equalizerPreset),
                    onClick = { choiceTarget = ChoiceTarget.EQUALIZER },
                    icon = Icons.Rounded.GraphicEq,
                )
                Spacer(Modifier.height(10.dp))
                ChoiceRow(
                    title = "Audio quality",
                    subtitle = "Bitrate ceiling for streams and downloads. Best-effort if the source caps lower.",
                    value = qualityLabel(state.audioQuality),
                    onClick = { choiceTarget = ChoiceTarget.QUALITY },
                    icon = Icons.Rounded.MusicNote,
                )
                Spacer(Modifier.height(10.dp))
                ChoiceRow(
                    title = "Sleep timer",
                    subtitle = "Pauses playback after the selected time. Survives app restarts.",
                    value = state.sleepTimerMinutes?.let { minutes ->
                        val endAt = state.sleepTimerEndAtMs
                        if (endAt != null && endAt > System.currentTimeMillis()) {
                            val left = ((endAt - System.currentTimeMillis()) / 60_000L).coerceAtLeast(1L)
                            "$left min left"
                        } else {
                            "$minutes min"
                        }
                    } ?: "Off",
                    onClick = { choiceTarget = ChoiceTarget.SLEEP_TIMER },
                    icon = Icons.Rounded.Timer,
                )

                Spacer(Modifier.height(24.dp))
                SectionLabel("Appearance", "How the player looks while you listen.", Icons.Rounded.AutoAwesome)
                Spacer(Modifier.height(10.dp))
                ToggleRow(
                    title = "Dynamic cover colors",
                    subtitle = "Tints the background from the artwork that is playing.",
                    checked = state.dynamicCoverColors,
                    onCheckedChange = onDynamicColorsChange,
                    icon = Icons.Rounded.AutoAwesome,
                )
                Spacer(Modifier.height(10.dp))
                ToggleRow(
                    title = "Animations",
                    subtitle = "Smooth fades and pulsing loading placeholders.",
                    checked = state.animationsEnabled,
                    onCheckedChange = onAnimationsChange,
                    icon = Icons.Rounded.Autorenew,
                )
            }

            SettingsTab.DEVELOPER -> {
                DeveloperSupportTab(
                    state = state,
                    onOpenAttribution = onOpenAttribution,
                )
            }
        }
    }

    if (editingProfile) {
        GlassDialog(
            onDismiss = { editingProfile = false },
            title = "Edit profile",
            buttons = {
                TextButton(onClick = { editingProfile = false }) {
                    Text("Cancel", color = AeroBrand.OnDarkMuted)
                }
                TextButton(onClick = {
                    onProfileNameChange(nameDraft.trim())
                    editingProfile = false
                }) {
                    Text("Save", color = AeroBrand.Blush, fontWeight = FontWeight.Bold)
                }
            },
        ) {
            OutlinedTextField(
                value = nameDraft,
                onValueChange = { nameDraft = it.take(40) },
                singleLine = true,
                label = { Text("Display name") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AeroBrand.White,
                    unfocusedTextColor = AeroBrand.White,
                    focusedBorderColor = AeroBrand.Blush,
                    unfocusedBorderColor = AeroBrand.White.copy(alpha = 0.4f),
                    focusedLabelColor = AeroBrand.Blush,
                    unfocusedLabelColor = AeroBrand.OnDarkMuted,
                    cursorColor = AeroBrand.Blush,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { photoPicker.launch("image/*") }) {
                    Text("Choose photo", color = AeroBrand.Blush, fontWeight = FontWeight.Bold)
                }
                if (state.profileAvatarPath != null) {
                    TextButton(onClick = { onProfileAvatarChange(null) }) {
                        Text("Remove photo", color = AeroBrand.OnDarkMuted, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    choiceTarget?.let { target ->
        when (target) {
            ChoiceTarget.SPEED -> ChoiceDialog(
                title = "Playback speed",
                options = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).map { speed ->
                    ChoiceOption(speed, formatSpeed(speed))
                },
                isSelected = { kotlin.math.abs(it - state.playbackSpeed) < 0.01f },
                onSelect = { onSpeedSelected(it); choiceTarget = null },
                onDismiss = { choiceTarget = null },
            )
            ChoiceTarget.EQUALIZER -> ChoiceDialog(
                title = "Equalizer",
                options = listOf("off", "flat", "bass", "vocal", "treble", "rock", "pop", "jazz", "classical", "electronic").map { preset ->
                    ChoiceOption(preset, equalizerLabel(preset))
                },
                isSelected = { it == state.equalizerPreset },
                onSelect = { onEqualizerSelected(it); choiceTarget = null },
                onDismiss = { choiceTarget = null },
            )
            ChoiceTarget.QUALITY -> ChoiceDialog(
                title = "Audio quality",
                options = listOf(
                    ChoiceOption("low", "Low", "64 kbps"),
                    ChoiceOption("normal", "Normal", "128 kbps"),
                    ChoiceOption("high", "High", "256 kbps"),
                    ChoiceOption("max", "Best available", "Highest bitrate the stream offers"),
                ),
                isSelected = { it == state.audioQuality },
                onSelect = { onQualitySelected(it); choiceTarget = null },
                onDismiss = { choiceTarget = null },
            )
            ChoiceTarget.SLEEP_TIMER -> ChoiceDialog(
                title = "Sleep timer",
                options = listOf<Int?>(null, 15, 30, 45, 60).map { minutes ->
                    ChoiceOption(minutes, minutes?.let { "$it minutes" } ?: "Off")
                },
                isSelected = { it == state.sleepTimerMinutes },
                onSelect = { onSleepTimerSelected(it); choiceTarget = null },
                onDismiss = { choiceTarget = null },
            )
        }
    }
}

private enum class ChoiceTarget { SPEED, EQUALIZER, QUALITY, SLEEP_TIMER }

private enum class SettingsTab(val label: String) {
    GENERAL("General"),
    DEVELOPER("Developer & Support"),
}

private data class ChoiceOption<T>(val value: T, val label: String, val hint: String? = null)

@Composable
private fun SettingsTabs(
    selected: SettingsTab,
    onSelected: (SettingsTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(AeroBrand.White.copy(alpha = 0.12f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SettingsTab.entries.forEach { tab ->
            val isSelected = tab == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (isSelected) AeroBrand.White else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelected(tab) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) AeroBrand.Ink else AeroBrand.White,
                    fontWeight = FontWeight.W800,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DeveloperSupportTab(
    state: SettingsUiState,
    onOpenAttribution: (String) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        SectionLabel("Developer", "The hands behind AerooMusic.", Icons.Rounded.Person)
        Spacer(Modifier.height(10.dp))
        AeroGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = AeroBrand.White.copy(alpha = 0.10f),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.Person)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "KanaeL Dev",
                        style = MaterialTheme.typography.titleLarge,
                        color = AeroBrand.White,
                        fontWeight = FontWeight.W800,
                    )
                    Text(
                        text = "Developer & maintainer",
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.OnDarkMuted,
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionLabel("Support", "Keep the project running.", Icons.Rounded.FavoriteBorder)
        Spacer(Modifier.height(10.dp))
        AeroGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable(role = Role.Button) { onOpenAttribution("https://saweria.co/pikalngr") },
            shape = RoundedCornerShape(24.dp),
            color = AeroBrand.White.copy(alpha = 0.14f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.Favorite)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Support AerooMusic",
                        style = MaterialTheme.typography.titleSmall,
                        color = AeroBrand.White,
                        fontWeight = FontWeight.W800,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Donate via Saweria \u00B7 saweria.co/pikalngr",
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.OnDarkMuted,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = AeroBrand.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionLabel("Attribution", "Sources and credits.", Icons.Rounded.MusicNote)
        Spacer(Modifier.height(10.dp))
        AeroGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = AeroBrand.White.copy(alpha = 0.1f),
            contentPadding = PaddingValues(16.dp),
        ) {
            Column {
                AttributionLine("YouTube Music", "Unofficial access for personal use. AerooMusic is not affiliated with YouTube or Google.")
                Spacer(Modifier.height(10.dp))
                AttributionLine("Last.fm", "Genre tags and similarity data come from the Last.fm API.")
            }
        }
    }
}

@Composable
private fun IconBadge(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AeroBrand.White.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AeroBrand.Blush,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<ChoiceOption<T>>,
    isSelected: (T) -> Boolean,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    GlassDialog(
        onDismiss = onDismiss,
        title = title,
        buttons = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = AeroBrand.Blush, fontWeight = FontWeight.Bold)
            }
        },
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            options.forEach { option ->
                val selected = isSelected(option.value)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) AeroBrand.White.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable(role = Role.RadioButton) { onSelect(option.value) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = AeroBrand.White,
                            fontWeight = if (selected) FontWeight.W800 else FontWeight.Medium,
                        )
                        option.hint?.let { hint ->
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.labelSmall,
                                color = AeroBrand.OnDarkMuted,
                            )
                        }
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = AeroBrand.Blush,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassDialog(
    onDismiss: () -> Unit,
    title: String,
    buttons: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = AeroBrand.Deep.copy(alpha = 0.86f),
            contentColor = AeroBrand.White,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
            shadowElevation = 18.dp,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = AeroBrand.White,
                    fontWeight = FontWeight.W800,
                )
                Spacer(Modifier.height(12.dp))
                content()
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    content = buttons,
                )
            }
        }
    }
}

@Composable
private fun ProfileCard(
    name: String,
    avatarPath: String?,
    onClick: () -> Unit,
) {
    val displayName = name.trim().ifBlank { "Set your name" }
    val imageUri = avatarPath?.takeIf { it.isNotBlank() }?.let { File(it).toURI().toString() }
    AeroCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AeroCoverArt(
                imageUrl = imageUri,
                title = displayName,
                modifier = Modifier.size(54.dp),
                shape = CircleShape,
                seed = displayName,
                contentDescription = "Profile photo",
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = AeroBrand.White,
                )
                Text(
                    text = "Tap to edit name and profile photo",
                    style = MaterialTheme.typography.bodySmall,
                    color = AeroBrand.OnDarkMuted,
                )
            }
        }
    }
}

@Composable
private fun AccountCard(account: ProviderAccount) {
    AeroCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(AeroBrand.Ink),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = AeroBrand.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = account.provider.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = AeroBrand.Ink,
                )
                Text(
                    text = "No Google account needed",
                    style = MaterialTheme.typography.bodySmall,
                    color = AeroBrand.InkMuted,
                )
            }
            AeroTag(
                text = "Built in",
                containerColor = AeroBrand.CardMuted,
                contentColor = AeroBrand.Ink,
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    AeroGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = AeroBrand.White.copy(alpha = 0.09f),
        contentPadding = PaddingValues(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon?.let {
                IconBadge(it)
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = AeroBrand.White,
                    fontWeight = FontWeight.W800,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = AeroBrand.Ink,
                    checkedTrackColor = AeroBrand.White,
                    checkedBorderColor = AeroBrand.White,
                    uncheckedThumbColor = AeroBrand.White,
                    uncheckedTrackColor = AeroBrand.White.copy(alpha = 0.12f),
                    uncheckedBorderColor = AeroBrand.White.copy(alpha = 0.45f),
                ),
            )
        }
    }
}

@Composable
private fun ChoiceRow(
    title: String,
    subtitle: String,
    value: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    AeroGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = AeroBrand.White.copy(alpha = 0.09f),
        contentPadding = PaddingValues(start = 12.dp, end = 10.dp, top = 14.dp, bottom = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon?.let {
                IconBadge(it)
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = AeroBrand.White,
                    fontWeight = FontWeight.W800,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = AeroBrand.White,
                fontWeight = FontWeight.W800,
                maxLines = 1,
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Open options",
                tint = AeroBrand.OnDarkMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun formatSpeed(speed: Float): String {
    val rounded = (speed * 100f).toInt() / 100f
    return if (rounded == rounded.toInt().toFloat()) "${rounded.toInt()}.0x" else "${rounded}x"
}

private fun equalizerLabel(preset: String): String = when (preset) {
    "flat" -> "Flat"
    "bass" -> "Bass"
    "vocal" -> "Vocal"
    "treble" -> "Treble"
    "rock" -> "Rock"
    "pop" -> "Pop"
    "jazz" -> "Jazz"
    "classical" -> "Classical"
    "electronic" -> "Electronic"
    else -> "Off"
}

private fun qualityLabel(quality: String): String = when (quality) {
    "low" -> "Low · 64 kbps"
    "normal" -> "Normal · 128 kbps"
    "max" -> "Best available"
    else -> "High · 256 kbps"
}

@Composable
private fun PillAction(
    text: String,
    filled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (filled) AeroBrand.Ink else AeroBrand.CardMuted)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (filled) AeroBrand.White else AeroBrand.Ink,
        )
    }
}

@Composable
private fun SectionLabel(
    title: String,
    caption: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        icon?.let {
            IconBadge(it)
            Spacer(Modifier.width(10.dp))
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = AeroBrand.White,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelMedium,
                color = AeroBrand.OnDarkMuted,
            )
        }
    }
}

@Composable
private fun AttributionLine(title: String, body: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = AeroBrand.White,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.labelMedium,
            color = AeroBrand.OnDarkMuted,
        )
    }
}

@Composable
private fun SettingsLoading() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(18.dp))
        AeroSkeletonLine(widthFraction = 0.45f, height = 28.dp)
        Spacer(Modifier.height(20.dp))
        AeroSkeleton(modifier = Modifier.fillMaxWidth().height(120.dp), shape = RoundedCornerShape(24.dp))
        Spacer(Modifier.height(20.dp))
        repeat(2) {
            AeroSkeleton(modifier = Modifier.fillMaxWidth().height(72.dp), shape = RoundedCornerShape(24.dp))
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(10.dp))
        AeroSkeleton(modifier = Modifier.fillMaxWidth().height(76.dp), shape = RoundedCornerShape(24.dp))
    }
}
