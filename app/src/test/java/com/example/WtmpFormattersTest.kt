package com.example

import com.example.core.common.WtmpFormatters
import com.example.core.navigation.WtmpRoutes
import com.example.core.permissions.PermissionKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WtmpFormattersTest {

  @Test
  fun formatBytes_handlesZeroNegativesAndUnits() {
    assertEquals("0 B", WtmpFormatters.formatBytes(0L))
    assertEquals("0 B", WtmpFormatters.formatBytes(-1024L))
    assertEquals("512 B", WtmpFormatters.formatBytes(512L))
    assertEquals("1 KB", WtmpFormatters.formatBytes(1024L))
    assertEquals("1.5 MB", WtmpFormatters.formatBytes((1.5 * 1024 * 1024).toLong()))
  }

  @Test
  fun formatDuration_formatsSecondsMinutesAndHours() {
    assertEquals("0s", WtmpFormatters.formatDuration(0L))
    assertEquals("0s", WtmpFormatters.formatDuration(-5000L))
    assertEquals("45s", WtmpFormatters.formatDuration(45_000L))
    assertEquals("12m", WtmpFormatters.formatDuration(12 * 60_000L))
    assertEquals("1h 05m", WtmpFormatters.formatDuration((65 * 60_000L)))
  }

  @Test
  fun formatClockDuration_formatsMmSsAndHhMmSs() {
    assertEquals("00:00", WtmpFormatters.formatClockDuration(0L))
    assertEquals("01:05", WtmpFormatters.formatClockDuration(65_000L))
    assertEquals("01:01:01", WtmpFormatters.formatClockDuration(3_661_000L))
  }

  @Test
  fun sanitizeFileName_removesTraversalAndUnsafeChars() {
    assertEquals("photo_test", WtmpFormatters.sanitizeFileName("../../photo test!!"))
    assertEquals("wtmp_item", WtmpFormatters.sanitizeFileName("   ...   "))
    assertFalse(WtmpFormatters.sanitizeFileName("../secret/file").contains("/"))
  }

  @Test
  fun formatDateTime_returnsNeverForZeroOrNegative() {
    assertEquals("Never", WtmpFormatters.formatDateTime(0L))
    assertEquals("Never", WtmpFormatters.formatDateTime(-10L))
  }

  @Test
  fun permissionKey_lookupMatchesRouteKey() {
    assertEquals(PermissionKey.USAGE_ACCESS, PermissionKey.fromRouteKey("usage_access"))
    assertEquals(PermissionKey.CAMERA, PermissionKey.fromRouteKey("camera"))
    assertNull(PermissionKey.fromRouteKey("unknown_key"))
  }

  @Test
  fun primaryRoutes_containsAllFiveTabs() {
    assertEquals(5, WtmpRoutes.PRIMARY_TAB_ROUTES.size)
    assertTrue(WtmpRoutes.HOME in WtmpRoutes.PRIMARY_TAB_ROUTES)
    assertTrue(WtmpRoutes.APPS in WtmpRoutes.PRIMARY_TAB_ROUTES)
    assertTrue(WtmpRoutes.ACTIVITY in WtmpRoutes.PRIMARY_TAB_ROUTES)
    assertTrue(WtmpRoutes.MEDIA in WtmpRoutes.PRIMARY_TAB_ROUTES)
    assertTrue(WtmpRoutes.SETTINGS in WtmpRoutes.PRIMARY_TAB_ROUTES)
  }
}
