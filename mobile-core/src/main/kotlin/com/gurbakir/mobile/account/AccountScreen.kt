@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@file:Suppress("FunctionNaming", "TooManyFunctions")

package com.gurbakir.mobile.account

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.DestinationLevel
import com.gurbakir.mobile.ui.DestinationScaffold
import com.gurbakir.mobile.ui.DestinationTitleAlignment
import com.gurbakir.mobile.ui.centeredDestinationContent
import com.gurbakir.mobile.ui.consumeDestinationInsets
import com.gurbakir.mobile.ui.withDestinationSpacing
import kotlinx.coroutines.launch

data class AccountActions(
    val onSignIn: () -> Unit,
    val onRetry: () -> Unit,
    val onRefresh: () -> Unit,
    val onLogout: () -> Unit,
    val onProfile: () -> Unit,
    val onAddresses: () -> Unit,
    val onOrders: () -> Unit,
    val onAccountDeletion: () -> Unit,
    val onLegalSupport: () -> Unit,
    val onSearchHistory: (() -> Unit)?,
    val onWishlist: (() -> Unit)?,
    val onCart: () -> Unit
)

@Composable
@Suppress("LongMethod") // The root state branches are easier to audit together.
fun AccountScreen(state: AccountUiState, actions: AccountActions) {
    val spacing = LocalBrandSpacing.current
    val signInFocusRequester = remember { FocusRequester() }
    var signInDetailsExpanded by rememberSaveable { mutableStateOf(false) }
    var localDataExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.notices) {
        if (AccountNotice.AUTHORIZATION_CANCELLED in state.notices) {
            withFrameNanos { }
            signInFocusRequester.requestFocus()
        }
    }

    DestinationScaffold(
        title = stringResource(R.string.account_title),
        level = DestinationLevel.PRIMARY,
        modifier = Modifier.testTag(AccountTestTags.ROOT),
        titleAlignment = DestinationTitleAlignment.START
    ) { padding ->
        LazyColumn(
            modifier =
                Modifier.fillMaxSize()
                    .centeredDestinationContent(720.dp)
                    .consumeDestinationInsets(padding)
                    .testTag(AccountTestTags.CONTENT),
            contentPadding =
                padding.withDestinationSpacing(
                    horizontal = spacing.generousDp.dp,
                    vertical = spacing.generousDp.dp
                ),
            verticalArrangement = Arrangement.spacedBy(spacing.sectionDp.dp)
        ) {
            if (state.busy) {
                item { AccountProgress(state.phase) }
            }

            if (state.notices.isNotEmpty() || state.failure != null) {
                item { AccountFeedback(state = state, actions = actions) }
            }

            val showServices = state.summary != null || state.sessionRetained ||
                state.phase !in setOf(AccountPhase.RESTORING, AccountPhase.LOGGING_OUT)
            if (state.summary != null) {
                item { AccountIdentitySummary(state.summary, !state.busy, actions.onProfile) }
            } else if (!state.sessionRetained && showServices && !state.retryable) {
                item {
                    AccountSignInCard(state, actions, signInFocusRequester, signInDetailsExpanded) {
                        signInDetailsExpanded = it
                    }
                }
            }
            if (showServices) {
                item { AccountShoppingShortcuts(actions, state.summary != null, !state.busy) }
                item {
                    AccountSupportAndPrivacy(
                        actions = actions,
                        authenticated = state.summary != null,
                        sessionActionsEnabled = state.canUseSessionActions,
                        localDataExpanded = localDataExpanded,
                        onLocalDataExpandedChanged = { localDataExpanded = it }
                    )
                }
            }
            if (state.sessionRetained || state.summary != null) {
                item { AccountSignOutAction(state.canUseSessionActions, actions.onLogout) }
            }
        }
    }
}

