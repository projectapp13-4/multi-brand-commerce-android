@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.product

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.DestinationLevel
import com.gurbakir.mobile.ui.DestinationScaffold
import com.gurbakir.mobile.ui.DestinationTitleAlignment
import com.gurbakir.mobile.ui.DestinationTopBar

@Composable
@Suppress("LongParameterList") // Navigation and purchase slots share one set of route actions across the two layouts.
internal fun ProductPageScaffold(
    title: String,
    gallery: Boolean,
    integrated: Boolean,
    reading: Boolean,
    onBack: () -> Unit,
    utilities: @Composable () -> Unit,
    purchase: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val page = Modifier.fillMaxSize().testTag(ProductDetailTestTags.ROOT)
    if (integrated) {
        Scaffold(
            modifier = page.semantics { paneTitle = title },
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = { if (reading) ReadingNavigation(onBack, utilities) },
            bottomBar = purchase,
            content = content
        )
    } else {
        DestinationScaffold(
            title = title,
            level = DestinationLevel.SECONDARY,
            titleAlignment = DestinationTitleAlignment.CENTER,
            topBar = if (gallery) DestinationTopBar.TITLE else DestinationTopBar.ACTIONS,
            onNavigateUp = onBack,
            navigateUpTestTag = ProductDetailTestTags.UP,
            modifier = page,
            actions = { utilities() },
            bottomBar = purchase,
            content = content
        )
    }
}

@Composable
internal fun BoxScope.ProductStageNavigation(
    horizontal: Boolean,
    onBack: () -> Unit,
    utilities: @Composable () -> Unit
) {
    IconButton(
        onClick = onBack,
        modifier = Modifier.align(
            Alignment.TopStart
        ).padding(start = 4.dp).size(48.dp).testTag(ProductDetailTestTags.UP)
    ) {
        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.back))
    }
    val end = Modifier.align(Alignment.TopEnd).padding(end = 4.dp)
    if (horizontal) {
        Row(end, verticalAlignment = Alignment.CenterVertically) { utilities() }
    } else {
        Column(end, horizontalAlignment = Alignment.CenterHorizontally) { utilities() }
    }
}

@Composable
private fun ReadingNavigation(onBack: () -> Unit, utilities: @Composable () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            Modifier.fillMaxWidth().windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            ).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier.clickable(role = Role.Button, onClick = onBack).heightIn(min = 48.dp)
                    .testTag(ProductDetailTestTags.UP).padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, Modifier.size(20.dp))
                Text(stringResource(R.string.back), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.weight(1f))
            utilities()
        }
    }
}
