@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandSpacing

@Composable
@Suppress("LongParameterList")
internal fun ShoppingEmptyState(
    @DrawableRes icon: Int,
    title: String,
    description: String,
    action: String,
    onClick: () -> Unit,
    actionTag: String,
    modifier: Modifier = Modifier
) {
    val spacing = LocalBrandSpacing.current
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = spacing.sectionDp.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
    ) {
        Icon(painterResource(icon), null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            description,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = 320.dp)
        )
        Button(onClick = onClick, shape = MaterialTheme.shapes.small, modifier = Modifier.testTag(actionTag)) {
            Text(action)
        }
    }
}
