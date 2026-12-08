package com.qiaeru.couplecards.ui.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.qiaeru.couplecards.state.ThemeMode
import com.qiaeru.couplecards.ui.card.cssLinearGradient
import com.qiaeru.couplecards.ui.common.AppDialog
import com.qiaeru.couplecards.ui.theme.accent2
import com.qiaeru.couplecards.ui.theme.appColors
import com.qiaeru.couplecards.ui.theme.gold
import com.qiaeru.couplecards.ui.theme.pileText
import com.qiaeru.couplecards.ui.theme.primary
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.FALLBACK_LOCALE
import com.qiaeru.couplecards.deck.SUPPORTED_LOCALES
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.common.PillSwitch
import com.qiaeru.couplecards.ui.common.SmallButton
import com.qiaeru.couplecards.ui.common.SmallButtonStyle
import com.qiaeru.couplecards.ui.common.SurfaceBorder
import com.qiaeru.couplecards.ui.common.TabScreen
import com.qiaeru.couplecards.ui.common.TextColor
import com.qiaeru.couplecards.ui.common.TextMuted
import com.qiaeru.couplecards.ui.common.TextSoft
import com.qiaeru.couplecards.ui.common.rememberPressScale
import com.qiaeru.couplecards.ui.common.tileSurface
import com.qiaeru.couplecards.ui.theme.Inter

// License names are proper nouns, not translated wording, so they live in code.
private val LICENSES = listOf(
  "Couplecards: MIT License",
  "Fluent UI Emoji (Microsoft): MIT License",
  "Inter (The Inter Project Authors): SIL Open Font License 1.1",
  "Fraunces (The Fraunces Project Authors): SIL Open Font License 1.1",
  "AndroidX and Jetpack Compose (Google): Apache License 2.0",
  "Kotlin and kotlinx libraries (JetBrains): Apache License 2.0"
)

private const val SOURCE_CODE_URL = "https://github.com/qiaeru/couplecards-android"

@Composable
fun SettingsScreen(
  viewModel: GameViewModel,
  onBack: () -> Unit,
  onReplayTutorial: () -> Unit,
  onResetData: () -> Unit
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val settings = uiState.playerState.settings
  val context = LocalContext.current
  var showLanguageDialog by remember { mutableStateOf(false) }
  var showResetDialog by remember { mutableStateOf(false) }
  var showLicensesDialog by remember { mutableStateOf(false) }

  TabScreen(title = stringResource(R.string.settings_title), onBack = onBack) { contentPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(contentPadding)
        .verticalScroll(rememberScrollState())
        .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      LanguageRow(
        label = stringResource(R.string.settings_language),
        onOpenDialog = { showLanguageDialog = true }
      )
      ThemeRow(selected = settings.theme, onSelect = viewModel::setTheme)
      TutorialRow(onReplay = onReplayTutorial)
      ToggleRow(
        label = stringResource(R.string.settings_vibrations),
        enabled = settings.vibrations,
        onEnabledChange = viewModel::setVibrations
      )
      ToggleRow(
        label = stringResource(R.string.settings_sounds),
        enabled = settings.sounds,
        onEnabledChange = viewModel::setSounds
      )
      ResetRow(onOpenDialog = { showResetDialog = true })
      Text(
        text = stringResource(R.string.settings_about).uppercase(),
        modifier = Modifier
          .padding(start = 4.dp, top = 14.dp, bottom = 2.dp)
          .semantics { heading() },
        style = TextStyle(
          fontFamily = Inter,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          letterSpacing = 0.18.em,
          color = TextMuted
        )
      )
      InfoRow(
        title = stringResource(R.string.settings_sourceCode),
        iconRes = R.drawable.ic_github,
        onClick = { context.openSourceCode() }
      )
      InfoRow(
        title = stringResource(R.string.settings_licenses),
        onClick = { showLicensesDialog = true }
      )
      // Plain text, not a row: nothing happens on a tap.
      Text(
        text = stringResource(R.string.settings_version, context.appVersionName()),
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 18.dp),
        style = TextStyle(fontFamily = Inter, fontSize = 13.sp, color = TextMuted, textAlign = TextAlign.Center)
      )
    }
  }

  if (showLanguageDialog) {
    LanguageDialog(onDismiss = { showLanguageDialog = false })
  }
  if (showResetDialog) {
    ResetDialog(
      onDismiss = { showResetDialog = false },
      onConfirm = {
        showResetDialog = false
        onResetData()
      }
    )
  }
  if (showLicensesDialog) {
    LicensesDialog(onDismiss = { showLicensesDialog = false })
  }
}

