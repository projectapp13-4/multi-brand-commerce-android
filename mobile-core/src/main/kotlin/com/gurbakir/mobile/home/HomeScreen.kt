@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@file:Suppress(
    "CyclomaticComplexMethod",
    "FunctionNaming",
    "LongMethod",
    "MagicNumber",
    "NestedBlockDepth"
) // One closed renderer makes every Home state share refresh and native support ownership.

package com.gurbakir.mobile.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandEditorialTypography
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.CommerceStatePanel
import com.gurbakir.mobile.ui.DestinationLevel
import com.gurbakir.mobile.ui.DestinationScaffold
import com.gurbakir.mobile.ui.DestinationTitleAlignment
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE
import com.gurbakir.mobile.ui.centeredDestinationContent
import com.gurbakir.mobile.ui.consumeDestinationInsets
import com.gurbakir.mobile.ui.withDestinationSpacing
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState

data class HomeActions(
    val refreshContent: () -> Unit,
    val openCategories: () -> Unit = {},
    val openCart: () -> Unit = {},
    val openLegalSupport: (() -> Unit)? = null,
    val openCollection: (String) -> Unit = {},
    val openProduct: (String) -> Unit = {},
    val onSetWishlist: ((String, Boolean) -> Unit)? = null,
    val playbackCoordinator: HomePlaybackCoordinator? = null
)

@Composable
@Suppress("LongParameterList") // Keep application presentation independent from live Home state and actions.
fun HomeScreen(
    state: HomeUiState,
    brandDisplayName: String,
    actions: HomeActions,
    wishlist: WishlistMembershipUiState? = null,
    cartQuantity: Int = 0,
    screenPresentation: HomeScreenPresentation = HomeScreenPresentation.Standard
) {
    val spacing = LocalBrandSpacing.current
    DestinationScaffold(
        title = brandDisplayName,
        level = DestinationLevel.PRIMARY,
        modifier = Modifier.testTag(HomeTestTags.ROOT),
        titleAlignment =
            if (LocalDensity.current.fontScale >= LARGE_TEXT_FONT_SCALE) {
                DestinationTitleAlignment.START
            } else {
                DestinationTitleAlignment.CENTER
            },
        titleTestTag = HomeTestTags.WORDMARK,
        actions = { HomeTopBarActions(actions, cartQuantity) }
    ) { scaffoldPadding ->
        val refreshLabel = stringResource(R.string.home_refresh_description)
        val refreshState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = state.requestActive,
            onRefresh = { if (!state.requestActive) actions.refreshContent() },
            state = refreshState,
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = refreshState,
                    isRefreshing = state.requestActive,
                    modifier = Modifier.align(Alignment.TopCenter)
                        .padding(top = scaffoldPadding.calculateTopPadding())
                        .testTag(HomeTestTags.REFRESHING)
                )
            },
            modifier = Modifier.fillMaxSize().testTag(HomeTestTags.REFRESH).semantics {
                customActions = if (state.requestActive) {
                    emptyList()
                } else {
                    listOf(
                        CustomAccessibilityAction(refreshLabel) {
                            actions.refreshContent()
                            true
                        }
                    )
                }
            }
        ) {
            if (screenPresentation is HomeScreenPresentation.Gallery) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val previewMaxHeight = (
                        maxHeight - scaffoldPadding.calculateTopPadding() -
                            scaffoldPadding.calculateBottomPadding() - spacing.compactDp.dp * 2
                        ).coerceAtLeast(48.dp)
                    HomeContentList(state, actions, wishlist, scaffoldPadding, screenPresentation, previewMaxHeight)
                }
            } else {
                HomeContentList(state, actions, wishlist, scaffoldPadding, screenPresentation, Dp.Infinity)
            }
        }
    }
}