@Composable
private fun AccountProgress(phase: AccountPhase) {
    val spacing = LocalBrandSpacing.current
    Column(
        modifier =
            Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                .testTag(AccountTestTags.STATUS),
        verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
    ) {
        Text(
            text = stringResource(phase.statusResourceId()),
            style = MaterialTheme.typography.titleMedium
        )
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth().testTag(AccountTestTags.PROGRESS)
        )
    }
}

@Composable
private fun AccountIdentitySummary(summary: AccountSummary, enabled: Boolean, onProfile: () -> Unit) {
    val spacing = LocalBrandSpacing.current
    Column(
        modifier = Modifier.fillMaxWidth().testTag(AccountTestTags.SUMMARY),
        verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
    ) {
        Text(
            stringResource(R.string.shopping_account_identity),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            summary.displayName,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() }.testTag(AccountTestTags.DISPLAY_NAME)
        )
        TextButton(onClick = onProfile, enabled = enabled, modifier = Modifier.testTag(AccountTestTags.PROFILE)) {
            Text(stringResource(R.string.shopping_profile_edit))
        }
    }
}

@Composable
private fun AccountFeedback(state: AccountUiState, actions: AccountActions) {
    val spacing = LocalBrandSpacing.current
    val hasFailure = state.failure != null
    Surface(
        modifier =
            Modifier.fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite }
                .testTag(AccountTestTags.FEEDBACK),
        color =
            if (hasFailure) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
        contentColor =
            if (hasFailure) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            },
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.generousDp.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
        ) {
            state.notices.sortedBy(AccountNotice::ordinal).forEach { notice ->
                Text(stringResource(notice.messageResourceId()))
            }
            state.failure?.let { failure ->
                Text(stringResource(failure.messageResourceId()))
            }
            if (state.retryable) {
                val retainedSession = state.summary != null
                OutlinedButton(
                    onClick = if (retainedSession) actions.onRefresh else actions.onRetry,
                    modifier =
                        Modifier.fillMaxWidth()
                            .testTag(
                                if (retainedSession) {
                                    AccountTestTags.REFRESH
                                } else {
                                    AccountTestTags.RETRY
                                }
                            )
                ) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
    }
}

@Composable
private fun AccountSignInCard(
    state: AccountUiState,
    actions: AccountActions,
    signInFocusRequester: FocusRequester,
    detailsExpanded: Boolean,
    onDetailsExpandedChanged: (Boolean) -> Unit
) {
    val spacing = LocalBrandSpacing.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
    ) {
        Text(
            stringResource(R.string.shopping_account_welcome),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            stringResource(R.string.shopping_signin_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = actions.onSignIn,
            enabled = state.canSignIn,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().focusRequester(signInFocusRequester).focusable()
                .testTag(AccountTestTags.SIGN_IN)
        ) {
            Text(stringResource(R.string.account_sign_in))
        }
        DisclosureButton(
            expanded = detailsExpanded,
            showLabel = R.string.account_sign_in_details,
            hideLabel = R.string.account_sign_in_details_hide,
            testTag = AccountTestTags.SIGN_IN_DETAILS,
            onExpandedChanged = onDetailsExpandedChanged
        )
        if (detailsExpanded) {
            Text(
                text = stringResource(R.string.account_hosted_sign_in_explanation),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(AccountTestTags.SIGN_IN_DETAILS_PANEL)
            )
        }
    }
}

@Composable
@Suppress("LongParameterList")
private fun AccountSupportAndPrivacy(
    actions: AccountActions,
    authenticated: Boolean,
    sessionActionsEnabled: Boolean,
    localDataExpanded: Boolean,
    onLocalDataExpandedChanged: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AccountSectionHeading(R.string.shopping_account_service)
        AccountMenuRow(
            title = stringResource(R.string.legal_support_title),
            iconResource = R.drawable.ic_account_help,
            testTag = AccountTestTags.LEGAL_SUPPORT,
            onClick = actions.onLegalSupport
        )
        actions.onSearchHistory?.let { onClick ->
            AccountDivider()
            AccountMenuRow(
                title = stringResource(R.string.account_manage_search_history),
                iconResource = R.drawable.ic_nav_search,
                testTag = AccountTestTags.SEARCH_HISTORY,
                onClick = onClick
            )
        }
        AccountDivider()
        AccountDeviceDataDisclosure(actions, localDataExpanded, onLocalDataExpandedChanged)
        if (authenticated) {
            AccountDivider()
            AccountDeletionButton(
                enabled = sessionActionsEnabled,
                onAccountDeletion = actions.onAccountDeletion
            )
        }
    }
}

