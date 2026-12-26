package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ScreenShare
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.StopScreenShare
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Centralized icon vocabulary for WTMP V2 (Doc 04).
 * Outlined is used for default controls; Filled is reserved for selected navigation / emphasis.
 */
object WtmpIcons {
  // Primary navigation (Outlined / Filled)
  val Home: ImageVector = Icons.Outlined.Home
  val HomeSelected: ImageVector = Icons.Filled.Home
  val Apps: ImageVector = Icons.Outlined.Apps
  val AppsSelected: ImageVector = Icons.Filled.Apps
  val Activity: ImageVector = Icons.Outlined.History
  val ActivitySelected: ImageVector = Icons.Filled.History
  val Media: ImageVector = Icons.Outlined.PermMedia
  val MediaSelected: ImageVector = Icons.Filled.PermMedia
  val Settings: ImageVector = Icons.Outlined.Settings
  val SettingsSelected: ImageVector = Icons.Filled.Settings

  // Privacy & permissions
  val Shield: ImageVector = Icons.Outlined.Shield
  val ShieldFilled: ImageVector = Icons.Filled.Shield
  val VerifiedUser: ImageVector = Icons.Outlined.VerifiedUser
  val VerifiedUserFilled: ImageVector = Icons.Filled.VerifiedUser
  val PrivacyTip: ImageVector = Icons.Outlined.PrivacyTip
  val Security: ImageVector = Icons.Outlined.Security
  val Lock: ImageVector = Icons.Outlined.Lock
  val Notifications: ImageVector = Icons.Outlined.Notifications

  // Capture & media
  val Camera: ImageVector = Icons.Outlined.PhotoCamera
  val CameraSwitch: ImageVector = Icons.Outlined.Cameraswitch
  val ScreenCapture: ImageVector = Icons.Outlined.ScreenShare
  val ScreenCaptureStop: ImageVector = Icons.Outlined.StopScreenShare
  val Video: ImageVector = Icons.Outlined.Videocam
  val Photo: ImageVector = Icons.Outlined.Image
  val Play: ImageVector = Icons.Outlined.PlayArrow
  val Pause: ImageVector = Icons.Outlined.Pause
  val Stop: ImageVector = Icons.Outlined.Stop
  val Folder: ImageVector = Icons.Outlined.Folder
  val File: ImageVector = Icons.AutoMirrored.Outlined.InsertDriveFile

  // Actions & navigation controls
  val Back: ImageVector = Icons.AutoMirrored.Outlined.ArrowBack
  val Close: ImageVector = Icons.Outlined.Close
  val Add: ImageVector = Icons.Outlined.Add
  val Edit: ImageVector = Icons.Outlined.Edit
  val Delete: ImageVector = Icons.Outlined.Delete
  val Share: ImageVector = Icons.Outlined.Share
  val Download: ImageVector = Icons.Outlined.Download
  val Search: ImageVector = Icons.Outlined.Search
  val Filter: ImageVector = Icons.Outlined.FilterList
  val Sort: ImageVector = Icons.AutoMirrored.Outlined.Sort
  val More: ImageVector = Icons.Outlined.MoreVert
  val Refresh: ImageVector = Icons.Outlined.Refresh
  val Copy: ImageVector = Icons.Outlined.ContentCopy
  val OpenInNew: ImageVector = Icons.AutoMirrored.Outlined.OpenInNew
  val ChevronRight: ImageVector = Icons.Outlined.ChevronRight

  // Status & metadata
  val Info: ImageVector = Icons.Outlined.Info
  val Help: ImageVector = Icons.AutoMirrored.Outlined.HelpOutline
  val Warning: ImageVector = Icons.Outlined.WarningAmber
  val Error: ImageVector = Icons.Outlined.ErrorOutline
  val Success: ImageVector = Icons.Outlined.CheckCircle
  val Calendar: ImageVector = Icons.Outlined.CalendarMonth
  val Schedule: ImageVector = Icons.Outlined.Schedule
  val Storage: ImageVector = Icons.Outlined.Storage
  val EmptyBox: ImageVector = Icons.Outlined.Inventory2
  val Visibility: ImageVector = Icons.Outlined.Visibility
  val VisibilityOff: ImageVector = Icons.Outlined.VisibilityOff

  // Appearance
  val ThemeDark: ImageVector = Icons.Outlined.DarkMode
  val ThemeLight: ImageVector = Icons.Outlined.LightMode
  val ThemeSystem: ImageVector = Icons.Outlined.BrightnessAuto
}
