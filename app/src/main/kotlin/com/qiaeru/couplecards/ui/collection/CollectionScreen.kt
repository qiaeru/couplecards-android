package com.qiaeru.couplecards.ui.collection

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.deck.textFor
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.common.EmptyState
import com.qiaeru.couplecards.ui.common.FilterChips
import com.qiaeru.couplecards.ui.common.TabScreen
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.pileGradient

private val FoilBorderColor = Color(0xFFFFD37A)
private val BannedMarkColor = Color(0xFFFF6677)

@Composable
fun CollectionScreen(
  initialFilter: String?,
  viewModel: GameViewModel,
  onOpenPreview: (String) -> Unit,
  onBack: () -> Unit
) {
  LaunchedEffect(initialFilter) {
    if (initialFilter == "banned") {
      viewModel.setCollectionFilter(CollectionFilter.BANNED)
    }
  }
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  if (!uiState.loaded) {
    // Nothing but the background until the deck is ready.
    return
  }
  val filter by viewModel.collectionFilter.collectAsStateWithLifecycle()
  // Screen state only: gone when the screen leaves composition.
  var query by rememberSaveable { mutableStateOf("") }
  val locales = LocalConfiguration.current.locales
  val language = if (locales.size() > 0) locales[0].language else "en"
  val discovered = uiState.playerState.history.mapTo(mutableSetOf()) { it.cardId }
  val banned = uiState.bannedIds
  val scoped = scopeCards(uiState.cards, filter, discovered, banned)
  val progress = collectionProgress(scoped, discovered)
  val results = searchCards(scoped, query, discovered, language)

  TabScreen(title = stringResource(R.string.collection_title), onBack = onBack) { contentPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(contentPadding)
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text(
        text = "${progress.seen} / ${progress.total} ${stringResource(R.string.collection_counter_label)}",
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 16.sp
      )
      LinearProgressIndicator(
        progress = { if (progress.total == 0) 0f else progress.seen.toFloat() / progress.total },
        modifier = Modifier.fillMaxWidth()
      )
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(stringResource(R.string.collection_search)) },
        trailingIcon = if (query.isNotEmpty()) {
          { ClearSearchButton(onClick = { query = "" }) }
        } else {
          null
        }
      )
      if (query.isNotBlank()) {
        val count = results.size
        Text(
          text = pluralStringResource(R.plurals.collection_search_results, count, count),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 12.sp,
          modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
      }
      FilterChips(
        options = listOf(
          CollectionFilter.ALL to stringResource(R.string.collection_filter_all),
          CollectionFilter.HOME to pileLabel(Pile.HOME),
          CollectionFilter.OUTDOOR to pileLabel(Pile.OUTDOOR),
          CollectionFilter.RARE to stringResource(R.string.collection_filter_rare),
          CollectionFilter.BANNED to stringResource(R.string.collection_filter_banned),
          CollectionFilter.UNDISCOVERED to stringResource(R.string.collection_filter_undiscovered)
        ),
        selected = filter,
        onSelect = viewModel::setCollectionFilter
      )
      if (results.isEmpty()) {
        if (query.isNotBlank()) {
          EmptyState(
            title = stringResource(R.string.collection_search_empty_title),
            hint = stringResource(R.string.collection_search_empty_hint),
            modifier = Modifier.weight(1f),
            actionLabel = stringResource(R.string.collection_search_clear),
            onAction = { query = "" }
          )
        } else {
          EmptyState(
            title = stringResource(R.string.collection_empty_filter_title),
            hint = stringResource(R.string.collection_empty_filter_hint),
            modifier = Modifier.weight(1f),
            actionLabel = stringResource(R.string.common_showAll),
            onAction = { viewModel.setCollectionFilter(CollectionFilter.ALL) }
          )
        }
      } else {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 104.dp),
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(results, key = { it.id }) { card ->
            CollectionTile(
              card = card,
              discovered = card.id in discovered,
              banned = card.id in banned,
              language = language,
              onClick = { onOpenPreview(card.id) }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ClearSearchButton(onClick: () -> Unit) {
  val clearLabel = stringResource(R.string.collection_search_clear)
  IconButton(onClick = onClick) {
    Text(
      text = "\u00D7",
      fontSize = 18.sp,
      modifier = Modifier.semantics {
        contentDescription = clearLabel
      }
    )
  }
}

@Composable
private fun CollectionTile(
  card: Card,
  discovered: Boolean,
  banned: Boolean,
  language: String,
  onClick: () -> Unit
) {
  val title = card.textFor(language).title
  if (!discovered) {
    val lockedLabel = stringResource(R.string.collection_tile_locked_label)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(0.68f)
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .semantics {
          contentDescription = lockedLabel
        },
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = stringResource(R.string.collection_tile_locked_placeholder),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 24.sp
      )
    }
    return
  }
  val tileDescription = stringResource(
    when {
      banned && card.foil -> R.string.collection_tile_bannedRare_label
      banned -> R.string.collection_tile_banned_label
      card.foil -> R.string.collection_tile_drawnRare_label
      else -> R.string.collection_tile_drawn_label
    },
    title
  )
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .aspectRatio(0.68f)
      .alpha(if (banned) 0.45f else 1f)
      .clip(RoundedCornerShape(12.dp))
      .background(Brush.verticalGradient(pileGradient(card.pile).map { it.copy(alpha = 0.22f) }))
      .then(
        if (card.foil) {
          Modifier.border(2.dp, FoilBorderColor, RoundedCornerShape(12.dp))
        } else {
          Modifier
        }
      )
      .clickable(onClick = onClick)
      .semantics {
        contentDescription = tileDescription
      }
      .padding(8.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = title,
      color = MaterialTheme.colorScheme.onSurface,
      fontSize = 13.sp,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis
    )
    if (banned) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 6.dp.toPx()
        drawLine(BannedMarkColor, Offset.Zero, Offset(size.width, size.height), strokeWidth)
        drawLine(BannedMarkColor, Offset(size.width, 0f), Offset.Zero, strokeWidth)
      }
    }
  }
}
