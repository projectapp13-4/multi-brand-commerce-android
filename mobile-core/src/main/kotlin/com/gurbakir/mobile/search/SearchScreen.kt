@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@file:Suppress("FunctionNaming", "MagicNumber")

package com.gurbakir.mobile.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.catalog.CatalogError
import com.gurbakir.mobile.catalog.SearchProductRow
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.DestinationLevel
import com.gurbakir.mobile.ui.DestinationScaffold
import com.gurbakir.mobile.ui.DestinationTopBar
import com.gurbakir.mobile.ui.consumeDestinationInsets
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState
import com.gurbakir.mobile.wishlist.productAction

@Composable
fun SearchScreen(state: SearchUiState, actions: SearchActions, wishlist: WishlistMembershipUiState? = null) {
    DestinationScaffold(
        title = stringResource(R.string.search_title),
        level = DestinationLevel.PRIMARY,
        modifier = Modifier.testTag(SearchTestTags.ROOT),
        topBar = DestinationTopBar.NONE
    ) { padding ->
        val spacing = LocalBrandSpacing.current
        val results = rememberLazyListState()
        LaunchedEffect(state.query) {
            if (results.firstVisibleItemIndex > 0 || results.firstVisibleItemScrollOffset > 0) results.scrollToItem(0)
        }
        Column(Modifier.fillMaxSize().padding(padding).consumeDestinationInsets(padding)) {
            SearchInput(state, actions)
            LazyColumn(
                state = results,
                modifier = Modifier.fillMaxWidth().weight(1f).testTag(SearchTestTags.GRID),
                contentPadding = PaddingValues(horizontal = spacing.generousDp.dp, vertical = spacing.normalDp.dp)
            ) {
                searchStateItems(state, actions, wishlist)
            }
        }
    }
}

@Composable
private fun SearchInput(state: SearchUiState, actions: SearchActions) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    val label = stringResource(R.string.search_input_label)
    val canSubmit = state.query.isNotBlank() && !state.isQueryTooShort
    val submit = {
        if (canSubmit) {
            actions.onSubmit()
            focus.clearFocus()
            keyboard?.hide()
        }
    }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = LocalBrandSpacing.current.generousDp.dp, vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = state.query,
            onValueChange = actions.onQueryChanged,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label }.testTag(SearchTestTags.INPUT),
            placeholder = { Text(label) },
            singleLine = true,
            shape = MaterialTheme.shapes.extraLarge,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            leadingIcon = {
                IconButton(
                    onClick = submit,
                    enabled = canSubmit,
                    modifier = Modifier.size(48.dp).testTag(SearchTestTags.SUBMIT)
                ) {
                    Icon(
                        painterResource(R.drawable.ic_nav_search),
                        contentDescription = stringResource(R.string.search_title)
                    )
                }
            },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = {
                        actions.onQueryChanged("")
                    }, modifier = Modifier.size(48.dp).testTag(SearchTestTags.CLEAR)) {
                        Icon(painterResource(R.drawable.ic_search_clear), stringResource(R.string.search_clear_query))
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submit() })
        )
        if (state.isQueryTooShort) {
            Text(
                stringResource(R.string.search_minimum_length),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).testTag(SearchTestTags.TOO_SHORT)
            )
        }
    }
}

private fun LazyListScope.searchStateItems(
    state: SearchUiState,
    actions: SearchActions,
    wishlist: WishlistMembershipUiState?
) {
    when {
        state.query.isBlank() -> {
            actions.onBrowseCategories?.let { item { BrowseCollections(it) } }
            item { SearchHistory(state, actions) }
        }

        state.isQueryTooShort -> Unit

        state.loadingInitial -> item {
            LinearProgressIndicator(Modifier.fillMaxWidth().testTag(SearchTestTags.LOADING))
        }

        state.initialFailure != null -> item {
            CatalogError(state.initialFailure, actions.onRetry, SearchTestTags.ERROR)
        }

        state.isEmptyResult -> item {
            Text(
                stringResource(R.string.search_empty),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 12.dp).testTag(SearchTestTags.EMPTY)
            )
            actions.onBrowseCategories?.let { BrowseCollections(it) }
        }

        state.hasSearched -> loadedSearchItems(state, actions, wishlist)
    }
}

@Composable
private fun BrowseCollections(onClick: () -> Unit) {
    val spacing = LocalBrandSpacing.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 64.dp).testTag("search-browse-collections"),
        horizontalArrangement = Arrangement.spacedBy(spacing.normalDp.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(R.drawable.ic_nav_categories), contentDescription = null)
        Text(
            stringResource(R.string.shopper_browse_collections),
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium
        )
        Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null)
    }
    HorizontalDivider(Modifier.padding(bottom = spacing.generousDp.dp))
}

