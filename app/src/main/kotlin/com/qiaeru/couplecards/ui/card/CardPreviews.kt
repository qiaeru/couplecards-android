package com.qiaeru.couplecards.ui.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.CardText
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.deck.ResolvedText
import com.qiaeru.couplecards.ui.theme.CouplecardsTheme
import com.qiaeru.couplecards.ui.theme.backgroundTop

private val SampleText = ResolvedText(
  title = "Scientific curiosity",
  description = "Visit to a chic sex shop. Inspect the accessories with an engineer's seriousness.",
  locale = "en"
)

private fun sample(pile: Pile, foil: Boolean) = Card(
  id = "preview",
  pile = pile,
  foil = foil,
  emoji = "microscope",
  translations = mapOf("en" to CardText(SampleText.title, SampleText.description))
)

@Composable
private fun Stage(content: @Composable () -> Unit) {
  CouplecardsTheme {
    Box(Modifier.background(backgroundTop).padding(32.dp)) { content() }
  }
}

@Preview(widthDp = 400, heightDp = 620)
@Composable
private fun HomeCardPreview() = Stage {
  CardFront(sample(Pile.HOME, foil = false), "Home", SampleText, Modifier.width(320.dp), shine = false)
}

@Preview(widthDp = 400, heightDp = 620)
@Composable
private fun FoilCardPreview() = Stage {
  CardFront(sample(Pile.OUTDOOR, foil = true), "Outdoor", SampleText, Modifier.width(320.dp), shine = false)
}

@Preview(widthDp = 400, heightDp = 620)
@Composable
private fun CardBackPreview() = Stage {
  CardBack(Pile.HOME, Modifier.width(320.dp), edgeLight = { 1f })
}