@Composable
private fun LanguageRow(label: String, onOpenDialog: () -> Unit) {
  CardRow(onClick = onOpenDialog) {
    RowLabel(label)
    // Looks like the web's `.setting-select`; the list opens in a dialog.
    Row(
      modifier = Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(appColors.wash.copy(alpha = 0.08f))
        .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
        .padding(start = 12.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      val language = currentLanguage()
      Flag(language, width = 22.dp)
      Text(languageLabel(language), style = rowText())
      Text("▾", style = rowText().copy(color = TextSoft, fontSize = 12.sp))
    }
  }
}

@Composable
private fun LanguageDialog(onDismiss: () -> Unit) {
  val selected = currentLanguage()
  AppDialog(title = stringResource(R.string.settings_language), onDismiss = onDismiss) {
    Column(
      modifier = Modifier.selectableGroup(),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      for (code in SUPPORTED_LOCALES) {
        LanguageOption(code, code == selected) {
          // The activity recreates itself with the new locale.
          AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
          onDismiss()
        }
      }
    }
  }
}

@Composable
private fun LanguageOption(code: String, selected: Boolean, onClick: () -> Unit) {
  val shape = RoundedCornerShape(16.dp)
  val wash = appColors.wash
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 56.dp)
      .clip(shape)
      .background(if (selected) gold.copy(alpha = 0.10f) else wash.copy(alpha = 0.05f))
      .border(1.dp, if (selected) gold.copy(alpha = 0.45f) else SurfaceBorder, shape)
      .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
      .padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Flag(code)
    Text(
      text = languageLabel(code),
      modifier = Modifier.weight(1f),
      style = rowText().copy(fontWeight = FontWeight.Medium)
    )
    if (selected) {
      val check = if (appColors.isLight) GoldDeep else gold
      Canvas(Modifier.size(20.dp).clearAndSetSemantics {}) {
        val u = size.width / 24f
        val path = Path().apply {
          moveTo(5f * u, 12.5f * u)
          lineTo(10f * u, 17.5f * u)
          lineTo(19f * u, 7f * u)
        }
        drawPath(path, check, style = Stroke(2.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
      }
    }
  }
}

// The gold reads too faint on the light page: the check mark goes deeper.
private val GoldDeep = Color(0xFFB07A1E)

/** Dark, light or auto, as a segmented pill like the web's `.segmented`. */
@Composable
private fun ThemeRow(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
  CardRow(onClick = null) {
    RowLabel(stringResource(R.string.settings_theme))
    val wash = appColors.wash
    Row(
      modifier = Modifier
        .clip(CircleShape)
        .background(wash.copy(alpha = 0.08f))
        .border(1.dp, SurfaceBorder, CircleShape)
        .padding(3.dp)
        .selectableGroup(),
      horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      for ((mode, label) in listOf(
        ThemeMode.DARK to R.string.settings_theme_dark,
        ThemeMode.LIGHT to R.string.settings_theme_light,
        ThemeMode.SYSTEM to R.string.settings_theme_system
      )) {
        val on = mode == selected
        Text(
          text = stringResource(label),
          modifier = Modifier
            .clip(CircleShape)
            .then(
              if (on) {
                Modifier.drawBehind { drawRect(cssLinearGradient(135f, size, 0f to primary, 1f to accent2)) }
              } else {
                Modifier
              }
            )
            .selectable(selected = on, role = Role.RadioButton) { onSelect(mode) }
            .heightIn(min = 36.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
          style = TextStyle(
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = if (on) pileText else TextSoft
          )
        )
      }
    }
  }
}

@Composable
private fun ToggleRow(label: String, enabled: Boolean, onEnabledChange: (Boolean) -> Unit) {
  CardRow(
    onClick = null,
    modifier = Modifier.toggleable(
      value = enabled,
      onValueChange = onEnabledChange,
      role = Role.Switch
    )
  ) {
    RowLabel(label)
    PillSwitch(checked = enabled)
  }
}

@Composable
private fun TutorialRow(onReplay: () -> Unit) {
  CardRow(onClick = null) {
    RowLabel(stringResource(R.string.settings_tutorial))
    SmallButton(
      text = stringResource(R.string.settings_tutorial_action),
      style = SmallButtonStyle.DEFAULT,
      onClick = onReplay
    )
  }
}

@Composable
private fun ResetRow(onOpenDialog: () -> Unit) {
  CardRow(onClick = null) {
    RowLabel(stringResource(R.string.settings_resetData))
    SmallButton(
      text = stringResource(R.string.settings_resetData_action),
      style = SmallButtonStyle.DANGER_OUTLINE,
      onClick = onOpenDialog
    )
  }
}

@Composable
private fun InfoRow(title: String, @DrawableRes iconRes: Int? = null, onClick: (() -> Unit)? = null) {
  CardRow(onClick = onClick) {
    if (iconRes != null) {
      Icon(painterResource(iconRes), contentDescription = null, tint = TextColor, modifier = Modifier.size(22.dp))
    }
    RowLabel(title)
    if (onClick != null) {
      Text("›", modifier = Modifier.clearAndSetSemantics {}, style = rowText().copy(color = TextSoft, fontSize = 22.sp))
    }
  }
}

@Composable
private fun rowText() = TextStyle(fontFamily = Inter, fontSize = 16.sp, color = TextColor)

@Composable
private fun RowScope.RowLabel(text: String) {
  Text(text = text, modifier = Modifier.weight(1f), style = rowText().copy(fontWeight = FontWeight.Medium))
}

@Composable
private fun ResetDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
  AppDialog(
    title = stringResource(R.string.settings_resetData),
    onDismiss = onDismiss,
    actions = {
      SmallButton(stringResource(R.string.common_cancel), SmallButtonStyle.DEFAULT, onDismiss)
      SmallButton(stringResource(R.string.settings_resetData_action), SmallButtonStyle.DANGER_OUTLINE, onConfirm)
    }
  ) {
    Text(
      stringResource(R.string.settings_resetData_confirm),
      style = TextStyle(fontFamily = Inter, fontSize = 15.sp, lineHeight = 1.5.em, color = TextSoft, textAlign = TextAlign.Center)
    )
  }
}

@Composable
private fun LicensesDialog(onDismiss: () -> Unit) {
  AppDialog(
    title = stringResource(R.string.settings_licenses),
    onDismiss = onDismiss,
    actions = { SmallButton(stringResource(R.string.common_confirm), SmallButtonStyle.PRIMARY, onDismiss) }
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      for (license in LICENSES) {
        val (name, terms) = license.split(": ", limit = 2)
        Column {
          Text(name, style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextColor))
          Text(terms, style = TextStyle(fontFamily = Inter, fontSize = 13.sp, color = TextMuted))
        }
      }
    }
  }
}

