package com.qiaeru.couplecards

import android.content.res.Configuration
import android.os.Bundle
import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.navigation.CouplecardsNavHost
import com.qiaeru.couplecards.ui.theme.CouplecardsTheme

// AppCompatActivity applies the stored per-app language on Android 8 to 12;
// Android 13+ uses the system per-app language setting.
class MainActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Bars for the system theme until the stored one is read (Auto is the
    // default); the nav host then picks them for the theme (see setSystemBars).
    val night = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    setSystemBars(light = night != Configuration.UI_MODE_NIGHT_YES)
    val container = (application as CouplecardsApplication).container
    setContent {
      // Scoped to the activity: one GameViewModel shared by every screen.
      val viewModel: GameViewModel = viewModel(factory = GameViewModel.Factory(container))
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      CouplecardsTheme(uiState.playerState.settings.theme) {
        CouplecardsNavHost(viewModel = viewModel, onSystemBars = ::setSystemBars)
      }
    }
  }

  // Not the auto style: it follows the system theme, not the app's, and would
  // draw dark icons over a dark screen when the phone is in light mode.
  private fun setSystemBars(light: Boolean) {
    val style = if (light) {
      SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    } else {
      SystemBarStyle.dark(Color.TRANSPARENT)
    }
    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
  }
}
