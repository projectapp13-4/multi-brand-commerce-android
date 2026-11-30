@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.wishlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.catalog.CatalogTestTags
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE
import com.gurbakir.mobile.ui.PriceBlock
import com.gurbakir.mobile.ui.PriceBlockEmphasis
import com.gurbakir.storefront.CatalogProductSummary

@Composable
internal fun SavedProductRow(product: CatalogProductSummary, onOpen: () -> Unit, remove: WishlistProductAction) {
    val spacing = LocalBrandSpacing.current
    Column(Modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = spacing.normalDp.dp),
            horizontalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
        ) {
            val openLabel = stringResource(R.string.collection_open_product, product.title)
            Row(
                modifier = Modifier.weight(1f).clickable(role = Role.Button, onClickLabel = openLabel, onClick = onOpen)
                    .testTag(CatalogTestTags.product(product.handle)),
                horizontalArrangement = Arrangement.spacedBy(spacing.generousDp.dp)
            ) {
                SavedProductImage(product)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)) {
                    Text(
                        product.title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.testTag(CatalogTestTags.productTitle(product.handle))
                    )
                    PriceBlock(
                        minimumPrice = product.minimumPrice,
                        maximumPrice = product.maximumPrice,
                        availabilityText = if (product.availableForSale) {
                            null
                        } else {
                            stringResource(
                                R.string.collection_unavailable
                            )
                        },
                        unavailable = !product.availableForSale,
                        emphasis = PriceBlockEmphasis.CARD,
                        priceTestTag = CatalogTestTags.productPrice(product.handle),
                        availabilityTestTag = CatalogTestTags.productAvailability(product.handle)
                    )
                }
            }
            WishlistProductIconButton(product.id, remove)
        }
    }
}

@Composable
private fun SavedProductImage(product: CatalogProductSummary) {
    val width = if (LocalDensity.current.fontScale < LARGE_TEXT_FONT_SCALE) 100.dp else 68.dp
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.size(
            width,
            width * SAVED_IMAGE_HEIGHT_RATIO
        ).testTag(CatalogTestTags.productMedia(product.handle))
    ) {
        if (product.media == null) {
            Box(contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_nav_wishlist), null, tint = MaterialTheme.colorScheme.outline)
            }
        } else {
            AsyncImage(
                model = product.media?.uri?.toASCIIString(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private const val SAVED_IMAGE_HEIGHT_RATIO = 1.25f
