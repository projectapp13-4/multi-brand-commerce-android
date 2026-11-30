@file:Suppress("FunctionNaming")

package com.gurbakir.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.config.PrimaryNavigationDestination
import com.gurbakir.mobile.ui.navigationIconTestTag

@Composable
internal fun RetailNavigationBar(
    destinations: List<PrimaryNavigationDestination>,
    selected: PrimaryNavigationDestination,
    showLabels: Boolean,
    showCaption: Boolean,
    onSelect: (PrimaryNavigationDestination) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(color = scheme.surface, contentColor = scheme.onSurface) {
        Column(
            Modifier.fillMaxWidth().windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalDivider(color = scheme.outlineVariant)
            if (showCaption) {
                Text(
                    stringResource(selected.presentation().accessibilityLabelResourceId),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 4.dp
                    ).testTag("production-primary-caption")
                )
            }
            Row(Modifier.fillMaxWidth().selectableGroup()) {
                destinations.forEach { destination ->
                    val active = destination == selected
                    RetailNavigationTab(
                        item = destination.presentation(),
                        active = active,
                        labelVisible = showLabels || (active && !showCaption),
                        onClick = { onSelect(destination) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RetailNavigationTab(
    item: PrimaryDestination,
    active: Boolean,
    labelVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val accessibleLabel = stringResource(item.accessibilityLabelResourceId)
    Box(
        modifier.heightIn(min = if (labelVisible) 60.dp else 48.dp)
            .selectable(active, role = Role.Tab) { onClick() }.testTag(item.testTag),
        contentAlignment = Alignment.Center
    ) {
        if (active) {
            Box(Modifier.align(Alignment.TopCenter).width(26.dp).height(2.dp).background(scheme.primary))
        }
        Column(
            Modifier.padding(horizontal = 2.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                painterResource(if (active) item.selectedIconResourceId else item.unselectedIconResourceId),
                contentDescription = if (labelVisible) null else accessibleLabel,
                tint = if (active) scheme.primary else scheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp).testTag(navigationIconTestTag(item.testTag, active))
            )
            if (labelVisible) {
                Text(
                    stringResource(item.labelResourceId),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = if (active) scheme.onSurface else scheme.onSurfaceVariant,
                    modifier = Modifier.testTag("${item.testTag}-label")
                        .clearAndSetSemantics { contentDescription = accessibleLabel }
                )
            }
        }
    }
}
