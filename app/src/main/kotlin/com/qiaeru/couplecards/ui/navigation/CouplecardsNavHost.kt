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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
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
import com.qiaeru.couplecards.ui.common.AppBackground
import com.qiaeru.couplecards.ui.common.Toast
import com.qiaeru.couplecards.ui.common.isShortLandscape
import com.qiaeru.couplecards.ui.draw.DrawScreen
import com.qiaeru.couplecards.ui.history.HistoryScreen
import com.qiaeru.couplecards.ui.home.HomeScreen
import com.qiaeru.couplecards.ui.preview.PreviewScreen
import com.qiaeru.couplecards.ui.rules.RulesScreen
import com.qiaeru.couplecards.ui.settings.SettingsScreen
import kotlinx.coroutines.delay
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

  val inactivityMessage = stringResource(R.string.draw_inactivity)

  // As on the web: a plain toast leaves after 1.8 s, one with an action stays
  // until the user taps it or closes it. A new toast replaces the one on
  // screen instead of queuing behind it, so a quick run of draws never
  // leaves a backlog of stale undo offers.
  fun showToast(message: String, actionLabel: String? = null, onAction: () -> Unit = {}) {
    snackbarHostState.currentSnackbarData?.dismiss()
    scope.launch {
      val timer = if (actionLabel == null) {
        launch {
          delay(TOAST_MS)
          snackbarHostState.currentSnackbarData?.takeIf { it.visuals.message == message }?.dismiss()
        }
      } else {
        null
      }
      val result = snackbarHostState.showSnackbar(
        message = message,
        actionLabel = actionLabel,
        withDismissAction = actionLabel != null,
        duration = SnackbarDuration.Indefinite
      )
      timer?.cancel()
      if (result == SnackbarResult.ActionPerformed) onAction()
    }
  }

  // Collected here rather than in the Draw screen so the toast outlives it.
  LaunchedEffect(viewModel, returnedMessage, bannedMessage, undoActionLabel) {
    viewModel.undoEvents.collect { event ->
      val message = when (event) {
        is UndoEvent.Returned -> returnedMessage
        is UndoEvent.Banned -> bannedMessage
      }
      showToast(message, undoActionLabel) { viewModel.undo(event) }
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

  val current = backStack.lastOrNull()
  // The draw and preview screens cover the bottom bar and keep their buttons
  // at the bottom, so their toasts show at the top, under the logo.
  val onStage = current is Draw || current is Preview

  Box(modifier = Modifier.fillMaxSize()) {
    AppBackground()
    Scaffold(
      containerColor = Color.Transparent,
      contentColor = MaterialTheme.colorScheme.onSurface,
      snackbarHost = {
        if (!onStage) SnackbarHost(snackbarHostState, Modifier.padding(bottom = 12.dp)) { Toast(it) }
      },
      bottomBar = {
        if (current !is Draw && current !is Preview) {
          BottomNav(
            listOf(
              NavTab(stringResource(R.string.rules_title), R.drawable.ic_nav_rules, current is Rules) { switchTab(Rules) },
              NavTab(stringResource(R.string.collection_title), R.drawable.ic_nav_collection, current is Collection) {
                switchTab(Collection())
              },
              NavTab(stringResource(R.string.history_title), R.drawable.ic_nav_history, current is History) { switchTab(History) },
              NavTab(stringResource(R.string.settings_title), R.drawable.ic_nav_settings, current is Settings) {
                switchTab(Settings)
              }
            )
          )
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
                onEmptyPile = { showToast(emptyPileMessage) }
              )
            }
          }
          entry<Draw> { key ->
            DrawScreen(
              pile = key.pile,
              viewModel = viewModel,
              onExit = { backStack.removeLastOrNull() },
              onInactive = {
                viewModel.clearCurrentCard()
                popToHome()
                showToast(inactivityMessage)
              }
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
                showToast(message, actionLabel, onAction)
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
                  showToast(resetDataMessage)
                }
              )
            }
          }
        }
      )
    }
    if (onStage) {
      SnackbarHost(
        snackbarHostState,
        Modifier
          .align(Alignment.TopCenter)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(top = if (isShortLandscape()) 12.dp else 68.dp)
      ) { Toast(it) }
    }
  }
}

private const val TOAST_MS = 1_800L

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
