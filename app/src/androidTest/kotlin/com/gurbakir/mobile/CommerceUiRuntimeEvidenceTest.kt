@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
@file:Suppress("MagicNumber", "LongMethod")

package com.gurbakir.mobile

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.drawable.ColorDrawable
import android.os.SystemClock
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gurbakir.mobile.account.AccountTestTags
import com.gurbakir.mobile.catalog.CatalogTestTags
import com.gurbakir.mobile.config.BuildConfigurationSource
import com.gurbakir.mobile.home.HomeTestTags
import com.gurbakir.mobile.product.ProductDetailUiState
import com.gurbakir.mobile.search.SearchTestTags
import com.gurbakir.mobile.wishlist.WishlistTestTags
import com.gurbakir.storefront.CatalogProductSummary
import com.gurbakir.storefront.ProductDetailRequest
import com.gurbakir.storefront.ProductSearchPageRequest
import com.gurbakir.storefront.StorefrontApolloClientFactory
import com.gurbakir.storefront.StorefrontMediaPolicy
import com.gurbakir.storefront.StorefrontProductDetail
import com.gurbakir.storefront.StorefrontResult
import java.io.File
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Opt-in exact-application visual evidence. Public reads and disposable device data only. */
@RunWith(AndroidJUnit4::class)
class CommerceUiRuntimeEvidenceTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val query get() = InstrumentationRegistry.getArguments().getString("searchQuery") ?: "tava"
    private val catalog by lazy { currentCatalog() }
    private val captureRun get() = InstrumentationRegistry.getArguments().getString("captureRun")

    @Before
    fun requireExplicitEvidenceRun() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("captureUi") == "true")
        captureRun?.let { require(it.matches(Regex("[A-Za-z0-9_-]{1,48}"))) { "Invalid capture run name." } }
    }

    @After
    fun restoreDisposableRuntimeAppearance() {
        if (InstrumentationRegistry.getArguments().getString("captureUi") == "true") {
            shell("settings put system font_scale 1.0")
            shell("cmd uimode night no")
        }
    }

    @Test
    fun publicHomeShopCollectionAndEmptyCart() {
        waitForHomeEditorial()
        capture("home-top", hasTestTag(HomeTestTags.FEATURED_CARD))
        composeRule.onNodeWithTag(HomeTestTags.CONTENT).performScrollToNode(hasTestTag(HomeTestTags.STORIES))
        composeRule.onNodeWithTag(HomeTestTags.STORIES).performClick()
        waitFor(HomeTestTags.STORIES_BACK)
        capture("stories")
        pressBack()
        composeRule.onNodeWithTag(HomeTestTags.CONTENT).performTouchInput { swipeUp() }
        capture("home-lower")
        navigate("categories", CatalogTestTags.CATEGORIES_ROOT)
        waitForProductTiles()
        capture("shop", tagPrefix("catalog-product-media-"))
        composeRule.onNodeWithTag(CatalogTestTags.BROWSE_CHOOSER).performClick()
        waitFor(CatalogTestTags.CATEGORIES_GRID)
        capture("collection-chooser")
        val category = tagPrefix("category-") and hasClickAction() and
            SemanticsMatcher.expectValue(SemanticsProperties.Selected, false)
        composeRule.onAllNodes(category)[0].performClick()
        waitFor(CatalogTestTags.COLLECTION_RESULT_COUNT)
        waitForProductTiles()
        capture("collection", tagPrefix("catalog-product-media-"))
        navigate("home", HomeTestTags.ROOT)
        composeRule.onNodeWithTag(HomeTestTags.CART).performClick()
        waitFor("cart-empty")
        capture("cart-empty")
    }

    @Test
    fun publicSearchWishlistAndProductPurchaseStates() {
        search()
        capture("search-results", tagPrefix("catalog-product-media-"))
        val detail = catalog.detail
        openSearchProduct(detail.handle)
        capture("product-initial", hasTestTag("product-detail-media-open"))
        openProductOptions()
        capture("product-variants")
        val variant = detail.variants.first { it.availableForSale }
        variant.selectedOptions.forEach { choice ->
            val tag = "product-option-${choice.name.hashCode().toUInt()}-${choice.value.hashCode().toUInt()}"
            composeRule.onNodeWithTag("product-detail-option-list").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertIsEnabled().performClick()
        }
        composeRule.onNodeWithTag("product-detail-close-options").performClick()
        waitFor("product-detail-add-to-cart")
        composeRule.onNodeWithTag("product-detail-add-to-cart").assertIsEnabled()
        capture("product-selected")
        composeRule.onNodeWithTag(
            "product-detail-content"
        ).performScrollToNode(hasTestTag("product-detail-description-toggle"))
        composeRule.onNodeWithTag("product-detail-description-toggle").performClick()
        composeRule.onNodeWithTag("product-detail-content")
            .performScrollToNode(hasTestTag("product-detail-description"))
        capture("product-description")
        captureWishlist(detail)
        search()
        val unavailable = catalog.products.firstOrNull { !it.availableForSale }
        if (unavailable == null) {
            fixture(
                Stage4EvidenceActivity::class.java,
                "PRODUCT_SOLD_OUT",
                "product-detail-purchase-bar",
                "product-unavailable-fixture"
            )
        } else {
            openSearchProduct(unavailable.handle)
            composeRule.onNodeWithTag("product-detail-add-to-cart").assertDoesNotExist()
            capture("product-unavailable")
            pressBack()
        }
        composeRule.onNodeWithTag(SearchTestTags.INPUT).assertIsDisplayed()
        composeRule.onNodeWithTag(SearchTestTags.CLEAR).performClick()
        waitFor(SearchTestTags.HISTORY)
        capture("search-history")
    }

    @Test
    fun signedOutAccountAndOwnedPolicyIndex() {
        navigate("account", AccountTestTags.ROOT)
        waitFor(AccountTestTags.SIGN_IN)
        capture("account-signed-out")
        composeRule.onNodeWithTag(AccountTestTags.LEGAL_SUPPORT).performScrollTo().performClick()
        waitForText(composeRule.activity.getString(R.string.legal_support_page_privacy))
        capture("help")
    }

    @Test
    fun controlledPrivateAndCartFixtures() {
        fixture(Stage3EvidenceActivity::class.java, "ACCOUNT", AccountTestTags.SUMMARY, "account-authenticated-fixture")
        fixture(Stage3EvidenceActivity::class.java, "PROFILE", "profile-content", "profile-fixture")
        fixture(Stage3EvidenceActivity::class.java, "ADDRESS", "address-form-content", "address-form-fixture")
        fixture(Stage4EvidenceActivity::class.java, "CART_CUSTOMER", "cart-root", "cart-populated-fixture")
    }

    @Test
    fun darkCommerceAndUtilityRemainReadable() {
        shell("cmd uimode night yes")
        composeRule.activityRule.scenario.recreate()
        check(
            composeRule.activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
                Configuration.UI_MODE_NIGHT_YES
        )
        waitForHomeEditorial()
        check(
            (composeRule.activity.window.decorView.background as? ColorDrawable)?.color ==
                com.gurbakir.mobile.brand.GurbakirBrand.configuration.designTokens.colors.dark.background.value.toInt()
        )
        capture("dark-home")
        search()
        capture("dark-search", tagPrefix("catalog-product-media-"))
        openSearchProduct(catalog.detail.handle)
        capture("dark-product", hasTestTag("product-detail-media-open"))
        fixture(Stage3EvidenceActivity::class.java, "ACCOUNT", AccountTestTags.SUMMARY, "dark-account-fixture")
    }

    @Test
    fun largeTextCommerceAndUtilityReflow() {
        shell("settings put system font_scale 2.0")
        composeRule.activityRule.scenario.recreate()
        check(composeRule.activity.resources.configuration.fontScale >= 1.9f)
        waitForHomeEditorial()
        capture("large-text-home")
        search()
        capture("large-text-search", tagPrefix("catalog-product-media-"))
        openSearchProduct(catalog.detail.handle)
        openProductOptions()
        capture("large-text-product-options")
        composeRule.onNodeWithTag("product-detail-close-options").performClick()
        fixture(Stage3EvidenceActivity::class.java, "ACCOUNT", AccountTestTags.SUMMARY, "large-text-account-fixture")
        fixture(Stage4EvidenceActivity::class.java, "CART_CUSTOMER", "cart-root", "large-text-cart-fixture")
    }

    private fun search() {
        navigate("search", SearchTestTags.ROOT)
        composeRule.onNodeWithTag(SearchTestTags.INPUT).performTextReplacement(query)
        composeRule.onNodeWithTag(SearchTestTags.SUBMIT).performClick()
        waitFor(SearchTestTags.RESULT_COUNT)
        waitForProductTiles()
        composeRule.runOnUiThread {
            ViewCompat.getWindowInsetsController(composeRule.activity.window.decorView)
                ?.hide(WindowInsetsCompat.Type.ime())
        }
        composeRule.waitUntil(10_000) {
            ViewCompat.getRootWindowInsets(composeRule.activity.window.decorView)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == false
        }
    }

    private data class CatalogSample(val products: List<CatalogProductSummary>, val detail: StorefrontProductDetail)

    private fun currentCatalog(): CatalogSample = runBlocking {
        withTimeout(60_000) {
            val configuration = BuildConfigurationSource.current.storefront
            val gateways = StorefrontApolloClientFactory.createGateways(
                configuration,
                StorefrontMediaPolicy(configuration.domain)
            )
            val result = gateways.search.searchProducts(ProductSearchPageRequest(query))
            check(result is StorefrontResult.Success) { "Configured Storefront search failed." }
            val products = result.value.products
            val candidates = products.filter { it.availableForSale && it.media != null }
                .sortedByDescending { it.hasPriceRange }.take(8)
            val detail = candidates.firstNotNullOfOrNull { candidate ->
                val response = gateways.product.loadProductDetail(ProductDetailRequest(candidate.id))
                (response as? StorefrontResult.Success)?.value?.takeIf { product ->
                    ProductDetailUiState(product).displayOptions.isNotEmpty() && product.media.isNotEmpty() &&
                        product.variants.any { it.availableForSale }
                }
            }
            CatalogSample(products, checkNotNull(detail) { "No illustrated selectable product in the search sample." })
        }
    }

    private fun openSearchProduct(handle: String) {
        val tile = hasTestTag(CatalogTestTags.product(handle))
        composeRule.onNodeWithTag(SearchTestTags.GRID).performScrollToNode(tile)
        composeRule.onNode(tile).performClick()
        waitFor("product-detail-purchase-bar")
    }

    private fun openProductOptions() {
        composeRule.onNodeWithTag("product-detail-choose-options").performClick()
        waitFor("product-detail-option-list")
    }

    private fun navigate(destination: String, root: String) {
        val target = hasTestTag("production-primary-$destination")
        composeRule.waitUntilExactlyOneExists(target, 60_000)
        if (destination in listOf("home", "categories", "wishlist")) {
            composeRule.onNode(target).performScrollTo()
        }
        composeRule.onNode(target).performClick()
        waitFor(root)
    }

    private fun waitFor(tag: String) {
        composeRule.waitUntilExactlyOneExists(hasTestTag(tag), 60_000)
        composeRule.onNodeWithTag(tag).assertIsDisplayed()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(60_000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasText(text))
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForProductTiles() {
        composeRule.waitUntil(60_000) {
            composeRule.onAllNodes(tagPrefix("catalog-product-title-"), useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForHomeEditorial() {
        waitFor(HomeTestTags.ROOT)
        composeRule.waitUntil(60_000) {
            val editorial = tagPrefix("home-video-") or tagPrefix("home-image-") or
                hasTestTag(HomeTestTags.FEATURED_CARD) or tagPrefix("home-collection-")
            composeRule.onAllNodes(editorial, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForWishlistItems() {
        composeRule.waitUntil(60_000) {
            composeRule.onAllNodes(tagPrefix("catalog-product-title-"), useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun captureWishlist(detail: StorefrontProductDetail) {
        val added = mutableListOf<String>()
        val journey = runCatching {
            saveProductToWishlist(detail.id, added)
            pressBack()
            navigate("wishlist", WishlistTestTags.ROOT)
            waitForWishlistItems()
            capture("wishlist-populated")
            search()
            val additional = catalog.products.filter { it.handle != detail.handle }.take(2)
            additional.forEach { product ->
                openSearchProduct(product.handle)
                saveProductToWishlist(product.id, added)
                pressBack()
                waitFor(SearchTestTags.INPUT)
            }
            navigate("wishlist", WishlistTestTags.ROOT)
            waitForWishlistItems()
            if (additional.isNotEmpty()) capture("wishlist-many")
        }
        val cleanup = runCatching { removeEvidenceMemberships(added) }
        journey.exceptionOrNull()?.let { primary ->
            cleanup.exceptionOrNull()?.let(primary::addSuppressed)
            throw primary
        }
        cleanup.getOrThrow()
        if (composeRule.onAllNodes(hasTestTag(WishlistTestTags.EMPTY)).fetchSemanticsNodes().isNotEmpty()) {
            capture("wishlist-empty")
        }
    }

    private fun removeEvidenceMemberships(added: List<String>) {
        if (added.isEmpty()) return
        if (composeRule.onAllNodes(hasTestTag("product-detail-root")).fetchSemanticsNodes().isNotEmpty()) {
            pressBack()
        }
        if (composeRule.onAllNodes(hasTestTag(WishlistTestTags.ROOT)).fetchSemanticsNodes().isEmpty()) {
            navigate("wishlist", WishlistTestTags.ROOT)
        }
        val grid = composeRule.onNodeWithTag(WishlistTestTags.CONTENT)
        val removeLabel = composeRule.activity.getString(R.string.wishlist_remove)
        val failures = added.mapNotNull { id ->
            runCatching {
                fun index() = grid.fetchSemanticsNode().config[SemanticsProperties.IndexForKey](id)
                composeRule.waitUntil(10_000) { index() >= 0 }
                grid.performScrollToKey(id)
                // A rough network can leave a saved product as an unresolved full-width row.
                val resolved = hasTestTag(WishlistTestTags.toggle(id))
                val unresolved = hasText(removeLabel) and hasClickAction() and
                    hasAnyAncestor(hasTestTag(WishlistTestTags.item(id)))
                val remove = resolved or unresolved
                composeRule.waitUntilExactlyOneExists(remove, timeoutMillis = 10_000)
                composeRule.onNode(remove).assertIsEnabled().performClick()
                composeRule.waitUntil(10_000) { index() < 0 }
            }.exceptionOrNull()
        }
        failures.firstOrNull()?.let { first ->
            failures.drop(1).forEach(first::addSuppressed)
            throw first
        }
    }

    private fun saveProductToWishlist(id: String, added: MutableList<String>) {
        val tag = WishlistTestTags.toggle(id)
        val button = composeRule.onNodeWithTag(tag)
        composeRule.waitUntil(10_000) {
            button.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Disabled) == null
        }
        val save = composeRule.activity.getString(R.string.wishlist_save)
        if (save in button.fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()) {
            button.performClick()
            added.add(id)
            val remove = composeRule.activity.getString(R.string.wishlist_remove)
            composeRule.waitUntil(10_000) {
                remove in button.fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
            }
        }
    }

    private fun tagPrefix(prefix: String) = SemanticsMatcher("tag starts with $prefix") {
        it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true
    }

    private fun <T : androidx.activity.ComponentActivity> fixture(
        activity: Class<T>,
        screen: String,
        tag: String,
        name: String
    ) {
        val intent = Intent(instrumentation.targetContext, activity).putExtra("screen", screen)
        ActivityScenario.launch<T>(intent).use { scenario ->
            waitFor(tag)
            scenario.onActivity { fixtureActivity ->
                val night = fixtureActivity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
                    Configuration.UI_MODE_NIGHT_YES
                val colors = com.gurbakir.mobile.brand.GurbakirBrand.configuration.designTokens.colors
                val expectedBackground = if (night) colors.dark.background else colors.light.background
                check(
                    (fixtureActivity.window.decorView.background as? ColorDrawable)?.color ==
                        expectedBackground.value.toInt()
                )
            }
            if (screen == "PRODUCT_SOLD_OUT") {
                composeRule.onNodeWithTag("product-detail-add-to-cart").assertDoesNotExist()
            }
            capture(name)
            if (screen == "CART_CUSTOMER") {
                composeRule.onNodeWithTag("cart-checkout").assertIsDisplayed()
                capture("$name-checkout")
            }
        }
    }

    private fun capture(name: String, imagery: SemanticsMatcher? = null) {
        composeRule.waitForIdle()
        if (imagery != null) waitForPaintedImages(imagery)
        SystemClock.sleep(300)
        val bitmap = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        val base = File(instrumentation.targetContext.getExternalFilesDir(null), "commerce-ui-v3")
        val directory = captureRun?.let { File(base, it) } ?: base
        check(directory.mkdirs() || directory.isDirectory)
        File(directory, "$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        File(directory, "$name.json").writeText(
            org.json.JSONObject().put("name", name)
                .put("api", android.os.Build.VERSION.SDK_INT)
                .put("widthPx", bitmap.width).put("heightPx", bitmap.height)
                .put("densityDpi", instrumentation.targetContext.resources.displayMetrics.densityDpi)
                .put("fontScale", instrumentation.targetContext.resources.configuration.fontScale)
                .put("uiMode", instrumentation.targetContext.resources.configuration.uiMode)
                .put("applicationId", BuildConfig.APPLICATION_ID)
                .put("version", BuildConfig.VERSION_NAME)
                .toString(2)
        )
        bitmap.recycle()
    }

    private fun waitForPaintedImages(matcher: SemanticsMatcher) {
        composeRule.waitUntil(25_000) {
            val frames = composeRule.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes()
                .map { it.boundsInWindow }.filter { it.width >= 80 && it.height >= 80 }.take(2)
            if (frames.isEmpty()) return@waitUntil false
            val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return@waitUntil false
            try {
                frames.all { bitmap.hasPhotograph(it) }
            } finally {
                bitmap.recycle()
            }
        }
    }

    // Sample the image interior away from card controls, text labels and rounded corners.
    private fun Bitmap.hasPhotograph(frame: Rect): Boolean {
        val colors = buildSet {
            for (row in 2..8) {
                for (column in 2..8) {
                    val x = (frame.left + frame.width * column / 10).toInt().coerceIn(0, width - 1)
                    val y = (frame.top + frame.height * row / 10).toInt().coerceIn(0, height - 1)
                    add(getPixel(x, y) and 0x00F0F0F0)
                }
            }
        }
        return colors.size >= 8
    }

    private fun shell(command: String) {
        instrumentation.uiAutomation.executeShellCommand(command).use { descriptor ->
            android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
        }
    }
}
