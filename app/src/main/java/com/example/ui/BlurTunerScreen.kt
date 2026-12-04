package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BlurMode
import com.example.data.BlurPreset
import com.example.data.BlurSettings
import com.example.data.DeviceDiagnostics
import com.example.ui.components.LiveBlurPreviewCard
import com.example.ui.theme.StatusActiveGreen
import com.example.ui.theme.StatusWarningAmber
import kotlin.math.roundToInt

@Composable
fun BlurTunerScreen(
  uiState: BlurTunerUiState,
  presets: List<BlurPreset>,
  onEnabledChange: (Boolean) -> Unit,
  onBlurRadiusChange: (Int) -> Unit,
  onStepBlurRadius: (Int) -> Unit,
  onSaturationChange: (Int) -> Unit,
  onStepSaturation: (Int) -> Unit,
  onBlurModeChange: (BlurMode) -> Unit,
  onSelectPreset: (BlurPreset) -> Unit,
  onResetDefaults: () -> Unit,
  onToggleHooksExpanded: () -> Unit,
  onRestartLauncher: () -> Unit,
  onDismissRestartEvent: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(uiState.restartEvent) {
    when (val event = uiState.restartEvent) {
      RestartEvent.Success -> {
        snackbarHostState.showSnackbar(context.getString(R.string.restart_success))
        onDismissRestartEvent()
      }
      is RestartEvent.Failure -> {
        snackbarHostState.showSnackbar(context.getString(R.string.restart_failed, event.reason))
        onDismissRestartEvent()
      }
      null -> Unit
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                  MaterialTheme.colorScheme.background,
                  MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f),
                )
            )
          )
          .padding(innerPadding)
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 700.dp

        if (isWideLayout) {
          Row(
            modifier =
              Modifier.fillMaxSize()
                .widthIn(max = 1120.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
          ) {
            Column(
              modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              HeaderSection(isWorldReadableActive = uiState.settings.isWorldReadableActive)
              LiveBlurPreviewCard(
                enabled = uiState.settings.enabled,
                blurRadius = uiState.settings.blurRadius,
                saturation = uiState.settings.saturation,
              )
              HooksAndDiagnosticsCard(
                expanded = uiState.hooksExpanded,
                diagnostics = uiState.diagnostics,
                onToggle = onToggleHooksExpanded,
              )
            }

            Column(
              modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              OverrideSwitchCard(
                enabled = uiState.settings.enabled,
                onEnabledChange = onEnabledChange,
              )
              PresetsStrip(
                presets = presets,
                settings = uiState.settings,
                onSelectPreset = onSelectPreset,
              )
              TuningSlidersCard(
                settings = uiState.settings,
                onBlurRadiusChange = onBlurRadiusChange,
                onStepBlurRadius = onStepBlurRadius,
                onSaturationChange = onSaturationChange,
                onStepSaturation = onStepSaturation,
              )
              BlurModeSelectorCard(
                selectedMode = uiState.settings.blurMode,
                enabled = uiState.settings.enabled,
                showNoSfHint = uiState.diagnostics.sfBackgroundBlurSupported == false,
                onModeSelected = onBlurModeChange,
              )
              ActionButtonsRow(
                isRestarting = uiState.isRestarting,
                onResetDefaults = onResetDefaults,
                onRestartLauncher = onRestartLauncher,
              )
            }
          }
        } else {
          Column(
            modifier =
              Modifier.fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            HeaderSection(isWorldReadableActive = uiState.settings.isWorldReadableActive)
            LiveBlurPreviewCard(
              enabled = uiState.settings.enabled,
              blurRadius = uiState.settings.blurRadius,
              saturation = uiState.settings.saturation,
            )
            OverrideSwitchCard(
              enabled = uiState.settings.enabled,
              onEnabledChange = onEnabledChange,
            )
            PresetsStrip(
              presets = presets,
              settings = uiState.settings,
              onSelectPreset = onSelectPreset,
            )
            TuningSlidersCard(
              settings = uiState.settings,
              onBlurRadiusChange = onBlurRadiusChange,
              onStepBlurRadius = onStepBlurRadius,
              onSaturationChange = onSaturationChange,
              onStepSaturation = onStepSaturation,
            )
            BlurModeSelectorCard(
              selectedMode = uiState.settings.blurMode,
              enabled = uiState.settings.enabled,
              showNoSfHint = uiState.diagnostics.sfBackgroundBlurSupported == false,
              onModeSelected = onBlurModeChange,
            )
            HooksAndDiagnosticsCard(
              expanded = uiState.hooksExpanded,
              diagnostics = uiState.diagnostics,
              onToggle = onToggleHooksExpanded,
            )
            ActionButtonsRow(
              isRestarting = uiState.isRestarting,
              onResetDefaults = onResetDefaults,
              onRestartLauncher = onRestartLauncher,
            )
            Spacer(modifier = Modifier.height(8.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun HeaderSection(isWorldReadableActive: Boolean) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Layers,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(26.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = stringResource(R.string.app_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    val statusColor = if (isWorldReadableActive) StatusActiveGreen else StatusWarningAmber
    Surface(
      modifier = Modifier.fillMaxWidth().testTag("lsposed_status_banner"),
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, statusColor.copy(alpha = 0.38f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector =
            if (isWorldReadableActive) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
          contentDescription = null,
          tint = statusColor,
          modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text =
              stringResource(
                if (isWorldReadableActive) R.string.status_lsposed_ready
                else R.string.status_lsposed_private
              ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              stringResource(
                if (isWorldReadableActive) R.string.target_package_label
                else R.string.status_lsposed_private_hint
              ),
            style =
              if (isWorldReadableActive) MaterialTheme.typography.labelSmall
              else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun OverrideSwitchCard(
  enabled: Boolean,
  onEnabledChange: (Boolean) -> Unit,
) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable { onEnabledChange(!enabled) }
        .testTag("override_switch_card"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = stringResource(R.string.enable_override_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.enable_override_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Switch(
        checked = enabled,
        onCheckedChange = onEnabledChange,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("enable_override_switch"),
      )
    }
  }
}

@Composable
private fun PresetsStrip(
  presets: List<BlurPreset>,
  settings: BlurSettings,
  onSelectPreset: (BlurPreset) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.AutoAwesome,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = stringResource(R.string.presets_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(end = 4.dp),
    ) {
      items(presets, key = { it.id }) { preset ->
        val isSelected =
          settings.enabled &&
            settings.blurRadius == preset.blurRadius &&
            settings.saturation == preset.saturation
        FilterChip(
          selected = isSelected,
          onClick = { onSelectPreset(preset) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("preset_${preset.id}"),
          label = {
            Text(
              text = stringResource(preset.labelResId),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        )
      }
    }
  }
}

@Composable
private fun TuningSlidersCard(
  settings: BlurSettings,
  onBlurRadiusChange: (Int) -> Unit,
  onStepBlurRadius: (Int) -> Unit,
  onSaturationChange: (Int) -> Unit,
  onStepSaturation: (Int) -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      ParameterSliderControl(
        title = stringResource(R.string.blur_radius_label),
        valueText = "${settings.blurRadius}px",
        icon = Icons.Outlined.BlurOn,
        value = settings.blurRadius.toFloat(),
        valueRange = BlurSettings.MIN_RADIUS.toFloat()..BlurSettings.MAX_RADIUS.toFloat(),
        steps = (BlurSettings.MAX_RADIUS - BlurSettings.MIN_RADIUS) / BlurSettings.RADIUS_STEP - 1,
        enabled = settings.enabled,
        sliderTag = "blur_radius_slider",
        decreaseDescription = stringResource(R.string.cd_decrease_radius),
        increaseDescription = stringResource(R.string.cd_increase_radius),
        decreaseTag = "decrease_radius_button",
        increaseTag = "increase_radius_button",
        onValueChange = { onBlurRadiusChange(it.roundToInt()) },
        onDecrease = { onStepBlurRadius(-BlurSettings.RADIUS_STEP) },
        onIncrease = { onStepBlurRadius(BlurSettings.RADIUS_STEP) },
        canDecrease = settings.blurRadius > BlurSettings.MIN_RADIUS,
        canIncrease = settings.blurRadius < BlurSettings.MAX_RADIUS,
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      ParameterSliderControl(
        title = stringResource(R.string.saturation_label),
        valueText = "${settings.saturation}%",
        icon = Icons.Outlined.Palette,
        value = settings.saturation.toFloat(),
        valueRange =
          BlurSettings.MIN_SATURATION.toFloat()..BlurSettings.MAX_SATURATION.toFloat(),
        steps =
          (BlurSettings.MAX_SATURATION - BlurSettings.MIN_SATURATION) /
            BlurSettings.SATURATION_STEP - 1,
        enabled = settings.enabled,
        sliderTag = "saturation_slider",
        decreaseDescription = stringResource(R.string.cd_decrease_saturation),
        increaseDescription = stringResource(R.string.cd_increase_saturation),
        decreaseTag = "decrease_saturation_button",
        increaseTag = "increase_saturation_button",
        onValueChange = { onSaturationChange(it.roundToInt()) },
        onDecrease = { onStepSaturation(-BlurSettings.SATURATION_STEP) },
        onIncrease = { onStepSaturation(BlurSettings.SATURATION_STEP) },
        canDecrease = settings.saturation > BlurSettings.MIN_SATURATION,
        canIncrease = settings.saturation < BlurSettings.MAX_SATURATION,
      )
    }
  }
}

@Composable
private fun BlurModeSelectorCard(
  selectedMode: BlurMode,
  enabled: Boolean,
  showNoSfHint: Boolean,
  onModeSelected: (BlurMode) -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Tune,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = stringResource(R.string.blur_mode_label),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(BlurMode.entries, key = { it.name }) { mode ->
          FilterChip(
            selected = selectedMode == mode,
            enabled = enabled,
            onClick = { onModeSelected(mode) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("blur_mode_${mode.name}"),
            label = { Text(text = stringResource(mode.labelResId)) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
              ),
          )
        }
      }

      if (showNoSfHint) {
        Text(
          text = stringResource(R.string.blur_mode_hint_no_sf),
          style = MaterialTheme.typography.bodyMedium,
          color = StatusWarningAmber,
        )
      }
    }
  }
}

@Composable
private fun ParameterSliderControl(
  title: String,
  valueText: String,
  icon: ImageVector,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  steps: Int,
  enabled: Boolean,
  sliderTag: String,
  decreaseDescription: String,
  increaseDescription: String,
  decreaseTag: String,
  increaseTag: String,
  onValueChange: (Float) -> Unit,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  canDecrease: Boolean,
  canIncrease: Boolean,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint =
            if (enabled) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color =
            if (enabled) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Surface(
        shape = CircleShape,
        color =
          if (enabled) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceVariant,
      ) {
        Text(
          text = valueText,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color =
            if (enabled) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      IconButton(
        onClick = onDecrease,
        enabled = enabled && canDecrease,
        modifier = Modifier.minimumInteractiveComponentSize().testTag(decreaseTag),
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
          ),
      ) {
        Icon(imageVector = Icons.Rounded.Remove, contentDescription = decreaseDescription)
      }

      Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        modifier = Modifier.weight(1f).testTag(sliderTag),
        colors =
          SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
          ),
      )

      IconButton(
        onClick = onIncrease,
        enabled = enabled && canIncrease,
        modifier = Modifier.minimumInteractiveComponentSize().testTag(increaseTag),
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
          ),
      ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = increaseDescription)
      }
    }
  }
}

@Composable
private fun HooksAndDiagnosticsCard(
  expanded: Boolean,
  diagnostics: DeviceDiagnostics,
  onToggle: () -> Unit,
) {
  val hookItems =
    listOf(
      "ActivityManager & Process.getTotalMemory" to "Spoofs 8 GB / non-low-RAM",
      "SemFloatingFeature & AnimationType" to "BLUR = true, HighEnd",
      "Rune / LauncherFeature & Settings" to "Bypasses One UI 5/6/7 gates",
      "SemBlurInfo.Builder & ColorCurve" to "Overrides mode, radius, saturation",
    )

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onToggle)
        .testTag("hooks_info_card"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.diagnostics_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(
        visible = expanded,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        Column(
          modifier = Modifier.padding(top = 12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          DiagnosticRow(
            label = stringResource(R.string.diag_ram_label),
            value =
              "${diagnostics.totalRamGb} (lowRam=${diagnostics.isLowRamDevice})",
          )
          DiagnosticRow(
            label = stringResource(R.string.diag_sf_blur_label),
            value =
              when (diagnostics.sfBackgroundBlurSupported) {
                true -> "Supported (1)"
                false -> "Disabled (0)"
                null -> "Unset"
              },
          )
          DiagnosticRow(
            label = stringResource(R.string.diag_cross_window_label),
            value =
              when (diagnostics.crossWindowBlurEnabled) {
                true -> "Enabled"
                false -> "Disabled"
                null -> "N/A"
              },
          )
          DiagnosticRow(
            label = stringResource(R.string.diag_launcher_label),
            value = diagnostics.launcherVersion ?: stringResource(R.string.diag_not_installed),
          )

          HorizontalDivider(
            modifier = Modifier.padding(vertical = 4.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
          )

          Text(
            text = stringResource(R.string.hooks_section_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )

          hookItems.forEach { (method, effect) ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = method,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = effect,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun ActionButtonsRow(
  isRestarting: Boolean,
  onResetDefaults: () -> Unit,
  onRestartLauncher: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    OutlinedButton(
      onClick = onResetDefaults,
      modifier = Modifier.height(52.dp).testTag("reset_defaults_button"),
      shape = MaterialTheme.shapes.medium,
    ) {
      Icon(
        imageVector = Icons.Outlined.Refresh,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(text = stringResource(R.string.reset_defaults))
    }

    Button(
      onClick = onRestartLauncher,
      enabled = !isRestarting,
      modifier = Modifier.weight(1f).height(52.dp).testTag("restart_launcher_button"),
      shape = MaterialTheme.shapes.medium,
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
      if (isRestarting) {
        CircularProgressIndicator(
          modifier = Modifier.size(18.dp),
          strokeWidth = 2.dp,
          color = MaterialTheme.colorScheme.onPrimary,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = stringResource(R.string.restarting_launcher_button))
      } else {
        Icon(
          imageVector = Icons.Outlined.RestartAlt,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.restart_launcher_button),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