@Composable
@Suppress("LongParameterList") // Reuse the unchanged list; only Gallery measures a preview viewport.
private fun HomeContentList(
    state: HomeUiState,
    actions: HomeActions,
    wishlist: WishlistMembershipUiState?,
    scaffoldPadding: PaddingValues,
    screenPresentation: HomeScreenPresentation,
    previewMaxHeight: Dp
) {
    val spacing = LocalBrandSpacing.current
    val sections = state.presentation?.renderedSections.orEmpty()
    val stories = sections.filter {
        it is HomeRenderedSection.Image ||
            (it is HomeRenderedSection.Video && actions.playbackCoordinator != null)
    }
    val hasShop = sections.any {
        it is HomeRenderedSection.FeaturedProduct ||
            (it is HomeRenderedSection.CollectionGrid && it.items.isNotEmpty())
    }
    var openedStories by rememberSaveable { mutableStateOf(false) }
    val readingStories = stories.isNotEmpty() && (openedStories || !hasShop)
    val shopPosition = rememberLazyListState()
    val storyPosition = rememberLazyListState()
    BackHandler(enabled = readingStories && hasShop) { openedStories = false }
    val edgeAligned = !readingStories && hasShop
    LazyColumn(
        state = if (readingStories) storyPosition else shopPosition,
        modifier = Modifier.fillMaxSize().centeredDestinationContent(1200.dp)
            .consumeDestinationInsets(scaffoldPadding).testTag(HomeTestTags.CONTENT),
        contentPadding = if (edgeAligned) {
            scaffoldPadding
        } else {
            scaffoldPadding.withDestinationSpacing(
                vertical = spacing.compactDp.dp
            )
        },
        verticalArrangement = Arrangement.spacedBy(if (edgeAligned) 0.dp else spacing.sectionDp.dp)
    ) {
        homeStateItems(state, actions, screenPresentation, hasShop || stories.isNotEmpty()) {
            if (readingStories) {
                if (hasShop) item(key = "stories:back") { StoriesBack { openedStories = false } }
                stories.forEach { section ->
                    when (section) {
                        is HomeRenderedSection.Image -> imageSection(section, actions, actions.playbackCoordinator)

                        is HomeRenderedSection.Video -> actions.playbackCoordinator?.let {
                            videoSection(section, actions, it)
                        }

                        else -> Unit
                    }
                }
            } else {
                storefrontItems(
                    sections,
                    actions,
                    wishlist,
                    screenPresentation,
                    previewMaxHeight,
                    stories.firstOrNull()
                ) {
                    openedStories = true
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.homeStateItems(
    state: HomeUiState,
    actions: HomeActions,
    screenPresentation: HomeScreenPresentation,
    hasRenderableItems: Boolean,
    ready: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    val presentation = state.presentation
    when {
        presentation != null -> {
            val showUnavailablePanel =
                presentation.resourceStatus == HomeResourceStatus.NONE_RENDERABLE || !hasRenderableItems
            when {
                presentation.editorial is HomeEditorialState.IntentionalEmpty -> item {
                    CommerceStatePanel(
                        title = stringResource(R.string.home_empty_title),
                        body = stringResource(R.string.home_empty),
                        primaryActionLabel = stringResource(R.string.home_browse_categories),
                        onPrimaryAction = actions.openCategories,
                        testTag = HomeTestTags.EMPTY
                    )
                }

                showUnavailablePanel -> item {
                    CommerceStatePanel(
                        title = stringResource(R.string.home_unavailable_title),
                        body = stringResource(R.string.home_nonrenderable),
                        primaryActionLabel = stringResource(R.string.home_browse_categories),
                        onPrimaryAction = actions.openCategories,
                        testTag = HomeTestTags.NONRENDERABLE
                    )
                }

                else -> ready()
            }
            if (screenPresentation is HomeScreenPresentation.Gallery &&
                presentation.resourceStatus == HomeResourceStatus.PARTIAL && state.failure == null
            ) {
                item { GalleryHomePartialNotice() }
            }
            state.failure?.let { failure ->
                item {
                    HomeSectionError(failure, actions.refreshContent, HomeTestTags.REFRESH_FAILURE, partial = true)
                }
            }
        }

        state.slowLoading -> item { HomeSlowLoadingPanel(actions.openCategories, HomeTestTags.SLOW_LOADING) }

        state.loading -> item { HomeSectionSkeleton(HomeTestTags.PRODUCT_RANGE_LOADING) }

        state.failure != null -> item {
            HomeSectionError(
                state.failure,
                actions.refreshContent,
                HomeTestTags.HOME_ERROR,
                onBrowse = actions.openCategories
            )
        }

        else -> item {
            CommerceStatePanel(
                title = stringResource(R.string.home_unavailable_title),
                body = stringResource(R.string.home_unavailable),
                primaryActionLabel = stringResource(R.string.home_browse_categories),
                onPrimaryAction = actions.openCategories,
                testTag = HomeTestTags.HOME_ERROR
            )
        }
    }
    actions.openLegalSupport?.let { onOpen ->
        item {
            androidx.compose.foundation.layout.Box(Modifier.padding(horizontal = 16.dp)) {
                LegalSupportHomeCard(onOpen)
            }
        }
    }
}

internal fun androidx.compose.foundation.lazy.LazyListScope.collectionGridSection(
    section: HomeRenderedSection.CollectionGrid,
    onOpenCollection: (String) -> Unit,
    onOpenCategories: () -> Unit
) {
    item(key = section.stableId) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = 20.dp,
                vertical = 16.dp
            ).testTag(HomeTestTags.PRODUCT_RANGE),
            verticalArrangement = Arrangement.spacedBy(LocalBrandSpacing.current.generousDp.dp)
        ) {
            HomeSectionHeading(section.title, R.string.home_view_all_collections, onOpenCategories)
            ProductRange(section.items, onOpenCollection)
        }
    }
}

@Composable
internal fun HomeSectionHeading(title: HomeText, actionResourceId: Int? = null, onAction: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(LocalBrandSpacing.current.normalDp.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.resolve(),
            style = LocalBrandEditorialTypography.current.title,
            modifier = Modifier.weight(1f).semantics { heading() }.testTag(HomeTestTags.TITLE)
        )
        actionResourceId?.let { resourceId -> TextButton(onClick = onAction) { Text(stringResource(resourceId)) } }
    }
}

@Composable
private fun ProductRange(items: List<HomeCollectionItem>, onOpenCollection: (String) -> Unit) {
    if (items.isEmpty()) return
    val spacing = LocalBrandSpacing.current
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = homeProductRangeColumnCount(maxWidth, LocalDensity.current.fontScale)
        val gap = spacing.normalDp.dp
        val itemWidth = (maxWidth - gap * (columns - 1)) / columns
        Column(verticalArrangement = Arrangement.spacedBy(spacing.generousDp.dp)) {
            items.chunked(columns).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    rowItems.forEach { item ->
                        CollectionTile(item, { onOpenCollection(item.summary.handle) }, Modifier.width(itemWidth))
                    }
                }
            }
        }
    }
}

