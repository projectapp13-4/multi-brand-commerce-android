@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@file:Suppress("FunctionNaming", "MagicNumber", "TooManyFunctions")

package com.gurbakir.mobile.product

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gurbakir.foundation.ui.LocalBrandProductTypography
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.catalog.CatalogError
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.CartIconAction
import com.gurbakir.mobile.ui.CommerceStatePanel
import com.gurbakir.mobile.ui.DestinationLevel
import com.gurbakir.mobile.ui.DestinationScaffold
import com.gurbakir.mobile.ui.DestinationTitleAlignment
import com.gurbakir.mobile.ui.DestinationTopBar
import com.gurbakir.mobile.ui.PriceBlock
import com.gurbakir.mobile.ui.PriceBlockEmphasis
import com.gurbakir.mobile.ui.consumeDestinationInsets
import com.gurbakir.mobile.ui.withDestinationSpacing
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState
import com.gurbakir.mobile.wishlist.WishlistProductIconButton
import com.gurbakir.mobile.wishlist.productAction
import com.gurbakir.storefront.StorefrontMedia
import com.gurbakir.storefront.StorefrontProductOption
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    wishlist: WishlistMembershipUiState? = null,
    presentation: ProductDetailPresentation = ProductDetailPresentation.Standard
) {
    CompositionLocalProvider(LocalProductDetailPresentation provides presentation) {
        ProductDetailDestination(state, actions, wishlist)
    }
}

@Composable
private fun ProductDetailDestination(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    wishlist: WishlistMembershipUiState?
) {
    val mediaOpenerFocusRequester = remember { FocusRequester() }
    var restoreMediaFocus by remember { mutableStateOf(false) }
    LaunchedEffect(state.mediaViewerOpen) {
        if (!state.mediaViewerOpen && restoreMediaFocus) {
            withFrameNanos { }
            mediaOpenerFocusRequester.requestFocus()
            restoreMediaFocus = false
        }
    }
    BoxWithConstraints {
        val presentation = LocalProductDetailPresentation.current
        val gallery = presentation as? ProductDetailPresentation.Gallery
        val expandedLayout = presentation.usesExpandedLayout(maxWidth, LocalDensity.current.fontScale)
        val listState = rememberLazyListState()
        val scope = rememberCoroutineScope()
        val chooseOption: (Int) -> Unit = { index ->
            // Both layouts show a summary before options. The compact list also starts with media.
            val position = index + if (expandedLayout) 1 else 2
            scope.launch { listState.scrollToItem(position) }
        }
        DestinationScaffold(
            title = stringResource(gallery?.titleResource ?: R.string.product_detail_title),
            level = DestinationLevel.SECONDARY,
            modifier = Modifier.fillMaxSize().testTag(ProductDetailTestTags.ROOT),
            titleAlignment = DestinationTitleAlignment.CENTER,
            topBar = if (gallery != null) DestinationTopBar.TITLE else DestinationTopBar.ACTIONS,
            onNavigateUp = actions.onBack,
            actions = {
                state.product?.let { product ->
                    WishlistProductIconButton(product.id, wishlist.productAction(product.id, actions.onSetWishlist))
                }
                CartIconAction(actions.onOpenCart)
            },
            bottomBar = {
                if (!expandedLayout && state.product != null) {
                    ProductPurchaseBar(state, actions, onChooseOption = chooseOption)
                }
            }
        ) { padding ->
            ProductDetailBody(
                state = state,
                actions = actions,
                padding = padding,
                expandedLayout = expandedLayout,
                listState = listState,
                onChooseOption = chooseOption,
                mediaOpenerFocusRequester = mediaOpenerFocusRequester,
                onOpenMediaViewer = {
                    restoreMediaFocus = true
                    actions.onOpenMediaViewer()
                }
            )
        }
        if (state.mediaViewerOpen) {
            if (gallery != null) ArtworkMediaViewer(state, actions) else ProductMediaViewer(state, actions)
        }
    }
}

