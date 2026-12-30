@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.about

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shihab.mukti.BuildConfig
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.ui.components.IconBadgeShape
import com.shihab.mukti.ui.components.rankItemShape
import com.shihab.mukti.ui.components.segmentedStackShape
import com.shihab.mukti.ui.components.shapeSpin

private const val DEVELOPER_NAME = "Muhammad Shihab"
private const val BKASH_NUMBER = "01614998052"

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
// they introduce — developer, connect, support, and the privacy facts. Sections are
// separated by space, not by nested containers.
@Composable
internal fun AboutPage(
    strings: Strings,
    modifier: Modifier = Modifier,
    onOpenWhatsNew: () -> Unit = {},
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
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
                        shape = IconBadgeShape,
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
            text = strings.appName,
            style = MaterialTheme.typography.headlineLargeEmphasized,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${strings.version} ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        TextButton(onClick = onOpenWhatsNew) {
            Text(
                text = strings.whatsNewSee,
                style = MaterialTheme.typography.labelLargeEmphasized,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.aboutDescription,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )

        Spacer(Modifier.height(32.dp))
        // Developer: an expressive avatar shape standing in for a photo, with a small code
        // badge tucked into its corner so the card still reads as "the person who builds it".
        AboutSectionLabel(icon = R.drawable.ic_person, title = strings.developer)
        Spacer(Modifier.height(12.dp))
        DeveloperCard(strings = strings)

        Spacer(Modifier.height(32.dp))
        AboutSectionLabel(icon = R.drawable.ic_link, title = strings.connect)
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Same connected-strip language as the Rank list: one tonal stack, outer corners
            // large, facing corners small.
            ABOUT_LINKS.forEachIndexed { index, link ->
                AboutStripRow(
                    icon = link.icon,
                    title = link.title,
                    subtitle = link.subtitle,
                    shape = rankItemShape(index, ABOUT_LINKS.size),
                    badgeColor = if (index % 2 == 0) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    badgeContentColor = if (index % 2 == 0) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    },
                    trailingIcon = R.drawable.ic_arrow_forward,
                    onClick = { uriHandler.openUri(link.url) },
                )
            }
        }

        Spacer(Modifier.height(32.dp))
        AboutSectionLabel(icon = R.drawable.ic_heart, title = strings.support)
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AboutStripRow(
                icon = R.drawable.ic_heart,
                title = strings.supportBkash,
                subtitle = strings.supportBkashSubtitle,
                shape = rankItemShape(0, 2),
                badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                trailingIcon = R.drawable.ic_copy,
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("bKash", BKASH_NUMBER))
                    Toast.makeText(context, strings.copied, Toast.LENGTH_SHORT).show()
                },
            )
            AboutStripRow(
                icon = R.drawable.ic_share,
                title = strings.share,
                subtitle = strings.shareSubtitle,
                shape = rankItemShape(1, 2),
                badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                trailingIcon = R.drawable.ic_arrow_forward,
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, strings.shareText)
                    }
                    context.startActivity(Intent.createChooser(send, strings.share))
                },
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = strings.supportNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        Spacer(Modifier.height(32.dp))
        AboutSectionLabel(icon = R.drawable.ic_lock, title = strings.privacy)
        Spacer(Modifier.height(12.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = segmentedStackShape(0, 0),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                PrivacyRow(text = strings.privacyOffline)
                PrivacyRow(text = strings.privacyNoInternet)
                PrivacyRow(text = strings.privacyNoAds)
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
            shape = IconBadgeShape,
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

// Developer card: the avatar sits on a nine-lobed cookie that gently turns, with a small
// four-lobed code badge overlapping its corner — the stand-in portrait and the "who builds
// this" marker live in the same expressive shape family as the app hero.
@Composable
private fun DeveloperCard(
    strings: Strings,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = segmentedStackShape(0, 0),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(64.dp)) {
                Box(modifier = Modifier.size(56.dp)) {
                    // Only the cookie polygon turns; the person glyph on top stays upright.
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .shapeSpin()
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = IconBadgeShape,
                            ),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_person),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(30.dp),
                    )
                }
                Surface(
                    shape = IconBadgeShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .size(26.dp)
                        .align(Alignment.BottomEnd),
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_code),
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DEVELOPER_NAME,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = strings.developerRole,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// One row of a connected tonal strip: cookie badge, title + subtitle, trailing glyph.
// Pressing dips the row slightly on the spatial spring while the ripple does its usual work.
@Composable
private fun AboutStripRow(
    icon: Int,
    title: String,
    subtitle: String,
    shape: Shape,
    badgeColor: Color,
    badgeContentColor: Color,
    trailingIcon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = motion.defaultSpatialSpec(),
        label = "stripPress",
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val s = 1f - 0.03f * pressProgress
                scaleX = s
                scaleY = s
            },
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = IconBadgeShape,
                color = badgeColor,
                contentColor = badgeContentColor,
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
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(trailingIcon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// One promise per line: a small check badge on the leading edge, the fact beside it.
@Composable
private fun PrivacyRow(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = IconBadgeShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(26.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}
