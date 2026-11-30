@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R

internal class HomeFeedScope(
    private val list: LazyListScope,
    val viewportHeight: Dp,
    val columns: Int,
    val columnWidth: Dp,
    private val sectionExtra: Dp
) {
    private var firstItem = true

    fun item(
        key: String? = null,
        withinSection: Boolean = false,
        contentType: String? = null,
        content: @Composable () -> Unit
    ) {
        // The list supplies the standard row gap. Only separate sections need extra space.
        val addSpace = !firstItem && !withinSection && sectionExtra > 0.dp
        firstItem = false
        list.item(key = key, contentType = contentType) {
            if (addSpace) Spacer(Modifier.height(sectionExtra))
            content()
        }
    }
}

internal fun HomeFeedScope.collectionGridSection(
    section: HomeRenderedSection.CollectionGrid,
    gallery: Boolean,
    actions: HomeActions
) {
    item(key = section.stableId) {
        Box(Modifier.fillMaxWidth().testTag(HomeTestTags.PRODUCT_RANGE)) {
            if (gallery) {
                GalleryHomeHeading(section.title)
            } else {
                HomeSectionHeading(section.title, R.string.home_view_all_collections, actions.openCategories)
            }
        }
    }
    section.items.chunked(columns).forEach { row ->
        val rowKey = "${section.stableId}:row:${row.first().stableId}"
        item(key = rowKey, withinSection = true, contentType = "collection-row") {
            val alignment = if (gallery) Alignment.Start else Alignment.CenterHorizontally
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(LocalBrandSpacing.current.normalDp.dp, alignment)
            ) {
                row.forEach { collection ->
                    CollectionTile(collection, gallery, Modifier.width(columnWidth)) {
                        actions.openCollection(collection.summary.handle)
                    }
                }
            }
        }
    }
    if (gallery) {
        item(key = "${section.stableId}:all", withinSection = true) {
            TextButton(onClick = actions.openCategories, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.home_view_all_collections))
            }
        }
    }
}

@Composable
private fun CollectionTile(item: HomeCollectionItem, gallery: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val label = item.label.resolve()
    Column(
        modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick)
            .testTag(HomeTestTags.collection(item.stableId)),
        verticalArrangement = Arrangement.spacedBy(LocalBrandSpacing.current.compactDp.dp)
    ) {
        val frame = Modifier.fillMaxWidth().aspectRatio(1f)
        HomeMedia(
            item.summary.media,
            label,
            if (gallery) frame.testTag("gallery-home-collection-image-${item.stableId}") else frame,
            if (gallery) ContentScale.Fit else ContentScale.Crop,
            if (gallery) RectangleShape else MaterialTheme.shapes.medium
        )
        if (gallery) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
        } else {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            )
        }
    }
}