/** A settings row with the parchment finish of the web's `.setting-row`. */
@Composable
private fun CardRow(
  onClick: (() -> Unit)?,
  modifier: Modifier = Modifier,
  content: @Composable RowScope.() -> Unit
) {
  val interaction = remember { MutableInteractionSource() }
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .scale(if (onClick != null) rememberPressScale(interaction) else 1f)
      .tileSurface()
      .then(modifier)
      .then(
        if (onClick != null) {
          Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
        } else {
          Modifier
        }
      )
      .heightIn(min = 58.dp)
      .padding(horizontal = 18.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    content = content
  )
}

@Composable
private fun languageLabel(code: String): String = stringResource(
  when (code) {
    "fr" -> R.string.settings_language_fr
    "de" -> R.string.settings_language_de
    "it" -> R.string.settings_language_it
    "es" -> R.string.settings_language_es
    else -> R.string.settings_language_en
  }
)

// The effective language: the app choice when one is stored, otherwise the
// system language if the app ships it, otherwise English.
@Composable
private fun currentLanguage(): String {
  val appLocales = AppCompatDelegate.getApplicationLocales()
  val configured = if (appLocales.isEmpty) {
    val locales = LocalConfiguration.current.locales
    if (locales.size() > 0) locales[0].language else ""
  } else {
    appLocales[0]?.language ?: ""
  }
  return if (configured in SUPPORTED_LOCALES) configured else FALLBACK_LOCALE
}

// The deprecated overload works on every API level and keeps the code short.
private fun Context.appVersionName(): String {
  @Suppress("DEPRECATION")
  val info = packageManager.getPackageInfo(packageName, 0)
  return info.versionName.orEmpty()
}

// The browser loads the page: the app itself has no INTERNET permission.
private fun Context.openSourceCode() {
  val intent = Intent(Intent.ACTION_VIEW, SOURCE_CODE_URL.toUri())
  try {
    startActivity(intent)
  } catch (_: ActivityNotFoundException) {
  }
}
