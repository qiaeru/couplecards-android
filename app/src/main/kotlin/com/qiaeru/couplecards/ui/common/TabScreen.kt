package com.qiaeru.couplecards.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.qiaeru.couplecards.R

@Composable
internal fun TabScreen(
  title: String,
  onBack: () -> Unit,
  content: @Composable (PaddingValues) -> Unit
) {
  // The app Scaffold already pads for the system bars: a second inset here
  // would double the space above the top bar.
  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets(0),
    topBar = {
      TopAppBar(
        windowInsets = WindowInsets(0),
        title = { Text(title) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              painter = painterResource(R.drawable.ic_back),
              contentDescription = stringResource(R.string.common_back)
            )
          }
        }
      )
    }
  ) { contentPadding ->
    Box(Modifier.fillMaxSize()) {
      content(contentPadding)
    }
  }
}