@Composable
@Suppress("LongParameterList") // Screen, inset and focus contracts are one destination boundary.
private fun ProductDetailBody(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    padding: PaddingValues,
    expandedLayout: Boolean,
    listState: LazyListState,
    onChooseOption: (Int) -> Unit,
    mediaOpenerFocusRequester: FocusRequester,
    onOpenMediaViewer: () -> Unit
) {
    val spacing = LocalBrandSpacing.current
    if (expandedLayout && state.canRenderExpandedProductContent()) {
        ExpandedProductDetailContent(
            state = state,
            actions = actions,
            padding = padding,
            listState = listState,
            onChooseOption = onChooseOption,
            mediaOpenerFocusRequester = mediaOpenerFocusRequester,
            onOpenMediaViewer = onOpenMediaViewer
        )
        return
    }
    LazyColumn(
        state = listState,
        modifier =
            Modifier.fillMaxSize()
                .padding(padding)
                .consumeDestinationInsets(padding)
                .testTag(ProductDetailTestTags.CONTENT),
        contentPadding = PaddingValues(horizontal = spacing.generousDp.dp, vertical = spacing.generousDp.dp),
        verticalArrangement = Arrangement.spacedBy(spacing.generousDp.dp)
    ) {
        when {
            state.loading -> item {
                LinearProgressIndicator(Modifier.fillMaxWidth().testTag(ProductDetailTestTags.LOADING))
            }

            state.notFound -> item { ProductNotFound(actions.onBrowse) }

            state.failure != null -> item {
                CatalogError(state.failure, actions.onRetry, ProductDetailTestTags.ERROR)
            }

            state.product != null -> {
                item {
                    ProductMediaGallery(state, actions, mediaOpenerFocusRequester, onOpenMediaViewer)
                }
                productInformation(state, actions)
            }
        }
    }
}

private fun ProductDetailUiState.canRenderExpandedProductContent(): Boolean =
    product != null && !loading && !notFound && failure == null

@Composable
@Suppress("LongParameterList", "LongMethod")
private fun ExpandedProductDetailContent(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    padding: PaddingValues,
    listState: LazyListState,
    onChooseOption: (Int) -> Unit,
    mediaOpenerFocusRequester: FocusRequester,
    onOpenMediaViewer: () -> Unit
) {
    val spacing = LocalBrandSpacing.current
    Row(
        modifier =
            Modifier.fillMaxSize()
                .consumeDestinationInsets(padding)
                .padding(padding.withDestinationSpacing())
                .testTag(ProductDetailTestTags.CONTENT),
        horizontalArrangement = Arrangement.spacedBy(spacing.sectionDp.dp)
    ) {
        ProductMediaGallery(
            state = state,
            actions = actions,
            openerFocusRequester = mediaOpenerFocusRequester,
            onOpenMediaViewer = onOpenMediaViewer,
            modifier = Modifier.weight(1f)
        )
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.generousDp.dp),
                contentPadding = PaddingValues(bottom = spacing.normalDp.dp)
            ) {
                productInformation(state, actions)
            }
            ProductPurchaseBar(state, actions, includeNavigationBarInset = false, onChooseOption = onChooseOption)
        }
    }
}

@Composable
private fun ProductNotFound(onBrowse: () -> Unit) {
    CommerceStatePanel(
        title = stringResource(R.string.product_not_found),
        body = stringResource(R.string.product_not_found_body),
        primaryActionLabel = stringResource(R.string.product_browse),
        onPrimaryAction = onBrowse,
        testTag = ProductDetailTestTags.NOT_FOUND
    )
}

private fun LazyListScope.productInformation(state: ProductDetailUiState, actions: ProductDetailActions) {
    val product = requireNotNull(state.product)
    item {
        ProductSummary(state)
    }
    state.displayOptions.forEach { option ->
        item(key = "product-option-${option.id}") { ProductOptionGroup(option, state, actions) }
    }
    if (product.description.isNotBlank()) {
        item {
            val spacing = LocalBrandSpacing.current
            Column(verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)) {
                Text(
                    stringResource(R.string.product_description_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    remember(product.description, product.descriptionHtml) { product.displayDescription() },
                    style = if (isGalleryProductPresentation()) {
                        LocalBrandProductTypography.current.body
                    } else {
                        MaterialTheme.typography.bodyLarge
                    },
                    modifier = Modifier.testTag(ProductDetailTestTags.DESCRIPTION)
                )
            }
        }
    }
}