@Composable
private fun AccountDeviceDataDisclosure(
    actions: AccountActions,
    localDataExpanded: Boolean,
    onLocalDataExpandedChanged: (Boolean) -> Unit
) {
    val privacySection = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val expandedDescription = stringResource(R.string.state_expanded)
    val collapsedDescription = stringResource(R.string.state_collapsed)
    Column(
        modifier = Modifier.fillMaxWidth().bringIntoViewRequester(
            privacySection
        ).testTag(AccountTestTags.LOCAL_DATA)
    ) {
        AccountMenuRow(
            title = stringResource(R.string.shopping_device_privacy),
            iconResource = R.drawable.ic_account_device,
            trailingIconResource = R.drawable.ic_expand_more,
            trailingIconRotationDegrees = if (localDataExpanded) 180f else 0f,
            modifier =
                Modifier.semantics {
                    stateDescription =
                        if (localDataExpanded) {
                            expandedDescription
                        } else {
                            collapsedDescription
                        }
                },
            testTag = AccountTestTags.LOCAL_DATA_DISCLOSURE,
            onClick = {
                onLocalDataExpandedChanged(!localDataExpanded)
                if (!localDataExpanded) {
                    scope.launch {
                        withFrameNanos { }
                        privacySection.bringIntoView()
                    }
                }
            }
        )
        if (localDataExpanded) {
            LocalDataPanel(actions)
        }
    }
}

@Composable
private fun LocalDataPanel(actions: AccountActions) {
    val spacing = LocalBrandSpacing.current
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .padding(
                    start = spacing.generousDp.dp,
                    end = spacing.generousDp.dp,
                    bottom = spacing.normalDp.dp
                ).testTag(AccountTestTags.LOCAL_DATA_PANEL),
        verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
    ) {
        Text(
            text = stringResource(
                when {
                    actions.onSearchHistory != null && actions.onWishlist != null ->
                        R.string.account_local_data_explanation

                    actions.onSearchHistory != null -> R.string.account_local_data_search_only

                    actions.onWishlist != null -> R.string.account_local_data_wishlist_only

                    else -> R.string.account_local_data_cart_only
                }
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AccountSignOutAction(enabled: Boolean, onLogout: () -> Unit) {
    TextButton(
        onClick = onLogout,
        enabled = enabled,
        modifier =
            Modifier.fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag(AccountTestTags.LOGOUT)
    ) {
        Text(stringResource(R.string.account_logout))
    }
}

@Composable
private fun AccountSectionHeading(titleResource: Int) {
    val spacing = LocalBrandSpacing.current
    Text(
        text = stringResource(titleResource),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier =
            Modifier.fillMaxWidth()
                .padding(bottom = spacing.normalDp.dp)
                .semantics { heading() }
    )
}

@Composable
private fun AccountDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = ACCOUNT_DIVIDER_ALPHA))
}

@Composable
private fun DisclosureButton(
    expanded: Boolean,
    showLabel: Int,
    hideLabel: Int,
    testTag: String,
    onExpandedChanged: (Boolean) -> Unit
) {
    val expandedDescription = stringResource(R.string.state_expanded)
    val collapsedDescription = stringResource(R.string.state_collapsed)
    TextButton(
        onClick = { onExpandedChanged(!expanded) },
        modifier =
            Modifier.fillMaxWidth()
                .semantics {
                    stateDescription = if (expanded) expandedDescription else collapsedDescription
                }.testTag(testTag)
    ) {
        Text(stringResource(if (expanded) hideLabel else showLabel))
    }
}

