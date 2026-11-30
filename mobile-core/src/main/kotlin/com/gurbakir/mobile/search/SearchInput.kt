@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@file:Suppress("FunctionNaming", "MagicNumber")

package com.gurbakir.mobile.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R

@Composable
internal fun SearchInput(state: SearchUiState, actions: SearchActions) {
    val spacing = LocalBrandSpacing.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val inputLabel = stringResource(R.string.search_input_label)
    val submit: () -> Unit = {
        actions.onSubmit()
        focusManager.clearFocus()
        keyboardController?.hide()
    }
    Column(verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)) {
        OutlinedTextField(
            value = state.query,
            onValueChange = actions.onQueryChanged,
            modifier =
                Modifier.fillMaxWidth()
                    .semantics { contentDescription = inputLabel }
                    .testTag(SearchTestTags.INPUT),
            placeholder = { Text(inputLabel) },
            leadingIcon = {
                SearchFieldButton(
                    R.drawable.ic_nav_search,
                    R.string.search_title,
                    SearchTestTags.SUBMIT,
                    enabled = state.query.isNotBlank(),
                    onClick = submit
                )
            },
            trailingIcon = {
                if (state.query.isNotBlank()) {
                    SearchFieldButton(R.drawable.ic_search_clear, R.string.search_clear_query, SearchTestTags.CLEAR) {
                        actions.onQueryChanged("")
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions =
                KeyboardActions(
                    onSearch = { submit() }
                )
        )
        if (state.isQueryTooShort) {
            Text(
                text = stringResource(R.string.search_minimum_length),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier =
                    Modifier.padding(horizontal = spacing.normalDp.dp)
                        .testTag(SearchTestTags.TOO_SHORT)
            )
        }
    }
}

@Composable
private fun SearchFieldButton(
    @androidx.annotation.DrawableRes icon: Int,
    @androidx.annotation.StringRes description: Int,
    tag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp).testTag(tag)) {
        Icon(painterResource(icon), contentDescription = stringResource(description))
    }
}
