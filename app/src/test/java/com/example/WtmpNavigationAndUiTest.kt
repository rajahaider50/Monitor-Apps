package com.example

import android.app.AppOpsManager
import android.content.Context
import android.os.Process
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.WtmpDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WtmpNavigationAndUiTest {

  private val denyUsageAccessRule = object : ExternalResource() {
    override fun before() {
      val context = ApplicationProvider.getApplicationContext<Context>()
      runBlocking {
        (context.applicationContext as WtmpApplication).container.preferencesDataStore.clearAll()
      }
      val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
      shadowOf(appOps).setMode(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        context.packageName,
        AppOpsManager.MODE_IGNORED,
      )
    }

    override fun after() {
      val context = ApplicationProvider.getApplicationContext<Context>()
      runBlocking {
        (context.applicationContext as WtmpApplication).container.preferencesDataStore.clearAll()
      }
      WtmpDatabase.resetForTesting()
    }
  }

  private val composeTestRule = createAndroidComposeRule<MainActivity>()

  @get:Rule
  val ruleChain: RuleChain = RuleChain.outerRule(denyUsageAccessRule).around(composeTestRule)

  @Test
  fun onboardingFlow_navigatesToHomeAndPrimaryTabsWork() {
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("onboarding_get_started_button")
        .fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNodeWithTag("onboarding_get_started_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Stored on this device").assertIsDisplayed()

    composeTestRule.onNodeWithTag("onboarding_privacy_continue_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Optional capabilities").assertIsDisplayed()

    composeTestRule.onNodeWithTag("onboarding_capabilities_skip_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()

    // Home dashboard & all 5 tabs
    composeTestRule.onNodeWithText("Device overview").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_apps").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("apps_search_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("apps_filter_chip_all").assertIsDisplayed()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("apps_list").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("apps_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("apps_filter_sheet_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Filter and sort apps").assertIsDisplayed()
    composeTestRule.onNodeWithTag("apps_sort_option_name_asc").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_tab_activity").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Usage access is not enabled").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_media").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("No saved media yet").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_settings").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_appearance").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("appearance_option_light").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("top_bar_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Light").assertIsDisplayed()
  }
}
