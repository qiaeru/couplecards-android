package com.qiaeru.couplecards.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.UndoEvent
import com.qiaeru.couplecards.ui.draw.DrawScreen
import com.qiaeru.couplecards.ui.home.HomeScreen
import com.qiaeru.couplecards.ui.theme.backgroundBottom
import com.qiaeru.couplecards.ui.theme.backgroundTop
import kotlinx.coroutines.launch

@Composable
fun CouplecardsNavHost(viewModel: GameViewModel) {
  val backStack = rememberNavBackStack(Home)
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  // Resolved at composition time so the snackbars never read stale strings.
  val returnedMessage = stringResource(R.string.draw_toast_returned)
  val bannedMessage = stringResource(R.string.draw_toast_banned)
  val undoActionLabel = stringResource(R.string.common_undo)
  val emptyPileMessage = stringResource(R.string.draw_toast_empty)

  // Collected here rather than in the Draw screen so the snackbar outlives it.
  LaunchedEffect(viewModel, returnedMessage, bannedMessage, undoActionLabel) {
    viewModel.undoEvents.collect { event ->
      val message = when (event) {
        is UndoEvent.Returned -> returnedMessage
        is UndoEvent.Banned -> bannedMessage
      }
      val result = snackbarHostState.showSnackbar(
        message = message,
        actionLabel = undoActionLabel
      )
      if (result == SnackbarResult.ActionPerformed) {
        viewModel.undo(event)
      }
    }
  }

  fun switchTab(key: NavKey) {
    backStack.clear()
    backStack.add(Home)
    backStack.add(key)
  }

  fun popToHome() {
    while (backStack.lastOrNull() != null && backStack.last() != Home) {
      backStack.removeLastOrNull()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(backgroundTop, backgroundBottom)))
  ) {
    Scaffold(
      containerColor = Color.Transparent,
      contentColor = MaterialTheme.colorScheme.onSurface,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (backStack.lastOrNull() !is Draw) {
          val current = backStack.lastOrNull()
          NavigationBar {
            NavigationBarItem(
              selected = current is Rules,
              onClick = { switchTab(Rules) },
              icon = { Icon(painterResource(R.drawable.ic_nav_rules), null) },
              label = { Text(stringResource(R.string.rules_title)) }
            )
            NavigationBarItem(
              selected = current is Collection,
              onClick = { switchTab(Collection()) },
              icon = { Icon(painterResource(R.drawable.ic_nav_collection), null) },
              label = { Text(stringResource(R.string.collection_title)) }
            )
            NavigationBarItem(
              selected = current is History,
              onClick = { switchTab(History) },
              icon = { Icon(painterResource(R.drawable.ic_nav_history), null) },
              label = { Text(stringResource(R.string.history_title)) }
            )
            NavigationBarItem(
              selected = current is Settings,
              onClick = { switchTab(Settings) },
              icon = { Icon(painterResource(R.drawable.ic_nav_settings), null) },
              label = { Text(stringResource(R.string.settings_title)) }
            )
          }
        }
      }
    ) { innerPadding ->
      NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = Modifier.padding(innerPadding),
        entryProvider = entryProvider {
          entry<Home> {
            HomeScreen(
              viewModel = viewModel,
              onOpenDraw = { pile -> backStack.add(Draw(pile)) },
              onOpenBannedCollection = { backStack.add(Collection(filter = "banned")) },
              onEmptyPile = {
                scope.launch {
                  snackbarHostState.showSnackbar(emptyPileMessage)
                }
              }
            )
          }
          entry<Draw> { key ->
            DrawScreen(
              pile = key.pile,
              viewModel = viewModel,
              onExit = { backStack.removeLastOrNull() }
            )
          }
          entry<Rules> {
            PlaceholderScreen(
              title = stringResource(R.string.rules_title),
              onBack = { popToHome() }
            )
          }
          entry<Collection> { _ ->
            // The filter argument is unused until the Collection screen lands.
            PlaceholderScreen(
              title = stringResource(R.string.collection_title),
              onBack = { popToHome() }
            )
          }
          entry<History> {
            PlaceholderScreen(
              title = stringResource(R.string.history_title),
              onBack = { popToHome() }
            )
          }
          entry<Settings> {
            PlaceholderScreen(
              title = stringResource(R.string.settings_title),
              onBack = { popToHome() }
            )
          }
        }
      )
    }
  }
}

@Composable
private fun PlaceholderScreen(title: String, onBack: () -> Unit) {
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
    Box(Modifier.fillMaxSize().padding(contentPadding))
  }
}