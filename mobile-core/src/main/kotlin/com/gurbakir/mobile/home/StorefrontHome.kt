@file:Suppress("FunctionNaming", "MagicNumber")

package com.gurbakir.mobile.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandEditorialTypography
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState
import com.gurbakir.mobile.wishlist.WishlistProductIconButton
import com.gurbakir.mobile.wishlist.productAction
import com.gurbakir.storefront.StorefrontMedia

@Suppress("LongParameterList")
internal fun LazyListScope.storefrontItems(
    sections: List<HomeRenderedSection>,
    actions: HomeActions,
    wishlist: WishlistMembershipUiState?,
    presentation: HomeScreenPresentation,
    previewMaxHeight: Dp,
    firstStory: HomeRenderedSection?,
    onOpenStories: () -> Unit
) {
    val products = sections.filterIsInstance<HomeRenderedSection.FeaturedProduct>().distinctBy { it.item.summary.id }
    val collections = sections.filterIsInstance<HomeRenderedSection.CollectionGrid>()
    val gallery = presentation == HomeScreenPresentation.Gallery
    val firstProduct = products.firstOrNull()
    val firstCollection = if (firstProduct ==
        null
    ) {
        collections.firstNotNullOfOrNull { it.items.firstOrNull() }
    } else {
        null
    }
    fun featureProduct(section: HomeRenderedSection.FeaturedProduct) {
        if (gallery) {
            galleryFeaturedSection(section, actions, wishlist, previewMaxHeight)
        } else {
            merchandiseFeature(section, actions, wishlist)
        }
    }
    if (firstProduct != null) {
        featureProduct(firstProduct)
    } else if (firstCollection != null) {
        collectionFeature(firstCollection, gallery, actions)
    }
    firstStory?.let { item(key = "stories:open") { StoriesLink(it.title.resolve(), onOpenStories) } }
    val remainingGroups = collections.map { group ->
        group.copy(items = group.items.filterNot { it.summary.handle == firstCollection?.summary?.handle })
    }.filter { it.items.isNotEmpty() }
    remainingGroups.forEach { section ->
        if (gallery) {
            galleryCollectionSection(section, actions)
        } else {
            collectionGridSection(section, actions.openCollection, actions.openCategories)
        }
    }
    if (firstCollection != null && remainingGroups.isEmpty()) {
        item {
            TextButton(onClick = actions.openCategories) { Text(stringResource(R.string.home_view_all_collections)) }
        }
    }
    products.drop(1).forEach(::featureProduct)
}

private fun LazyListScope.collectionFeature(item: HomeCollectionItem, gallery: Boolean, actions: HomeActions) {
    item(key = "feature:${item.stableId}") {
        StorefrontFeature(
            media = item.summary.media,
            title = item.label.resolve(),
            price = null,
            label = stringResource(R.string.storefront_view_collection),
            tag = HomeTestTags.collection(item.stableId),
            onOpen = { actions.openCollection(item.summary.handle) },
            contentScale = if (gallery) ContentScale.Fit else ContentScale.Crop
        )
    }
}

private fun LazyListScope.merchandiseFeature(
    section: HomeRenderedSection.FeaturedProduct,
    actions: HomeActions,
    wishlist: WishlistMembershipUiState?
) {
    val product = section.item.summary
    val saveAction = wishlist.productAction(product.id, actions.onSetWishlist)
    item(key = section.stableId) {
        Box(Modifier.fillMaxWidth().testTag(HomeTestTags.FEATURED)) {
            StorefrontFeature(
                media = product.media,
                title = product.title,
                price = stringResource(R.string.gallery_home_price_from, product.price.localizedText()),
                label = stringResource(R.string.storefront_view_product),
                tag = HomeTestTags.FEATURED_CARD,
                onOpen = { actions.openProduct(product.id) },
                titleEndPadding = if (product.media == null && saveAction != null) 48.dp else 0.dp
            )
            WishlistProductIconButton(
                product.id,
                saveAction,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                onMedia = true
            )
        }
    }
}

@Composable
@Suppress("LongParameterList")
private fun StorefrontFeature(
    media: StorefrontMedia?,
    title: String,
    price: String?,
    label: String,
    tag: String,
    onOpen: () -> Unit,
    contentScale: ContentScale = ContentScale.Crop,
    titleEndPadding: Dp = 0.dp
) {
    BoxWithConstraints(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = label, onClick = onOpen).testTag(tag)
    ) {
        val split = media != null && maxWidth >= 800.dp && LocalDensity.current.fontScale < LARGE_TEXT_FONT_SCALE
        val widePhotoHeight = (maxWidth * 0.56f / 1.8f).coerceIn(224.dp, 320.dp)
        Surface(
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface
        ) {
            if (split) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    HomeMedia(media, title, Modifier.weight(0.56f).height(widePhotoHeight), contentScale)
                    FeatureInformation(
                        title,
                        price,
                        label,
                        modifier = Modifier.weight(0.44f).padding(horizontal = 32.dp, vertical = 24.dp),
                        wide = true
                    )
                }
            } else {
                Column(Modifier.fillMaxWidth()) {
                    media?.let {
                        HomeMedia(
                            it,
                            title,
                            Modifier.fillMaxWidth().heightIn(max = 500.dp).aspectRatio(1.58f),
                            contentScale
                        )
                    }
                    FeatureInformation(
                        title,
                        price,
                        label,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                        titleEndPadding = titleEndPadding
                    )
                }
            }
        }
    }
}

@Composable
@Suppress("LongParameterList")
private fun FeatureInformation(
    title: String,
    price: String?,
    label: String,
    modifier: Modifier = Modifier,
    titleEndPadding: Dp = 0.dp,
    wide: Boolean = false
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(if (wide) 16.dp else 8.dp)) {
        Text(
            title,
            style = LocalBrandEditorialTypography.current.hero,
            modifier = Modifier.padding(end = titleEndPadding).semantics { heading() }
        )
        if (wide) {
            price?.let { FeaturePrice(it) }
            Surface(
                color = MaterialTheme.colorScheme.inverseOnSurface,
                contentColor = MaterialTheme.colorScheme.inverseSurface,
                shape = MaterialTheme.shapes.extraSmall
            ) {
                FeatureActionLabel(label, Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
            }
        } else {
            androidx.compose.foundation.layout.FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                price?.let { FeaturePrice(it) }
                FeatureActionLabel(label)
            }
        }
    }
}

@Composable
private fun FeaturePrice(price: String) {
    Text(price, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag(HomeTestTags.FEATURED_PRICE))
}

@Composable
private fun FeatureActionLabel(label: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(18.dp))
    }
}

@Composable
private fun StoriesLink(title: String, onOpen: () -> Unit) {
    Column {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable(role = Role.Button, onClick = onOpen)
                .testTag(HomeTestTags.STORIES).padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.storefront_stories), style = MaterialTheme.typography.labelLarge)
                Text(
                    title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(painterResource(R.drawable.ic_chevron_right), null)
        }
        HorizontalDivider()
    }
}

@Composable
internal fun StoriesBack(onBack: () -> Unit) {
    TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp).testTag(HomeTestTags.STORIES_BACK)) {
        Icon(painterResource(R.drawable.ic_arrow_back), null, Modifier.size(20.dp))
        Text(stringResource(R.string.storefront_return_to_shop), Modifier.padding(start = 8.dp))
    }
}
