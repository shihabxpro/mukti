@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.toPath
import androidx.compose.material3.toShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.core.view.WindowCompat
import com.shihab.mukti.BuildConfig
import com.shihab.mukti.Language
import com.shihab.mukti.LanguageSetting
import com.shihab.mukti.MuktiTheme
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.ThemeMode
import com.shihab.mukti.ThemePalette
import com.shihab.mukti.data.ResetEvent
import com.shihab.mukti.paletteHint
import com.shihab.mukti.paletteName
import com.shihab.mukti.paletteSwatch
import com.shihab.mukti.stringsFor
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import android.text.format.DateFormat as AndroidDateFormat

@Composable
internal fun SettingsPage(
    strings: Strings,
    darkTheme: Boolean,
    themeMode: ThemeMode,
    languageSetting: LanguageSetting,
    language: Language,
    dynamicColor: Boolean,
    amoledDark: Boolean,
    palette: ThemePalette,
    journeyStartMillis: Long?,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (LanguageSetting) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAmoledDarkChange: (Boolean) -> Unit,
    onPaletteChange: (ThemePalette) -> Unit,
    onAdjustJourneyStart: (Long) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showStartPicker by remember { mutableStateOf(false) }
    var showPaletteDialog by remember { mutableStateOf(false) }
    // Expressive grouped stack: each section is a segment of one stack, 4dp apart, with the
    // outer top and bottom of the whole stack large and the inner corners small.
    val lastSection = if (journeyStartMillis != null) 3 else 2
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SettingsCard(
            icon = R.drawable.ic_palette,
            title = strings.appearance,
            description = strings.appearanceDescription,
            shape = segmentedStackShape(0, lastSection),
        ) {
            val modes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
            ExpressiveSegmentedControl(
                options = modes,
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
            Spacer(Modifier.height(14.dp))
            PaletteRow(
                palette = palette,
                language = language,
                dynamicColor = dynamicColor,
                darkTheme = darkTheme,
                onClick = { showPaletteDialog = true },
            )
        }

        SettingsCard(
            icon = R.drawable.ic_language,
            title = strings.language,
            description = strings.languageDescription,
            shape = segmentedStackShape(1, lastSection),
        ) {
            ExpressiveSegmentedControl(
                options = LanguageSetting.entries.toList(),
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
                        shape = MaterialShapes.Cookie4Sided.toShape(),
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

    if (showPaletteDialog) {
        PalettePickerDialog(
            strings = strings,
            language = language,
            palette = palette,
            darkTheme = darkTheme,
            dynamicColor = dynamicColor,
            onSelect = onPaletteChange,
            onDismiss = { showPaletteDialog = false },
        )
    }
}

// Dev palette row: a quiet pill on the page tone (same step as the unchecked segments), with
// the live swatch and the palette name. Disabled while dynamic color owns the scheme, since
// wallpaper colors would override any pick made here.
@Composable
private fun PaletteRow(
    palette: ThemePalette,
    language: Language,
    dynamicColor: Boolean,
    darkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = !dynamicColor
    val strings = stringsFor(language)
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PaletteSwatch(palette = palette, darkTheme = darkTheme)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = paletteName(palette, language),
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    },
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (enabled) {
                        "${strings.palette} · ${paletteHint(palette, language)}"
                    } else {
                        strings.paletteDynamicOn
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.38f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// Palette sample drawn from the palette's own tones: the page surface as a soft pill with
// three accent dots on top — primary, secondary container, tertiary container. Follows the
// active theme's brightness so light and dark previews show what the user will actually see.
@Composable
private fun PaletteSwatch(
    palette: ThemePalette,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    pillWidth: Dp = 56.dp,
    pillHeight: Dp = 30.dp,
    dot: Dp = 16.dp,
) {
    val colors = paletteSwatch(palette, darkTheme)
    Box(
        modifier = modifier
            .size(width = pillWidth, height = pillHeight)
            .background(colors[0], RoundedCornerShape(percent = 50)),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.size(dot).background(colors[1], CircleShape))
            Box(Modifier.size(dot).background(colors[2], CircleShape))
            Box(Modifier.size(dot).background(colors[3], CircleShape))
        }
    }
}

// Single-choice palette list. Tapping a row applies it to the whole app immediately (the
// dialog stays open so the preview is live) and OK closes; the selected row carries the
// sage container and a primary check.
@Composable
private fun PalettePickerDialog(
    strings: Strings,
    language: Language,
    palette: ThemePalette,
    darkTheme: Boolean,
    dynamicColor: Boolean,
    onSelect: (ThemePalette) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = strings.paletteDialogTitle,
                style = MaterialTheme.typography.headlineSmallEmphasized,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (dynamicColor) strings.paletteDynamicOn else strings.paletteDialogDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                ThemePalette.entries.forEach { option ->
                    val selected = option == palette
                    Surface(
                        onClick = { onSelect(option) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            Color.Transparent
                        },
                        contentColor = if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PaletteSwatch(
                                palette = option,
                                darkTheme = darkTheme,
                                pillWidth = 48.dp,
                                pillHeight = 26.dp,
                                dot = 14.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = paletteName(option, language),
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                )
                                Text(
                                    text = paletteHint(option, language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (selected) {
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    painter = painterResource(R.drawable.ic_check),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = strings.ok,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
        },
    )
}

/**
 * Material 3 Expressive single-select button group: real [ButtonGroup] + [ToggleButton]s in
 * the connected shapes (leading / middle / trailing), so pressing one expands it and
 * compresses its neighbours, and each toggle morphs its own shape on press. Flat by design —
 * no elevation, and the checked state uses the primary fill while unchecked stays tonal.
 */
@Composable
internal fun <T> ExpressiveSegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: @Composable (T) -> String,
    optionIcon: (T) -> Int? = { null },
) {
    val labels = options.map { optionLabel(it) }
    val icons = options.map { optionIcon(it) }
    val connectedShapes = options.indices.map { index ->
        when {
            options.size == 1 || index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
            index == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        }
    }
    // Icon+label segments need the tighter horizontal padding, otherwise labels like
    // "System" truncate inside the equal-width group.
    val iconPadding = if (options.any { optionIcon(it) != null }) 4.dp else 10.dp
    val interactions = remember(options.size) { List(options.size) { MutableInteractionSource() } }
    ButtonGroup(
        overflowIndicator = { menuState ->
            ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
        },
        modifier = modifier,
        expandedRatio = 1f,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        val group = this
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            val label = labels[index]
            val shapes = connectedShapes[index]
            val iconRes = icons[index]
            val toggleIcon: (@Composable () -> Unit)? = if (iconRes != null) {
                { Icon(painter = painterResource(iconRes), contentDescription = null) }
            } else {
                null
            }
            customItem(
                buttonGroupContent = {
                    ToggleButton(
                        checked = isSelected,
                        onCheckedChange = { if (!isSelected) onSelect(option) },
                        buttonSize = ToggleButtonSize.Medium,
                        icon = toggleIcon,
                        shapes = shapes,
                        // The section card sits on surfaceContainer now, and the stock unchecked
                        // toggle is also surfaceContainer, so it vanished into the card. Lift the
                        // unchecked segment one tonal step to surfaceContainerHigh to keep the
                        // previous visible-segment contrast without adding borders.
                        colors = ToggleButtonDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        elevation = null,
                        contentPadding = PaddingValues(horizontal = iconPadding),
                        interactionSource = interactions[index],
                        modifier = with(group) {
                            Modifier
                                .weight(1f)
                                .animateWidth(
                                    interactionSource = interactions[index],
                                    compressionLimit = 10.dp,
                                )
                        }
                            .height(48.dp)
                            .semantics { role = Role.RadioButton },
                    ) {
                        Text(
                            text = label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                menuContent = {
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            onSelect(option)
                            it.dismiss()
                        },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    painter = painterResource(R.drawable.ic_check),
                                    contentDescription = null,
                                )
                            }
                        } else {
                            null
                        },
                    )
                },
            )
        }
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
            shape = MaterialShapes.Cookie4Sided.toShape(),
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
// The whole row is the toggle target so the state is announced once with its label.
@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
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
    val logoShape = MaterialShapes.Cookie9Sided.toShape()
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
                            shape = logoShape,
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
