@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R

private const val MIN_POSTER_RATIO = 0.45f
private const val STACKED_FONT_SCALE = 1.3f

internal fun HomeRenderedSection.Video.portraitPosterRatio(): Float? {
    val media = poster
    val source = sources.firstOrNull()?.takeIf { it.width > 0 && it.height > it.width }
    if (source == null || media == null) return null
    val width = media.width ?: 0
    val height = media.height ?: 0
    return if (width > 0 && height > 0) {
        width.toFloat() / height
    } else {
        source.width.toFloat() / source.height
    }
}

internal fun usePortraitVideoFeature(width: Dp, height: Dp, ratio: Float, fontScale: Float): Boolean = when {
    width !in 288.dp..600.dp || height < 160.dp -> false
    ratio < MIN_POSTER_RATIO || ratio >= 1f -> false
    else -> fontScale < STACKED_FONT_SCALE
}

@Composable
internal fun PortraitVideoFeature(
    section: HomeRenderedSection.Video,
    coordinator: HomePlaybackCoordinator,
    modifier: Modifier,
    retry: Boolean,
    onPlay: () -> Unit
) {
    val spacing = LocalBrandSpacing.current
    val action = stringResource(if (retry) R.string.retry else R.string.home_video_play)
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(role = Role.Button, onClickLabel = action, onClick = onPlay)
            .testTag(HomeTestTags.videoPlay(section.stableId)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            Modifier.weight(1f).padding(spacing.generousDp.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.generousDp.dp)
        ) {
            HomeSectionHeading(section.title)
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.compactDp.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(if (retry) R.drawable.ic_refresh else R.drawable.ic_play),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.background(MaterialTheme.colorScheme.primary, CircleShape).padding(6.dp)
                        .size(16.dp)
                )
                Text(action, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        HomeV2Image(
            content = HomeV2ImageContent(checkNotNull(section.poster), section.altText, section.revisionKey),
            coordinator = coordinator,
            modifier = modifier.testTag(HomeTestTags.VIDEO_POSTER),
            contentScale = ContentScale.Fit,
            shape = RectangleShape
        )
    }
}