private fun LazyListScope.loadedSearchItems(
    state: SearchUiState,
    actions: SearchActions,
    wishlist: WishlistMembershipUiState?
) {
    item {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                stringResource(R.string.shopper_search_results),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.search_result_count, state.totalCount ?: state.products.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                }.testTag(SearchTestTags.RESULT_COUNT)
            )
        }
    }
    items(state.products, key = { it.id }) { product ->
        SearchProductRow(product, {
            actions.onOpenProduct(product.id)
        }, wishlist.productAction(product.id, actions.onSetWishlist))
    }
    item {
        when {
            state.loadingNext -> LinearProgressIndicator(Modifier.fillMaxWidth())

            state.nextPageFailure != null -> CatalogError(
                state.nextPageFailure,
                actions.onLoadMore,
                SearchTestTags.NEXT_ERROR
            )

            state.hasNextPage -> TextButton(
                onClick = actions.onLoadMore,
                modifier = Modifier.fillMaxWidth().testTag(SearchTestTags.LOAD_MORE)
            ) {
                Text(stringResource(R.string.search_load_more))
            }
        }
    }
}

@Composable
private fun SearchHistory(state: SearchUiState, actions: SearchActions) {
    val spacing = LocalBrandSpacing.current
    var settingsExpanded by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxWidth().testTag(SearchTestTags.HISTORY),
        verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.search_history_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            SearchHistorySettingsButton(
                expanded = settingsExpanded,
                onExpandedChanged = { settingsExpanded = it }
            )
        }
        when {
            !state.historyStorageAvailable ->
                Text(
                    stringResource(R.string.search_history_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag(SearchTestTags.HISTORY_UNAVAILABLE)
                )

            !state.historyEnabled ->
                Text(
                    stringResource(R.string.search_history_disabled),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            state.historyLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())

            state.history.isEmpty() ->
                Text(
                    stringResource(R.string.search_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            else -> HistoryEntries(state.history, actions)
        }
        if (settingsExpanded) {
            SearchHistorySettingsPanel(state, actions.onHistoryEnabledChanged)
        }
    }
}

@Composable
private fun SearchHistorySettingsButton(expanded: Boolean, onExpandedChanged: (Boolean) -> Unit) {
    val expandedDescription = stringResource(R.string.state_expanded)
    val collapsedDescription = stringResource(R.string.state_collapsed)
    val actionDescription = stringResource(R.string.search_history_settings)
    TextButton(
        onClick = { onExpandedChanged(!expanded) },
        modifier =
            Modifier.semantics {
                contentDescription = actionDescription
                stateDescription = if (expanded) expandedDescription else collapsedDescription
            }.testTag(SearchTestTags.HISTORY_SETTINGS)
    ) {
        Text(
            stringResource(R.string.search_history_settings_short),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SearchHistorySettingsPanel(state: SearchUiState, onHistoryEnabledChanged: (Boolean) -> Unit) {
    val spacing = LocalBrandSpacing.current
    Card(
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
        modifier = Modifier.fillMaxWidth().testTag(SearchTestTags.HISTORY_SETTINGS_PANEL)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.generousDp.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
        ) {
            Text(
                stringResource(R.string.search_privacy_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .heightIn(min = MINIMUM_TOUCH_TARGET_SIZE)
                        .toggleable(
                            value = state.historyEnabled,
                            enabled = state.historyStorageAvailable && !state.historyLoading,
                            role = Role.Switch,
                            onValueChange = onHistoryEnabledChanged
                        )
                        .testTag(SearchTestTags.HISTORY_TOGGLE),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.search_history_enabled),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = state.historyEnabled,
                    onCheckedChange = null,
                    enabled = state.historyStorageAvailable && !state.historyLoading
                )
            }
        }
    }
}

@Composable
private fun HistoryEntries(entries: List<StoredSearchQuery>, actions: SearchActions) {
    val spacing = LocalBrandSpacing.current
    entries.forEach { entry ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.compactDp.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { actions.onSelectHistory(entry.display) },
                modifier =
                    Modifier.weight(1f)
                        .heightIn(min = MINIMUM_TOUCH_TARGET_SIZE)
                        .testTag(SearchTestTags.historyItem(entry.normalized)),
                contentPadding = PaddingValues(horizontal = spacing.normalDp.dp)
            ) {
                Text(
                    text = entry.display,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            TextButton(
                onClick = { actions.onRemoveHistory(entry.normalized) },
                modifier =
                    Modifier.heightIn(min = MINIMUM_TOUCH_TARGET_SIZE)
                        .testTag(SearchTestTags.historyRemove(entry.normalized)),
                contentPadding = PaddingValues(horizontal = spacing.normalDp.dp)
            ) {
                Text(stringResource(R.string.search_history_remove))
            }
        }
        HorizontalDivider()
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        TextButton(
            onClick = actions.onClearHistory,
            modifier = Modifier.testTag(SearchTestTags.HISTORY_CLEAR)
        ) {
            Text(stringResource(R.string.search_history_clear))
        }
    }
}

private val MINIMUM_TOUCH_TARGET_SIZE = 48.dp
