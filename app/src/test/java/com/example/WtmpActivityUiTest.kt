package com.example

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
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
import org.robolectric.shadows.ShadowUsageStatsManager
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WtmpActivityUiTest {

  private val grantUsageAccessAndSeedOsRule = object : ExternalResource() {
    override fun before() {
      val context = ApplicationProvider.getApplicationContext<Context>()
      runBlocking {
        (context.applicationContext as WtmpApplication).container.preferencesDataStore.clearAll()
      }
      val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
      val usageManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

      shadowOf(appOps).setMode(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        context.packageName,
        AppOpsManager.MODE_ALLOWED,
      )

      val now = System.currentTimeMillis()
      val sample = ShadowUsageStatsManager.UsageStatsBuilder.newBuilder()
        .setPackageName("com.os.testapp")
        .setFirstTimeStamp(now - TimeUnit.MINUTES.toMillis(20))
        .setLastTimeStamp(now)
        .setLastTimeUsed(now - TimeUnit.SECONDS.toMillis(10))
        .setTotalTimeInForeground(TimeUnit.MINUTES.toMillis(12))
        .build()
      shadowOf(usageManager).addUsageStats(UsageStatsManager.INTERVAL_DAILY, sample)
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
  val ruleChain: RuleChain = RuleChain.outerRule(grantUsageAccessAndSeedOsRule).around(composeTestRule)

  @Test
  fun activityTab_displaysRealOsUsageReportAndListToggle() {
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("onboarding_get_started_button")
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("onboarding_get_started_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_privacy_continue_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("onboarding_capabilities_skip_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_tab_activity").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("activity_summary_card").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("activity_summary_card").assertIsDisplayed()
    composeTestRule.onNode(
      androidx.compose.ui.test.hasText("12m") and
        androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("activity_summary_card")),
    ).assertIsDisplayed()
    composeTestRule.onNodeWithTag("activity_usage_bar_chart").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("activity_chart_toggle_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Chart").assertIsDisplayed()
    composeTestRule.onNodeWithTag("usage_item_com.os.testapp").performScrollTo().assertIsDisplayed()
  }
}
