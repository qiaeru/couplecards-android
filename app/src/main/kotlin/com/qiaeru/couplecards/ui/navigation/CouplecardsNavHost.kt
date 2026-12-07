package com.qiaeru.couplecards.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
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
import com.qiaeru.couplecards.ui.collection.CollectionScreen
import com.qiaeru.couplecards.ui.draw.DrawScreen
import com.qiaeru.couplecards.ui.history.HistoryScreen
import com.qiaeru.couplecards.ui.home.HomeScreen
import com.qiaeru.couplecards.ui.preview.PreviewScreen
import com.qiaeru.couplecards.ui.rules.RulesScreen
import com.qiaeru.couplecards.ui.settings.SettingsScreen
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
  val resetDataMessage = stringResource(R.string.settings_resetData_toast)

  // Collected here rather than in the Draw screen so the snackbar outlives it.
  LaunchedEffect(viewModel, returnedMessage, bannedMessage, undoActionLabel) {
    viewModel.undoEvents.collect { event ->
      val message = when (event) {
        is UndoEvent.Returned -> returnedMessage
        is UndoEvent.Banned -> bannedMessage
      }
      // A new message replaces the one on screen instead of queuing behind it,
      // so a quick run of draws never leaves a backlog of stale undo offers.
      snackbarHostState.currentSnackbarData?.dismiss()
      launch {
        val result = snackbarHostState.showSnackbar(
          message = message,
          actionLabel = undoActionLabel
        )
        if (result == SnackbarResult.ActionPerformed) {
          viewModel.undo(event)
        }
      }
    }
  }

  // Leaving a screen dismisses its message, like the web app does on navigation.
  fun switchTab(key: NavKey) {
    snackbarHostState.currentSnackbarData?.dismiss()
    backStack.clear()
    backStack.add(Home)
    backStack.add(key)
  }

  fun popToHome() {
    while (backStack.lastOrNull() != null && backStack.last() != Home) {
      backStack.removeLastOrNull()
    }
  }

  fun showSnackbar(message: String, actionLabel: String? = null, onAction: () -> Unit = {}) {
    snackbarHostState.currentSnackbarData?.dismiss()
    scope.launch {
      val result = snackbarHostState.showSnackbar(
        message = message,
        actionLabel = actionLabel
      )
      if (result == SnackbarResult.ActionPerformed) {
        onAction()
      }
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
        val current = backStack.lastOrNull()
        if (current !is Draw && current !is Preview) {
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
        modifier = Modifier.fillMaxSize(),
        entryProvider = entryProvider {
          entry<Home> {
            Padded(innerPadding) {
              HomeScreen(
                viewModel = viewModel,
                onOpenDraw = { pile ->
                  snackbarHostState.currentSnackbarData?.dismiss()
                  backStack.add(Draw(pile))
                },
                onOpenBannedCollection = { backStack.add(Collection(filter = "banned")) },
                onEmptyPile = { showSnackbar(emptyPileMessage) }
              )
            }
          }
          entry<Draw> { key ->
            DrawScreen(
              pile = key.pile,
              viewModel = viewModel,
              onExit = { backStack.removeLastOrNull() }
            )
          }
          entry<Rules> {
            Padded(innerPadding) {
              RulesScreen(onBack = { popToHome() })
            }
          }
          entry<Collection> { key ->
            Padded(innerPadding) {
              CollectionScreen(
                initialFilter = key.filter,
                viewModel = viewModel,
                onOpenPreview = { cardId -> backStack.add(Preview(cardId)) },
                onBack = { popToHome() }
              )
            }
          }
          entry<History> {
            Padded(innerPadding) {
              HistoryScreen(
                viewModel = viewModel,
                onOpenPreview = { cardId -> backStack.add(Preview(cardId)) },
                onBack = { popToHome() }
              )
            }
          }
          entry<Preview> { key ->
            PreviewScreen(
              cardId = key.cardId,
              viewModel = viewModel,
              onExit = { backStack.removeLastOrNull() },
              showSnackbar = { message, actionLabel, onAction ->
                showSnackbar(message, actionLabel, onAction)
              }
            )
          }
          entry<Settings> {
            Padded(innerPadding) {
              SettingsScreen(
                viewModel = viewModel,
                onBack = { popToHome() },
                onResetData = {
                  viewModel.resetData()
                  showSnackbar(resetDataMessage)
                }
              )
            }
          }
        }
      )
    }
  }
}

/** Tab screens sit between the system bars and the bottom navigation. */
@Composable
private fun Padded(padding: PaddingValues, content: @Composable () -> Unit) {
  Box(
    Modifier
      .fillMaxSize()
      .padding(padding)
      .consumeWindowInsets(padding)
  ) {
    content()
  }
}
