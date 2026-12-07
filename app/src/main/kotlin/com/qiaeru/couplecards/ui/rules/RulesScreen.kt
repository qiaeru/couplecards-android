package com.qiaeru.couplecards.ui.rules

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.ui.common.TabScreen
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.pileGradient
import com.qiaeru.couplecards.ui.theme.pileText

@Composable
fun RulesScreen(onBack: () -> Unit) {
  TabScreen(title = stringResource(R.string.rules_title), onBack = onBack) { contentPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(contentPadding)
        .padding(horizontal = 20.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      BodyText(stringResource(R.string.rules_intro))
      PileLine(pile = Pile.HOME, text = stringResource(R.string.rules_home_text))
      PileLine(pile = Pile.OUTDOOR, text = stringResource(R.string.rules_outdoor_text))
      HeartDivider()
      BodyText(stringResource(R.string.rules_draw))
      BodyText(stringResource(R.string.rules_foil))
      BodyText(stringResource(R.string.rules_reveal))
      BulletText(stringResource(R.string.rules_return))
      BulletText(stringResource(R.string.rules_ban))
      HeartDivider()
      BodyText(stringResource(R.string.rules_swipe))
    }
  }
}

@Composable
private fun BodyText(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.bodyLarge,
    lineHeight = 24.sp,
    color = MaterialTheme.colorScheme.onSurface
  )
}

@Composable
private fun PileLine(pile: Pile, text: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Text(
      text = pileLabel(pile),
      color = pileText,
      fontSize = 12.sp,
      modifier = Modifier
        .clip(RoundedCornerShape(8.dp))
        .background(Brush.verticalGradient(pileGradient(pile)))
        .padding(horizontal = 8.dp, vertical = 2.dp)
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyLarge,
      lineHeight = 24.sp,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f)
    )
  }
}

@Composable
private fun BulletText(text: String) {
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = "•",
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MaterialTheme.typography.bodyLarge,
      lineHeight = 24.sp
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyLarge,
      lineHeight = 24.sp,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f)
    )
  }
}

@Composable
private fun HeartDivider() {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Box(
      modifier = Modifier
        .weight(1f)
        .height(1.dp)
        .background(MaterialTheme.colorScheme.outline)
    )
    // Purely decorative: no content description on purpose.
    Image(
      painter = painterResource(R.drawable.ic_heart),
      contentDescription = null,
      modifier = Modifier.size(20.dp)
    )
    Box(
      modifier = Modifier
        .weight(1f)
        .height(1.dp)
        .background(MaterialTheme.colorScheme.outline)
    )
  }
}
