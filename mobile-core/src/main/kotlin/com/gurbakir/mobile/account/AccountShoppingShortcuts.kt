@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.account

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R

@Composable
internal fun AccountShoppingShortcuts(actions: AccountActions, authenticated: Boolean, sessionEnabled: Boolean) {
    val items = shoppingShortcuts(actions, authenticated, sessionEnabled)
    val spacing = LocalBrandSpacing.current
    Column(
        modifier = Modifier.fillMaxWidth().testTag(AccountTestTags.CUSTOMER_TASKS),
        verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
    ) {
        Text(
            stringResource(R.string.shopping_account_section),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        BoxWithConstraints {
            val count = if (maxWidth / LocalDensity.current.fontScale < 260.dp) 1 else 2
            Column(verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)) {
                items.chunked(count).forEach { group ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)) {
                        group.forEach { item -> ShortcutButton(item, Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

private fun shoppingShortcuts(
    actions: AccountActions,
    authenticated: Boolean,
    sessionEnabled: Boolean
): List<AccountShortcut> = buildList {
    if (authenticated) {
        add(
            AccountShortcut(
                R.string.account_manage_orders,
                R.drawable.ic_account_orders,
                AccountTestTags.ORDERS,
                actions.onOrders,
                sessionEnabled
            )
        )
        add(
            AccountShortcut(
                R.string.account_manage_addresses,
                R.drawable.ic_account_address,
                AccountTestTags.ADDRESSES,
                actions.onAddresses,
                sessionEnabled
            )
        )
    }
    actions.onWishlist?.let {
        add(
            AccountShortcut(
                R.string.account_manage_wishlist,
                R.drawable.ic_nav_wishlist,
                AccountTestTags.WISHLIST,
                it
            )
        )
    }
    add(
        AccountShortcut(
            R.string.account_manage_cart,
            R.drawable.ic_account_cart,
            AccountTestTags.CART,
            actions.onCart
        )
    )
}

@Composable
private fun ShortcutButton(item: AccountShortcut, modifier: Modifier) {
    val spacing = LocalBrandSpacing.current
    Surface(
        onClick = item.onClick,
        enabled = item.enabled,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.small,
        modifier = modifier.testTag(item.tag)
    ) {
        Column(
            Modifier.heightIn(min = 76.dp).padding(spacing.normalDp.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
        ) {
            Icon(painterResource(item.icon), null, Modifier.size(22.dp))
            Text(stringResource(item.label), style = MaterialTheme.typography.titleSmall)
        }
    }
}

private data class AccountShortcut(
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    val tag: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true
)
