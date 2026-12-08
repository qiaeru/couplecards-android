package com.qiaeru.couplecards.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.deck.textFor
import com.qiaeru.couplecards.state.HistoryAction
import com.qiaeru.couplecards.state.HistoryEntry
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.common.DangerBright
import com.qiaeru.couplecards.ui.common.EmptyState
import com.qiaeru.couplecards.ui.common.FilterChips
import com.qiaeru.couplecards.ui.common.GoldTag
import com.qiaeru.couplecards.ui.common.PileTag
import com.qiaeru.couplecards.ui.common.Stamp
import com.qiaeru.couplecards.ui.common.SuccessBright
import com.qiaeru.couplecards.ui.common.TabScreen
import com.qiaeru.couplecards.ui.common.TextColor
import com.qiaeru.couplecards.ui.common.TextMuted
import com.qiaeru.couplecards.ui.common.TextSoft
import com.qiaeru.couplecards.ui.common.fadingEdges
import com.qiaeru.couplecards.ui.common.formatDrawnAt
import com.qiaeru.couplecards.ui.common.rememberPressScale
import com.qiaeru.couplecards.ui.common.staggerIn
import com.qiaeru.couplecards.ui.common.tileSurface
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.gold
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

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
  val entries = remember(history, filter, uiState.cardsById) { filterHistory(history, filter, uiState.cardsById) }
  val locales = LocalConfiguration.current.locales
  val locale = if (locales.size() > 0) locales[0] else Locale.ENGLISH
  val zone = ZoneId.systemDefault()
  val language = locale.language

  TabScreen(title = stringResource(R.string.history_title), onBack = onBack) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      if (history.isEmpty()) {
        EmptyState(
          title = stringResource(R.string.history_empty_title),
          hint = stringResource(R.string.history_empty_hint)
        )
        return@Column
      }
      Column(
        modifier = Modifier.padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // The stats always cover the full history, whatever the filter shows.
        val total = history.size
        val bannedCount = history.count { it.action == HistoryAction.BANNED }
        Text(
          text = pluralStringResource(R.plurals.history_stats_draws, total, total) +
            " · " + pluralStringResource(R.plurals.history_stats_banned, bannedCount, bannedCount),
          style = TextStyle(
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = TextSoft,
            fontFeatureSettings = "tnum"
          )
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
      }
      if (entries.isEmpty()) {
        EmptyState(
          title = stringResource(R.string.history_empty_filter_title),
          hint = stringResource(R.string.history_empty_filter_hint),
          actionLabel = stringResource(R.string.common_showAll),
          onAction = { viewModel.setHistoryFilter(HistoryFilter.ALL) }
        )
        return@Column
      }
      // A new filter remounts the rows, so they stagger in again as on the web.
      val groups = remember(entries, zone) { groupHistory(entries, ZonedDateTime.now(zone)) }
      key(filter) {
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fadingEdges(),
          contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          var stagger = 0
          groups.forEachIndexed { groupIndex, (group, groupEntries) ->
            item(key = "header-${group.name}") {
              GroupHeader(
                text = stringResource(
                  when (group) {
                    HistoryGroup.TODAY -> R.string.history_groups_today
                    HistoryGroup.YESTERDAY -> R.string.history_groups_yesterday
                    HistoryGroup.WEEK -> R.string.history_groups_week
                    HistoryGroup.MONTH -> R.string.history_groups_month
                    HistoryGroup.OLDER -> R.string.history_groups_older
                  }
                ),
                first = groupIndex == 0
              )
            }
            for (entry in groupEntries) {
              val index = stagger++
              item(key = entry.id) {
                HistoryRow(
                  entry = entry,
                  card = uiState.cardsById[entry.cardId],
                  locale = locale,
                  zone = zone,
                  language = language,
                  modifier = Modifier.staggerIn(index),
                  onClick = { onOpenPreview(entry.cardId) }
                )
              }
            }
          }
        }
      }
    }
  }
}

/** A date heading followed by a gold hairline (`.history-group-header`). */
@Composable
private fun GroupHeader(text: String, first: Boolean) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(start = 4.dp, end = 4.dp, top = if (first) 0.dp else 16.dp, bottom = 6.dp)
      .semantics { heading() },
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Text(
      text = text.uppercase(),
      style = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 0.18.em,
        color = TextMuted
      )
    )
    Box(
      Modifier
        .weight(1f)
        .height(1.dp)
        .background(Brush.horizontalGradient(listOf(gold.copy(alpha = 0.3f), Color.Transparent)))
    )
  }
}

@Composable
private fun HistoryRow(
  entry: HistoryEntry,
  card: Card?,
  locale: Locale,
  zone: ZoneId,
  language: String,
  modifier: Modifier,
  onClick: () -> Unit
) {
  val (date, time) = formatDrawnAt(entry.drawnAt, locale, zone)
  val drawnAt = stringResource(
    R.string.history_entry_drawnAt,
    stringResource(R.string.common_dateAtTime, date, time)
  )
  val interaction = remember { MutableInteractionSource() }
  Row(
    modifier = modifier
      .fillMaxWidth()
      .scale(if (card != null) rememberPressScale(interaction) else 1f)
      .tileSurface()
      .then(
        if (card != null) {
          Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
        } else {
          Modifier
        }
      )
      .padding(horizontal = 18.dp, vertical = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      if (card != null) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          PileTag(pile = card.pile)
          if (card.foil) GoldTag(stringResource(R.string.draw_foil_rare))
        }
      }
      Text(
        text = card?.textFor(language)?.title ?: stringResource(R.string.history_card_deleted),
        style = TextStyle(
          fontFamily = Inter,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          letterSpacing = (-0.005).em,
          color = TextColor
        )
      )
      Text(
        text = drawnAt,
        style = TextStyle(fontFamily = Inter, fontSize = 14.sp, lineHeight = 1.3.em, color = TextSoft)
      )
    }
    Box(Modifier.widthIn(min = 96.dp), contentAlignment = Alignment.Center) {
      when (entry.action) {
        HistoryAction.RETURNED -> Stamp(stringResource(R.string.history_action_returned), SuccessBright)
        HistoryAction.BANNED -> Stamp(stringResource(R.string.history_action_banned), DangerBright)
      }
    }
  }
}