private fun AccountPhase.statusResourceId(): Int = when (this) {
    AccountPhase.RESTORING -> R.string.account_status_restoring
    AccountPhase.SIGNED_OUT -> R.string.account_status_signed_out
    AccountPhase.PREPARING -> R.string.account_status_preparing
    AccountPhase.AWAITING_BROWSER -> R.string.account_status_awaiting_browser
    AccountPhase.EXCHANGING -> R.string.account_status_exchanging
    AccountPhase.AUTHENTICATED -> R.string.account_status_authenticated
    AccountPhase.REFRESHING -> R.string.account_status_refreshing
    AccountPhase.LOGGING_OUT -> R.string.account_status_logging_out
    AccountPhase.FAILED -> R.string.account_status_failed
}

private fun AccountNotice.messageResourceId(): Int = when (this) {
    AccountNotice.AUTHORIZATION_CANCELLED -> R.string.account_notice_cancelled
    AccountNotice.SESSION_EXPIRED -> R.string.account_notice_session_expired
    AccountNotice.REMOTE_LOGOUT_UNVERIFIED -> R.string.account_notice_remote_logout
    AccountNotice.CART_PROTECTED -> R.string.account_notice_cart_protected
    AccountNotice.CART_RECONCILIATION_FAILED -> R.string.account_notice_cart_reconciliation
}

private fun AccountFailure.messageResourceId(): Int = when (this) {
    AccountFailure.SECURE_STORAGE -> R.string.account_failure_secure_storage

    AccountFailure.DISCOVERY -> R.string.account_failure_discovery

    AccountFailure.CALLBACK -> R.string.account_failure_callback

    AccountFailure.TOKEN_TRANSIENT,
    AccountFailure.IDENTITY_TRANSPORT -> R.string.account_failure_connection

    AccountFailure.TOKEN_REJECTED,
    AccountFailure.TOKEN_INVALID,
    AccountFailure.TOKEN_MISSING_FIELDS,
    AccountFailure.TOKEN_TYPE,
    AccountFailure.TOKEN_SCOPE,
    AccountFailure.TOKEN_EXPIRED,
    AccountFailure.TOKEN_IDENTITY,
    AccountFailure.IDENTITY_AUTHENTICATION -> R.string.account_failure_session

    AccountFailure.IDENTITY_DISCOVERY,
    AccountFailure.IDENTITY_GRAPHQL -> R.string.account_failure_service
}

private const val ACCOUNT_DIVIDER_ALPHA = 0.55f

object AccountTestTags {
    const val ROOT = "account-root"
    const val CONTENT = "account-content"
    const val STATUS = "account-status"
    const val PROGRESS = "account-progress"
    const val SUMMARY = "account-summary"
    const val DISPLAY_NAME = "account-display-name"
    const val FEEDBACK = "account-feedback"
    const val SIGN_IN = "account-sign-in"
    const val SIGN_IN_DETAILS = "account-sign-in-details"
    const val SIGN_IN_DETAILS_PANEL = "account-sign-in-details-panel"
    const val REFRESH = "account-refresh"
    const val LOGOUT = "account-logout"
    const val PROFILE = "account-profile"
    const val ADDRESSES = "account-addresses"
    const val ORDERS = "account-orders"
    const val CUSTOMER_TASKS = "account-customer-tasks"
    const val SESSION_SETTINGS = "account-session-settings"
    const val SESSION_PANEL = "account-session-panel"
    const val ACCOUNT_DELETION = "account-deletion"
    const val RETRY = "account-retry"
    const val LOCAL_DATA = "account-local-data"
    const val LOCAL_DATA_DISCLOSURE = "account-local-data-disclosure"
    const val LOCAL_DATA_PANEL = "account-local-data-panel"
    const val SEARCH_HISTORY = "account-search-history"
    const val WISHLIST = "account-wishlist"
    const val CART = "account-cart"
    const val LEGAL_SUPPORT = "account-legal-support"
}
