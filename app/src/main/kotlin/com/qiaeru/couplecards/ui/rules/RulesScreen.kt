package com.qiaeru.couplecards.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.ui.common.HeartDivider
import com.qiaeru.couplecards.ui.common.PileTag
import com.qiaeru.couplecards.ui.common.RadiusLg
import com.qiaeru.couplecards.ui.common.ShadowLg
import com.qiaeru.couplecards.ui.common.TabScreen
import com.qiaeru.couplecards.ui.common.TextColor
import com.qiaeru.couplecards.ui.common.tileSurface
import com.qiaeru.couplecards.ui.theme.Inter

private val Body = TextStyle(
  fontFamily = Inter,
  fontSize = 16.sp,
  lineHeight = 1.5.em,
  color = TextColor,
  lineBreak = LineBreak.Paragraph
)

/** The rules as the web's `.manual`: one parchment panel with gold dividers. */
@Composable
fun RulesScreen(onBack: () -> Unit) {
  TabScreen(title = stringResource(R.string.rules_title), onBack = onBack) { contentPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(contentPadding)
        .verticalScroll(rememberScrollState())
        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 620.dp)
          .fillMaxWidth()
          .tileSurface(RadiusLg, ShadowLg)
          .padding(horizontal = 20.dp, vertical = 18.dp)
      ) {
        Paragraph(stringResource(R.string.rules_intro))
        Column(
          modifier = Modifier.padding(top = 2.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          PileLine(Pile.HOME, stringResource(R.string.rules_home_text))
          PileLine(Pile.OUTDOOR, stringResource(R.string.rules_outdoor_text))
        }
        HeartDivider()
        Paragraph(stringResource(R.string.rules_draw))
        Paragraph(stringResource(R.string.rules_foil))
        Paragraph(stringResource(R.string.rules_reveal), last = true)
        Column(
          modifier = Modifier.padding(top = 6.dp, start = 4.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Bullet(stringResource(R.string.rules_return))
          Bullet(stringResource(R.string.rules_ban))
        }
        HeartDivider()
        Paragraph(stringResource(R.string.rules_swipe), last = true)
      }
    }
  }
}

@Composable
private fun Paragraph(text: String, last: Boolean = false) {
  Text(text, modifier = Modifier.padding(bottom = if (last) 0.dp else 10.dp), style = Body)
}

@Composable
private fun PileLine(pile: Pile, text: String) {
  Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
    PileTag(pile, Modifier.padding(top = 2.dp))
    Text(text, modifier = Modifier.weight(1f), style = Body)
  }
}

@Composable
private fun Bullet(text: String) {
  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    Text("•", modifier = Modifier.clearAndSetSemantics {}, style = Body)
    Text(text, modifier = Modifier.weight(1f), style = Body)
  }
}
