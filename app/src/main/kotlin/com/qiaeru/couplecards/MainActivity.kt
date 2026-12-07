package com.qiaeru.couplecards

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.navigation.CouplecardsNavHost
import com.qiaeru.couplecards.ui.theme.CouplecardsTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // The app is dark only: the auto style follows the system theme and would
    // draw dark icons over the dark background when the phone is in light mode.
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
    )
    val container = (application as CouplecardsApplication).container
    setContent {
      CouplecardsTheme {
        // Scoped to the activity: one GameViewModel shared by every screen.
        val viewModel: GameViewModel = viewModel(factory = GameViewModel.Factory(container))
        CouplecardsNavHost(viewModel = viewModel)
      }
    }
  }
}