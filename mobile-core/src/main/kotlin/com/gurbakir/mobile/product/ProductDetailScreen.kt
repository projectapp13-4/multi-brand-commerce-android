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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.semantics.stateDescription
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
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState
import com.gurbakir.mobile.wishlist.WishlistProductAction
import com.gurbakir.mobile.wishlist.WishlistProductIconButton
import com.gurbakir.mobile.wishlist.productAction
import com.gurbakir.storefront.StorefrontMedia
import com.gurbakir.storefront.StorefrontProductOption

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
    val mediaOpener = remember { FocusRequester() }
    var restoreMediaFocus by remember { mutableStateOf(false) }
    var chooseOptions by rememberSaveable(state.product?.id) { mutableStateOf(false) }
    LaunchedEffect(state.mediaViewerOpen) {
        if (!state.mediaViewerOpen && restoreMediaFocus) {
            withFrameNanos { }
            mediaOpener.requestFocus()
            restoreMediaFocus = false
        }
    }
    val gallery = LocalProductDetailPresentation.current as? ProductDetailPresentation.Gallery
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
            if (state.product != null && !chooseOptions) {
                ProductPurchaseBar(state, actions, onChooseOptions = { chooseOptions = true })
            }
        }
    ) { padding ->
        ProductDetailBody(state, actions, padding, mediaOpener) {
            restoreMediaFocus = true
            actions.onOpenMediaViewer()
        }
    }
    if (chooseOptions && state.product != null) {
        ProductChoiceSheet(state, actions, onClose = { chooseOptions = false })
    }
    if (state.mediaViewerOpen) {
        if (gallery != null) ArtworkMediaViewer(state, actions) else ProductMediaViewer(state, actions)
    }
}

@Composable
private fun ProductDetailBody(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    padding: PaddingValues,
    mediaOpener: FocusRequester,
    onOpenMedia: () -> Unit
) {
    val spacing = LocalBrandSpacing.current
    val gallery = isGalleryProductPresentation()
    BoxWithConstraints(Modifier.fillMaxSize().padding(padding).consumeDestinationInsets(padding)) {
        val wide = if (gallery) {
            isGalleryProductLayout(maxWidth, LocalDensity.current.fontScale)
        } else {
            isExpandedProductLayout(maxWidth)
        }
        val resolving = state.loading || state.notFound || state.failure != null
        if (wide && !resolving && state.product != null) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = spacing.generousDp.dp),
                horizontalArrangement = Arrangement.spacedBy(spacing.sectionDp.dp)
            ) {
                ProductMediaGallery(state, actions, mediaOpener, onOpenMedia, Modifier.weight(1f))
                LazyColumn(
                    Modifier.weight(1f).fillMaxHeight().testTag(ProductDetailTestTags.CONTENT),
                    contentPadding = PaddingValues(vertical = spacing.normalDp.dp)
                ) {
                    item { ProductLead(state) }
                    productInformation(state)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag(ProductDetailTestTags.CONTENT),
                contentPadding = PaddingValues(bottom = spacing.generousDp.dp)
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
                        if (!gallery) item { ProductLead(state) }
                        item { ProductMediaGallery(state, actions, mediaOpener, onOpenMedia) }
                        if (gallery) item { ProductLead(state) }
                        productInformation(state)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductLead(state: ProductDetailUiState) {
    val product = requireNotNull(state.product)
    val gallery = isGalleryProductPresentation()
    val spacing = LocalBrandSpacing.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = spacing.generousDp.dp, vertical = spacing.normalDp.dp),
        verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
    ) {
        Text(
            text = product.title,
            style = if (gallery) {
                LocalBrandProductTypography.current.title
            } else {
                MaterialTheme.typography.headlineMedium
            },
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
            priceTextStyle = if (gallery) {
                LocalBrandProductTypography.current.price
            } else {
                MaterialTheme.typography.titleMedium
            },
            availabilityTestTag = ProductDetailTestTags.AVAILABILITY
        )
    }
}

