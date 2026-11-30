@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)

package com.gurbakir.mobile.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gurbakir.mobile.CoreTestTheme
import com.gurbakir.mobile.captureReviewScreenshot
import com.gurbakir.mobile.catalog.CatalogTestTags
import com.gurbakir.mobile.navigateProduct
import com.gurbakir.mobile.navigation.CollectionRoute
import com.gurbakir.mobile.performDeterministicClick
import com.gurbakir.storefront.CatalogProductSummary
import com.gurbakir.storefront.HomeCollectionSummary
import com.gurbakir.storefront.HomeProductSummary
import com.gurbakir.storefront.StorefrontMedia
import com.gurbakir.storefront.StorefrontMediaPolicy
import com.gurbakir.storefront.StorefrontMoney
import com.gurbakir.storefront.StorefrontVideoSource
import java.math.BigDecimal
import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private fun performContentRefresh() {
        val refresh = composeRule.onNodeWithTag(HomeTestTags.REFRESH).assertIsDisplayed()
            .fetchSemanticsNode().config[SemanticsActions.CustomActions].single()
        composeRule.runOnIdle { assertTrue(refresh.action()) }
    }

    @Test
    fun quietHomeRetainsRefreshAsAnAccessibleContentAction() {
        var refreshes = 0
        composeRule.setContent {
            CoreTestTheme {
                HomeScreen(presentationState(), "Test", HomeActions(refreshContent = { refreshes += 1 }))
            }
        }
        val refresh = composeRule.onNodeWithTag(HomeTestTags.REFRESH)
            .fetchSemanticsNode().config[SemanticsActions.CustomActions].single()
        composeRule.runOnIdle { assertTrue(refresh.action()) }
        assertEquals(1, refreshes)
    }

    @Test
    fun activeRefreshKeepsItsIndicatorBelowTheHeaderAndVisibleAboveEditorialContent() {
        val initial = presentationState()
        setHome(
            initial.copy(requestActive = true, presentation = initial.presentation?.copy(refreshing = true)),
            HomeActions(refreshContent = {})
        )
        val wordmark = composeRule.onNodeWithTag(HomeTestTags.WORDMARK).fetchSemanticsNode().boundsInRoot
        val indicator = composeRule.onNodeWithTag(HomeTestTags.REFRESHING)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("The refresh indicator must stay below the header", indicator.top >= wordmark.bottom)
        captureReviewScreenshot("home-refreshing", composeRule)
    }

    @Test
    fun wordmarkDoesNotOverlapCartAtLargeTextOnCompactWidth() {
        composeRule.setContent {
            CoreTestTheme {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, 1.5f)) {
                    Box(Modifier.requiredWidth(274.dp).fillMaxHeight()) {
                        HomeScreen(HomeUiState(requestActive = true), "Gürbakır", HomeActions(refreshContent = {}))
                    }
                }
            }
        }

        val wordmark = composeRule.onNodeWithTag(HomeTestTags.WORDMARK).fetchSemanticsNode().boundsInRoot
        val cart = composeRule.onNodeWithTag(HomeTestTags.CART).fetchSemanticsNode().boundsInRoot
        assertTrue("Home wordmark overlaps Cart at large text", wordmark.right <= cart.left)
    }

    @Test
    fun imageAndVideoProductTargetsUseTheProductionProductNavigationBinding() {
        val target = RemoteHomeTarget(
            com.gurbakir.storefront.HomeResourceKey(com.gurbakir.storefront.HomeResourceKind.PRODUCT, PRODUCT_GID),
            "current-product-handle"
        )
        val image = HomeRenderedSection.Image(
            "target-image",
            HomeText.Remote("Image"),
            HomeImagePresentation.BANNER,
            media(),
            "Image",
            null,
            target,
            "image-revision"
        )
        val video = videoSection().copy(target = target)
        lateinit var nav: androidx.navigation.NavHostController
        val coordinator = HomePlaybackCoordinator(StorefrontMediaPolicy("example.com"), HomePlaybackClock { 0 })
        composeRule.setContent {
            CoreTestTheme {
                val controller = androidx.navigation.compose.rememberNavController()
                androidx.compose.runtime.SideEffect { nav = controller }
                com.gurbakir.mobile.ProductionNavHost(
                    navController = controller,
                    deepLinks = com.gurbakir.mobile.capabilityDeepLinks,
                    applicationComposition = com.gurbakir.mobile.capabilityComposition(account = false),
                    content = com.gurbakir.mobile.ProductionDestinationContent(
                        home = {
                            HomeScreen(
                                presentationState(sections = listOf(image, video)),
                                "Test",
                                HomeActions(
                                    refreshContent = {},
                                    openProduct = controller::navigateProduct,
                                    openCollection = { controller.navigate(CollectionRoute(it)) },
                                    playbackCoordinator = coordinator
                                )
                            )
                        },
                        product = { androidx.compose.material3.Text(it.productId) }
                    )
                )
            }
        }
        composeRule.onNode(hasClickAction() and hasAnyAncestor(hasTestTag(HomeTestTags.image(image.stableId))))
            .performScrollTo().performDeterministicClick()
        composeRule.onNodeWithText("1").assertIsDisplayed()
        composeRule.runOnIdle { nav.popBackStack() }
        composeRule.onNodeWithTag(
            HomeTestTags.videoTarget(video.stableId)
        ).performScrollTo().performDeterministicClick()
        composeRule.onNodeWithText("1").assertIsDisplayed()
    }

    @Test
    fun healthyAndEmptyHomeExposeAccessibleManualRefresh() {
        var refreshes = 0
        var state by mutableStateOf(presentationState())
        val actions = HomeActions(refreshContent = { refreshes += 1 })
        composeRule.setContent { CoreTestTheme { HomeScreen(state, "Test", actions) } }
        performContentRefresh()
        assertEquals(1, refreshes)

        composeRule.runOnIdle {
            state = presentationState(editorial = HomeEditorialState.IntentionalEmpty, sections = emptyList())
        }
        composeRule.onNodeWithTag(HomeTestTags.EMPTY).assertIsDisplayed()
        performContentRefresh()
        assertEquals(2, refreshes)
    }

    @Test
    fun refreshIsDisabledOnlyWhileRequestIsActive() {
        var state by mutableStateOf(HomeUiState(requestActive = true))
        val actions = HomeActions(refreshContent = {})
        composeRule.setContent { CoreTestTheme { HomeScreen(state, "Test", actions) } }
        assertTrue(
            composeRule.onNodeWithTag(HomeTestTags.REFRESH).assertIsDisplayed()
                .fetchSemanticsNode().config[SemanticsActions.CustomActions].isEmpty()
        )

        composeRule.runOnIdle {
            state = HomeUiState(
                loading = false,
                requestActive = false,
                failure = HomeLoadFailure(HomeLoadFailureCategory.SERVICE, false)
            )
        }
        composeRule.onNodeWithTag(HomeTestTags.HOME_ERROR).assertIsDisplayed()
        assertEquals(
            1,
            composeRule.onNodeWithTag(HomeTestTags.REFRESH)
                .fetchSemanticsNode().config[SemanticsActions.CustomActions].size
        )
    }

    @Test
    fun legalSupportIsAppendedAcrossLoadingEmptyErrorAndHealthyStates() {
        val actions = HomeActions(refreshContent = {}, openLegalSupport = {})
        val states = listOf(
            HomeUiState(requestActive = true),
            presentationState(editorial = HomeEditorialState.IntentionalEmpty, sections = emptyList()),
            HomeUiState(
                loading = false,
                requestActive = false,
                failure = HomeLoadFailure(HomeLoadFailureCategory.CONNECTION, true)
            ),
            presentationState()
        )
        var state by mutableStateOf(states.first())
        composeRule.setContent { CoreTestTheme { HomeScreen(state, "Test", actions) } }
        states.forEach { next ->
            composeRule.runOnIdle { state = next }
            composeRule.onNodeWithTag(HomeTestTags.CONTENT).performScrollToNode(hasTestTag(HomeTestTags.LEGAL_SUPPORT))
            composeRule.onNodeWithTag(HomeTestTags.LEGAL_SUPPORT).assertIsDisplayed()
        }
    }

    @Test
    fun typedCollectionAndProductActionsUseCurrentResolvedIdentity() {
        var collection: String? = null
        var product: String? = null
        setHome(
            presentationState(sections = listOf(collectionSection(), productSection())),
            HomeActions(
                refreshContent = {},
                openCollection = { collection = it },
                openProduct = { product = it }
            )
        )

        val list = composeRule.onNodeWithTag(HomeTestTags.CONTENT)
        val collectionTag = HomeTestTags.collection(COLLECTION_GID)
        list.performScrollToNode(hasTestTag(collectionTag))
        composeRule.onNodeWithTag(collectionTag).performDeterministicClick()
        list.performScrollToNode(hasTestTag(HomeTestTags.FEATURED_CARD))
        composeRule.onNodeWithTag(HomeTestTags.FEATURED_CARD).performDeterministicClick()
        assertEquals("current-collection-handle", collection)
        assertEquals(PRODUCT_GID, product)
    }

    @Test
    fun galleryDirectoryComposesDistantRowsOnlyWhenApproachedAndRoutesTheScrolledCollection() {
        val section = collectionSection()
        val template = section.items.single()
        val entries = (1..6).map { index ->
            template.copy(stableId = "entry-$index", summary = template.summary.copy(handle = "collection-$index"))
        }
        val state = presentationState(sections = listOf(section.copy(items = entries)))
        var opened: String? = null
        composeRule.setContent {
            CoreTestTheme {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                    Box(Modifier.requiredWidth(320.dp).height(380.dp)) {
                        HomeScreen(
                            state,
                            "Test",
                            HomeActions(refreshContent = {}, openCollection = { opened = it }),
                            screenPresentation = HomeScreenPresentation.Gallery
                        )
                    }
                }
            }
        }
        val list = composeRule.onNodeWithTag(HomeTestTags.CONTENT)
        list.performScrollToNode(hasTestTag(HomeTestTags.collection("entry-2")))
        val finalEntry = HomeTestTags.collection("entry-6")
        composeRule.onNodeWithTag(finalEntry).assertDoesNotExist()
        list.performScrollToNode(hasTestTag(finalEntry))
        composeRule.onNodeWithTag(finalEntry).assertIsDisplayed().performDeterministicClick()
        assertEquals("collection-6", opened)
    }

    @Test
    fun collectionPreviewOpensItsActualProductDirectlyFromHome() {
        val price = StorefrontMoney(BigDecimal("12.50"), "TRY")
        val product = CatalogProductSummary(PRODUCT_GID, "one", "First work", true, null, price, price)
        var opened: String? = null
        setHome(
            presentationState().copy(collectionProducts = listOf(product)),
            HomeActions(refreshContent = {}, openProduct = { opened = it })
        )
        composeRule.onNodeWithTag(HomeTestTags.collection(COLLECTION_GID)).assertIsDisplayed()
        val tag = CatalogTestTags.product(product.handle)
        composeRule.onNodeWithTag(HomeTestTags.CONTENT).performScrollToNode(hasTestTag(tag))
        composeRule.onNodeWithTag(tag).assertIsDisplayed().performDeterministicClick()
        assertEquals(PRODUCT_GID, opened)
    }

    @Test
    fun nonemptyEditorialWithNoRenderableResourcesIsNotIntentionalEmpty() {
        setHome(
            presentationState(
                editorial = HomeEditorialState.NonEmpty(emptyList()),
                sections = emptyList(),
                resourceStatus = HomeResourceStatus.NONE_RENDERABLE
            ),
            HomeActions(refreshContent = {})
        )
        composeRule.onNodeWithTag(HomeTestTags.NONRENDERABLE).assertIsDisplayed()
    }

    @Test
    fun temporarilyUnresolvedMediaShowsAnExplanatoryPanel() {
        setHome(
            presentationState(
                editorial = HomeEditorialState.NonEmpty(emptyList()),
                sections = emptyList(),
                resourceStatus = HomeResourceStatus.NON_PLAYABLE
            ),
            HomeActions(refreshContent = {})
        )
        composeRule.onNodeWithTag(HomeTestTags.NONRENDERABLE).assertIsDisplayed()
    }

    @Test
    fun videoRendersAnExplicitPlayControlWithoutStartingAPlaybackAttempt() {
        val section = videoSection()
        val coordinator = HomePlaybackCoordinator(StorefrontMediaPolicy("example.com"), HomePlaybackClock { 0 })
        composeRule.setContent {
            CoreTestTheme {
                HomeScreen(
                    state = presentationState(sections = listOf(section)),
                    brandDisplayName = "Test",
                    actions = HomeActions(refreshContent = {}, playbackCoordinator = coordinator)
                )
            }
        }

        composeRule.onNodeWithTag(HomeTestTags.videoPlay(section.stableId)).performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(null, coordinator.session(section).currentAttempt) }
    }

    private fun setHome(state: HomeUiState, actions: HomeActions) {
        composeRule.setContent { CoreTestTheme { HomeScreen(state, "Test", actions) } }
    }

    private fun presentationState(
        editorial: HomeEditorialState = HomeEditorialState.Packaged,
        sections: List<HomeRenderedSection> = listOf(collectionSection()),
        resourceStatus: HomeResourceStatus = HomeResourceStatus.COMPLETE
    ) = HomeUiState(
        presentation = HomePresentation(
            editorial,
            sections,
            HomeContentSource.PACKAGED,
            resourceStatus,
            null
        ),
        loading = false,
        requestActive = false
    )

    private fun collectionSection() = HomeRenderedSection.CollectionGrid(
        "grid",
        HomeText.Remote("Collections"),
        listOf(
            HomeCollectionItem(
                COLLECTION_GID,
                HomeText.Remote("Collection"),
                HomeCollectionSummary(COLLECTION_GID, "current-collection-handle", "Collection", media())
            )
        )
    )

    private fun productSection() = HomeRenderedSection.FeaturedProduct(
        "featured",
        HomeText.Remote("Featured"),
        HomeFeaturedItem(
            HomeProductSummary(
                PRODUCT_GID,
                "current-product-handle",
                "Product",
                true,
                media(),
                StorefrontMoney(BigDecimal("1.00"), "TRY")
            )
        )
    )

    private fun videoSection() = HomeRenderedSection.Video(
        stableId = "video-section",
        title = HomeText.Remote("Video"),
        sources =
            listOf(
                StorefrontVideoSource(
                    URI("https://cdn.shopify.com/videos/video.mp4"),
                    "video/mp4",
                    "mp4",
                    1280,
                    720
                )
            ),
        poster = null,
        altText = "Video",
        caption = null,
        target = null,
        revisionKey = "revision"
    )

    private fun media() = StorefrontMedia(
        URI("https://cdn.shopify.com/s/files/1/test.jpg"),
        "Product",
        100,
        100
    )

    private companion object {
        const val COLLECTION_GID = "gid://shopify/Collection/1"
        const val PRODUCT_GID = "gid://shopify/Product/1"
    }
}
