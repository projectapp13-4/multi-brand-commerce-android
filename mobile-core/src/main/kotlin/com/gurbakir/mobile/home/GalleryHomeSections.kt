@file:Suppress("FunctionNaming", "LongMethod", "MagicNumber")

package com.gurbakir.mobile.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandEditorialTypography
import com.gurbakir.foundation.ui.LocalBrandProductTypography
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.product.ArtworkImage
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState
import com.gurbakir.mobile.wishlist.WishlistProductIconButton
import com.gurbakir.mobile.wishlist.productAction

internal fun HomeFeedScope.galleryFeaturedSection(
    section: HomeRenderedSection.FeaturedProduct,
    actions: HomeActions,
    wishlist: WishlistMembershipUiState?,
    previewMaxHeight: Dp
) {
    item(key = section.stableId) {
        val product = section.item.summary
        val spacing = LocalBrandSpacing.current
        Column(verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)) {
            GalleryHomeHeading(section.title)
            BoxWithConstraints(Modifier.fillMaxWidth().testTag(HomeTestTags.FEATURED)) {
                val largeText = LocalDensity.current.fontScale >= LARGE_TEXT_FONT_SCALE
                val stackedImageWidth = minOf(maxWidth, previewMaxHeight * .42f)
                val art: @Composable (Modifier) -> Unit = { modifier ->
                    product.media?.let { media ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = modifier.aspectRatio(1f).testTag("gallery-home-featured-image")
                        ) {
                            ArtworkImage(media, product.title, Modifier.fillMaxWidth())
                        }
                    }
                }
                val details: @Composable (Modifier) -> Unit = { modifier ->
                    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            product.title,
                            style = LocalBrandProductTypography.current.title,
                            modifier = Modifier.testTag("gallery-home-artwork-title")
                        )
                        Text(
                            stringResource(R.string.gallery_home_price_from, product.price.localizedText()),
                            style = LocalBrandProductTypography.current.price,
                            modifier = Modifier.testTag(HomeTestTags.FEATURED_PRICE)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                stringResource(R.string.gallery_home_view_artwork),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.weight(1f)
                            )
                            WishlistProductIconButton(
                                product.id,
                                wishlist.productAction(product.id, actions.onSetWishlist)
                            )
                        }
                    }
                }
                val action = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { actions.openProduct(product.id) }
                    .testTag("gallery-home-open-artwork")
                if (largeText || maxWidth < 300.dp) {
                    Column(action, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        art(Modifier.widthIn(max = stackedImageWidth).fillMaxWidth())
                        details(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(
                        action,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        art(Modifier.weight(.42f).widthIn(max = 240.dp))
                        details(Modifier.weight(.58f))
                    }
                }
            }
        }
    }
}

@Composable
internal fun GalleryHomePartialNotice() {
    Text(
        stringResource(R.string.home_error_partial),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("gallery-home-partial")
    )
}

@Composable
internal fun GalleryHomeHeading(title: HomeText) {
    Text(
        title.resolve(),
        style = LocalBrandEditorialTypography.current.title,
        modifier = Modifier.semantics { heading() }.testTag(HomeTestTags.TITLE)
    )
}
