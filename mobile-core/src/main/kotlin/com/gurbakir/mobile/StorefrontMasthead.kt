@file:Suppress("FunctionNaming")

package com.gurbakir.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.config.PrimaryNavigationDestination
import com.gurbakir.foundation.config.PrimaryNavigationDestination.ACCOUNT
import com.gurbakir.foundation.config.PrimaryNavigationDestination.SEARCH
import com.gurbakir.foundation.ui.LocalBrandEditorialTypography
import com.gurbakir.mobile.home.HomeTestTags
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE

internal val PrimaryNavigationDestination.isStoreUtility: Boolean get() = this == SEARCH || this == ACCOUNT

@Composable
internal fun StorefrontMasthead(
    storeName: String,
    destinations: List<PrimaryNavigationDestination>,
    selected: PrimaryNavigationDestination,
    bag: @Composable () -> Unit,
    navigate: (PrimaryNavigationDestination) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val tabs = destinations.filterNot { it.isStoreUtility }
    BoxWithConstraints(
        Modifier.fillMaxWidth().background(scheme.background).testTag(ProductionTestTags.PRIMARY_NAVIGATION)
    ) {
        val wide = maxWidth >= 740.dp && LocalDensity.current.fontScale < LARGE_TEXT_FONT_SCALE
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                Modifier.widthIn(max = 1240.dp).fillMaxWidth().heightIn(min = 56.dp)
                    .padding(start = 18.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    storeName,
                    modifier = Modifier.weight(1f).semantics { heading() }.testTag(HomeTestTags.WORDMARK),
                    style = LocalBrandEditorialTypography.current.hero,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (wide) StorefrontTabs(tabs, selected, navigate, Modifier.padding(horizontal = 12.dp))
                destinations.filter { it.isStoreUtility }.forEach { destination ->
                    StoreUtility(destination.presentation(), selected == destination) { navigate(destination) }
                }
                bag()
            }
            if (!wide) StorefrontTabs(tabs, selected, navigate, Modifier.fillMaxWidth())
            HorizontalDivider(color = scheme.outlineVariant)
        }
    }
}

@Composable
private fun StoreUtility(destination: PrimaryDestination, active: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier.size(48.dp).clip(CircleShape).selectable(active, role = Role.Button, onClick = onClick)
            .testTag(destination.testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(36.dp).then(if (active) Modifier.background(scheme.primary, CircleShape) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(
                    if (active) destination.selectedIconResourceId else destination.unselectedIconResourceId
                ),
                contentDescription = stringResource(destination.labelResourceId),
                tint = if (active) scheme.onPrimary else scheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun StorefrontTabs(
    tabs: List<PrimaryNavigationDestination>,
    selected: PrimaryNavigationDestination,
    navigate: (PrimaryNavigationDestination) -> Unit,
    modifier: Modifier
) {
    Row(
        modifier.horizontalScroll(rememberScrollState()).selectableGroup().padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        tabs.forEach { destination ->
            val item = destination.presentation()
            val active = selected == destination
            val scheme = MaterialTheme.colorScheme
            val opener = remember(destination) { BringIntoViewRequester() }
            LaunchedEffect(active) { if (active) opener.bringIntoView() }
            Box(
                modifier = Modifier.widthIn(min = 48.dp).heightIn(min = 48.dp)
                    .bringIntoViewRequester(opener)
                    .selectable(active, role = Role.Tab) { navigate(destination) }.testTag(item.testTag),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(item.labelResourceId),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    softWrap = false,
                    color = if (active) scheme.onSurface else scheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 6.dp).testTag("${item.testTag}-label")
                )
                if (active) {
                    Box(Modifier.matchParentSize(), contentAlignment = Alignment.BottomCenter) {
                        Box(
                            Modifier.fillMaxWidth()
                                .height(3.dp)
                                .background(scheme.primary)
                                .testTag("storefront-active-line")
                        )
                    }
                }
            }
        }
    }
}