private fun LazyListScope.productInformation(state: ProductDetailUiState) {
    if (state.invalidRequestedVariant) {
        item {
            Text(
                stringResource(R.string.product_variant_changed),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(
                    LocalBrandSpacing.current.generousDp.dp
                ).testTag(ProductDetailTestTags.INVALID_VARIANT)
            )
        }
    }
    val product = requireNotNull(state.product)
    if (product.description.isNotBlank()) {
        item(key = "description") {
            var expanded by rememberSaveable(product.id) { mutableStateOf(false) }
            val spacing = LocalBrandSpacing.current
            val disclosure = stringResource(if (expanded) R.string.state_expanded else R.string.state_collapsed)
            Column(Modifier.fillMaxWidth().padding(horizontal = spacing.generousDp.dp)) {
                HorizontalDivider()
                Row(
                    Modifier.fillMaxWidth().clickable(role = Role.Button) { expanded = !expanded }
                        .semantics { stateDescription = disclosure }.heightIn(min = 56.dp)
                        .testTag(ProductDetailTestTags.DESCRIPTION_TOGGLE),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.product_description_title),
                        Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Icon(painterResource(R.drawable.ic_expand_more), null, Modifier.rotate(if (expanded) 180f else 0f))
                }
                if (expanded) {
                    Text(
                        remember(product.description, product.descriptionHtml) { product.displayDescription() },
                        style = if (isGalleryProductPresentation()) {
                            LocalBrandProductTypography.current.body
                        } else {
                            MaterialTheme.typography.bodyLarge
                        },
                        modifier = Modifier.padding(
                            bottom = spacing.generousDp.dp
                        ).testTag(ProductDetailTestTags.DESCRIPTION)
                    )
                }
                HorizontalDivider()
            }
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

@Composable
internal fun ProductOptionGroup(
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
    val openLabel = stringResource(R.string.product_media_expand)
    if (media.isEmpty()) {
        Box(
            modifier.fillMaxWidth().heightIn(min = 84.dp).testTag(ProductDetailTestTags.MEDIA),
            contentAlignment = Alignment.Center
        ) { Text(stringResource(R.string.product_no_media), style = MaterialTheme.typography.bodyMedium) }
        return
    }
    BoxWithConstraints(modifier.fillMaxWidth().testTag(ProductDetailTestTags.MEDIA)) {
        val naturalRatio = media.first().let { image ->
            val width = image.width ?: 0
            val height = image.height ?: 0
            if (width > 0 && height > 0) width.toFloat() / height else 1f
        }
        val height = (maxWidth / naturalRatio).coerceIn(220.dp, 412.dp)
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth().height(height)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    Modifier.fillMaxSize().focusRequester(openerFocusRequester).focusable()
                        .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpenMediaViewer)
                        .testTag(ProductDetailTestTags.MEDIA_OPEN)
                ) {
                    key(media.map { it.uri }) {
                        ProductMediaPager(media, index, requireNotNull(state.product).title, actions.onSelectMedia)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                ) {
                    IconButton(onClick = onOpenMediaViewer, modifier = Modifier.size(48.dp)) {
                        Icon(painterResource(R.drawable.ic_artwork_expand), contentDescription = openLabel)
                    }
                }
                if (media.size > 1) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MediaArrowButton(
                                {
                                    actions.onSelectMedia(index - 1)
                                },
                                index > 0,
                                stringResource(R.string.product_media_previous),
                                testTag = ProductDetailTestTags.MEDIA_PREVIOUS
                            )
                            Text(
                                stringResource(R.string.product_media_position, index + 1, media.size),
                                style = MaterialTheme.typography.labelMedium
                            )
                            MediaArrowButton(
                                {
                                    actions.onSelectMedia(index + 1)
                                },
                                index < media.lastIndex,
                                stringResource(R.string.product_media_next),
                                rotate = true,
                                testTag = ProductDetailTestTags.MEDIA_NEXT
                            )
                        }
                    }
                }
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
        ProductMediaImage(media[page], description, tagPrefix = "product")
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
                ProductMediaImage(
                    media[index],
                    requireNotNull(state.product).title,
                    onDarkBackground = true,
                    tagPrefix = "product"
                )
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
