@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import coil3.compose.AsyncImage
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.PriceBlock
import com.gurbakir.mobile.ui.PriceBlockEmphasis
import com.gurbakir.mobile.wishlist.WishlistProductAction
import com.gurbakir.mobile.wishlist.WishlistProductIconButton
import com.gurbakir.storefront.CatalogProductSummary

@Composable
internal fun CatalogProductTile(
    product: CatalogProductSummary,
    onClick: () -> Unit,
    wishlist: WishlistProductAction? = null,
    gallery: Boolean = false
) {
    val spacing = LocalBrandSpacing.current
    Column(
        modifier = Modifier.productLink(product, onClick),
        verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
    ) {
        CatalogProductMedia(product, gallery, Modifier.fillMaxWidth())
        if (gallery) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                ProductTitle(product, gallery = true, modifier = Modifier.weight(1f))
                wishlist?.let { WishlistProductIconButton(product.id, it) }
            }
            ProductCardPrice(product, stackedRange = true)
        } else {
            ProductTitle(product, gallery = false)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ProductCardPrice(product, modifier = Modifier.weight(1f))
                wishlist?.let { WishlistProductIconButton(product.id, it) }
            }
        }
    }
}

@Composable
internal fun SearchProductRow(product: CatalogProductSummary, onClick: () -> Unit, wishlist: WishlistProductAction?) {
    val spacing = LocalBrandSpacing.current
    val largeText = LocalDensity.current.fontScale >= LARGE_TEXT
    Column {
        Row(
            modifier = Modifier.productLink(product, onClick).padding(vertical = spacing.normalDp.dp),
            horizontalArrangement = Arrangement.spacedBy(spacing.normalDp.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CatalogProductMedia(product, gallery = true, modifier = Modifier.width(if (largeText) 64.dp else 84.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)) {
                ProductTitle(product, gallery = false)
                ProductCardPrice(product)
            }
            wishlist?.let { WishlistProductIconButton(product.id, it) }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun Modifier.productLink(product: CatalogProductSummary, onClick: () -> Unit): Modifier = fillMaxWidth()
    .clickable(
        onClickLabel = stringResource(R.string.collection_open_product, product.title),
        role = Role.Button,
        onClick = onClick
    )
    .testTag(CatalogTestTags.product(product.handle))

@Composable
private fun ProductTitle(product: CatalogProductSummary, gallery: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = product.title,
        style = if (gallery) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
        minLines = if (gallery) 2 else 1,
        maxLines = if (gallery || LocalDensity.current.fontScale >= LARGE_TEXT) Int.MAX_VALUE else 3,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.testTag(CatalogTestTags.productTitle(product.handle))
    )
}

@Composable
private fun ProductCardPrice(
    product: CatalogProductSummary,
    modifier: Modifier = Modifier,
    stackedRange: Boolean = false
) {
    PriceBlock(
        minimumPrice = product.minimumPrice,
        maximumPrice = product.maximumPrice,
        availabilityText = if (product.availableForSale) null else stringResource(R.string.collection_unavailable),
        unavailable = !product.availableForSale,
        modifier = modifier,
        emphasis = PriceBlockEmphasis.CARD,
        stackedRange = stackedRange,
        priceTestTag = CatalogTestTags.productPrice(product.handle),
        availabilityTestTag = CatalogTestTags.productAvailability(product.handle)
    )
}

@Composable
private fun CatalogProductMedia(product: CatalogProductSummary, gallery: Boolean, modifier: Modifier) {
    var mediaFailed by remember(product.media?.uri) { mutableStateOf(false) }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = if (gallery) MaterialTheme.shapes.small else RoundedCornerShape(2.dp),
        modifier = modifier.aspectRatio(PRODUCT_MEDIA_RATIO).testTag(CatalogTestTags.productMedia(product.handle))
    ) {
        Box(contentAlignment = Alignment.Center) {
            product.media?.let { media ->
                AsyncImage(
                    model = media.uri.toASCIIString(),
                    contentDescription = media.altText ?: product.title,
                    contentScale = if (gallery) ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    onError = { mediaFailed = true },
                    onSuccess = { mediaFailed = false }
                )
            }
            if (product.media == null || mediaFailed) {
                Text(
                    stringResource(R.string.gallery_image_unavailable),
                    Modifier.padding(4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private const val PRODUCT_MEDIA_RATIO = 4f / 5f
private const val LARGE_TEXT = 1.5f
