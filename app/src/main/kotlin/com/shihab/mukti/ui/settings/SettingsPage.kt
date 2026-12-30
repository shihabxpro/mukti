@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shihab.mukti.BuildConfig
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.data.model.Language
import com.shihab.mukti.data.model.LanguageSetting
import com.shihab.mukti.data.model.ThemeMode
import com.shihab.mukti.ui.common.formatStartDate
import com.shihab.mukti.ui.common.formatStartTime
import com.shihab.mukti.ui.components.ExpressiveSegmentedControl
import com.shihab.mukti.ui.components.FloatingToolbarContentClearance
import com.shihab.mukti.ui.components.IconBadgeShape
import com.shihab.mukti.ui.components.segmentedStackShape
import com.shihab.mukti.ui.components.shapeSpin
import com.shihab.mukti.ui.dialogs.JourneyStartPickerDialog

private val THEME_MODES = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)

@Composable
internal fun SettingsPage(
    strings: Strings,
    themeMode: ThemeMode,
    languageSetting: LanguageSetting,
    language: Language,
    dynamicColor: Boolean,
    amoledDark: Boolean,
    journeyStartMillis: Long?,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (LanguageSetting) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAmoledDarkChange: (Boolean) -> Unit,
    onAdjustJourneyStart: (Long) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showStartPicker by remember { mutableStateOf(false) }
    // Expressive grouped stack: each section is a segment of one stack, 4dp apart, with the
    // outer top and bottom of the whole stack large and the inner corners small.
    val lastSection = if (journeyStartMillis != null) 3 else 2
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = FloatingToolbarContentClearance),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SettingsCard(
            icon = R.drawable.ic_palette,
            title = strings.appearance,
            description = strings.appearanceDescription,
            shape = segmentedStackShape(0, lastSection),
        ) {
            ExpressiveSegmentedControl(
                options = THEME_MODES,
                selected = themeMode,
                onSelect = onThemeModeChange,
                modifier = Modifier.fillMaxWidth(),
                optionLabel = { mode ->
                    when (mode) {
                        ThemeMode.SYSTEM -> strings.system
                        ThemeMode.LIGHT -> strings.light
                        ThemeMode.DARK -> strings.dark
                    }
                },
                optionIcon = { mode ->
                    when (mode) {
                        ThemeMode.SYSTEM -> R.drawable.ic_theme_system
                        ThemeMode.LIGHT -> R.drawable.ic_light_mode
                        ThemeMode.DARK -> R.drawable.ic_dark_mode
                    }
                },
            )
            Spacer(Modifier.height(18.dp))
            SettingsSwitchRow(
                title = strings.dynamicColor,
                description = strings.dynamicColorDescription,
                checked = dynamicColor,
                onCheckedChange = onDynamicColorChange,
            )
            Spacer(Modifier.height(14.dp))
            SettingsSwitchRow(
                title = strings.amoledDark,
                description = strings.amoledDarkDescription,
                checked = amoledDark,
                onCheckedChange = onAmoledDarkChange,
            )
        }

        SettingsCard(
            icon = R.drawable.ic_language,
            title = strings.language,
            description = strings.languageDescription,
            shape = segmentedStackShape(1, lastSection),
        ) {
            ExpressiveSegmentedControl(
                options = LanguageSetting.entries,
                selected = languageSetting,
                onSelect = onLanguageChange,
                modifier = Modifier.fillMaxWidth(),
                optionLabel = { setting ->
                    when (setting) {
                        LanguageSetting.SYSTEM -> strings.system
                        LanguageSetting.ENGLISH -> Language.ENGLISH.label
                        LanguageSetting.BENGALI -> Language.BENGALI.label
                    }
                },
            )
        }

        if (journeyStartMillis != null) {
            SettingsCard(
                icon = R.drawable.ic_calendar,
                title = strings.journeyStart,
                description = strings.journeyStartDescription,
                shape = segmentedStackShape(2, lastSection),
            ) {
                FilledTonalButton(
                    onClick = { showStartPicker = true },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp),
                    elevation = null,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.startedOn,
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = LocalContentColor.current.copy(alpha = 0.78f),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${formatStartDate(journeyStartMillis, language)} · ${
                                formatStartTime(journeyStartMillis, language)
                            }",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = IconBadgeShape,
                        color = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_edit),
                                contentDescription = strings.edit,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        AboutSegment(
            strings = strings,
            shape = segmentedStackShape(lastSection, lastSection),
            onClick = onOpenAbout,
        )
    }

    if (showStartPicker && journeyStartMillis != null) {
        JourneyStartPickerDialog(
            strings = strings,
            language = language,
            initialMillis = journeyStartMillis,
            adjusting = true,
            onConfirm = { picked ->
                showStartPicker = false
                onAdjustJourneyStart(picked)
            },
            onDismiss = { showStartPicker = false },
        )
    }
}

@Composable
internal fun SettingsCard(
    icon: Int,
    title: String,
    description: String,
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            SectionHeader(icon = icon, title = title, description = description)
            Spacer(Modifier.height(20.dp))
            content()
        }
    }
}

@Composable
internal fun SectionHeader(icon: Int, title: String, description: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = IconBadgeShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(44.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// A flat setting row: label and explanation on the left, Material switch on the right.
// The whole row is the toggle target so the state is announced once with its label. The
// pressed state layer is clipped to a rounded pill that bleeds 12dp past the card's content
// padding on both sides; without that it shows as a grey rectangle cut off at the text column.
@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bleed = 12.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val bleedPx = bleed.roundToPx()
                val width = constraints.maxWidth + bleedPx * 2
                val placeable = measurable.measure(
                    constraints.copy(minWidth = width, maxWidth = width),
                )
                layout(constraints.maxWidth, placeable.height) {
                    placeable.place(-bleedPx, 0)
                }
            }
            .clip(RoundedCornerShape(22.dp))
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .heightIn(min = 48.dp)
            .padding(horizontal = bleed),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmallEmphasized,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
        )
    }
}

// Last segment of the Settings stack: opens the full-screen About leaf.
@Composable
internal fun AboutSegment(
    strings: Strings,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                // The cookie turns; the "M" stays upright.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .shapeSpin()
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = IconBadgeShape,
                        ),
                )
                Text(
                    text = "M",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.about,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                Text(
                    text = "${strings.version} ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
