package com.qiaeru.couplecards.ui.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.common.TabScreen

private val SUPPORTED_LANGUAGES = listOf("fr", "en", "de", "it", "es")

// License names are proper nouns, not translated wording, so they live in code.
private val LICENSES = listOf(
  "Couplecards: MIT License",
  "Fluent UI Emoji (Microsoft): MIT License",
  "Inter (The Inter Project Authors): SIL Open Font License 1.1",
  "Fraunces (The Fraunces Project Authors): SIL Open Font License 1.1",
  "AndroidX and Jetpack Compose (Google): Apache License 2.0",
  "Kotlin and kotlinx libraries (JetBrains): Apache License 2.0"
)

private val SOURCE_CODE_URL = "https://github.com/qiaeru/couplecards-android"

@Composable
fun SettingsScreen(
  viewModel: GameViewModel,
  onBack: () -> Unit,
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
        .padding(16.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      LanguageRow(
        label = stringResource(R.string.settings_language),
        onOpenDialog = { showLanguageDialog = true }
      )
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
        text = stringResource(R.string.settings_about),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp)
      )
      InfoRow(title = stringResource(R.string.settings_version, context.appVersionName()))
      InfoRow(
        title = stringResource(R.string.settings_sourceCode),
        onClick = { context.openSourceCode() }
      )
      InfoRow(
        title = stringResource(R.string.settings_licenses),
        onClick = { showLicensesDialog = true }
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
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = label,
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 16.sp
      )
      Text(
        text = languageLabel(currentLanguage()),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 14.sp
      )
    }
  }
}

@Composable
private fun LanguageDialog(onDismiss: () -> Unit) {
  val selected = currentLanguage()
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.settings_language)) },
    text = {
      Column {
        for (code in SUPPORTED_LANGUAGES) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                // The activity recreates itself with the new locale.
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
                onDismiss()
              },
            verticalAlignment = Alignment.CenterVertically
          ) {
            RadioButton(selected = code == selected, onClick = null)
            Text(languageLabel(code))
          }
        }
      }
    },
    // The choice applies at once, so the dialog needs no action button.
    confirmButton = {}
  )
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
    Text(
      text = label,
      color = MaterialTheme.colorScheme.onSurface,
      fontSize = 16.sp,
      modifier = Modifier.weight(1f)
    )
    Switch(checked = enabled, onCheckedChange = null)
  }
}

@Composable
private fun ResetRow(onOpenDialog: () -> Unit) {
  CardRow(onClick = null) {
    Text(
      text = stringResource(R.string.settings_resetData),
      color = MaterialTheme.colorScheme.onSurface,
      fontSize = 16.sp,
      modifier = Modifier.weight(1f)
    )
    Button(
      onClick = onOpenDialog,
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.error
      )
    ) {
      Text(stringResource(R.string.settings_resetData_action))
    }
  }
}

@Composable
private fun InfoRow(title: String, onClick: (() -> Unit)? = null) {
  CardRow(onClick = onClick) {
    Text(
      text = title,
      color = MaterialTheme.colorScheme.onSurface,
      fontSize = 16.sp,
      modifier = Modifier.weight(1f)
    )
  }
}

@Composable
private fun ResetDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.settings_resetData)) },
    text = { Text(stringResource(R.string.settings_resetData_confirm)) },
    confirmButton = {
      TextButton(onClick = onConfirm) {
        Text(
          stringResource(R.string.settings_resetData_action),
          color = MaterialTheme.colorScheme.error
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.common_cancel))
      }
    }
  )
}

@Composable
private fun LicensesDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.settings_licenses)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (license in LICENSES) {
          Text(license)
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.common_confirm))
      }
    }
  )
}

@Composable
private fun CardRow(
  onClick: (() -> Unit)?,
  modifier: Modifier = Modifier,
  content: @Composable RowScope.() -> Unit
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(MaterialTheme.colorScheme.surface)
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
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
  return if (configured in SUPPORTED_LANGUAGES) configured else "en"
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
