package io.github.bodyaant.expressivebypass.ui

import android.Manifest
import android.app.role.RoleManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.bodyaant.expressivebypass.BuildConfig
import io.github.bodyaant.expressivebypass.R
import io.github.bodyaant.expressivebypass.data.manager.UpdateCheckState
import io.github.bodyaant.expressivebypass.data.model.CallEventLog
import io.github.bodyaant.expressivebypass.data.model.VipContact
import io.github.bodyaant.expressivebypass.service.BypassTileService
import io.github.bodyaant.expressivebypass.ui.components.AddContactBottomSheet
import io.github.bodyaant.expressivebypass.ui.components.AddVipContactSegment
import io.github.bodyaant.expressivebypass.ui.components.EventLogCard
import io.github.bodyaant.expressivebypass.ui.components.LanguageBottomSheet
import io.github.bodyaant.expressivebypass.ui.components.ServiceToggleCard
import io.github.bodyaant.expressivebypass.ui.components.SoundAndScheduleSection
import io.github.bodyaant.expressivebypass.ui.components.SystemHealthCard
import io.github.bodyaant.expressivebypass.ui.components.SystemHealthCollapsibleSegment
import io.github.bodyaant.expressivebypass.ui.components.ThemeSelectorSegment
import io.github.bodyaant.expressivebypass.ui.components.VipContactRow
import io.github.bodyaant.expressivebypass.ui.designsystem.AppTopAppBar
import io.github.bodyaant.expressivebypass.ui.designsystem.SettingsRow
import io.github.bodyaant.expressivebypass.ui.designsystem.SettingsSectionHeader
import io.github.bodyaant.expressivebypass.ui.designsystem.SettingsSwitchRow
import io.github.bodyaant.expressivebypass.ui.designsystem.SheetHint
import io.github.bodyaant.expressivebypass.ui.theme.ExpressiveBypassTheme
import io.github.bodyaant.expressivebypass.ui.theme.HapticFeedbackHelper
import io.github.bodyaant.expressivebypass.ui.theme.Spacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val vipContacts by viewModel.vipContacts.collectAsState()
    val isBypassEnabled by viewModel.isBypassEnabled.collectAsState()
    val eventLogs by viewModel.eventLogs.collectAsState()

    val targetVolumePercent by viewModel.targetVolumePercent.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()

    val isIgnoringBatteryOpt by viewModel.isIgnoringBatteryOpt.collectAsState()
    val isDndAccessGranted by viewModel.isDndAccessGranted.collectAsState()
    val isCallScreeningRoleHeld by viewModel.isCallScreeningRoleHeld.collectAsState()
    val hasPhonePermissions by viewModel.hasPhonePermissions.collectAsState()
    val hasContactsPermission by viewModel.hasContactsPermission.collectAsState()
    val isStarredContactsEnabled by viewModel.isStarredContactsEnabled.collectAsState()
    val starredContactsCount by viewModel.starredContactsCount.collectAsState()
    val isAscendingVolumeEnabled by viewModel.isAscendingVolumeEnabled.collectAsState()
    val ascendingDurationSec by viewModel.ascendingDurationSec.collectAsState()
    val isScheduleEnabled by viewModel.isScheduleEnabled.collectAsState()
    val scheduleStartHour by viewModel.scheduleStartHour.collectAsState()
    val scheduleStartMinute by viewModel.scheduleStartMinute.collectAsState()
    val scheduleEndHour by viewModel.scheduleEndHour.collectAsState()
    val scheduleEndMinute by viewModel.scheduleEndMinute.collectAsState()
    val scheduleDays by viewModel.scheduleDays.collectAsState()
    val updateCheckState by viewModel.updateCheckState.collectAsState()
    val isQsTileAdded by viewModel.isQsTileAdded.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var showManualAddSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by rememberSaveable { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val requiredPermissions = remember {
        mutableStateListOf<String>().apply {
            add(Manifest.permission.READ_PHONE_STATE)
            add(Manifest.permission.READ_CALL_LOG)
            add(Manifest.permission.READ_CONTACTS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Auto-refresh diagnostics & permissions on resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemIntegrity()
                viewModel.refreshEventLogs()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshSystemIntegrity()
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemIntegrity()
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        uri?.let { viewModel.processPickedContactUri(it) }
    }

    val allOptimal = isIgnoringBatteryOpt && isDndAccessGranted && isCallScreeningRoleHeld && hasPhonePermissions

    val requestCallScreeningRoleAction: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            val intent = roleManager?.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
            if (intent != null) {
                roleLauncher.launch(intent)
            }
        }
    }

    val requestAddQsTileAction: () -> Unit = {
        BypassTileService.requestAddTile(context) { outcome ->
            when (outcome) {
                BypassTileService.TileAddOutcome.ADDED -> {
                    viewModel.setQsTileAdded(true)
                    HapticFeedbackHelper.performConfirm(haptic)
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(context.getString(R.string.qs_tile_result_added))
                    }
                }
                BypassTileService.TileAddOutcome.ALREADY_ADDED -> {
                    viewModel.setQsTileAdded(true)
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(context.getString(R.string.qs_tile_result_already_added))
                    }
                }
                BypassTileService.TileAddOutcome.CANCELLED -> {
                    viewModel.setQsTileAdded(false)
                }
                BypassTileService.TileAddOutcome.IN_PROGRESS -> Unit
                BypassTileService.TileAddOutcome.ERROR -> {
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(context.getString(R.string.qs_tile_result_error))
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
        topBar = {
            AppTopAppBar(
                title = stringResource(R.string.app_name),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = Spacing.screenHorizontal,
                end = Spacing.screenHorizontal,
                top = Spacing.sm,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + Spacing.xxl
            )
        ) {
            // 1. Hero Main Service Toggle Pill
            item(key = "hero_service_toggle") {
                ServiceToggleCard(
                    isEnabled = isBypassEnabled,
                    onToggle = { enabled ->
                        if (enabled && !hasPhonePermissions) {
                            permissionLauncher.launch(requiredPermissions.toTypedArray())
                        }
                        viewModel.toggleBypassEnabled(enabled)
                    }
                )
            }

            // 2. Contextual Actionable Permissions Section (only shown at top if setup is incomplete)
            if (!allOptimal) {
                item(key = "urgent_system_health") {
                    SystemHealthCard(
                        isIgnoringBatteryOpt = isIgnoringBatteryOpt,
                        isDndAccessGranted = isDndAccessGranted,
                        isCallScreeningRoleHeld = isCallScreeningRoleHeld,
                        hasPhonePermissions = hasPhonePermissions,
                        onRequestBatteryOpt = { viewModel.requestIgnoreBatteryOptimizations() },
                        onRequestDndAccess = { viewModel.openDndSettings() },
                        onRequestCallScreeningRole = requestCallScreeningRoleAction,
                        onRequestPhonePermissions = {
                            permissionLauncher.launch(requiredPermissions.toTypedArray())
                        }
                    )
                }
            }

            // 3. "Who can reach you" Section (Starred Contacts + VIP List + Add Contact Two-Target Row)
            item(key = "who_can_reach_section") {
                WhoCanReachSection(
                    isStarredContactsEnabled = isStarredContactsEnabled,
                    hasContactsPermission = hasContactsPermission,
                    starredContactsCount = starredContactsCount,
                    vipContacts = vipContacts,
                    onToggleStarredContacts = { enabled -> viewModel.toggleStarredBypass(enabled) },
                    onRemoveVipContact = { viewModel.removeVipContact(it) },
                    onPickFromContacts = {
                        if (!hasContactsPermission) {
                            permissionLauncher.launch(requiredPermissions.toTypedArray())
                        } else {
                            contactPickerLauncher.launch(null)
                        }
                    },
                    onAddManually = { showManualAddSheet = true }
                )
            }

            // 4. "Sound & schedule" Section (Volume + Ramp-Up + Schedule)
            item(key = "sound_and_schedule_section") {
                SoundAndScheduleSection(
                    volumePercent = targetVolumePercent,
                    maxSteps = viewModel.maxRingVolumeIndex,
                    minSteps = viewModel.minRingVolumeIndex,
                    onVolumeChange = { viewModel.setTargetVolumePercent(it) },
                    onTestSound = { viewModel.playSoundPreview() },
                    isAscendingEnabled = isAscendingVolumeEnabled,
                    ascendingDurationSec = ascendingDurationSec,
                    onToggleAscending = { viewModel.toggleAscendingVolume(it) },
                    onSetAscendingDuration = { viewModel.setAscendingDuration(it) },
                    isScheduleEnabled = isScheduleEnabled,
                    scheduleStartHour = scheduleStartHour,
                    scheduleStartMinute = scheduleStartMinute,
                    scheduleEndHour = scheduleEndHour,
                    scheduleEndMinute = scheduleEndMinute,
                    scheduleDays = scheduleDays,
                    onToggleSchedule = { viewModel.toggleSchedule(it) },
                    onSetScheduleTime = { sh, sm, eh, em -> viewModel.setScheduleTime(sh, sm, eh, em) },
                    onToggleScheduleDay = { viewModel.toggleScheduleDay(it) }
                )
            }

            // 5. "Activity & system" Section (Call Log + System Permissions + Theme Switch)
            item(key = "activity_and_system_section") {
                ActivityAndSystemSection(
                    eventLogs = eventLogs,
                    onAddVipFromLog = { viewModel.addContactFromLog(it) },
                    onClearLogs = { viewModel.clearEventLogs() },
                    allOptimal = allOptimal,
                    isIgnoringBatteryOpt = isIgnoringBatteryOpt,
                    isDndAccessGranted = isDndAccessGranted,
                    isCallScreeningRoleHeld = isCallScreeningRoleHeld,
                    hasPhonePermissions = hasPhonePermissions,
                    onRequestBatteryOpt = { viewModel.requestIgnoreBatteryOptimizations() },
                    onRequestDndAccess = { viewModel.openDndSettings() },
                    onRequestCallScreeningRole = requestCallScreeningRoleAction,
                    onRequestPhonePermissions = {
                        permissionLauncher.launch(requiredPermissions.toTypedArray())
                    },
                    isQsTileAdded = isQsTileAdded,
                    onRequestAddQsTile = requestAddQsTileAction,
                    themeMode = themeMode,
                    onThemeSelected = { viewModel.setThemeMode(it) },
                    onOpenLanguage = { showLanguageSheet = true },
                    updateCheckState = updateCheckState,
                    onOpenAbout = onOpenAbout
                )
            }

            // 6. Footer Info Hint (Android Settings FooterPreference)
            item(key = "footer_info_hint") {
                SheetHint(
                    text = stringResource(R.string.aosp_footer_info),
                    modifier = Modifier.padding(top = Spacing.xl)
                )
            }
        }
    }

    if (showManualAddSheet) {
        AddContactBottomSheet(
            onDismiss = { showManualAddSheet = false },
            onConfirm = { name, number ->
                viewModel.addManualContact(name, number)
                showManualAddSheet = false
            }
        )
    }

    if (showLanguageSheet) {
        LanguageBottomSheet(
            onDismissRequest = { showLanguageSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WhoCanReachSection(
    isStarredContactsEnabled: Boolean,
    hasContactsPermission: Boolean,
    starredContactsCount: Int,
    vipContacts: List<VipContact>,
    onToggleStarredContacts: (Boolean) -> Unit,
    onRemoveVipContact: (String) -> Unit,
    onPickFromContacts: () -> Unit,
    onAddManually: () -> Unit,
    modifier: Modifier = Modifier
) {
    val starredTitle = stringResource(R.string.rules_starred_title)
    val starredSubtitle = when {
        !hasContactsPermission -> stringResource(R.string.rules_starred_desc_no_access)
        starredContactsCount > 0 -> stringResource(R.string.rules_starred_desc_with_count, starredContactsCount)
        else -> stringResource(R.string.rules_starred_desc)
    }
    val totalCount = vipContacts.size + 2

    Column(modifier = modifier) {
        SettingsSectionHeader(
            text = stringResource(R.string.who_can_reach_title),
            badgeText = if (vipContacts.isNotEmpty()) "${vipContacts.size}" else null
        )

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            SettingsSwitchRow(
                title = starredTitle,
                supporting = starredSubtitle,
                icon = Icons.Filled.Star,
                checked = isStarredContactsEnabled && hasContactsPermission,
                onCheckedChange = onToggleStarredContacts,
                index = 0,
                count = totalCount,
                enabled = hasContactsPermission
            )

            vipContacts.forEachIndexed { idx, contact ->
                VipContactRow(
                    contact = contact,
                    index = idx + 1,
                    count = totalCount,
                    onDelete = { onRemoveVipContact(contact.id) }
                )
            }

            AddVipContactSegment(
                onPickFromContacts = onPickFromContacts,
                onAddManually = onAddManually,
                shape = ListItemDefaults.segmentedShapes(totalCount - 1, totalCount).shape
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActivityAndSystemSection(
    eventLogs: List<CallEventLog>,
    onAddVipFromLog: (CallEventLog) -> Unit,
    onClearLogs: () -> Unit,
    allOptimal: Boolean,
    isIgnoringBatteryOpt: Boolean,
    isDndAccessGranted: Boolean,
    isCallScreeningRoleHeld: Boolean,
    hasPhonePermissions: Boolean,
    onRequestBatteryOpt: () -> Unit,
    onRequestDndAccess: () -> Unit,
    onRequestCallScreeningRole: () -> Unit,
    onRequestPhonePermissions: () -> Unit,
    isQsTileAdded: Boolean,
    onRequestAddQsTile: () -> Unit,
    themeMode: String,
    onThemeSelected: (String) -> Unit,
    onOpenLanguage: () -> Unit,
    updateCheckState: UpdateCheckState,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCount = if (allOptimal) 6 else 5
    val currentPlatformLocale = LocalLocale.current.platformLocale
    val languageDisplay = currentPlatformLocale
        .getDisplayLanguage(currentPlatformLocale)
        .replaceFirstChar { it.titlecase(currentPlatformLocale) }

    Column(modifier = modifier) {
        SettingsSectionHeader(
            text = stringResource(R.string.system_and_logs_title)
        )

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            EventLogCard(
                eventLogs = eventLogs,
                onAddVipFromLog = onAddVipFromLog,
                onClearLogs = onClearLogs,
                shape = ListItemDefaults.segmentedShapes(0, totalCount).shape
            )

            if (allOptimal) {
                SystemHealthCollapsibleSegment(
                    isIgnoringBatteryOpt = isIgnoringBatteryOpt,
                    isDndAccessGranted = isDndAccessGranted,
                    isCallScreeningRoleHeld = isCallScreeningRoleHeld,
                    hasPhonePermissions = hasPhonePermissions,
                    onRequestBatteryOpt = onRequestBatteryOpt,
                    onRequestDndAccess = onRequestDndAccess,
                    onRequestCallScreeningRole = onRequestCallScreeningRole,
                    onRequestPhonePermissions = onRequestPhonePermissions,
                    shape = ListItemDefaults.segmentedShapes(1, totalCount).shape
                )
            }

            SettingsRow(
                title = stringResource(R.string.qs_tile_title),
                supporting = if (isQsTileAdded) {
                    stringResource(R.string.qs_tile_added_desc)
                } else {
                    stringResource(R.string.qs_tile_desc)
                },
                index = totalCount - 4,
                count = totalCount,
                onClick = if (isQsTileAdded) onRequestAddQsTile else null,
                trailing = {
                    if (isQsTileAdded) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        FilledTonalButton(onClick = onRequestAddQsTile) {
                            Text(text = stringResource(R.string.qs_tile_action_add))
                        }
                    }
                },
            )

            ThemeSelectorSegment(
                currentTheme = themeMode,
                onThemeSelected = onThemeSelected,
                shape = ListItemDefaults.segmentedShapes(totalCount - 3, totalCount).shape
            )

            SettingsRow(
                title = stringResource(R.string.settings_language),
                supporting = languageDisplay,
                index = totalCount - 2,
                count = totalCount,
                onClick = onOpenLanguage,
                trailing = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )

            val hasUpdate = updateCheckState is UpdateCheckState.NewUpdate
            SettingsRow(
                title = stringResource(R.string.about_app),
                supporting = if (hasUpdate) {
                    stringResource(
                        R.string.about_update_available,
                        updateCheckState.release.tagName.orEmpty(),
                    )
                } else {
                    "${BuildConfig.VERSION_NAME} · ${stringResource(R.string.about_app_desc)}"
                },
                index = totalCount - 1,
                count = totalCount,
                onClick = onOpenAbout,
                trailing = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    ) {
                        if (hasUpdate) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = stringResource(R.string.about_update_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(
                                        horizontal = Spacing.sm,
                                        vertical = Spacing.xxs,
                                    ),
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        }
    }
}

@Preview(name = "Activity & System Light")
@Preview(name = "Activity & System Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ActivityAndSystemTileNotAddedPreview() {
    ExpressiveBypassTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            ActivityAndSystemSection(
                eventLogs = emptyList(),
                onAddVipFromLog = {},
                onClearLogs = {},
                allOptimal = true,
                isIgnoringBatteryOpt = true,
                isDndAccessGranted = true,
                isCallScreeningRoleHeld = true,
                hasPhonePermissions = true,
                onRequestBatteryOpt = {},
                onRequestDndAccess = {},
                onRequestCallScreeningRole = {},
                onRequestPhonePermissions = {},
                isQsTileAdded = false,
                onRequestAddQsTile = {},
                themeMode = "SYSTEM",
                onThemeSelected = {},
                onOpenLanguage = {},
                updateCheckState = UpdateCheckState.Idle,
                onOpenAbout = {},
                modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
            )
        }
    }
}

@Preview(name = "QS Tile Added Light")
@Preview(name = "QS Tile Added Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ActivityAndSystemTileAddedPreview() {
    ExpressiveBypassTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            ActivityAndSystemSection(
                eventLogs = emptyList(),
                onAddVipFromLog = {},
                onClearLogs = {},
                allOptimal = false,
                isIgnoringBatteryOpt = false,
                isDndAccessGranted = true,
                isCallScreeningRoleHeld = true,
                hasPhonePermissions = true,
                onRequestBatteryOpt = {},
                onRequestDndAccess = {},
                onRequestCallScreeningRole = {},
                onRequestPhonePermissions = {},
                isQsTileAdded = true,
                onRequestAddQsTile = {},
                themeMode = "SYSTEM",
                onThemeSelected = {},
                onOpenLanguage = {},
                updateCheckState = UpdateCheckState.Idle,
                onOpenAbout = {},
                modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
            )
        }
    }
}

@Preview(name = "Compact Large Font", widthDp = 320, fontScale = 1.3f)
@Composable
private fun ActivityAndSystemCompactLargeFontPreview() {
    ExpressiveBypassTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            ActivityAndSystemSection(
                eventLogs = emptyList(),
                onAddVipFromLog = {},
                onClearLogs = {},
                allOptimal = true,
                isIgnoringBatteryOpt = true,
                isDndAccessGranted = true,
                isCallScreeningRoleHeld = true,
                hasPhonePermissions = true,
                onRequestBatteryOpt = {},
                onRequestDndAccess = {},
                onRequestCallScreeningRole = {},
                onRequestPhonePermissions = {},
                isQsTileAdded = false,
                onRequestAddQsTile = {},
                themeMode = "SYSTEM",
                onThemeSelected = {},
                onOpenLanguage = {},
                updateCheckState = UpdateCheckState.Idle,
                onOpenAbout = {},
                modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
            )
        }
    }
}
