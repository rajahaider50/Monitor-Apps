package com.example.ui

import android.net.Uri
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.core.navigation.WtmpRoutes
import com.example.core.permissions.PermissionKey
import com.example.core.permissions.PermissionStatus
import com.example.ui.components.WtmpBottomNavigation
import com.example.ui.components.WtmpIcons
import com.example.ui.components.WtmpNavItem
import com.example.ui.components.WtmpTopAppBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ActivityTabScreen
import com.example.ui.screens.AppDetailsScreen
import com.example.ui.screens.AppLockShell
import com.example.ui.screens.AppearanceSettingsScreen
import com.example.ui.screens.AppsTabScreen
import com.example.ui.screens.CameraCaptureScreen
import com.example.ui.screens.CameraReviewScreen
import com.example.ui.screens.DataManagementScreen
import com.example.ui.screens.EventDetailsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MediaTabScreen
import com.example.ui.screens.OnboardingCapabilitiesScreen
import com.example.ui.screens.OnboardingPrivacyScreen
import com.example.ui.screens.OnboardingWelcomeScreen
import com.example.ui.screens.PermissionDetailsScreen
import com.example.ui.screens.PhaseModuleShellScreen
import com.example.ui.screens.PrivacyCenterScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ScreenCaptureIntroScreen
import com.example.ui.screens.ScreenCaptureSessionScreen
import com.example.ui.screens.SecurityEventsScreen
import com.example.ui.screens.SettingsTabScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StorageManagerScreen
import com.example.ui.screens.UsageDetailsScreen
import com.example.ui.screens.UsageSettingsScreen
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.WtmpTheme

