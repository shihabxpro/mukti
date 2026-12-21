@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui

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
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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

// Full-screen About leaf. The hero sits on the page surface, then Developer and Support ride
// a slightly deeper surfaceContainerLow band with soft wave edges, while Connect and Privacy
// rest on the plain surface between them. The gentle tonal step under each wave is what
// marks a section boundary — no divider lines, no nested containers around titles.
@Composable
internal fun AboutPage(
    strings: Strings,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                // The cookie polygon turns; the "M" stays upright, so it reads as an app icon
                // on a living shape rather than a spinning glyph.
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
        }

        // Developer: an expressive avatar shape standing in for a photo, with a small code
        // badge tucked into its corner so the card still reads as "the person who builds it".
        AboutBand(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            AboutSectionLabel(icon = R.drawable.ic_person, title = strings.developer)
            Spacer(Modifier.height(12.dp))
            DeveloperCard(strings = strings)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 22.dp),
        ) {
            AboutSectionLabel(icon = R.drawable.ic_link, title = strings.connect)
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // Same connected-strip language as the Rank list: one tonal stack, outer
                // corners large, facing corners small.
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
        }

        AboutBand(color = MaterialTheme.colorScheme.surfaceContainerLow) {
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
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 32.dp),
        ) {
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
}

// A full-width tonal band whose top and bottom edges ripple in a gentle wave, so a section
// reads as its own stretch of paper without a hard divider line. Content keeps its own
// horizontal padding and sits clear of the waves.
@Composable
private fun AboutBand(
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val w = size.width
                val h = size.height
                val a = 12.dp.toPx()
                val path = Path().apply {
                    moveTo(0f, a * 0.55f)
                    cubicTo(w * 0.08f, a * 0.05f, w * 0.20f, 0f, w * 0.31f, a * 0.5f)
                    cubicTo(w * 0.42f, a, w * 0.55f, a, w * 0.66f, a * 0.5f)
                    cubicTo(w * 0.76f, a * 0.05f, w * 0.90f, 0f, w, a * 0.55f)
                    lineTo(w, h - a * 0.45f)
                    cubicTo(w * 0.90f, h, w * 0.78f, h - a * 0.05f, w * 0.67f, h - a * 0.5f)
                    cubicTo(w * 0.55f, h - a, w * 0.42f, h - a, w * 0.30f, h - a * 0.5f)
                    cubicTo(w * 0.20f, h - a * 0.05f, w * 0.08f, h - a * 0.1f, 0f, h - a * 0.55f)
                    close()
                }
                drawPath(path, color)
            }
            .padding(horizontal = 16.dp)
            .padding(top = 28.dp, bottom = 30.dp),
        content = content,
    )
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
                                shape = MaterialShapes.Cookie9Sided.toShape(),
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
                    shape = MaterialShapes.Cookie4Sided.toShape(),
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
                shape = MaterialShapes.Cookie4Sided.toShape(),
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
            shape = MaterialShapes.Cookie4Sided.toShape(),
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
