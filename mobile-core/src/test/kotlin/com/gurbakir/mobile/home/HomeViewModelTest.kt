package com.gurbakir.mobile.home

import com.gurbakir.mobile.catalog.HomeCollectionPreview
import com.gurbakir.storefront.CatalogProductSummary
import com.gurbakir.storefront.HomeCollectionSummary
import com.gurbakir.storefront.HomeProductSummary
import com.gurbakir.storefront.StorefrontMedia
import com.gurbakir.storefront.StorefrontMediaPolicy
import com.gurbakir.storefront.StorefrontMoney
import com.gurbakir.storefront.StorefrontVideoSource
import java.math.BigDecimal
import java.net.URI
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val noPreview = HomeCollectionPreview { error("No collection preview expected") }

    @Test
    fun `collection preview cannot delay Home or publish after refresh replaces its collection`() = runTest {
        withMainDispatcher(StandardTestDispatcher(testScheduler)) {
            val homes = mutableListOf<HomeLoadResult>(collectionHome("one"), collectionHome("two"))
            val repo = QueueRepository(homes, CompletableDeferred())
            val requests = mutableListOf<String>()
            val old = CompletableDeferred<List<CatalogProductSummary>>()
            val vm = HomeViewModel(repo, HomeLoadingClock(), FixedClock(), playbackCoordinator()) { handle ->
                requests += handle
                if (handle == "one") old.await() else listOf(previewProduct(handle))
            }
            runCurrent()
            assertFalse(vm.state.value.requestActive)
            assertEquals("one", vm.state.value.presentation?.collectionForPreview()?.summary?.handle)
            assertTrue(vm.state.value.collectionProducts.isEmpty())

            vm.refreshContent()
            runCurrent()
            old.complete(listOf(previewProduct("old")))
            runCurrent()
            assertEquals(listOf("one", "two"), requests)
            assertEquals(listOf("two"), vm.state.value.collectionProducts.map { it.handle })
        }
    }

    @Test
    fun `Home with existing featured merchandise skips supplemental collection network read`() {
        val home = collectionHome("collection").presentation
        val summary = HomeProductSummary("p", "p", "Item", true, null, StorefrontMoney(BigDecimal.ONE, "TRY"))
        val product = HomeRenderedSection.FeaturedProduct(
            "product",
            HomeText.Remote("Feature"),
            HomeFeaturedItem(summary)
        )
        assertNull(home.copy(renderedSections = home.renderedSections + product).collectionForPreview())
    }

    private fun collectionHome(handle: String): HomeLoadResult.Accepted {
        val media = StorefrontMedia(URI("https://example.com/cover"), null, 32, 32)
        val summary = HomeCollectionSummary(handle, handle, handle, media)
        val item = HomeCollectionItem(handle, HomeText.Remote(handle), summary)
        val ready = accepted(handle)
        return ready.copy(
            presentation = ready.presentation.copy(
                renderedSections = listOf(
                    HomeRenderedSection.CollectionGrid("collections", HomeText.Remote("Collections"), listOf(item))
                )
            )
        )
    }

    private fun previewProduct(handle: String): CatalogProductSummary {
        val money = StorefrontMoney(BigDecimal.ONE, "TRY")
        return CatalogProductSummary(handle, handle, handle, true, null, money, money)
    }

    @Test
    fun `healthy manual refresh retains content and prevents overlapping requests`() = runTest {
        withMainDispatcher(StandardTestDispatcher(testScheduler)) {
            val replacement = CompletableDeferred<HomeLoadResult>()
            val repository = QueueRepository(mutableListOf(accepted("initial")), replacement)
            val viewModel = HomeViewModel(
                repository,
                HomeLoadingClock(),
                FixedClock(),
                playbackCoordinator(),
                noPreview
            )
            advanceUntilIdle()

            viewModel.refreshContent()
            viewModel.refreshContent()
            runCurrent()

            assertEquals(2, repository.calls)
            assertTrue(viewModel.state.value.requestActive)
            assertTrue(requireNotNull(viewModel.state.value.presentation).refreshing)

            replacement.complete(accepted("replacement"))
            advanceUntilIdle()
            assertFalse(viewModel.state.value.requestActive)
            assertEquals("replacement", viewModel.state.value.presentation?.renderedSections?.single()?.stableId)
        }
    }

    @Test
    fun `resume at the editorial deadline hides expired content while one refresh runs`() = runTest {
        withMainDispatcher(StandardTestDispatcher(testScheduler)) {
            val clock = FixedClock(now = 100L)
            val repository = PendingAfterInitial(accepted("fresh", expiresAt = 200L))
            val viewModel = HomeViewModel(repository, HomeLoadingClock(), clock, playbackCoordinator(), noPreview)
            runCurrent()
            assertEquals("fresh", viewModel.state.value.presentation?.renderedSections?.single()?.stableId)

            clock.now = 200L
            viewModel.onHomeResumed()
            viewModel.onHomeResumed()
            runCurrent()

            assertEquals(2, repository.calls)
            assertTrue(viewModel.state.value.expired)
            assertTrue(viewModel.state.value.requestActive)
            assertNull(viewModel.state.value.presentation)
            repository.complete(
                HomeLoadResult.Failed(HomeLoadFailure(HomeLoadFailureCategory.CONNECTION, true))
            )
            runCurrent()
        }
    }

    @Test
    fun `superseded refresh reinstalls expiry after the prior timer completes while active`() = runTest {
        withMainDispatcher(StandardTestDispatcher(testScheduler)) {
            val refresh = CompletableDeferred<HomeLoadResult>()
            val clock = ReleasableClock(now = 100L)
            val viewModel =
                HomeViewModel(
                    QueueRepository(mutableListOf(accepted("initial", expiresAt = 200L)), refresh),
                    HomeLoadingClock(),
                    clock,
                    playbackCoordinator(),
                    noPreview
                )
            runCurrent()
            assertEquals(1, clock.waits)

            viewModel.refreshContent()
            runCurrent()
            clock.now = 200L
            clock.releaseFirstWait.complete(Unit)
            runCurrent()
            refresh.complete(HomeLoadResult.Superseded)
            runCurrent()

            assertEquals(2, clock.waits)
        }
    }

    @Test
    fun `accepted content removal terminates the old video attempt`() = runTest {
        withMainDispatcher(StandardTestDispatcher(testScheduler)) {
            val coordinator = playbackCoordinator()
            val repository =
                QueueRepository(
                    mutableListOf(acceptedVideo(), accepted("replacement")),
                    CompletableDeferred()
                )
            val viewModel = HomeViewModel(repository, HomeLoadingClock(), FixedClock(), coordinator, noPreview)
            advanceUntilIdle()
            val video = viewModel.state.value.presentation?.renderedSections?.single() as HomeRenderedSection.Video
            val attempt = coordinator.session(video).play()

            viewModel.refreshContent()
            advanceUntilIdle()

            assertEquals(HomePlaybackTerminalReason.SOURCE_CHANGED, attempt.terminalReason)
        }
    }

    private fun accepted(id: String, expiresAt: Long? = null): HomeLoadResult.Accepted = HomeLoadResult.Accepted(
        HomePresentation(
            editorial = HomeEditorialState.Packaged,
            renderedSections = listOf(
                HomeRenderedSection.CollectionGrid(id, HomeText.Remote(id), emptyList())
            ),
            source = HomeContentSource.PACKAGED,
            resourceStatus = HomeResourceStatus.COMPLETE,
            editorialExpiresAtMillis = expiresAt
        ),
        HomePersistenceStatus.NOT_APPLICABLE
    )

    private fun acceptedVideo(): HomeLoadResult.Accepted = HomeLoadResult.Accepted(
        HomePresentation(
            editorial = HomeEditorialState.NonEmpty(emptyList()),
            renderedSections =
                listOf(
                    HomeRenderedSection.Video(
                        stableId = "video",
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
                        revisionKey = "revision-one"
                    )
                ),
            source = HomeContentSource.REMOTE,
            resourceStatus = HomeResourceStatus.COMPLETE,
            editorialExpiresAtMillis = null
        ),
        HomePersistenceStatus.CONFIRMED
    )

    private fun playbackCoordinator(): HomePlaybackCoordinator =
        HomePlaybackCoordinator(StorefrontMediaPolicy("example.com"), HomePlaybackClock { 0 })

    private suspend fun withMainDispatcher(dispatcher: TestDispatcher, block: suspend () -> Unit) {
        Dispatchers.setMain(dispatcher)
        try {
            block()
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class QueueRepository(
        private val immediate: MutableList<HomeLoadResult>,
        private val pending: CompletableDeferred<HomeLoadResult>
    ) : HomeContentRepository {
        var calls = 0
        override suspend fun load(trigger: HomeLoadTrigger): HomeLoadResult {
            calls += 1
            return if (immediate.isNotEmpty()) immediate.removeAt(0) else pending.await()
        }
    }

    private class PendingAfterInitial(private val initial: HomeLoadResult) : HomeContentRepository {
        private val pending = CompletableDeferred<HomeLoadResult>()
        var calls = 0
        override suspend fun load(trigger: HomeLoadTrigger): HomeLoadResult {
            calls += 1
            return if (calls == 1) initial else pending.await()
        }

        fun complete(result: HomeLoadResult) = pending.complete(result)
    }

    private class FixedClock(var now: Long = 0L) : HomeEditorialClock {
        override fun nowMillis(): Long = now
        override suspend fun awaitUntil(deadlineMillis: Long) = awaitCancellation()
    }

    private class ReleasableClock(var now: Long) : HomeEditorialClock {
        val releaseFirstWait = CompletableDeferred<Unit>()
        var waits = 0

        override fun nowMillis(): Long = now

        override suspend fun awaitUntil(deadlineMillis: Long) {
            waits += 1
            if (waits == 1) releaseFirstWait.await() else awaitCancellation()
        }
    }
}
