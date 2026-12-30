@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shihab.mukti.R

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
    // ButtonGroupDefaults.connected*ButtonShapes() are @Composable calls, so they must stay
    // in composition rather than inside a remember calculation.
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
                        // The section card sits on surfaceContainer, and the stock unchecked
                        // toggle is also surfaceContainer, so it vanished into the card. Lift the
                        // unchecked segment to surfaceContainerHighest so it reads as a separate
                        // pill against the card without adding borders.
                        colors = ToggleButtonDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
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
