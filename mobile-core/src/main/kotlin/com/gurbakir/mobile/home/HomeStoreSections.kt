@file:Suppress("FunctionNaming", "MagicNumber", "LongParameterList")

package com.gurbakir.mobile.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.mobile.catalog.CatalogTestTags
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.CommercePhoto
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState
import com.gurbakir.mobile.wishlist.WishlistProductIconButton
import com.gurbakir.mobile.wishlist.productAction
import com.gurbakir.storefront.CatalogProductSummary

internal fun HomeFeedScope.homeStoreSections(
    presentation: HomePresentation,
    preview: List<CatalogProductSummary>,
    actions: HomeActions,
    wishlist: WishlistMembershipUiState?,
    screen: HomeScreenPresentation
) {
    val gallery = screen is HomeScreenPresentation.Gallery
    val sections = presentation.renderedSections
    val lead = sections.storeLead(gallery)
    when (lead) {
        is HomeRenderedSection.FeaturedProduct -> productCover(lead, viewportHeight, gallery, actions, wishlist)
        is HomeRenderedSection.CollectionGrid -> collectionCover(lead, preview, gallery, viewportHeight, actions)
        else -> Unit
    }
    sections.filterIsInstance<HomeRenderedSection.FeaturedProduct>().filterNot { it == lead }.forEach { feature ->
        if (gallery) {
            galleryFeaturedSection(feature, actions, wishlist, viewportHeight)
        } else {
            featuredProductSection(feature, actions.openProduct, actions.onSetWishlist, wishlist)
        }
    }
    collectionDirectory(sections.filterIsInstance<HomeRenderedSection.CollectionGrid>(), lead, gallery, actions)
    sections.forEach { section ->
        when (section) {
            is HomeRenderedSection.Image -> imageSection(section, actions, actions.playbackCoordinator)
            is HomeRenderedSection.Video -> actions.playbackCoordinator?.let { videoSection(section, actions, it) }
            is HomeRenderedSection.CollectionGrid, is HomeRenderedSection.FeaturedProduct -> Unit
        }
    }
}

private fun List<HomeRenderedSection>.storeLead(gallery: Boolean): HomeRenderedSection? {
    val firstShop = firstOrNull {
        it is HomeRenderedSection.FeaturedProduct || (it is HomeRenderedSection.CollectionGrid && it.items.isNotEmpty())
    }
    return if (gallery) firstShop else firstOrNull { it is HomeRenderedSection.FeaturedProduct } ?: firstShop
}

private fun HomeFeedScope.collectionCover(
    lead: HomeRenderedSection.CollectionGrid,
    preview: List<CatalogProductSummary>,
    gallery: Boolean,
    viewport: Dp,
    actions: HomeActions
) {
    val collection = lead.items.first()
    item(key = "cover:${lead.stableId}") {
        val title = collection.label.resolve()
        HomeCover(
            title, stringResource(R.string.discovery_shop_collection), collection.summary.media,
            gallery, viewport, HomeTestTags.collection(collection.stableId),
            "gallery-home-collection-image-${collection.stableId}",
            onOpen = { actions.openCollection(collection.summary.handle) },
            collection = true
        )
    }
    if (preview.isNotEmpty()) {
        item(key = "works:${lead.stableId}") {
            CollectionProducts(preview, gallery, actions.openProduct)
        }
    }
}

private fun HomeFeedScope.collectionDirectory(
    sections: List<HomeRenderedSection.CollectionGrid>,
    lead: HomeRenderedSection?,
    gallery: Boolean,
    actions: HomeActions
) {
    sections.forEach { section ->
        val remaining = if (section == lead) section.copy(items = section.items.drop(1)) else section
        if (remaining.items.isNotEmpty()) {
            collectionGridSection(remaining, gallery, actions)
        } else if (section == lead) {
            item { HomeSectionHeading(section.title, R.string.home_view_all_collections, actions.openCategories) }
        }
    }
}

private fun HomeFeedScope.productCover(
    section: HomeRenderedSection.FeaturedProduct,
    viewport: Dp,
    gallery: Boolean,
    actions: HomeActions,
    wishlist: WishlistMembershipUiState?
) {
    val product = section.item.summary
    item(key = "cover:${section.stableId}") {
        Column(Modifier.testTag(HomeTestTags.FEATURED)) {
            HomeCover(
                product.title, stringResource(R.string.gallery_home_price_from, product.price.localizedText()),
                product.media, gallery, viewport,
                if (gallery) "gallery-home-open-artwork" else HomeTestTags.FEATURED_CARD,
                "gallery-home-featured-image",
                onOpen = { actions.openProduct(product.id) },
                captionTag = HomeTestTags.FEATURED_PRICE,
                trailing = {
                    WishlistProductIconButton(product.id, wishlist.productAction(product.id, actions.onSetWishlist))
                }
            )
        }
    }
}

@Composable
private fun CollectionProducts(
    products: List<CatalogProductSummary>,
    gallery: Boolean,
    onOpenProduct: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.discovery_in_collection),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cardWidth = if (LocalDensity.current.fontScale >= LARGE_TEXT_FONT_SCALE) {
                maxWidth * .76f
            } else {
                (maxWidth * .36f).coerceIn(116.dp, 176.dp)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(products, key = { it.id }) { product ->
                    Column(
                        Modifier.width(cardWidth).clickable(role = Role.Button) { onOpenProduct(product.id) }
                            .testTag(CatalogTestTags.product(product.handle)),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            Modifier.fillMaxWidth().aspectRatio(.94f)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            CommercePhoto(
                                product.media,
                                product.media?.altText ?: product.title,
                                if (gallery) ContentScale.Fit else ContentScale.Crop
                            )
                        }
                        Text(product.title, style = MaterialTheme.typography.bodyMedium)
                        val amount = product.minimumPrice.localizedText()
                        val price = when {
                            product.minimumPrice.currencyCode != product.maximumPrice.currencyCode ->
                                stringResource(
                                    R.string.price_range_stacked,
                                    amount,
                                    product.maximumPrice.localizedText()
                                )

                            product.hasPriceRange -> stringResource(R.string.gallery_home_price_from, amount)

                            else -> amount
                        }
                        Text(price, style = MaterialTheme.typography.labelLarge)
                        if (!product.availableForSale) {
                            Text(
                                stringResource(R.string.collection_unavailable),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
