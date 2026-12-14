package com.example.ubbbicicletas.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ubbbicicletas.data.local.GuardAlertStatus
import com.example.ubbbicicletas.data.local.UserEntity
import com.example.ubbbicicletas.data.local.UserRole
import com.example.ubbbicicletas.ui.components.BottomNavItemSpec
import com.example.ubbbicicletas.ui.components.GuardIncomingAlarmDialog
import com.example.ubbbicicletas.ui.components.UbbCurvedBottomBar
import com.example.ubbbicicletas.ui.screens.CampusRacksScreen
import com.example.ubbbicicletas.ui.screens.GuardDashboardScreen
import com.example.ubbbicicletas.ui.screens.GuardIncidentsScreen
import com.example.ubbbicicletas.ui.screens.GuardVerifyScreen
import com.example.ubbbicicletas.ui.screens.HistoryScreen
import com.example.ubbbicicletas.ui.screens.LoginScreen
import com.example.ubbbicicletas.ui.screens.QrScannerScreen
import com.example.ubbbicicletas.ui.screens.StudentHomeScreen
import com.example.ubbbicicletas.ui.screens.VehiclesScreen
import com.example.ubbbicicletas.ui.theme.BikeUbbTheme
import com.example.ubbbicicletas.ui.theme.UbbNavy
import com.example.ubbbicicletas.ui.util.AlarmFeedbackHelper
import com.example.ubbbicicletas.ui.viewmodel.BikeUbbViewModel
import kotlinx.coroutines.delay

private enum class StudentTab {
    HOME, CAMPUS, QR, VEHICLES, HISTORY
}

private enum class GuardTab {
    CONTROL, VERIFY, INCIDENTS
}

@Composable
fun BikeUbbApp(viewModel: BikeUbbViewModel) {
    val isInitialized by viewModel.isInitialized.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BikeUbbTheme {
        if (!isInitialized) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@BikeUbbTheme
        }

        val user = currentUser
        if (user == null) {
            Scaffold(
                containerColor = UbbNavy,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { _ ->
                LoginScreen(
                    onLoginDemoRole = viewModel::loginAsDemoRole,
                    onLoginEmail = viewModel::loginByEmail,
                    onRegisterStudent = viewModel::registerStudent
                )
            }
        } else if (user.userRole == UserRole.GUARD) {
            GuardShell(
                guardUser = user,
                viewModel = viewModel,
                snackbarHostState = snackbarHostState
            )
        } else {
            StudentShell(
                studentUser = user,
                viewModel = viewModel,
                snackbarHostState = snackbarHostState
            )
        }
    }
}

