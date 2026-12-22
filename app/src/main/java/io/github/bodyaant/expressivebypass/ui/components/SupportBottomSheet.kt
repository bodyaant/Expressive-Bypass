package io.github.bodyaant.expressivebypass.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.github.bodyaant.expressivebypass.R
import io.github.bodyaant.expressivebypass.ui.designsystem.AppBottomSheet
import io.github.bodyaant.expressivebypass.ui.designsystem.AppSheetContent
import io.github.bodyaant.expressivebypass.ui.designsystem.SegmentedSelector
import io.github.bodyaant.expressivebypass.ui.designsystem.SettingsRow
import io.github.bodyaant.expressivebypass.ui.theme.ExpressiveBypassTheme
import io.github.bodyaant.expressivebypass.ui.theme.HapticFeedbackHelper
import io.github.bodyaant.expressivebypass.ui.theme.Spacing
import kotlinx.coroutines.delay

private enum class SupportTier(
    val titleRes: Int,
    val icon: ImageVector,
    val tributeUrl: String,
) {
    ENERGY(
        titleRes = R.string.support_tier_energy,
        icon = Icons.Filled.LocalCafe,
        tributeUrl = "https://web.tribute.tg/d/X8l",
    ),
    LUNCH(
        titleRes = R.string.support_tier_lunch,
        icon = Icons.Filled.Restaurant,
        tributeUrl = "https://web.tribute.tg/d/X8m",
    ),
    COMBO(
        titleRes = R.string.support_tier_fullhouse,
        icon = Icons.Filled.Favorite,
        tributeUrl = "https://web.tribute.tg/d/X8n",
    ),
}

private data class CryptoWallet(
    val network: String,
    val address: String,
    val iconRes: Int,
)

private const val BOOSTY_URL = "https://boosty.to/bodyaant"

private val cryptoWallets = listOf(
    CryptoWallet("USDT (TRC20)", "TLvG5GqGTjQDWuDwzbQjRZdrwhbhGeCGKF", R.drawable.ic_tron),
    CryptoWallet("USDT (TON)", "UQAi59fjZuZpGbSL8O7oSOTSkJItSWnjQT0YbBLSFf1jym8Y", R.drawable.ic_ton),
    CryptoWallet("USDT (ERC20)", "0xc3b756aaf4c51acc51421ac08bb82779ba20f33a", R.drawable.ic_ethereum),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportBottomSheet(
    onDismissRequest: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    AppBottomSheet(
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.support_dev_title),
    ) {
        SupportSheetBody(
            onOpenUrl = { url -> openSafeUri(uriHandler, context, url) },
            onCopyWallet = { wallet ->
                HapticFeedbackHelper.performConfirm(haptic)
                copyToClipboard(context, wallet.network, wallet.address)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SupportSheetBody(
    onOpenUrl: (String) -> Unit,
    onCopyWallet: (CryptoWallet) -> Unit,
) {
    var selectedTier by remember { mutableStateOf(SupportTier.ENERGY) }
    var copiedNetwork by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedNetwork) {
        if (copiedNetwork != null) {
            delay(1800L)
            copiedNetwork = null
        }
    }

    val selectedTierTitle = stringResource(selectedTier.titleRes)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Text(
            text = stringResource(R.string.support_dev_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(
                text = stringResource(R.string.support_tier_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(horizontal = Spacing.xs)
                    .semantics { heading() },
            )
            SegmentedSelector(
                options = SupportTier.entries,
                selected = selectedTier,
                onSelect = { selectedTier = it },
                label = { stringResource(it.titleRes) },
                icon = { it.icon },
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            SettingsRow(
                title = "Tribute",
                supporting = "${stringResource(R.string.support_payment_tribute_desc)} · $selectedTierTitle",
                icon = ImageVector.vectorResource(R.drawable.ic_telegram),
                index = 0,
                count = 2,
                onClick = { onOpenUrl(selectedTier.tributeUrl) },
                trailing = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            SettingsRow(
                title = "Boosty",
                supporting = stringResource(R.string.support_payment_boosty_desc),
                icon = Icons.Filled.Favorite,
                index = 1,
                count = 2,
                onClick = { onOpenUrl(BOOSTY_URL) },
                trailing = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(
                text = stringResource(R.string.crypto_wallets),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(horizontal = Spacing.xs)
                    .semantics { heading() },
            )

            Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                cryptoWallets.forEachIndexed { index, wallet ->
                    val isCopied = copiedNetwork == wallet.network
                    CryptoWalletRow(
                        wallet = wallet,
                        index = index,
                        count = cryptoWallets.size,
                        copied = isCopied,
                        onCopy = {
                            copiedNetwork = wallet.network
                            onCopyWallet(wallet)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CryptoWalletRow(
    wallet: CryptoWallet,
    index: Int,
    count: Int,
    copied: Boolean,
    onCopy: () -> Unit,
) {
    val shortenedAddress = if (wallet.address.length > 16) {
        "${wallet.address.take(10)}...${wallet.address.takeLast(10)}"
    } else {
        wallet.address
    }
    SettingsRow(
        title = wallet.network,
        supporting = if (copied) stringResource(R.string.copied_short) else shortenedAddress,
        icon = ImageVector.vectorResource(wallet.iconRes),
        index = index,
        count = count,
        onClick = onCopy,
        trailing = {
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                    contentDescription = stringResource(if (copied) R.string.copied_short else R.string.copy_address),
                    tint = if (copied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun SupportBottomSheetPreview() {
    ExpressiveBypassTheme(dynamicColor = false) {
        Surface(
            shape = BottomSheetDefaults.ExpandedShape,
            color = BottomSheetDefaults.ContainerColor,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BottomSheetDefaults.DragHandle()
                AppSheetContent(title = stringResource(R.string.support_dev_title)) {
                    SupportSheetBody(
                        onOpenUrl = {},
                        onCopyWallet = {},
                    )
                }
            }
        }
    }
}