@Composable
fun WtmpApp(viewModel: MainViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }
  val lifecycleOwner = LocalLifecycleOwner.current

  // Re-check actual Android permission states whenever returning from System Settings (Doc 03/05)
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissions()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(uiState.statusMessage) {
    uiState.statusMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.consumeStatusMessage()
    }
  }

  val navItems = listOf(
    WtmpNavItem(WtmpRoutes.HOME, stringResource(R.string.nav_home), WtmpIcons.Home, WtmpIcons.HomeSelected, "nav_tab_home"),
    WtmpNavItem(WtmpRoutes.APPS, stringResource(R.string.nav_apps), WtmpIcons.Apps, WtmpIcons.AppsSelected, "nav_tab_apps"),
    WtmpNavItem(WtmpRoutes.ACTIVITY, stringResource(R.string.nav_activity), WtmpIcons.Activity, WtmpIcons.ActivitySelected, "nav_tab_activity"),
    WtmpNavItem(WtmpRoutes.MEDIA, stringResource(R.string.nav_media), WtmpIcons.Media, WtmpIcons.MediaSelected, "nav_tab_media"),
    WtmpNavItem(WtmpRoutes.SETTINGS, stringResource(R.string.nav_settings), WtmpIcons.Settings, WtmpIcons.SettingsSelected, "nav_tab_settings"),
  )

  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route
  val showBottomBar = currentRoute in WtmpRoutes.PRIMARY_TAB_ROUTES
  val showRootTopBar = currentRoute in WtmpRoutes.PRIMARY_TAB_ROUTES

  val topBarTitle = when (currentRoute) {
    WtmpRoutes.HOME -> stringResource(R.string.app_name)
    WtmpRoutes.APPS -> stringResource(R.string.nav_apps)
    WtmpRoutes.ACTIVITY -> stringResource(R.string.nav_activity)
    WtmpRoutes.MEDIA -> stringResource(R.string.nav_media)
    WtmpRoutes.SETTINGS -> stringResource(R.string.nav_settings)
    else -> ""
  }

  WtmpTheme(themeMode = uiState.preferences.themeMode) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        if (showRootTopBar) {
          WtmpTopAppBar(title = topBarTitle)
        }
      },
      bottomBar = {
        if (showBottomBar) {
          WtmpBottomNavigation(
            items = navItems,
            selectedRoute = currentRoute ?: WtmpRoutes.HOME,
            onItemSelected = { target ->
              navController.navigate(target) {
                popUpTo(navController.graph.findStartDestination().id) {
                  saveState = true
                }
                launchSingleTop = true
                restoreState = true
              }
            },
          )
        }
      },
    ) { innerPadding ->
      NavHost(
        navController = navController,
        startDestination = WtmpRoutes.SPLASH,
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        enterTransition = { fadeIn(animationSpec = tween(200)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
      ) {
        composable(WtmpRoutes.SPLASH) {
          LaunchedEffect(uiState.isInitialized, uiState.preferences.onboardingCompleted) {
            if (uiState.isInitialized) {
              val destination = if (uiState.preferences.onboardingCompleted) {
                WtmpRoutes.HOME
              } else {
                WtmpRoutes.ONBOARDING_WELCOME
              }
              navController.navigate(destination) {
                popUpTo(WtmpRoutes.SPLASH) { inclusive = true }
              }
            }
          }
          SplashScreen()
        }

        composable(WtmpRoutes.ONBOARDING_WELCOME) {
          OnboardingWelcomeScreen(
            onGetStarted = { navController.navigate(WtmpRoutes.ONBOARDING_PRIVACY) },
            onOpenPrivacyPolicy = { navController.navigate(WtmpRoutes.PRIVACY_POLICY) },
          )
        }

        composable(WtmpRoutes.ONBOARDING_PRIVACY) {
          OnboardingPrivacyScreen(
            onContinue = { navController.navigate(WtmpRoutes.ONBOARDING_CAPABILITIES) },
            onBack = { navController.popBackStack() },
            onOpenPrivacyPolicy = { navController.navigate(WtmpRoutes.PRIVACY_POLICY) },
          )
        }

        composable(WtmpRoutes.ONBOARDING_CAPABILITIES) {
          OnboardingCapabilitiesScreen(
            permissions = uiState.permissions,
            onContinue = {
              viewModel.completeOnboarding(skipped = false)
              navController.navigate(WtmpRoutes.HOME) {
                popUpTo(WtmpRoutes.ONBOARDING_WELCOME) { inclusive = true }
              }
            },
            onSetUpLater = {
              viewModel.completeOnboarding(skipped = true)
              navController.navigate(WtmpRoutes.HOME) {
                popUpTo(WtmpRoutes.ONBOARDING_WELCOME) { inclusive = true }
              }
            },
            onOpenPermissionDetail = { key ->
              navController.navigate(WtmpRoutes.permissionDetails(key.routeKey))
            },
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.HOME) {
          HomeScreen(
            uiState = uiState,
            onNavigateApps = { navController.navigate(WtmpRoutes.APPS) },
            onNavigateActivity = { navController.navigate(WtmpRoutes.ACTIVITY) },
            onNavigateMedia = { navController.navigate(WtmpRoutes.MEDIA) },
            onNavigateScreenCapture = { navController.navigate(WtmpRoutes.SCREEN_CAPTURE_INTRO) },
            onNavigateCamera = { navController.navigate(WtmpRoutes.CAMERA_CAPTURE) },
            onNavigatePrivacyCenter = { navController.navigate(WtmpRoutes.PRIVACY_CENTER) },
            onNavigateStorageManager = { navController.navigate(WtmpRoutes.STORAGE_MANAGER) },
            onNavigateSecurityEvents = { navController.navigate(WtmpRoutes.SECURITY_EVENTS) },
            onOpenEvent = { id -> navController.navigate(WtmpRoutes.eventDetails(id)) },
          )
        }

        composable(WtmpRoutes.APPS) {
          LaunchedEffect(Unit) {
            viewModel.ensureAppsScannedIfEmpty()
          }
          val usageStatus = uiState.permissions[PermissionKey.USAGE_ACCESS] ?: PermissionStatus.UNKNOWN
          AppsTabScreen(
            apps = uiState.installedApps,
            usageByPackage = uiState.usageByPackage,
            usageStatus = usageStatus,
            isScanning = uiState.isScanningApps,
            scanError = uiState.appsScanError,
            lastScanMs = uiState.lastAppsScanMs,
            onRefreshApps = viewModel::refreshInstalledApps,
            onOpenAppDetails = { pkg -> navController.navigate(WtmpRoutes.appDetails(pkg)) },
            loadIcon = viewModel::loadAppIcon,
          )
        }

        composable(
          route = WtmpRoutes.APP_DETAILS,
          arguments = listOf(navArgument("packageName") { type = NavType.StringType }),
        ) { entry ->
          val pkg = Uri.decode(entry.arguments?.getString("packageName").orEmpty())
          val usageStatus = uiState.permissions[PermissionKey.USAGE_ACCESS] ?: PermissionStatus.UNKNOWN
          AppDetailsScreen(
            packageName = pkg,
            cachedApp = uiState.appsByPackage[pkg],
            usageStatus = usageStatus,
            usageDurationMs = uiState.usageByPackage[pkg] ?: 0L,
            loadMetadata = viewModel::loadAppMetadata,
            loadIcon = viewModel::loadAppIcon,
            getLaunchIntent = viewModel::getLaunchIntent,
            onOpenUsageDetails = { target -> navController.navigate(WtmpRoutes.usageDetails(target)) },
            onOpenUsageAccess = {
              navController.navigate(WtmpRoutes.permissionDetails(PermissionKey.USAGE_ACCESS.routeKey))
            },
            onShowMessage = viewModel::showMessage,
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.ACTIVITY) {
          val usageStatus = uiState.permissions[PermissionKey.USAGE_ACCESS] ?: PermissionStatus.UNKNOWN
          ActivityTabScreen(
            usageStatus = usageStatus,
            selectedRange = uiState.selectedUsageRange,
            usageReport = uiState.usageReport,
            usageError = uiState.usageError,
            isRefreshingUsage = uiState.isRefreshingUsage,
            installedAppsByPackage = uiState.appsByPackage,
            onSelectRange = viewModel::selectUsageRange,
            onRefreshUsage = viewModel::refreshUsage,
            onOpenUsageDetails = { pkg -> navController.navigate(WtmpRoutes.usageDetails(pkg)) },
            onOpenUsageAccessExplanation = {
              navController.navigate(WtmpRoutes.permissionDetails(PermissionKey.USAGE_ACCESS.routeKey))
            },
            onOpenSecurityEvents = { navController.navigate(WtmpRoutes.SECURITY_EVENTS) },
            loadIcon = viewModel::loadAppIcon,
          )
        }

        composable(
          route = WtmpRoutes.USAGE_DETAILS,
          arguments = listOf(navArgument("packageName") { type = NavType.StringType }),
        ) { entry ->
          val pkg = Uri.decode(entry.arguments?.getString("packageName").orEmpty())
          val historyFlow = remember(pkg) { viewModel.observeUsageHistory(pkg) }
          val history by historyFlow.collectAsStateWithLifecycle(initialValue = emptyList())
          val appLabel = uiState.appsByPackage[pkg]?.label ?: pkg
          UsageDetailsScreen(
            packageName = pkg,
            appLabel = appLabel,
            history = history,
            rangeTotalMs = uiState.usageByPackage[pkg] ?: 0L,
            selectedRange = uiState.selectedUsageRange,
            loadIcon = viewModel::loadAppIcon,
            onOpenAppDetails = { target -> navController.navigate(WtmpRoutes.appDetails(target)) },
            onShowMessage = viewModel::showMessage,
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.SECURITY_EVENTS) {
          SecurityEventsScreen(
            events = uiState.allEvents,
            onOpenEvent = { id -> navController.navigate(WtmpRoutes.eventDetails(id)) },
            onClearHistory = viewModel::clearSecurityEvents,
            onBack = { navController.popBackStack() },
          )
        }

        composable(
          route = WtmpRoutes.EVENT_DETAILS,
          arguments = listOf(navArgument("eventId") { type = NavType.LongType }),
        ) { entry ->
          val eventId = entry.arguments?.getLong("eventId") ?: -1L
          val event = uiState.allEvents.firstOrNull { it.id == eventId }
          EventDetailsScreen(
            event = event,
            onDelete = viewModel::deleteSecurityEvent,
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.MEDIA) {
          MediaTabScreen(
            uiState = uiState,
            onOpenMedia = { id -> navController.navigate(WtmpRoutes.mediaDetails(id)) },
            onNavigateCamera = { navController.navigate(WtmpRoutes.CAMERA_CAPTURE) },
            onNavigateScreenCapture = { navController.navigate(WtmpRoutes.SCREEN_CAPTURE_INTRO) },
          )
        }

        composable(
          route = WtmpRoutes.MEDIA_DETAILS,
          arguments = listOf(navArgument("mediaId") { type = NavType.StringType }),
        ) { entry ->
          val mediaId = Uri.decode(entry.arguments?.getString("mediaId").orEmpty())
          PhaseModuleShellScreen(
            title = "Media details",
            description = "Image viewing, Media3 playback, export, and confirmed delete for item $mediaId connect in Phase 9.",
            phaseLabel = "Scheduled for Phase 9",
            icon = WtmpIcons.Media,
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.SCREEN_CAPTURE_INTRO) {
          val availableBytes = remember(uiState.screenCaptureState) {
            viewModel.availableStorageBytes()
          }
          ScreenCaptureIntroScreen(
            captureState = uiState.screenCaptureState,
            availableStorageBytes = availableBytes,
            onCaptureStarted = {
              navController.navigate(WtmpRoutes.SCREEN_CAPTURE_SESSION)
            },
            onOpenActiveSession = {
              navController.navigate(WtmpRoutes.SCREEN_CAPTURE_SESSION)
            },
            onOpenPermissionDetails = {
              navController.navigate(WtmpRoutes.permissionDetails(PermissionKey.SCREEN_CAPTURE.routeKey))
            },
            onShowMessage = viewModel::showMessage,
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.SCREEN_CAPTURE_SESSION) {
          val context = androidx.compose.ui.platform.LocalContext.current
          ScreenCaptureSessionScreen(
            captureState = uiState.screenCaptureState,
            onStopRecording = {
              com.example.core.capture.ScreenRecordingService.stopRecording(context)
            },
            onStartAnother = {
              viewModel.resetScreenCaptureState()
              navController.popBackStack()
            },
            onViewInMedia = {
              viewModel.resetScreenCaptureState()
              navController.navigate(WtmpRoutes.MEDIA) {
                popUpTo(navController.graph.findStartDestination().id) {
                  saveState = true
                }
                launchSingleTop = true
                restoreState = true
              }
            },
            onResetAndBack = {
              viewModel.resetScreenCaptureState()
              navController.popBackStack()
            },
          )
        }

        composable(WtmpRoutes.CAMERA_CAPTURE) {
          CameraCaptureScreen(
            hasCameraHardware = viewModel.hasCameraHardware,
            createDraftTarget = viewModel::createPhotoDraftTarget,
            onPhotoCaptured = { captureId, file, lensLabel ->
              val draft = viewModel.registerPhotoDraft(captureId, file, lensLabel)
              if (draft != null) {
                navController.navigate(WtmpRoutes.cameraReview(captureId))
              }
              draft
            },
            onOpenCameraPermissionDetails = {
              navController.navigate(WtmpRoutes.permissionDetails(PermissionKey.CAMERA.routeKey))
            },
            onPermissionStateChanged = viewModel::refreshPermissions,
            onBack = { navController.popBackStack() },
          )
        }

        composable(
          route = WtmpRoutes.CAMERA_REVIEW,
          arguments = listOf(navArgument("captureId") { type = NavType.StringType }),
        ) { entry ->
          val captureId = Uri.decode(entry.arguments?.getString("captureId").orEmpty())
          val draft = remember(captureId) { viewModel.getPhotoDraft(captureId) }
          CameraReviewScreen(
            draft = draft,
            onSavePhoto = { pending ->
              viewModel.savePhotoDraft(pending) {
                navController.navigate(WtmpRoutes.MEDIA) {
                  popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                  }
                  launchSingleTop = true
                  restoreState = true
                }
              }
            },
            onRetake = { id ->
              viewModel.discardPhotoDraft(id)
              navController.popBackStack()
            },
            onDelete = { id ->
              viewModel.discardPhotoDraft(id)
              viewModel.showMessage("Photo draft deleted.")
              navController.popBackStack()
            },
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.SETTINGS) {
          val themeLabel = when (uiState.preferences.themeMode) {
            ThemeMode.DARK -> "Dark"
            ThemeMode.LIGHT -> "Light"
            ThemeMode.SYSTEM -> "System default"
          }
          SettingsTabScreen(
            themeLabel = themeLabel,
            onNavigateAppearance = { navController.navigate(WtmpRoutes.APPEARANCE_SETTINGS) },
            onNavigatePrivacyCenter = { navController.navigate(WtmpRoutes.PRIVACY_CENTER) },
            onNavigateAppLock = { navController.navigate(WtmpRoutes.APP_LOCK) },
            onNavigateUsageSettings = { navController.navigate(WtmpRoutes.USAGE_SETTINGS) },
            onNavigateMediaSettings = { navController.navigate(WtmpRoutes.MEDIA_SETTINGS) },
            onNavigateStorageManager = { navController.navigate(WtmpRoutes.STORAGE_MANAGER) },
            onNavigateDataManagement = { navController.navigate(WtmpRoutes.DATA_MANAGEMENT) },
            onNavigateAbout = { navController.navigate(WtmpRoutes.ABOUT) },
            onNavigatePrivacyPolicy = { navController.navigate(WtmpRoutes.PRIVACY_POLICY) },
          )
        }

        composable(WtmpRoutes.APPEARANCE_SETTINGS) {
          AppearanceSettingsScreen(
            currentMode = uiState.preferences.themeMode,
            onSelectMode = viewModel::setThemeMode,
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.PRIVACY_CENTER) {
          PrivacyCenterScreen(
            permissions = uiState.permissions,
            lastCheckedMs = uiState.lastPermissionCheckMs,
            onRefresh = viewModel::refreshPermissions,
            onOpenPermissionDetail = { key ->
              navController.navigate(WtmpRoutes.permissionDetails(key.routeKey))
            },
            onBack = { navController.popBackStack() },
          )
        }

        composable(
          route = WtmpRoutes.PERMISSION_DETAILS,
          arguments = listOf(navArgument("permissionKey") { type = NavType.StringType }),
        ) { entry ->
          val key = PermissionKey.fromRouteKey(Uri.decode(entry.arguments?.getString("permissionKey").orEmpty()))
          val status = key?.let { uiState.permissions[it] } ?: PermissionStatus.UNKNOWN
          PermissionDetailsScreen(
            permissionKey = key,
            status = status,
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.STORAGE_MANAGER) {
          StorageManagerScreen(
            uiState = uiState,
            onOpenMedia = { id -> navController.navigate(WtmpRoutes.mediaDetails(id)) },
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.DATA_MANAGEMENT) {
          DataManagementScreen(
            onClearHistory = viewModel::clearSecurityEvents,
            onDeleteAllData = viewModel::deleteAllLocalData,
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.APP_LOCK) {
          AppLockShell(onBack = { navController.popBackStack() })
        }

        composable(WtmpRoutes.USAGE_SETTINGS) {
          val usageStatus = uiState.permissions[PermissionKey.USAGE_ACCESS] ?: PermissionStatus.UNKNOWN
          UsageSettingsScreen(
            usageStatus = usageStatus,
            defaultRange = uiState.selectedUsageRange,
            isRefreshingUsage = uiState.isRefreshingUsage,
            onSelectDefaultRange = viewModel::setDefaultUsageRange,
            onRefreshUsage = viewModel::refreshUsage,
            onOpenUsageAccess = {
              navController.navigate(WtmpRoutes.permissionDetails(PermissionKey.USAGE_ACCESS.routeKey))
            },
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.MEDIA_SETTINGS) {
          PhaseModuleShellScreen(
            title = "Media settings",
            description = "Retention (disabled by default) and export sorting preferences connect in Phase 9.",
            phaseLabel = "Scheduled for Phase 9",
            icon = WtmpIcons.Media,
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.ABOUT) {
          AboutScreen(
            onOpenPrivacyPolicy = { navController.navigate(WtmpRoutes.PRIVACY_POLICY) },
            onBack = { navController.popBackStack() },
          )
        }

        composable(WtmpRoutes.PRIVACY_POLICY) {
          PrivacyPolicyScreen(onBack = { navController.popBackStack() })
        }
      }
    }
  }
}
