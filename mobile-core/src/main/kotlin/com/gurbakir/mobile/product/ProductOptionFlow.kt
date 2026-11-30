package com.gurbakir.mobile.product

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.gurbakir.storefront.StorefrontProductOption
import kotlinx.coroutines.launch

internal class ProductOptionFlow(
    val pending: StorefrontProductOption?,
    val expanded: String?,
    val inspect: (String?) -> Unit,
    val select: (String, String) -> Unit,
    val goToPending: () -> Unit
)

@Composable
internal fun rememberProductOptionFlow(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    list: LazyListState,
    wide: Boolean
): ProductOptionFlow {
    val scope = rememberCoroutineScope()
    var inspecting by rememberSaveable(state.product?.id) { mutableStateOf<String?>(null) }
    var requested by remember(state.product?.id) { mutableStateOf<Pair<String, String>?>(null) }
    val options = state.displayOptions
    val pending = options.firstOrNull { it.name !in state.selectedOptions }
        ?: options.firstOrNull().takeIf { state.purchaseIntent == null }
    // The compact list starts with the photo and product label. In wide layouts the photo sits outside the list.
    val firstGroupIndex = if (wide) 1 else 2
    val pendingIndex = pending?.let { firstGroupIndex + options.indexOf(it) }
    LaunchedEffect(requested, state.selectedOptions, pendingIndex) {
        val (name, value) = requested ?: return@LaunchedEffect
        if (state.selectedOptions[name] == value) {
            if (pendingIndex != null) list.scrollToItem(pendingIndex)
            requested = null
        }
    }
    return ProductOptionFlow(
        pending = pending,
        expanded = inspecting ?: pending?.name,
        inspect = { inspecting = it },
        select = { name, value ->
            requested = name to value
            actions.onSelectOption(name, value)
        },
        goToPending = {
            if (pendingIndex != null) {
                inspecting = pending?.name
                scope.launch { list.scrollToItem(pendingIndex) }
            }
        }
    )
}
