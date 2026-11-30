@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.cart

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gurbakir.mobile.CoreTestTheme
import com.gurbakir.mobile.captureReviewScreenshot
import com.gurbakir.mobile.checkout.CheckoutFailure
import com.gurbakir.mobile.checkout.CheckoutFailureCategory
import com.gurbakir.mobile.checkout.CheckoutState
import com.gurbakir.mobile.checkout.CheckoutStatus
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.performDeterministicClick
import com.gurbakir.storefront.CartOwnership
import com.gurbakir.storefront.CartQuantityRule
import com.gurbakir.storefront.SensitiveCartLineId
import com.gurbakir.storefront.StorefrontMoney
import java.math.BigDecimal
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartScreenTest {
    @Test
    fun sharedPreparationStorageFailureShowsOneSessionRecoveryAction() {
        var retried = 0
        var checkedOut = 0
        setCartContent {
            CartScreen(
                state = CartState(
                    status = CartStatus.RESTRICTED,
                    ownership = CartOwnership.VERIFY_PENDING,
                    failure = CartFailure(CartFailureCategory.SECURE_STORAGE, true, true)
                ),
                checkoutState = CheckoutState(
                    status = CheckoutStatus.FAILED,
                    failure = CheckoutFailure(CheckoutFailureCategory.SECURE_STORAGE, true, true)
                ),
                actions = actions(retry = { retried++ }, checkout = { checkedOut++ })
            )
        }
        val notice = InstrumentationRegistry.getInstrumentation().targetContext.getString(
            R.string.account_failure_secure_storage
        )
        composeRule.onNodeWithText(notice).assertIsDisplayed()
        composeRule.onAllNodesWithTag(CartTestTags.RETRY).assertCountEquals(1)
        composeRule.onNodeWithTag(CartTestTags.RETRY).performDeterministicClick()
        composeRule.waitForIdle()
        assertEquals(1, retried)
        assertEquals(0, checkedOut)
        composeRule.onAllNodesWithTag(CartTestTags.CHECKOUT).assertCountEquals(0)
    }

    @Test
    fun pendingOwnershipOffersRetryWithoutDiscardingTheRetainedCart() {
        var retried = 0
        var discarded = 0
        setCartContent {
            CartScreen(
                state = CartState(status = CartStatus.RESTRICTED, ownership = CartOwnership.VERIFY_PENDING),
                actions = actions(retry = { retried++ }, discard = { discarded++ })
            )
        }
        composeRule.onNodeWithTag(CartTestTags.RETRY).assertIsDisplayed().performDeterministicClick()
        composeRule.waitForIdle()
        assertEquals(1, retried)
        assertEquals(0, discarded)
    }

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun providerAdjustmentRemainsVisibleForAVerifiedEmptyCart() {
        val zero = StorefrontMoney(BigDecimal.ZERO, "TRY")
        setCartContent {
            CartScreen(
                state = CartState(
                    status = CartStatus.ACTIVE,
                    cart = CartSummary(0, emptyList(), zero, zero, hasWarnings = true),
                    ownership = CartOwnership.ANONYMOUS
                ),
                actions = actions()
            )
        }

        val notice = InstrumentationRegistry.getInstrumentation().targetContext.getString(
            R.string.cart_server_adjustment
        )
        composeRule.onNodeWithText(notice).assertIsDisplayed()
        composeRule.onNodeWithTag(CartTestTags.EMPTY).assertIsDisplayed()
        composeRule.onAllNodesWithTag(CartTestTags.CHECKOUT).assertCountEquals(0)
    }

    @Test
    fun correctedQuantityRemainsVisibleWithoutAProviderWarningOrRemainingLines() {
        val zero = StorefrontMoney(BigDecimal.ZERO, "TRY")
        setCartContent {
            CartScreen(
                state = CartState(
                    status = CartStatus.ACTIVE,
                    cart = CartSummary(0, emptyList(), zero, zero, hasWarnings = false),
                    ownership = CartOwnership.ANONYMOUS,
                    adjustment = CartActionAdjustment(CartActionKind.UPDATE, 2L, 4L, 0L)
                ),
                actions = actions()
            )
        }

        val notice = InstrumentationRegistry.getInstrumentation().targetContext.getString(
            R.string.cart_server_adjustment
        )
        composeRule.onNodeWithText(notice).assertIsDisplayed()
        composeRule.onNodeWithTag(CartTestTags.EMPTY).assertIsDisplayed()
        composeRule.onAllNodesWithTag(CartTestTags.CHECKOUT).assertCountEquals(0)
    }

    @Test
    fun trueEmptyCartRemainsReadableAtTwoHundredPercentText() {
        var browsed = 0
        setCartContent(fontScale = 2f) {
            CartScreen(CartState(status = CartStatus.EMPTY), actions(browse = { browsed += 1 }))
        }

        composeRule.onNodeWithTag(CartTestTags.ROOT).assertIsDisplayed()
        composeRule.onNodeWithTag(CartTestTags.EMPTY).assertIsDisplayed()
        composeRule.onNodeWithTag(CartTestTags.BROWSE).performDeterministicClick()
        composeRule.waitForIdle()
        assertEquals(1, browsed)
    }

    @Test
    fun activeCartUsesServerQuantityRuleAndExposesRemoveSeparately() {
        val line = line(quantity = 2, CartQuantityRule(minimum = 2, maximum = 4, increment = 2))
        var increased: CartLine? = null
        var removed: SensitiveCartLineId? = null
        setCartContent {
            CartScreen(
                state = activeState(line),
                actions =
                    actions(
                        increase = { increased = it },
                        remove = { removed = it }
                    )
            )
        }

        composeRule.onNodeWithTag(CartTestTags.line(line.productId)).assertIsDisplayed()
        composeRule
            .onNodeWithTag(CartTestTags.increase(line.productId))
            .performScrollTo()
            .performDeterministicClick()
        composeRule.waitForIdle()
        composeRule
            .onNodeWithTag(CartTestTags.remove(line.productId))
            .performScrollTo()
            .performDeterministicClick()
        composeRule.waitForIdle()

        assertEquals(line, increased)
        assertEquals(line.id, removed)
    }

    @Test
    fun activeCartKeepsQuantityActionsReadableAtTwoHundredPercentText() {
        val line = line(quantity = 2, CartQuantityRule(minimum = 1, maximum = 4, increment = 1))
        setCartContent(fontScale = 2f) {
            CartScreen(state = activeState(line), actions = actions())
        }

        val decreaseBounds =
            composeRule
                .onNodeWithTag(CartTestTags.decrease(line.productId))
                .performScrollTo()
                .assertIsDisplayed()
                .fetchSemanticsNode()
                .boundsInRoot
        val increaseBounds =
            composeRule
                .onNodeWithTag(CartTestTags.increase(line.productId))
                .assertIsDisplayed()
                .fetchSemanticsNode()
                .boundsInRoot

        assertTrue(
            "Decrease and increase must share a row: $decreaseBounds vs $increaseBounds",
            abs(decreaseBounds.center.y - increaseBounds.center.y) <= ROW_ALIGNMENT_TOLERANCE_PX
        )
        assertTrue(
            "Quantity actions must not collapse into vertical text",
            increaseBounds.width > increaseBounds.height
        )
        assertTrue("Quantity actions must remain distinct", decreaseBounds.right <= increaseBounds.left)
    }

    @Test
    fun quarantinedCartShowsNoLinesAndRequiresDiscardConfirmation() {
        var discarded = false
        setCartContent {
            CartScreen(
                CartState(
                    status = CartStatus.RESTRICTED,
                    ownership = CartOwnership.QUARANTINED
                ),
                actions(discard = { discarded = true })
            )
        }

        composeRule.onNodeWithTag(CartTestTags.RESTRICTED).assertIsDisplayed()
        composeRule.onNodeWithTag(CartTestTags.DISCARD).performDeterministicClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(CartTestTags.DISCARD_CONFIRM).performDeterministicClick()
        composeRule.waitForIdle()

        assertTrue(discarded)
    }

    @Test
    fun refreshedActiveCartExposesProductionCheckoutAction() {
        val line = line(quantity = 1, CartQuantityRule(minimum = 1, maximum = null, increment = 1))
        var checkoutStarted = false
        setCartContent {
            CartScreen(
                state = activeState(line),
                actions = actions(checkout = { checkoutStarted = true })
            )
        }

        composeRule.waitForIdle()
        captureReviewScreenshot("cart-active", composeRule)

        composeRule
            .onNodeWithTag(CartTestTags.CHECKOUT)
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        assertTrue(checkoutStarted)
        val content = composeRule.onNodeWithTag(CartTestTags.CONTENT).fetchSemanticsNode().boundsInRoot
        val checkout = composeRule.onNodeWithTag(CartTestTags.CHECKOUT).fetchSemanticsNode().boundsInRoot
        assertTrue("Checkout must sit below the scrollable items", checkout.top >= content.bottom)
    }

    @Test
    fun customerAssociatedCartMakesOwnershipVisibleWithoutExposingIdentity() {
        val line = line(quantity = 1, CartQuantityRule(minimum = 1, maximum = null, increment = 1))
        setCartContent {
            CartScreen(
                state = activeState(line, CartOwnership.CUSTOMER_ASSOCIATED),
                actions = actions()
            )
        }

        composeRule.onNodeWithTag(CartTestTags.OWNERSHIP).assertIsDisplayed()
        composeRule.onNodeWithTag(CartTestTags.line(line.productId)).assertIsDisplayed()
    }

    @Test
    fun largeTextCheckoutRemainsDockedWhileTheReceiptScrollsAndReceivesANativeClick() {
        var checkoutStarted = false
        val line = line(quantity = 1, CartQuantityRule(minimum = 1, maximum = null, increment = 1))
        setCartContent(fontScale = 2f) {
            CartScreen(activeState(line), actions(checkout = { checkoutStarted = true }))
        }
        val checkout = composeRule.onNodeWithTag(CartTestTags.CHECKOUT).assertIsDisplayed()
        composeRule.onNodeWithTag(CartTestTags.CONTENT).performScrollToNode(hasTestTag(CartTestTags.DISCARD))
        val viewport = composeRule.onNodeWithTag(CartTestTags.CONTENT).fetchSemanticsNode().boundsInRoot
        val root = composeRule.onNodeWithTag(CartTestTags.ROOT).fetchSemanticsNode().boundsInRoot
        val button = checkout.assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("The complete checkout control must fit above the gesture area", button.bottom <= root.bottom)
        assertTrue("The checkout control must stay below the item viewport", button.top >= viewport.bottom)
        checkout.performClick()
        composeRule.waitForIdle()
        assertTrue(checkoutStarted)
        captureReviewScreenshot("cart-checkout-safe-large-text", composeRule)
    }

    @Test
    fun shortViewportCanScrollFromBagItemsToTheSingleCheckoutAction() {
        val line = line(quantity = 1, CartQuantityRule(minimum = 1, maximum = null, increment = 1))
        var started = false
        setCartContent(fontScale = 2f) {
            Box(Modifier.height(360.dp)) {
                CartScreen(activeState(line), actions(checkout = { started = true }))
            }
        }
        val list = composeRule.onNodeWithTag(CartTestTags.CONTENT)
        list.performScrollToNode(hasTestTag(CartTestTags.increase(line.productId)))
        composeRule.onNodeWithTag(CartTestTags.increase(line.productId)).performScrollTo().assertIsDisplayed()
        list.performScrollToNode(hasTestTag(CartTestTags.CHECKOUT))
        composeRule.onAllNodesWithTag(CartTestTags.CHECKOUT).assertCountEquals(1)
        composeRule.onNodeWithTag(CartTestTags.CHECKOUT).performScrollTo().assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertTrue(started) }
    }

    @Test
    fun unavailableBagLineOffersRefreshAndBlocksCheckout() {
        val line = line(quantity = 1, CartQuantityRule(minimum = 1, maximum = null, increment = 1))
            .copy(availableForSale = false)
        var refreshed = 0
        setCartContent { CartScreen(activeState(line), actions(retry = { refreshed++ })) }
        composeRule.onNodeWithTag(CartTestTags.CHECKOUT).assertIsDisplayed().assertIsNotEnabled()
        composeRule.onNodeWithTag(CartTestTags.CONTENT).performScrollToNode(hasTestTag(CartTestTags.RETRY))
        composeRule.onNodeWithTag(CartTestTags.RETRY).performDeterministicClick()
        composeRule.runOnIdle { assertEquals(1, refreshed) }
    }

    @Test
    fun retryableCartErrorOffersRefreshAndBrowseRecovery() {
        var retried = 0
        setCartContent {
            CartScreen(
                state =
                    CartState(
                        status = CartStatus.ERROR,
                        failure =
                            CartFailure(
                                CartFailureCategory.CONNECTION,
                                retryable = true,
                                cartRetained = false
                            )
                    ),
                actions = actions(retry = { retried += 1 })
            )
        }

        composeRule.onNodeWithTag(CartTestTags.ERROR).assertIsDisplayed()
        val latestCartMessage = InstrumentationRegistry.getInstrumentation().targetContext.getString(
            R.string.cart_error_not_retained
        )
        composeRule.onNodeWithText(latestCartMessage).assertIsDisplayed()
        composeRule.onNodeWithTag(CartTestTags.RETRY).performDeterministicClick()
        composeRule.waitForIdle()
        assertEquals(1, retried)
    }

    @Test
    fun cancellationFollowedByAnUnavailableLineOffersCartRefreshAndHidesCheckoutRetry() {
        val line = line(quantity = 1, CartQuantityRule(minimum = 1, maximum = null, increment = 1))
        var cart by mutableStateOf(activeState(line))
        var refreshes = 0
        setCartContent {
            CartScreen(
                cart,
                actions(retry = { refreshes++ }),
                checkoutState = CheckoutState(status = CheckoutStatus.CANCELLED, cartRetained = true)
            )
        }
        composeRule.onNodeWithTag(CartTestTags.CHECKOUT_FEEDBACK_ACTION).assertIsDisplayed()
        composeRule.runOnIdle { cart = activeState(line.copy(availableForSale = false)) }
        composeRule.onNodeWithTag(CartTestTags.CHECKOUT_FEEDBACK).assertIsDisplayed()
        composeRule.onNodeWithTag(CartTestTags.CHECKOUT_FEEDBACK_ACTION).assertDoesNotExist()
        composeRule.onNodeWithTag(CartTestTags.CHECKOUT).assertDoesNotExist()
        composeRule.onNodeWithTag(CartTestTags.CONTENT).performScrollToNode(hasTestTag(CartTestTags.RETRY))
        composeRule.onNodeWithTag(CartTestTags.RETRY).performDeterministicClick()
        assertEquals(1, refreshes)
    }

    @Test
    fun retryableCheckoutFailureOffersCheckoutRecovery() {
        val line = line(quantity = 1, CartQuantityRule(minimum = 1, maximum = null, increment = 1))
        var checkoutStarted = false
        setCartContent {
            CartScreen(
                state = activeState(line),
                actions = actions(checkout = { checkoutStarted = true }),
                checkoutState =
                    CheckoutState(
                        status = CheckoutStatus.FAILED,
                        failure =
                            CheckoutFailure(
                                CheckoutFailureCategory.NETWORK,
                                retryable = true,
                                cartRetained = true
                            )
                    )
            )
        }

        composeRule.onAllNodesWithTag(CartTestTags.CHECKOUT).assertCountEquals(0)
        composeRule.onNodeWithTag(CartTestTags.CHECKOUT_FEEDBACK).assertIsDisplayed()
        composeRule
            .onNodeWithTag(CartTestTags.CHECKOUT_FEEDBACK_ACTION)
            .performDeterministicClick()
        composeRule.waitForIdle()
        assertTrue(checkoutStarted)
    }

    @Test
    fun confirmedCompletionShowsHonestReturnInsteadOfAnEmptyCartClaim() {
        setCartContent(fontScale = 2f) {
            CartScreen(
                state = CartState(status = CartStatus.EMPTY),
                actions = actions(),
                checkoutState = CheckoutState(CheckoutStatus.COMPLETED, cartRetained = false)
            )
        }

        composeRule.onNodeWithTag(CartTestTags.CHECKOUT_FEEDBACK).assertIsDisplayed()
        composeRule.onAllNodesWithTag(CartTestTags.EMPTY).assertCountEquals(0)
    }

    private fun setCartContent(fontScale: Float = 1f, content: @androidx.compose.runtime.Composable () -> Unit) {
        composeRule.setContent {
            CoreTestTheme(darkTheme = false) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                    content()
                }
            }
        }
        composeRule.waitUntilExactlyOneExists(hasTestTag(CartTestTags.ROOT), timeoutMillis = 5_000)
    }

    private fun actions(
        browse: () -> Unit = {},
        retry: () -> Unit = {},
        increase: (CartLine) -> Unit = {},
        remove: (SensitiveCartLineId) -> Unit = {},
        discard: () -> Unit = {},
        checkout: () -> Unit = {}
    ): CartActions = CartActions(
        onBack = {},
        onBrowse = browse,
        onRetry = retry,
        onOpenProduct = {},
        onIncrease = increase,
        onDecrease = {},
        onRemove = remove,
        onDiscard = discard,
        onCheckout = checkout,
        onRetryCheckoutCleanup = {}
    )

    private fun activeState(line: CartLine, ownership: CartOwnership = CartOwnership.ANONYMOUS): CartState {
        val subtotal = line.totalPrice
        return CartState(
            status = CartStatus.ACTIVE,
            cart = CartSummary(line.quantity, listOf(line), subtotal, subtotal, hasWarnings = false),
            ownership = ownership
        )
    }

    private fun line(quantity: Int, rule: CartQuantityRule): CartLine {
        val unit = StorefrontMoney(BigDecimal("10.00"), "TRY")
        return CartLine(
            id = syntheticLineId("gid://shopify/CartLine/1"),
            merchandiseId = "gid://shopify/ProductVariant/1",
            productId = "gid://shopify/Product/1",
            productTitle = "Copper pan",
            variantTitle = "Large",
            quantity = quantity,
            quantityRule = rule,
            canRemove = true,
            canUpdateQuantity = true,
            availableForSale = true,
            currentlyNotInStock = false,
            image = null,
            unitPrice = unit,
            totalPrice = StorefrontMoney(unit.amount.multiply(BigDecimal.valueOf(quantity.toLong())), "TRY")
        )
    }
}

private const val ROW_ALIGNMENT_TOLERANCE_PX = 1f

private fun syntheticLineId(value: String): SensitiveCartLineId =
    SensitiveCartLineId::class.java.getDeclaredConstructor(String::class.java).run {
        isAccessible = true
        newInstance(value)
    }
