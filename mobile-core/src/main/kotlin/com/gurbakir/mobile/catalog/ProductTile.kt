@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.CommercePhoto
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE
import com.gurbakir.mobile.ui.PriceBlock
import com.gurbakir.mobile.ui.PriceBlockEmphasis
import com.gurbakir.mobile.wishlist.WishlistProductAction
import com.gurbakir.mobile.wishlist.WishlistProductIconButton
import com.gurbakir.storefront.CatalogProductSummary

@Composable
@Suppress("LongMethod") // Tile hierarchy is one visual and accessibility interaction surface.
internal fun CatalogProductTile(
    product: CatalogProductSummary,
    onClick: () -> Unit,
    wishlist: WishlistProductAction? = null,
    gallery: Boolean = false
) {
    val spacing = LocalBrandSpacing.current
    val openLabel = stringResource(R.string.collection_open_product, product.title)
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onClick)
                .testTag(CatalogTestTags.product(product.handle))
    ) {
        Box {
            CatalogProductMedia(product, gallery)
            wishlist?.takeUnless { gallery }?.let { action ->
                WishlistProductIconButton(
                    product.id,
                    action,
                    modifier = Modifier.align(Alignment.TopEnd),
                    onMedia = true
                )
            }
        }
        Column(
            modifier = Modifier.padding(top = if (gallery) spacing.compactDp.dp else spacing.normalDp.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
        ) {
            if (gallery) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    CatalogProductTitle(product, gallery = true, modifier = Modifier.weight(1f))
                    wishlist?.let { WishlistProductIconButton(product.id, it) }
                }
            } else {
                CatalogProductTitle(product, gallery = false)
            }
            ProductTilePrice(product, gallery)
        }
    }
}

@Composable
internal fun SavedProductRow(
    product: CatalogProductSummary,
    onClick: () -> Unit,
    wishlist: WishlistProductAction,
    gallery: Boolean
) {
    val openLabel = stringResource(R.string.collection_open_product, product.title)
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = openLabel, role = Role.Button, onClick = onClick)
            .testTag(CatalogTestTags.product(product.handle)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.weight(SAVED_PHOTO_SHARE).widthIn(max = 152.dp)) { CatalogProductMedia(product, gallery) }
        Column(Modifier.weight(1f - SAVED_PHOTO_SHARE), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CatalogProductTitle(product, gallery, expanded = true)
            ProductTilePrice(product, true)
            WishlistProductIconButton(product.id, wishlist)
        }
    }
}

@Composable
private fun ProductTilePrice(product: CatalogProductSummary, stacked: Boolean) {
    PriceBlock(
        minimumPrice = product.minimumPrice,
        maximumPrice = product.maximumPrice,
        availabilityText = if (product.availableForSale) null else stringResource(R.string.collection_unavailable),
        unavailable = !product.availableForSale,
        emphasis = PriceBlockEmphasis.CARD,
        stackedRange = stacked,
        priceTestTag = CatalogTestTags.productPrice(product.handle),
        availabilityTestTag = CatalogTestTags.productAvailability(product.handle)
    )
}

@Composable
private fun CatalogProductTitle(
    product: CatalogProductSummary,
    gallery: Boolean,
    modifier: Modifier = Modifier,
    expanded: Boolean = false
) {
    Text(
        text = product.title,
        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        minLines = if (gallery && !expanded) PRODUCT_TITLE_LINES else 1,
        maxLines = if (gallery || expanded || LocalDensity.current.fontScale >= LARGE_TEXT_FONT_SCALE) {
            Int.MAX_VALUE
        } else {
            PRODUCT_TITLE_LINES
        },
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.testTag(CatalogTestTags.productTitle(product.handle))
    )
}

@Composable
private fun CatalogProductMedia(product: CatalogProductSummary, gallery: Boolean) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = if (gallery) MaterialTheme.shapes.small else MaterialTheme.shapes.medium,
        modifier =
            Modifier.fillMaxWidth()
                .aspectRatio(if (gallery) GALLERY_PRODUCT_MEDIA_RATIO else PRODUCT_MEDIA_RATIO)
                .testTag(CatalogTestTags.productMedia(product.handle))
    ) {
        CommercePhoto(product.media, product.media?.altText ?: product.title, ContentScale.Fit)
    }
}

private const val PRODUCT_TITLE_LINES = 2
private const val PRODUCT_MEDIA_RATIO = 1f
private const val GALLERY_PRODUCT_MEDIA_RATIO = 4f / 5f

private const val SAVED_PHOTO_SHARE = .36f
