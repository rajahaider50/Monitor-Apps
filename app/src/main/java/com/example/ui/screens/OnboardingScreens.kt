package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.permissions.PermissionKey
import com.example.core.permissions.PermissionStatus
import com.example.ui.components.WtmpIcons
import com.example.ui.components.WtmpPermissionCard
import com.example.ui.components.WtmpPrimaryButton
import com.example.ui.components.WtmpSecondaryButton
import com.example.ui.components.WtmpStatusTone
import com.example.ui.components.WtmpTopAppBar
import com.example.ui.theme.WtmpSpacing

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
    ) {
      Image(
        painter = painterResource(id = R.drawable.ic_wtmp_mark),
        contentDescription = stringResource(R.string.cd_wtmp_logo),
        modifier = Modifier.size(80.dp),
      )
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = stringResource(R.string.app_descriptor),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(WtmpSpacing.md))
      CircularProgressIndicator(
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(28.dp),
        strokeWidth = 2.5.dp,
      )
    }
  }
}

@Composable
fun OnboardingWelcomeScreen(
  onGetStarted: () -> Unit,
  onOpenPrivacyPolicy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 560.dp)
        .padding(WtmpSpacing.xl),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Spacer(modifier = Modifier.height(WtmpSpacing.xl))
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
        Image(
          painter = painterResource(id = R.drawable.ic_wtmp_mark),
          contentDescription = stringResource(R.string.cd_wtmp_logo),
          modifier = Modifier.size(84.dp),
        )
        Text(
          text = "Understand your device activity.",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Review app usage, manage your permissions, and save captures you choose to create — all locally on this device.",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
      ) {
        WtmpPrimaryButton(
          text = "Get started",
          onClick = onGetStarted,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("onboarding_get_started_button"),
        )
        TextButton(
          onClick = onOpenPrivacyPolicy,
          modifier = Modifier.testTag("onboarding_privacy_link"),
        ) {
          Text(text = "Privacy & data")
        }
      }
    }
  }
}

@Composable
fun OnboardingPrivacyScreen(
  onContinue: () -> Unit,
  onBack: () -> Unit,
  onOpenPrivacyPolicy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(
      title = "Your privacy",
      onNavigateBack = onBack,
    )
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp)
          .verticalScroll(rememberScrollState())
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
        Text(
          text = "Built on transparency and local control.",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        PromiseCard(
          icon = WtmpIcons.Storage,
          title = "Stored on this device",
          description = "App data, usage summaries, and saved captures stay in local app storage. There is no cloud backend or account.",
        )
        PromiseCard(
          icon = WtmpIcons.VerifiedUser,
          title = "You control capture",
          description = "Screen capture and camera open only when you explicitly start them, with Android system prompts and indicators visible.",
        )
        PromiseCard(
          icon = WtmpIcons.Delete,
          title = "Review and delete",
          description = "Inspect permissions, export files manually, and permanently delete history or media whenever you choose.",
        )
        TextButton(
          onClick = onOpenPrivacyPolicy,
          modifier = Modifier.testTag("onboarding_full_policy_link"),
        ) {
          Text(text = "Read full privacy policy")
        }
        Spacer(modifier = Modifier.weight(1f))
        WtmpPrimaryButton(
          text = stringResource(R.string.action_continue),
          onClick = onContinue,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("onboarding_privacy_continue_button"),
        )
      }
    }
  }
}

@Composable
fun OnboardingCapabilitiesScreen(
  permissions: Map<PermissionKey, PermissionStatus>,
  onContinue: () -> Unit,
  onSetUpLater: () -> Unit,
  onOpenPermissionDetail: (PermissionKey) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(
      title = "Optional capabilities",
      onNavigateBack = onBack,
    )
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp)
          .verticalScroll(rememberScrollState())
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
      ) {
        Text(
          text = "Nothing is requested automatically. Enable only what you need later from its feature screen.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PermissionKey.entries.forEach { key ->
          val status = permissions[key] ?: PermissionStatus.UNKNOWN
          WtmpPermissionCard(
            title = key.title,
            description = key.summary,
            statusLabel = status.label,
            statusTone = status.toTone(),
            icon = key.toIcon(),
            onCardClick = { onOpenPermissionDetail(key) },
          )
        }
        Spacer(modifier = Modifier.height(WtmpSpacing.sm))
        WtmpPrimaryButton(
          text = stringResource(R.string.action_continue),
          onClick = onContinue,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("onboarding_capabilities_continue_button"),
        )
        WtmpSecondaryButton(
          text = "Set up later",
          onClick = onSetUpLater,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("onboarding_capabilities_skip_button"),
        )
      }
    }
  }
}

@Composable
private fun PromiseCard(
  icon: ImageVector,
  title: String,
  description: String,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(WtmpSpacing.md),
      horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
      verticalAlignment = Alignment.Top,
    ) {
      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

fun PermissionStatus.toTone(): WtmpStatusTone = when (this) {
  PermissionStatus.GRANTED -> WtmpStatusTone.SUCCESS
  PermissionStatus.NOT_GRANTED -> WtmpStatusTone.WARNING
  PermissionStatus.LIMITED -> WtmpStatusTone.WARNING
  PermissionStatus.NOT_REQUIRED -> WtmpStatusTone.NEUTRAL
  PermissionStatus.UNAVAILABLE -> WtmpStatusTone.ERROR
  PermissionStatus.UNKNOWN -> WtmpStatusTone.NEUTRAL
}

fun PermissionKey.toIcon(): ImageVector = when (this) {
  PermissionKey.USAGE_ACCESS -> WtmpIcons.Activity
  PermissionKey.CAMERA -> WtmpIcons.Camera
  PermissionKey.NOTIFICATIONS -> WtmpIcons.Notifications
  PermissionKey.SCREEN_CAPTURE -> WtmpIcons.ScreenCapture
}
