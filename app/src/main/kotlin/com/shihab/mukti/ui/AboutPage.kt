@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

// Full-screen About leaf. The page reads as one quiet column: a brand hero, then section
// labels that sit directly on the page surface (no card around a title), then the content
// they introduce — cardless tonal buttons for the social links, and a single tonal card for
// the app facts. Sections are separated by space, not by nested containers.
@Composable
internal fun AboutPage(
    strings: Strings,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            // The cookie polygon turns; the "M" stays upright, so it reads as an app icon on
            // a living shape rather than a spinning glyph.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .shapeSpin()
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialShapes.Cookie9Sided.toShape(),
                    ),
            )
            Text(
                text = "M",
                style = MaterialTheme.typography.headlineLargeEmphasized,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Mukti",
            style = MaterialTheme.typography.headlineLargeEmphasized,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${strings.version} ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = strings.aboutDescription,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )

        Spacer(Modifier.height(32.dp))
        AboutSectionLabel(icon = R.drawable.ic_link, title = strings.connect)
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ABOUT_LINKS.forEach { link ->
                AboutLinkButton(
                    link = link,
                    onClick = { uriHandler.openUri(link.url) },
                )
            }
        }

        Spacer(Modifier.height(32.dp))
        AboutSectionLabel(icon = R.drawable.ic_info, title = strings.appInfo)
        Spacer(Modifier.height(12.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = segmentedStackShape(0, 0),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AboutInfoRow(title = strings.version, value = BuildConfig.VERSION_NAME)
                AboutInfoRow(title = strings.packageLabel, value = BuildConfig.APPLICATION_ID)
                AboutInfoRow(title = strings.builtWithTitle, value = strings.builtWith)
            }
        }
    }
}

// Section label outside any container: a small brand badge and a compact title, aligned with
// the card padding below it so the label and its content share one left edge.
@Composable
private fun AboutSectionLabel(
    icon: Int,
    title: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = MaterialShapes.Cookie4Sided.toShape(),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(28.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmallEmphasized,
        )
    }
}

@Composable
private fun AboutLinkButton(
    link: AboutLink,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                shape = MaterialShapes.Cookie4Sided.toShape(),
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

// One fact per line: label on the leading edge, value on the trailing edge.
@Composable
private fun AboutInfoRow(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmallEmphasized,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
        )
    }
}
