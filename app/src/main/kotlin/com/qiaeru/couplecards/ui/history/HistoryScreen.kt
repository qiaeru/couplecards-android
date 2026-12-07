package com.qiaeru.couplecards.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.deck.textFor
import com.qiaeru.couplecards.state.HistoryAction
import com.qiaeru.couplecards.state.HistoryEntry
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.common.EmptyState
import com.qiaeru.couplecards.ui.common.FilterChips
import com.qiaeru.couplecards.ui.common.TabScreen
import com.qiaeru.couplecards.ui.common.formatDrawnAt
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.pileGradient
import com.qiaeru.couplecards.ui.theme.pileText
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

private val RareBadgeColor = Color(0xFFFFD37A)

@Composable
fun HistoryScreen(
  viewModel: GameViewModel,
  onOpenPreview: (String) -> Unit,
  onBack: () -> Unit
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  if (!uiState.loaded) {
    // Nothing but the background until the deck is ready.
    return
  }
  val filter by viewModel.historyFilter.collectAsStateWithLifecycle()
  val history = uiState.playerState.history
  val entries = filterHistory(history, filter, uiState.cardsById)
  val locales = LocalConfiguration.current.locales
  val locale = if (locales.size() > 0) locales[0] else Locale.ENGLISH
  val zone = ZoneId.systemDefault()
  val language = locale.language

  TabScreen(title = stringResource(R.string.history_title), onBack = onBack) { contentPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(contentPadding)
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // The stats always cover the full history, whatever the filter shows.
      val total = history.size
      val bannedCount = history.count { it.action == HistoryAction.BANNED }
      Text(
        text = pluralStringResource(R.plurals.history_stats_draws, total, total) +
          " · " + pluralStringResource(R.plurals.history_stats_banned, bannedCount, bannedCount),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 14.sp
      )
      FilterChips(
        options = listOf(
          HistoryFilter.ALL to stringResource(R.string.collection_filter_all),
          HistoryFilter.HOME to pileLabel(Pile.HOME),
          HistoryFilter.OUTDOOR to pileLabel(Pile.OUTDOOR),
          HistoryFilter.RETURNED to stringResource(R.string.history_filter_returned),
          HistoryFilter.BANNED to stringResource(R.string.history_filter_banned)
        ),
        selected = filter,
        onSelect = viewModel::setHistoryFilter
      )
      when {
        history.isEmpty() -> EmptyState(
          title = stringResource(R.string.history_empty_title),
          hint = stringResource(R.string.history_empty_hint),
          modifier = Modifier.weight(1f)
        )
        entries.isEmpty() -> EmptyState(
          title = stringResource(R.string.history_empty_filter_title),
          hint = stringResource(R.string.history_empty_filter_hint),
          modifier = Modifier.weight(1f),
          actionLabel = stringResource(R.string.common_showAll),
          onAction = { viewModel.setHistoryFilter(HistoryFilter.ALL) }
        )
        else -> LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val groups = groupHistory(entries, ZonedDateTime.now(zone))
          for ((group, groupEntries) in groups) {
            item(key = "header-${group.name}") {
              Text(
                text = stringResource(
                  when (group) {
                    HistoryGroup.TODAY -> R.string.history_groups_today
                    HistoryGroup.YESTERDAY -> R.string.history_groups_yesterday
                    HistoryGroup.WEEK -> R.string.history_groups_week
                    HistoryGroup.MONTH -> R.string.history_groups_month
                    HistoryGroup.OLDER -> R.string.history_groups_older
                  }
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              )
            }
            items(groupEntries, key = { it.id }) { entry ->
              HistoryRow(
                entry = entry,
                card = uiState.cardsById[entry.cardId],
                locale = locale,
                zone = zone,
                language = language,
                onClick = { onOpenPreview(entry.cardId) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HistoryRow(
  entry: HistoryEntry,
  card: Card?,
  locale: Locale,
  zone: ZoneId,
  language: String,
  onClick: () -> Unit
) {
  val (date, time) = formatDrawnAt(entry.drawnAt, locale, zone)
  val drawnAt = stringResource(
    R.string.history_entry_drawnAt,
    stringResource(R.string.common_dateAtTime, date, time)
  )
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(MaterialTheme.colorScheme.surface)
      .then(if (card != null) Modifier.clickable(onClick = onClick) else Modifier)
      .padding(12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      if (card != null) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          PileBadge(pile = card.pile)
          if (card.foil) {
            Text(
              text = stringResource(R.string.draw_foil_rare),
              color = RareBadgeColor,
              fontSize = 12.sp
            )
          }
        }
        Text(
          text = card.textFor(language).title,
          color = MaterialTheme.colorScheme.onSurface,
          fontSize = 16.sp
        )
      } else {
        Text(
          text = stringResource(R.string.history_card_deleted),
          color = MaterialTheme.colorScheme.onSurface,
          fontSize = 16.sp
        )
      }
      Text(
        text = drawnAt,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 12.sp
      )
    }
    Text(
      text = stringResource(
        when (entry.action) {
          HistoryAction.RETURNED -> R.string.history_action_returned
          HistoryAction.BANNED -> R.string.history_action_banned
        }
      ),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontSize = 12.sp,
      textAlign = TextAlign.Center
    )
  }
}

@Composable
private fun PileBadge(pile: Pile) {
  Text(
    text = pileLabel(pile),
    color = pileText,
    fontSize = 12.sp,
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(Brush.verticalGradient(pileGradient(pile)))
      .padding(horizontal = 8.dp, vertical = 2.dp)
  )
}