@Composable
private fun StudentShell(
    studentUser: UserEntity,
    viewModel: BikeUbbViewModel,
    snackbarHostState: SnackbarHostState
) {
    var activeTab by remember(studentUser.id) { mutableStateOf(StudentTab.HOME) }

    val vehicles by viewModel.userVehicles.collectAsStateWithLifecycle()
    val records by viewModel.userRecords.collectAsStateWithLifecycle()
    val activeRecord by viewModel.userActiveRecord.collectAsStateWithLifecycle()
    val stats by viewModel.userStats.collectAsStateWithLifecycle()
    val racks by viewModel.rackAvailabilities.collectAsStateWithLifecycle()
    val pendingQrResult by viewModel.pendingQrResult.collectAsStateWithLifecycle()
    val guards by viewModel.allGuards.collectAsStateWithLifecycle()
    val activeGuardAlert by viewModel.studentActiveGuardAlert.collectAsStateWithLifecycle()

    val leftItems = remember {
        listOf(
            BottomNavItemSpec(StudentTab.HOME, "Inicio", Icons.Rounded.Home, Icons.Outlined.Home),
            BottomNavItemSpec(StudentTab.CAMPUS, "Campus", Icons.Rounded.Map, Icons.Outlined.Map)
        )
    }
    val centerItem = remember {
        BottomNavItemSpec(StudentTab.QR, "Escanear QR", Icons.Rounded.QrCodeScanner, Icons.Outlined.QrCodeScanner)
    }
    val rightItems = remember {
        listOf(
            BottomNavItemSpec(
                StudentTab.VEHICLES,
                "Vehículos",
                Icons.AutoMirrored.Rounded.DirectionsBike,
                Icons.AutoMirrored.Outlined.DirectionsBike
            ),
            BottomNavItemSpec(StudentTab.HISTORY, "Historial", Icons.Rounded.History, Icons.Outlined.History)
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            UbbCurvedBottomBar(
                leftItems = leftItems,
                rightItems = rightItems,
                centerItem = centerItem,
                selectedTab = activeTab,
                onSelect = { activeTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (activeTab) {
                StudentTab.HOME -> StudentHomeScreen(
                    user = studentUser,
                    activeRecord = activeRecord,
                    vehicles = vehicles,
                    racks = racks,
                    guards = guards,
                    activeGuardAlert = activeGuardAlert,
                    stats = stats,
                    onSwitchToGuardDemo = { viewModel.loginAsDemoRole(UserRole.GUARD) },
                    onOpenQrScanner = { activeTab = StudentTab.QR },
                    onOpenVehicles = { activeTab = StudentTab.VEHICLES },
                    onOpenCampusMap = { activeTab = StudentTab.CAMPUS },
                    onCheckOut = { recordId -> viewModel.checkOutCurrentRecord(recordId) },
                    onCallGuard = viewModel::callNearestGuard,
                    onCancelGuardAlert = viewModel::cancelGuardAlert,
                    onResolveGuardAlert = viewModel::resolveGuardAlert,
                    onUpdateProfile = viewModel::updateProfile,
                    onLogout = viewModel::logout
                )

                StudentTab.CAMPUS -> CampusRacksScreen(
                    currentUserId = studentUser.id,
                    racks = racks,
                    guards = guards,
                    activeGuardAlert = activeGuardAlert,
                    onCallGuard = viewModel::callNearestGuard,
                    onSelectSpotToScan = { qrCode ->
                        activeTab = StudentTab.QR
                        viewModel.handleStudentQrScan(qrCode)
                    }
                )

                StudentTab.QR -> QrScannerScreen(
                    racks = racks,
                    vehicles = vehicles,
                    pendingQrResult = pendingQrResult,
                    onScanCode = viewModel::handleStudentQrScan,
                    onDismissResult = viewModel::dismissQrResult,
                    onConfirmCheckIn = { vehicleId, rackId, spot, qr ->
                        viewModel.confirmCheckIn(vehicleId, rackId, spot, qr)
                        activeTab = StudentTab.HOME
                    },
                    onConfirmCheckOut = { recordId ->
                        viewModel.checkOutCurrentRecord(recordId)
                        activeTab = StudentTab.HOME
                    },
                    onGoToVehicles = { activeTab = StudentTab.VEHICLES }
                )

                StudentTab.VEHICLES -> VehiclesScreen(
                    vehicles = vehicles,
                    onSaveVehicle = viewModel::saveVehicle,
                    onSetPrimary = viewModel::setPrimaryVehicle,
                    onDeleteVehicle = viewModel::deleteVehicle
                )

                StudentTab.HISTORY -> HistoryScreen(
                    records = records,
                    stats = stats,
                    onCheckOut = { recordId -> viewModel.checkOutCurrentRecord(recordId) }
                )
            }
        }
    }
}

@Composable
private fun GuardShell(
    guardUser: UserEntity,
    viewModel: BikeUbbViewModel,
    snackbarHostState: SnackbarHostState
) {
    var activeTab by remember(guardUser.id) { mutableStateOf(GuardTab.CONTROL) }
    var prefillRackId by remember { mutableStateOf<Long?>(null) }
    var prefillSpotNumber by remember { mutableStateOf<Int?>(null) }
    var prefillRecordId by remember { mutableStateOf<Long?>(null) }

    val activeRecords by viewModel.allActiveRecords.collectAsStateWithLifecycle()
    val racks by viewModel.rackAvailabilities.collectAsStateWithLifecycle()
    val incidents by viewModel.allIncidents.collectAsStateWithLifecycle()
    val guardVerifyResult by viewModel.guardVerifyResult.collectAsStateWithLifecycle()
    val allGuards by viewModel.allGuards.collectAsStateWithLifecycle()
    val allGuardAlerts by viewModel.allGuardAlerts.collectAsStateWithLifecycle()
    val guardActiveAlerts by viewModel.guardActiveAlerts.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var mutedAlertIds by remember(guardUser.id) { mutableStateOf(setOf<Long>()) }
    var dismissedAlarmDialogIds by remember(guardUser.id) { mutableStateOf(setOf<Long>()) }

    val pendingAlarmForGuard = remember(guardActiveAlerts) {
        guardActiveAlerts.firstOrNull { it.alert.alertStatus == GuardAlertStatus.PENDING }
    }

    LaunchedEffect(pendingAlarmForGuard?.alert?.id, mutedAlertIds) {
        val alertId = pendingAlarmForGuard?.alert?.id ?: return@LaunchedEffect
        while (alertId !in mutedAlertIds) {
            AlarmFeedbackHelper.triggerAlarmPulse(context)
            delay(2_400L)
        }
    }

    val leftItems = remember {
        listOf(
            BottomNavItemSpec(GuardTab.CONTROL, "Control", Icons.Rounded.Security, Icons.Outlined.Security)
        )
    }
    val centerItem = remember {
        BottomNavItemSpec(GuardTab.VERIFY, "Verificar QR", Icons.Rounded.VerifiedUser, Icons.Outlined.VerifiedUser)
    }
    val rightItems = remember {
        listOf(
            BottomNavItemSpec(GuardTab.INCIDENTS, "Incidencias", Icons.Rounded.ReportProblem, Icons.Outlined.ReportProblem)
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            UbbCurvedBottomBar(
                leftItems = leftItems,
                rightItems = rightItems,
                centerItem = centerItem,
                selectedTab = activeTab,
                onSelect = { activeTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (activeTab) {
                GuardTab.CONTROL -> GuardDashboardScreen(
                    guardUser = guardUser,
                    allGuards = allGuards,
                    allGuardAlerts = allGuardAlerts,
                    assignedAlerts = guardActiveAlerts,
                    mutedAlertIds = mutedAlertIds,
                    activeRecords = activeRecords,
                    racks = racks,
                    incidents = incidents,
                    onSwitchGuard = viewModel::switchGuardProfile,
                    onAcknowledgeAlert = { alertId ->
                        mutedAlertIds = mutedAlertIds + alertId
                        dismissedAlarmDialogIds = dismissedAlarmDialogIds + alertId
                        viewModel.acknowledgeGuardAlert(alertId)
                    },
                    onSilenceAlert = { alertId ->
                        mutedAlertIds = mutedAlertIds + alertId
                        dismissedAlarmDialogIds = dismissedAlarmDialogIds + alertId
                    },
                    onResolveAlert = viewModel::resolveGuardAlert,
                    onSwitchToStudentDemo = { viewModel.loginAsDemoRole(UserRole.STUDENT) },
                    onReleaseByGuard = { recordId, note ->
                        viewModel.checkOutCurrentRecord(recordId, byGuard = true, guardNote = note)
                    },
                    onQuickReportIncident = { rackId, spot, recId ->
                        prefillRackId = rackId
                        prefillSpotNumber = spot
                        prefillRecordId = recId
                        activeTab = GuardTab.INCIDENTS
                    },
                    onLogout = viewModel::logout
                )

                GuardTab.VERIFY -> GuardVerifyScreen(
                    activeRecords = activeRecords,
                    verifyResult = guardVerifyResult,
                    onVerifyQr = viewModel::verifyQrAsGuard,
                    onClearResult = viewModel::clearGuardVerifyResult,
                    onReleaseByGuard = { recordId, note ->
                        viewModel.checkOutCurrentRecord(recordId, byGuard = true, guardNote = note)
                    }
                )

                GuardTab.INCIDENTS -> GuardIncidentsScreen(
                    incidents = incidents,
                    racks = racks,
                    prefillRackId = prefillRackId,
                    prefillSpotNumber = prefillSpotNumber,
                    prefillRecordId = prefillRecordId,
                    onClearPrefill = {
                        prefillRackId = null
                        prefillSpotNumber = null
                        prefillRecordId = null
                    },
                    onCreateIncident = viewModel::createIncident,
                    onToggleResolved = viewModel::toggleIncidentResolved
                )
            }
        }
    }

    if (pendingAlarmForGuard != null && pendingAlarmForGuard.alert.id !in dismissedAlarmDialogIds) {
        GuardIncomingAlarmDialog(
            detail = pendingAlarmForGuard,
            isMuted = pendingAlarmForGuard.alert.id in mutedAlertIds,
            onAcknowledge = {
                val id = pendingAlarmForGuard.alert.id
                mutedAlertIds = mutedAlertIds + id
                dismissedAlarmDialogIds = dismissedAlarmDialogIds + id
                viewModel.acknowledgeGuardAlert(id)
            },
            onSilence = {
                val id = pendingAlarmForGuard.alert.id
                mutedAlertIds = mutedAlertIds + id
                dismissedAlarmDialogIds = dismissedAlarmDialogIds + id
            }
        )
    }
}