internal fun homeProductRangeColumnCount(availableWidth: Dp, fontScale: Float = 1f): Int = when {
    fontScale >= LARGE_TEXT_FONT_SCALE && availableWidth < 600.dp -> 1
    availableWidth >= 960.dp -> 4
    availableWidth >= 600.dp -> 3
    else -> 2
}

@Composable
private fun CollectionTile(item: HomeCollectionItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = item.label.resolve()
    Column(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick)
            .testTag(HomeTestTags.collection(item.stableId)),
        verticalArrangement = Arrangement.spacedBy(LocalBrandSpacing.current.compactDp.dp)
    ) {
        HomeMedia(
            item.summary.media,
            label,
            Modifier.fillMaxWidth().aspectRatio(1.35f),
            ContentScale.Crop
        )
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

object HomeTestTags {
    const val STORIES = "home-open-stories"
    const val STORIES_BACK = "home-stories-back"
    const val ROOT = "home-root"
    const val CONTENT = "home-content"
    const val WORDMARK = "home-wordmark"
    const val TITLE = "home-title"
    const val CATEGORIES = "home-categories"
    const val SEARCH = "home-search"
    const val WISHLIST = "home-wishlist"
    const val CART = "home-cart"
    const val REFRESH = "home-refresh"
    const val REFRESHING = "home-refreshing"
    const val REFRESH_FAILURE = "home-refresh-failure"
    const val LEGAL_SUPPORT = "home-legal-support"
    const val EMPTY = "home-empty"
    const val NONRENDERABLE = "home-nonrenderable"
    const val HOME_ERROR = "home-error"
    const val SLOW_LOADING = "home-slow-loading"
    const val PRODUCT_RANGE = "home-product-range"
    const val PRODUCT_RANGE_LOADING = "home-product-range-loading"
    const val PRODUCT_RANGE_SLOW_LOADING = "home-product-range-slow-loading"
    const val PRODUCT_RANGE_ERROR = "home-product-range-error"
    const val PRODUCT_RANGE_PARTIAL_ERROR = "home-product-range-partial-error"
    const val FEATURED = "home-featured"
    const val FEATURED_LOADING = "home-featured-loading"
    const val FEATURED_SLOW_LOADING = "home-featured-slow-loading"
    const val FEATURED_ERROR = "home-featured-error"
    const val FEATURED_CARD = "home-featured-card"
    const val FEATURED_PRICE = "home-featured-price"
    const val VIDEO_POSTER = "home-video-poster"
    const val VIDEO_PLAYER = "home-video-player"

    fun collection(stableId: String): String = "home-collection-${stableId.lowercase()}"

    fun image(stableId: String): String = "home-image-${stableId.lowercase()}"

    fun video(stableId: String): String = "home-video-${stableId.lowercase()}"

    fun videoPlay(stableId: String): String = "home-video-play-${stableId.lowercase()}"

    fun videoTarget(stableId: String): String = "home-video-target-${stableId.lowercase()}"

    fun videoError(stableId: String): String = "home-video-error-${stableId.lowercase()}"
}