@Composable
private fun ProductSummary(state: ProductDetailUiState) {
    val gallery = isGalleryProductPresentation()
    val spacing = LocalBrandSpacing.current
    Column(verticalArrangement = Arrangement.spacedBy(if (gallery) spacing.generousDp.dp else spacing.compactDp.dp)) {
        Text(
            text = requireNotNull(state.product).title,
            style = if (gallery) LocalBrandProductTypography.current.title else MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() }.testTag(ProductDetailTestTags.TITLE)
        )
        PriceBlock(
            minimumPrice = state.minimumPrice,
            maximumPrice = state.maximumPrice,
            currentPrice = state.selectedVariant?.price,
            compareAtPrice = state.selectedVariant?.compareAtPrice,
            availabilityText = state.availabilityText(),
            unavailable = state.hasUnavailableSelection,
            emphasis = PriceBlockEmphasis.DETAIL,
            priceTestTag = ProductDetailTestTags.PRICE,
            priceTextStyle = if (gallery) LocalBrandProductTypography.current.price else null,
            availabilityTestTag = ProductDetailTestTags.AVAILABILITY
        )
        if (state.invalidRequestedVariant) {
            Text(
                text = stringResource(R.string.product_variant_changed),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag(ProductDetailTestTags.INVALID_VARIANT)
            )
        }
    }
}

@Composable
private fun ProductOptionGroup(
    option: StorefrontProductOption,
    state: ProductDetailUiState,
    actions: ProductDetailActions
) {
    val canClear = option.id == state.displayOptions.firstOrNull()?.id &&
        state.selectedOptions.isNotEmpty() && state.product?.variants?.any { it.availableForSale } == true
    VariantSelector(
        name = option.name,
        values = state.valueStates(option),
        onSelect = { value -> actions.onSelectOption(option.name, value) },
        onClearSelection = actions.onClearSelection.takeIf { canClear },
        clearSelectionEnabled = !state.addingToCart
    )
}

@Composable
@Suppress("LongMethod") // Gallery controls share one indexed media semantics surface.
private fun ProductMediaGallery(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    openerFocusRequester: FocusRequester,
    onOpenMediaViewer: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isGalleryProductPresentation()) {
        ArtworkMediaGallery(state, actions, openerFocusRequester, onOpenMediaViewer, modifier)
        return
    }
    val media = state.displayMedia
    val index = state.mediaIndex.coerceIn(0, media.lastIndex.coerceAtLeast(0))
    val spacing = LocalBrandSpacing.current
    val openLabel = stringResource(R.string.product_media_expand)
    Column(
        modifier =
            modifier.fillMaxWidth()
                .testTag(ProductDetailTestTags.MEDIA)
    ) {
        if (media.isEmpty()) {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.medium) {
                Box(Modifier.fillMaxWidth().padding(spacing.generousDp.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.cart_no_image), style = MaterialTheme.typography.bodyMedium)
                }
            }
            return@Column
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        ) {
            Box(
                Modifier.fillMaxSize()
                    .focusRequester(openerFocusRequester)
                    .focusable()
                    .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpenMediaViewer)
                    .testTag(ProductDetailTestTags.MEDIA_OPEN)
            ) {
                key(media.map { it.uri }) {
                    ProductMediaPager(media, index, requireNotNull(state.product).title, actions.onSelectMedia)
                }
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(spacing.normalDp.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape
                ) {
                    Icon(
                        painterResource(R.drawable.ic_artwork_expand),
                        contentDescription = null,
                        modifier = Modifier.padding(spacing.normalDp.dp).size(MEDIA_ARROW_SIZE)
                    )
                }
            }
        }
        if (media.size > 1) {
            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediaArrowButton(
                    onClick = { actions.onSelectMedia(index - 1) },
                    enabled = index > 0,
                    contentDescription = stringResource(R.string.product_media_previous),
                    testTag = ProductDetailTestTags.MEDIA_PREVIOUS
                )
                Text(
                    stringResource(R.string.product_media_position, index + 1, media.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(
                        horizontal = spacing.normalDp.dp,
                        vertical = spacing.compactDp.dp
                    )
                )
                MediaArrowButton(
                    onClick = { actions.onSelectMedia(index + 1) },
                    enabled = index < media.lastIndex,
                    contentDescription = stringResource(R.string.product_media_next),
                    rotate = true,
                    testTag = ProductDetailTestTags.MEDIA_NEXT
                )
            }
        }
    }
}

