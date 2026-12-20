@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shihab.mukti.BuildConfig
import com.shihab.mukti.R
import com.shihab.mukti.Strings

private data class AboutLink(
    val icon: Int,
    val title: String,
    val subtitle: String,
    val url: String,
)

private val ABOUT_LINKS = listOf(
    AboutLink(
        icon = R.drawable.ic_facebook,
        title = "Facebook",
        subtitle = "Muhammad Shihab",
        url = "https://www.facebook.com/muhammadshihabjht",
    ),
    AboutLink(
        icon = R.drawable.ic_telegram,
        title = "Telegram",
        subtitle = "@shihabxai",
        url = "https://t.me/shihabxai",
    ),
    AboutLink(
        icon = R.drawable.ic_github,
        title = "GitHub",
        subtitle = "shihabxpro",
        url = "https://github.com/shihabxpro",
    ),
)

// Full-screen About leaf: a quiet brand hero, then the same expressive grouped stack the
// rest of the app uses — a Connect section with shape-morphing tonal buttons for the
// social links and an App info section with version and build details.
@Composable
internal fun AboutPage(
    strings: Strings,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val logoShape = MaterialShapes.Cookie9Sided.toShape()
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(8.dp))
        Surface(
            shape = logoShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(96.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "M",
                    style = MaterialTheme.typography.headlineLargeEmphasized,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Mukti",
            style = MaterialTheme.typography.headlineMediumEmphasized,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.aboutDescription,
            style = MaterialTheme.typography.bodyMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        Spacer(Modifier.height(28.dp))

        SettingsCard(
            icon = R.drawable.ic_link,
            title = strings.connect,
            description = strings.connectDescription,
            shape = segmentedStackShape(0, 1),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ABOUT_LINKS.forEach { link ->
                    AboutLinkButton(
                        link = link,
                        onClick = { uriHandler.openUri(link.url) },
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        SettingsCard(
            icon = R.drawable.ic_info,
            title = strings.appInfo,
            description = strings.appInfoDescription,
            shape = segmentedStackShape(1, 1),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AboutInfoRow(
                    icon = R.drawable.ic_tag,
                    title = strings.version,
                    value = BuildConfig.VERSION_NAME,
                )
                AboutInfoRow(
                    icon = R.drawable.ic_code,
                    title = strings.builtWithTitle,
                    value = strings.builtWith,
                )
            }
        }
    }
}

@Composable
private fun AboutLinkButton(
    link: AboutLink,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val badgeShape = MaterialShapes.Cookie4Sided.toShape()
    FilledTonalButton(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        elevation = null,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Translucent overlay instead of a fixed surface colour, so the badge keeps
            // contrast on the tonal button in every palette (light, dark, AMOLED, dynamic).
            Surface(
                shape = badgeShape,
                color = LocalContentColor.current.copy(alpha = 0.10f),
                contentColor = LocalContentColor.current,
                modifier = Modifier.size(40.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(link.icon),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = link.title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = link.subtitle,
                    style = MaterialTheme.typography.bodySmallEmphasized,
                    color = LocalContentColor.current.copy(alpha = 0.76f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun AboutInfoRow(
    icon: Int,
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val badgeShape = MaterialShapes.Cookie4Sided.toShape()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = badgeShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(40.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmallEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun AboutTopBar(
    title: String,
    backDescription: String,
    scrollState: TopAppBarState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val scrolled by remember(scrollState) {
        derivedStateOf { scrollState.overlappedFraction > 0.01f }
    }
    val scrollFraction by animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = motion.defaultEffectsSpec(),
        label = "aboutTopBarScrolled",
    )
    val containerColor = lerp(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.surfaceContainer,
        scrollFraction,
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor)
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(64.dp)
            .onSizeChanged { scrollState.heightOffsetLimit = -it.height.toFloat() },
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = backDescription,
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
