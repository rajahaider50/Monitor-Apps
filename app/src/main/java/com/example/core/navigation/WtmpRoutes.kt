package com.example.core.navigation

import android.net.Uri

/**
 * Centralized route definitions matching Doc 03 Section 2.
 */
object WtmpRoutes {
  // Startup & onboarding
  const val SPLASH = "splash"
  const val ONBOARDING_WELCOME = "onboarding_welcome"
  const val ONBOARDING_PRIVACY = "onboarding_privacy"
  const val ONBOARDING_CAPABILITIES = "onboarding_capabilities"
  const val APP_LOCK = "app_lock"

  // Primary 5 tabs
  const val HOME = "home"
  const val APPS = "apps"
  const val ACTIVITY = "activity"
  const val MEDIA = "media"
  const val SETTINGS = "settings"

  // Detail & feature routes
  const val APP_DETAILS = "app_details/{packageName}"
  const val USAGE_DETAILS = "usage_details/{packageName}"
  const val SECURITY_EVENTS = "security_events"
  const val EVENT_DETAILS = "event_details/{eventId}"
  const val MEDIA_DETAILS = "media_details/{mediaId}"
  const val SCREEN_CAPTURE_INTRO = "screen_capture_intro"
  const val SCREEN_CAPTURE_SESSION = "screen_capture_session"
  const val CAMERA_CAPTURE = "camera_capture"
  const val CAMERA_REVIEW = "camera_review/{captureId}"
  const val PRIVACY_CENTER = "privacy_center"
  const val PERMISSION_DETAILS = "permission_details/{permissionKey}"
  const val STORAGE_MANAGER = "storage_manager"
  const val APPEARANCE_SETTINGS = "appearance_settings"
  const val USAGE_SETTINGS = "usage_settings"
  const val MEDIA_SETTINGS = "media_settings"
  const val DATA_MANAGEMENT = "data_management"
  const val ABOUT = "about"
  const val PRIVACY_POLICY = "privacy_policy"

  val PRIMARY_TAB_ROUTES = setOf(HOME, APPS, ACTIVITY, MEDIA, SETTINGS)

  fun appDetails(packageName: String): String = "app_details/${Uri.encode(packageName)}"
  fun usageDetails(packageName: String): String = "usage_details/${Uri.encode(packageName)}"
  fun eventDetails(eventId: Long): String = "event_details/$eventId"
  fun mediaDetails(mediaId: String): String = "media_details/${Uri.encode(mediaId)}"
  fun cameraReview(captureId: String): String = "camera_review/${Uri.encode(captureId)}"
  fun permissionDetails(permissionKey: String): String =
    "permission_details/${Uri.encode(permissionKey)}"
}