@Composable
private fun ProductMediaPager(media: List<StorefrontMedia>, index: Int, description: String, onSelect: (Int) -> Unit) {
    val pager = rememberPagerState(initialPage = index, pageCount = { media.size })
    val currentIndex by rememberUpdatedState(index)
    val currentOnSelect by rememberUpdatedState(onSelect)
    LaunchedEffect(index) {
        with(pager) {
            scroll(MutatePriority.PreventUserInput) { updateCurrentPage(index) }
        }
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { page ->
            if (page != currentIndex) currentOnSelect(page)
        }
    }
    HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
        ArtworkImage(media[page], description)
    }
}

@Composable
private fun MediaArrowButton(
    onClick: () -> Unit,
    enabled: Boolean,
    contentDescription: String,
    rotate: Boolean = false,
    testTag: String? = null
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier =
            Modifier.size(MINIMUM_TOUCH_TARGET_SIZE).then(
                if (testTag == null) Modifier else Modifier.testTag(testTag)
            )
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = contentDescription,
            modifier = Modifier.size(MEDIA_ARROW_SIZE).rotate(if (rotate) HALF_TURN_DEGREES else 0f)
        )
    }
}

@Composable
@Suppress("LongMethod") // Full-screen media, safe controls, Back, and focus form one dialog contract.
private fun ProductMediaViewer(state: ProductDetailUiState, actions: ProductDetailActions) {
    val media = state.displayMedia
    if (media.isEmpty()) return
    val index = state.mediaIndex.coerceIn(0, media.lastIndex)
    val closeFocusRequester = remember { FocusRequester() }
    Dialog(
        onDismissRequest = actions.onCloseMediaViewer,
        properties =
            DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                dismissOnClickOutside = false
            )
    ) {
        BackHandler(onBack = actions.onCloseMediaViewer)
        DialogSystemBarAppearance()
        RequestDialogFocus(closeFocusRequester)
        Surface(
            color = Color.Black,
            modifier = Modifier.fillMaxSize().testTag(ProductDetailTestTags.MEDIA_VIEWER)
        ) {
            Box(Modifier.fillMaxSize()) {
                ArtworkImage(media[index], requireNotNull(state.product).title, onDarkBackground = true)
                Column(
                    modifier =
                        Modifier.fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(LocalBrandSpacing.current.normalDp.dp),
                    verticalArrangement = Arrangement.spacedBy(LocalBrandSpacing.current.normalDp.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = MEDIA_VIEWER_CONTROL_ALPHA)
                        ) {
                            Text(
                                stringResource(R.string.product_media_position, index + 1, media.size),
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                modifier =
                                    Modifier.padding(
                                        horizontal = LocalBrandSpacing.current.normalDp.dp,
                                        vertical = LocalBrandSpacing.current.compactDp.dp
                                    )
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = MEDIA_VIEWER_CONTROL_ALPHA)
                        ) {
                            TextButton(
                                onClick = actions.onCloseMediaViewer,
                                modifier =
                                    Modifier.focusRequester(closeFocusRequester)
                                        .focusable()
                                        .heightIn(min = MINIMUM_TOUCH_TARGET_SIZE)
                                        .testTag(ProductDetailTestTags.MEDIA_CLOSE)
                            ) {
                                Text(stringResource(R.string.close), color = Color.White)
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ViewerNavigationButton(
                            text = stringResource(R.string.product_media_previous),
                            onClick = { actions.onSelectMedia(index - 1) },
                            enabled = index > 0
                        )
                        ViewerNavigationButton(
                            text = stringResource(R.string.product_media_next),
                            onClick = { actions.onSelectMedia(index + 1) },
                            enabled = index < media.lastIndex
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewerNavigationButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = MEDIA_VIEWER_CONTROL_ALPHA)
    ) {
        TextButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.heightIn(min = MINIMUM_TOUCH_TARGET_SIZE)
        ) {
            Text(text, color = if (enabled) Color.White else Color.White.copy(alpha = DISABLED_ALPHA))
        }
    }
}

private val MEDIA_ARROW_SIZE = 20.dp
private const val MEDIA_VIEWER_CONTROL_ALPHA = 0.72f
internal fun isExpandedProductLayout(availableWidth: Dp): Boolean = availableWidth >= EXPANDED_PRODUCT_WIDTH

private val EXPANDED_PRODUCT_WIDTH = 840.dp
private const val DISABLED_ALPHA = 0.38f
private const val HALF_TURN_DEGREES = 180f
private val MINIMUM_TOUCH_TARGET_SIZE = 48.dp
