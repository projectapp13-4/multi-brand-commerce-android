@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.product

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandProductTypography
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R

@Composable
@Suppress("LongParameterList") // The group header and its radio choices share one selection state.
internal fun VariantSelector(
    name: String,
    selectedValue: String?,
    values: List<ProductOptionValueState>,
    expanded: Boolean,
    onExpand: () -> Unit,
    onSelect: (String) -> Unit,
    onClearSelection: (() -> Unit)?,
    clearSelectionEnabled: Boolean
) {
    val spacing = LocalBrandSpacing.current
    val status = stringResource(if (expanded) R.string.state_expanded else R.string.state_collapsed)
    Column(Modifier.fillMaxWidth().padding(horizontal = spacing.generousDp.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onExpand)
                .heightIn(min = 52.dp).semantics { stateDescription = status }
                .testTag(ProductDetailTestTags.group(name)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
        ) {
            Text(name, Modifier.weight(1f).semantics { heading() }, style = LocalBrandProductTypography.current.option)
            if (!selectedValue.isNullOrBlank()) {
                Text(
                    selectedValue,
                    Modifier.weight(1f, fill = false),
                    style = LocalBrandProductTypography.current.action
                )
            }
            Icon(
                painterResource(R.drawable.ic_expand_more),
                null,
                Modifier.size(20.dp).rotate(if (expanded) HALF_TURN_DEGREES else 0f)
            )
        }
        if (expanded) {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(bottom = spacing.normalDp.dp),
                horizontalArrangement = Arrangement.spacedBy(spacing.normalDp.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
            ) {
                values.forEach { value -> ProductOptionValue(name, value) { onSelect(value.name) } }
            }
            onClearSelection?.let {
                TextButton(
                    onClick = it,
                    enabled = clearSelectionEnabled,
                    modifier = Modifier.heightIn(min = 48.dp).testTag(ProductDetailTestTags.CLEAR_SELECTION)
                ) { Text(stringResource(R.string.product_clear_selection)) }
            }
        }
    }
}

@Composable
private fun ProductOptionValue(name: String, value: ProductOptionValueState, onClick: () -> Unit) {
    val enabled = value.existsForCurrentSelection && value.hasAvailableMatch
    val unavailable = stringResource(R.string.product_unavailable)
    val colors = MaterialTheme.colorScheme
    Surface(
        color = if (value.selected) colors.primary else colors.surface,
        contentColor = if (value.selected) colors.onPrimary else colors.onSurface,
        border = BorderStroke(1.dp, if (value.selected) colors.primary else colors.outlineVariant),
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            Modifier.selectable(
                selected = value.selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            )
                .semantics { if (!enabled) stateDescription = unavailable }
                .heightIn(min = 48.dp).widthIn(min = 48.dp).testTag(ProductDetailTestTags.option(name, value.name))
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                value.name,
                style = LocalBrandProductTypography.current.action,
                textDecoration = if (enabled) TextDecoration.None else TextDecoration.LineThrough
            )
        }
    }
}

private const val HALF_TURN_DEGREES = 180f
