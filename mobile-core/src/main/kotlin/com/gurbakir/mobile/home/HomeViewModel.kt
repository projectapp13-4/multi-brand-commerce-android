package com.gurbakir.mobile.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gurbakir.mobile.catalog.HomeCollectionPreview
import com.gurbakir.storefront.CatalogProductSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel
@Inject
constructor(
    private val repository: HomeContentRepository,
    private val loadingClock: HomeLoadingClock,
    private val editorialClock: HomeEditorialClock,
    internal val playbackCoordinator: HomePlaybackCoordinator,
    private val collectionPreview: HomeCollectionPreview
) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var requestJob: Job? = null
    private var expiryJob: Job? = null
    private var previewJob: Job? = null

    init {
        start(HomeLoadTrigger.INITIAL)
    }

    fun refreshContent() {
        if (_state.value.requestActive) return
        start(HomeLoadTrigger.MANUAL_REFRESH)
    }

    fun onHomeResumed() {
        val deadline = _state.value.presentation?.editorialExpiresAtMillis ?: return
        if (editorialClock.nowMillis() >= deadline && !_state.value.requestActive) {
            start(HomeLoadTrigger.EXPIRY)
        }
    }

    fun onHomeHidden() {
        playbackCoordinator.finishAll(HomePlaybackTerminalReason.NAVIGATION)
    }

    private fun start(trigger: HomeLoadTrigger) {
        if (trigger == HomeLoadTrigger.EXPIRY) {
            previewJob?.cancel()
            expiryJob?.cancel()
            playbackCoordinator.reconcile(null)
        }
        _state.update { current ->
            val retained = if (trigger == HomeLoadTrigger.EXPIRY) null else current.presentation
            current.copy(
                presentation = retained?.copy(refreshing = true),
                collectionProducts = if (retained == null) emptyList() else current.collectionProducts,
                loading = retained == null,
                slowLoading = false,
                requestActive = true,
                failure = null,
                expired = trigger == HomeLoadTrigger.EXPIRY
            )
        }
        requestJob = viewModelScope.launch {
            val slowJob = launch {
                loadingClock.awaitSlowLoading()
                _state.update { state -> if (state.requestActive) state.copy(slowLoading = true) else state }
            }
            val result = repository.load(trigger)
            slowJob.cancel()
            when (result) {
                is HomeLoadResult.Accepted -> accept(result.presentation)

                is HomeLoadResult.Failed -> fail(result.failure, trigger)

                HomeLoadResult.Superseded -> {
                    _state.update { state ->
                        state.copy(
                            presentation = state.presentation?.copy(refreshing = false),
                            loading = false,
                            slowLoading = false,
                            requestActive = false
                        )
                    }
                    installExpiry(_state.value.presentation?.editorialExpiresAtMillis)
                }
            }
        }
    }

    private fun accept(presentation: HomePresentation) {
        previewJob?.cancel()
        val settled = presentation.copy(refreshing = false)
        playbackCoordinator.reconcile(settled)
        _state.value = HomeUiState(
            presentation = settled,
            loading = false,
            slowLoading = false,
            requestActive = false,
            failure = null,
            expired = false
        )
        installExpiry(settled.editorialExpiresAtMillis)
        val collection = settled.collectionForPreview() ?: return
        previewJob = viewModelScope.launch {
            val products = collectionPreview.load(collection.summary.handle)
            ensureActive()
            _state.update { it.copy(collectionProducts = products) }
        }
    }

    private fun fail(failure: HomeLoadFailure, trigger: HomeLoadTrigger) {
        val retained = if (trigger == HomeLoadTrigger.MANUAL_REFRESH) {
            _state.value.presentation?.copy(refreshing = false)
        } else {
            null
        }
        _state.value = HomeUiState(
            presentation = retained,
            collectionProducts = if (retained != null) _state.value.collectionProducts else emptyList(),
            loading = false,
            slowLoading = false,
            requestActive = false,
            failure = failure,
            expired = trigger == HomeLoadTrigger.EXPIRY
        )
        playbackCoordinator.reconcile(retained)
        if (retained != null) installExpiry(retained.editorialExpiresAtMillis)
    }

    override fun onCleared() {
        playbackCoordinator.close(HomePlaybackTerminalReason.NAVIGATION)
        super.onCleared()
    }

    private fun installExpiry(deadlineMillis: Long?) {
        expiryJob?.cancel()
        if (deadlineMillis == null) return
        expiryJob = viewModelScope.launch {
            editorialClock.awaitUntil(deadlineMillis)
            if (editorialClock.nowMillis() >= deadlineMillis && !_state.value.requestActive) {
                start(HomeLoadTrigger.EXPIRY)
            }
        }
    }
}

data class HomeUiState(
    val presentation: HomePresentation? = null,
    val loading: Boolean = true,
    val slowLoading: Boolean = false,
    val requestActive: Boolean = true,
    val failure: HomeLoadFailure? = null,
    val expired: Boolean = false,
    val collectionProducts: List<CatalogProductSummary> = emptyList()
)

internal fun HomePresentation.collectionForPreview(): HomeCollectionItem? =
    if (editorial is HomeEditorialState.IntentionalEmpty ||
        resourceStatus == HomeResourceStatus.NONE_RENDERABLE ||
        renderedSections.any { it is HomeRenderedSection.FeaturedProduct }
    ) {
        null
    } else {
        renderedSections.filterIsInstance<HomeRenderedSection.CollectionGrid>()
            .firstNotNullOfOrNull { it.items.firstOrNull() }
    }
