package com.qiaeru.couplecards.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The chip row of the Collection and History toolbars: wraps, as on the web. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> FilterChips(
  options: List<Pair<T, String>>,
  selected: T,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier
) {
  FlowRow(
    modifier = modifier.selectableGroup(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    for ((value, label) in options) {
      Chip(text = label, selected = value == selected, onClick = { onSelect(value) })
    }
  }
}
