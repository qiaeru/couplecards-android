package com.qiaeru.couplecards.ui.card

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.runtime.State
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import com.qiaeru.couplecards.ui.common.HeightClass
import com.qiaeru.couplecards.ui.common.heightClass
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.deck.ResolvedText
import com.qiaeru.couplecards.deck.emojiOrDefault
import com.qiaeru.couplecards.ui.feedback.rememberReducedMotion
import com.qiaeru.couplecards.ui.theme.FrauncesDisplay
import com.qiaeru.couplecards.ui.theme.FrauncesText
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.accent2
import com.qiaeru.couplecards.ui.theme.CardPalette
import com.qiaeru.couplecards.ui.theme.appColors
import com.qiaeru.couplecards.ui.theme.foil4
import com.qiaeru.couplecards.ui.theme.gold
import com.qiaeru.couplecards.ui.theme.goldPale
import com.qiaeru.couplecards.ui.theme.homePileGradient
import com.qiaeru.couplecards.ui.theme.outdoorPileGradient
import com.qiaeru.couplecards.ui.theme.pileGradient
import com.qiaeru.couplecards.ui.theme.violet
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/** Width over height of every full-size card, as on the web (340 by 500). */
const val CARD_ASPECT = 0.68f

internal val CardShape = RoundedCornerShape(22.dp)
private val FrameShape = RoundedCornerShape(8.dp)
private val ArtShape = RoundedCornerShape(10.dp)

private val EaseOut = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
private val CssEaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)

private fun Color.a(alpha: Float) = copy(alpha = alpha)

/**
 * The revealed face of a card: gold frame, pile label, illustrated panel,
 * Fraunces title, heart divider and italic description. Foil cards add the
 * holographic band, the animated gold border, the sliding hearts, sparkles
 * and a pulsing halo.
 *
 * [textShown] false hides the texts (the back is still facing the user);
 * when it turns true with [cascade], they fade in one after the other.
 */
@Composable
internal fun CardFront(
  card: Card,
  label: String,
  text: ResolvedText,
  modifier: Modifier = Modifier,
  textShown: Boolean = true,
  cascade: Boolean = false,
  shine: Boolean = true,
  announce: Boolean = true,
  holoPoint: () -> Offset = { Offset(0.5f, 0.5f) },
  holoAlpha: () -> Float = { 0f },
  streak: () -> Float = { -1f }
) {
  val reduced = rememberReducedMotion()
  val cards = appColors.cards
  val foil = card.foil
  val pile = card.pile
  // The web shrinks the face on short screens (its 740 and 620 px queries).
  val tier = heightClass()
  val short = tier != HeightClass.REGULAR
  val tiny = tier == HeightClass.TINY
  val announcement = stringResource(R.string.draw_announce, text.title, text.description)
  val pileLabel = if (foil) "$label · ${stringResource(R.string.draw_foil_rare)}" else label

  val loop = rememberInfiniteTransition(label = "card")
  val band = loop.loopOrStill(reduced || !foil, 10_000, "band")
  val border = loop.loopOrStill(reduced || !foil, 4_000, "border")
  val hearts = loop.loopOrStill(reduced || !foil, 20_000, "hearts")
  val sparkleClock = loop.loopOrStill(reduced || !foil, 2_600, "sparkles")
  val halo = if (reduced || !foil) remember { mutableFloatStateOf(1f) } else loop.animateFloat(
    initialValue = 0.6f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(1_500, easing = EaseInOut), RepeatMode.Reverse),
    label = "halo"
  )
  val shineX = if (reduced || !shine) remember { mutableFloatStateOf(-1f) } else loop.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      keyframes {
        durationMillis = 6_500
        0f at 0 using EaseInOut
        1f at 3_120
      }
    ),
    label = "shine"
  )

  val cascadeClock = remember(card.id) { Animatable(if (cascade) 0f else CASCADE_END) }
  // The draw composes the face mid-flip, before it turns cascade on: the clock
  // waits at 0 while the text is hidden, or the cascade would start finished.
  LaunchedEffect(card.id, textShown, cascade) {
    when {
      textShown && cascade && !reduced ->
        cascadeClock.animateTo(CASCADE_END, tween(CASCADE_END.toInt(), easing = LinearEasing))
      textShown -> cascadeClock.snapTo(CASCADE_END)
      else -> cascadeClock.snapTo(0f)
    }
  }
  fun Modifier.cascadeStep(delay: Int, duration: Int, easing: CubicBezierEasing = CssEaseOut) =
    graphicsLayer {
      val p = easing.transform(((cascadeClock.value - delay) / duration).coerceIn(0f, 1f))
      alpha = if (textShown) p else 0f
      translationY = (1f - p) * 8.dp.toPx()
    }

  Box(
    modifier = modifier
      .aspectRatio(CARD_ASPECT)
      .then(
        if (foil) {
          Modifier.dropShadow(CardShape) {
            radius = 40.dp.toPx()
            spread = 6.dp.toPx()
            color = gold.a(0.30f)
            alpha = halo.value
          }
        } else {
          Modifier
        }
      )
      .dropShadow(CardShape, cardDropShadow(cards))
      .clip(CardShape)
      .drawWithCache {
        val grain = grainBrush()
        val layers = faceLayers(cards, pile, foil, size)
        val foilBand = if (foil) foilBandBrush(size) else null
        onDrawBehind {
          for (layer in layers) drawRect(layer)
          if (foilBand != null) drawFoilBand(foilBand, band.value)
          drawRect(grain, alpha = cards.grainAlpha)
          drawFaceRim(cards)
        }
      }
      .semantics(mergeDescendants = true) {
        if (announce) {
          liveRegion = LiveRegionMode.Polite
          contentDescription = announcement
        }
      }
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(if (short) 10.dp else 14.dp)
        .drawBehind { drawFrame(cards, foil, border.value) }
        .then(
          if (short) {
            Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 12.dp)
          } else {
            Modifier.padding(start = 22.dp, top = 18.dp, end = 22.dp, bottom = 16.dp)
          }
        ),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      PileLabel(pileLabel, foil, Modifier.cascadeStep(150, 500), letterSpacing = if (short) 0.2.em else 0.32.em)
      CardArt(
        slug = card.emojiOrDefault(),
        pile = pile,
        foil = foil,
        hearts = hearts,
        modifier = Modifier
          .padding(top = if (short) 8.dp else 12.dp, bottom = if (short) 10.dp else 14.dp)
          .fillMaxWidth()
          .weight(1f),
        emojiSize = if (short) 56.dp else 88.dp
      )
      Text(
        text = text.title,
        modifier = Modifier
          .padding(bottom = if (short) 4.dp else 6.dp)
          .cascadeStep(300, 550, EaseOut),
        style = TextStyle(
          fontFamily = FrauncesDisplay,
          fontWeight = FontWeight.Bold,
          fontSize = if (short) 18.sp else 22.sp,
          lineHeight = 1.15.em,
          letterSpacing = (-0.01).em,
          color = cards.title,
          textAlign = TextAlign.Center,
          lineBreak = LineBreak.Heading,
          shadow = if (foil) {
            Shadow(gold.a(0.45f), blurRadius = 16f)
          } else {
            Shadow(cards.shade(0.4f), Offset(0f, 1f), 3f)
          }
        )
      )
      Divider(
        foil,
        Modifier
          .padding(top = if (short) 2.dp else 4.dp, bottom = if (short) 6.dp else 10.dp)
          .cascadeStep(480, 500),
        heartSize = if (short) 12.dp else 16.dp
      )
      Text(
        text = text.description,
        modifier = Modifier
          .padding(horizontal = 4.dp)
          .cascadeStep(620, 600),
        style = TextStyle(
          fontFamily = FrauncesText,
          fontStyle = FontStyle.Italic,
          fontSize = if (tiny) 14.sp else 16.sp,
          lineHeight = when (tier) {
            HeightClass.REGULAR -> 1.5.em
            HeightClass.SHORT -> 1.4.em
            HeightClass.TINY -> 1.35.em
          },
          color = cards.text,
          textAlign = TextAlign.Center,
          lineBreak = LineBreak.Paragraph
        )
      )
      Text(
        text = "·  ·  ·",
        modifier = Modifier
          .padding(top = if (short) 6.dp else 10.dp)
          .cascadeStep(750, 500),
        style = TextStyle(
          fontFamily = Inter,
          fontSize = 12.sp,
          letterSpacing = 0.6.em,
          color = cards.gold.a(0.5f)
        )
      )
    }
    Holo(holoPoint, holoAlpha)
    if (foil) Sparkles(sparkleClock, reduced)
    if (shine && !reduced) Shine(shineX, holoAlpha)
    Streak(streak)
  }
}

/**
 * The face behind the frame: the pile's dusk gradient, or the foil base that
 * [foilBandBrush] then covers. Depends on the size only, so it is cached.
 */
private fun faceLayers(cards: CardPalette, pile: Pile, foil: Boolean, size: Size): List<Brush> {
  if (foil) {
    return listOf(cssLinearGradient(160f, size, 0f to cards.foil[0], 0.6f to cards.foil[1], 1f to cards.foil[2]))
  }
  val (base, warm, cool) = when (pile) {
    Pile.HOME -> Triple(cards.home, homePileGradient[0].a(0.32f), homePileGradient[1].a(0.22f))
    Pile.OUTDOOR -> Triple(cards.outdoor, outdoorPileGradient[0].a(0.30f), violet.a(0.22f))
  }
  return listOf(
    cssLinearGradient(160f, size, 0f to base[0], 0.55f to base[1], 1f to base[2]),
    cssRadialGradient(Offset(0.3f, 0f), size, warm, 0.6f),
    cssRadialGradient(Offset(0.8f, 1f), size, cool, 0.6f)
  )
}

/** The foil's iridescent band, twice the card wide and repeating. */
private fun foilBandBrush(size: Size): Brush = Brush.horizontalGradient(
  0f to homePileGradient[1].a(0.4f),
  0.2f to gold.a(0.4f),
  0.4f to foil4.a(0.4f),
  0.6f to outdoorPileGradient[0].a(0.4f),
  0.8f to violet.a(0.4f),
  1f to homePileGradient[1].a(0.4f),
  startX = 0f,
  endX = size.width * 2f,
  tileMode = TileMode.Repeated
)

/** Draws the cached [brush] slid left by [band] (0 to 1) of its length. */
private fun DrawScope.drawFoilBand(brush: Brush, band: Float) {
  val shift = -band * size.width * 2f
  translate(left = shift) {
    drawRect(brush, topLeft = Offset(-shift, 0f), size = size)
  }
}

/**
 * The card front shrunk into a Collection tile (`.coll-tile .card-front`):
 * same face, frame and panel, scaled-down type, no description, and every
 * foil animation frozen but the slow slide of the hearts.
 */
@Composable
internal fun MiniCardFront(card: Card, label: String, title: String, modifier: Modifier = Modifier) {
  val reduced = rememberReducedMotion()
  val cards = appColors.cards
  val foil = card.foil
  val hearts = rememberInfiniteTransition(label = "miniCard").loopOrStill(reduced || !foil, 70_000, "hearts")
  Box(
    modifier = modifier
      .clip(MiniCardShape)
      .drawWithCache {
        val grain = grainBrush()
        val layers = faceLayers(cards, card.pile, foil, size)
        val foilBand = if (foil) foilBandBrush(size) else null
        onDrawBehind {
          for (layer in layers) drawRect(layer)
          if (foilBand != null) drawRect(foilBand)
          drawRect(grain, alpha = cards.grainAlpha)
          drawFaceRim(cards, 12.dp)
        }
      }
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(5.dp)
        .drawBehind { drawFrame(cards, foil, 0f, 7.dp) }
        .padding(start = 8.dp, top = 6.dp, end = 8.dp, bottom = 5.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      PileLabel(label, foil, Modifier.padding(bottom = 4.dp), mini = true)
      CardArt(
        slug = card.emojiOrDefault(),
        pile = card.pile,
        foil = foil,
        hearts = hearts,
        modifier = Modifier
          .padding(bottom = 4.dp)
          .fillMaxWidth()
          .weight(1f),
        mini = true
      )
      Text(
        text = title,
        modifier = Modifier.padding(bottom = 2.dp),
        style = TextStyle(
          fontFamily = FrauncesDisplay,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          lineHeight = 1.15.em,
          color = cards.title,
          textAlign = TextAlign.Center,
          hyphens = Hyphens.Auto,
          lineBreak = LineBreak.Heading,
          shadow = if (foil) Shadow(gold.a(0.45f), blurRadius = 8f) else Shadow(cards.shade(0.4f), Offset(0f, 1f), 3f)
        ),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
      )
      Divider(foil, Modifier.padding(top = 1.dp, bottom = 3.dp), heartSize = 7.dp, gap = 4.dp)
      Text(
        text = "·  ·  ·",
        modifier = Modifier.padding(top = 2.dp),
        style = TextStyle(fontFamily = Inter, fontSize = 12.sp, lineHeight = 1.em, letterSpacing = 0.6.em, color = cards.gold.a(0.5f))
      )
    }
  }
}

private val MiniCardShape = RoundedCornerShape(12.dp)
private val MiniArtShape = RoundedCornerShape(6.dp)
private val MiniHeartTile = 14.dp

private const val CASCADE_END = 1_350f

private fun cardDropShadow(cards: CardPalette) = androidx.compose.ui.graphics.shadow.Shadow(
  radius = 60.dp,
  color = cards.shade(0.6f),
  offset = DpOffset(0.dp, 30.dp)
)

/**
 * The back of a card, tinted like the pile the user tapped, with the pile's
 * emoji in the center. [edgeLight] (0 to 1) is the gold light that builds
 * along the edges while the card charges before the flip.
 */
@Composable
internal fun CardBack(
  pile: Pile,
  modifier: Modifier = Modifier,
  edgeLight: () -> Float = { 0f }
) {
  val cards = appColors.cards
  val gradient = pileGradient(pile)
  val (washStart, washEnd, crestGlow) = when (pile) {
    Pile.HOME -> Triple(0.48f, 0.55f, 0.18f)
    Pile.OUTDOOR -> Triple(0.52f, 0.58f, 0.14f)
  }
  Box(
    modifier = modifier
      .aspectRatio(CARD_ASPECT)
      .dropShadow(CardShape, cardDropShadow(cards))
      .clip(CardShape)
      .drawWithCache {
        val grain = grainBrush()
        val layers = listOf(
          cssLinearGradient(145f, size, 0f to gradient[0], 1f to gradient[1]),
          cssLinearGradient(145f, size, 0f to cards.veil(washStart), 1f to cards.veil(washEnd)),
          cssRadialGradient(Offset(0.5f, 0.45f), size, gold.a(crestGlow), 0.65f),
          cssRadialGradient(Offset(0.28f, 0.18f), size, goldPale.a(0.22f), 0.55f)
        )
        onDrawBehind {
          for (layer in layers) drawRect(layer)
          drawRect(grain, alpha = cards.grainAlpha)
          drawFaceRim(cards)
        }
      }
      .innerShadow(CardShape) {
        radius = 24.dp.toPx()
        color = goldPale.a(0.55f)
        alpha = edgeLight()
      }
      .innerShadow(CardShape) {
        radius = 4.dp.toPx()
        color = goldPale.a(0.9f)
        alpha = edgeLight()
      },
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(14.dp)
        .drawBehind {
          val stroke = 1.5.dp.toPx()
          drawRoundRect(
            color = cards.liner,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(size.width - stroke, size.height - stroke),
            cornerRadius = CornerRadius(14.dp.toPx()),
            style = Stroke(
              width = stroke,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
            )
          )
        },
      contentAlignment = Alignment.Center
    ) {
      ShadowedEmoji(if (pile == Pile.HOME) "house" else "city", shadow = cards.shade(0.3f))
    }
  }
}

@Composable
private fun PileLabel(
  text: String,
  foil: Boolean,
  modifier: Modifier,
  mini: Boolean = false,
  letterSpacing: TextUnit = 0.32.em
) {
  val dotGap = if (mini) 4.dp else 6.dp
  val cardGold = appColors.cards.gold
  val style = TextStyle(
    fontFamily = Inter,
    fontWeight = if (foil) FontWeight.ExtraBold else FontWeight.Bold,
    fontSize = 12.sp,
    letterSpacing = if (mini) 0.06.em else letterSpacing,
    color = cardGold,
    shadow = Shadow(gold.a(if (foil) 0.5f else 0.4f), blurRadius = 10f)
  )
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    Text("·", style = style, modifier = Modifier.padding(end = dotGap).graphicsLayer { alpha = 0.7f })
    Text(text.uppercase(), style = style, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
    Text("·", style = style, modifier = Modifier.padding(start = dotGap).graphicsLayer { alpha = 0.7f })
  }
}

@Composable
private fun CardArt(
  slug: String,
  pile: Pile,
  foil: Boolean,
  hearts: State<Float>,
  modifier: Modifier,
  mini: Boolean = false,
  emojiSize: Dp = 88.dp
) {
  val cards = appColors.cards
  val tint = pileGradient(pile)[0]
  val artShape = if (mini) MiniArtShape else ArtShape
  val artRadius = if (mini) 6.dp else 10.dp
  Box(
    modifier = modifier
      .then(
        if (foil) {
          Modifier.dropShadow(artShape, androidx.compose.ui.graphics.shadow.Shadow(if (mini) 10.dp else 24.dp, gold.a(0.3f)))
        } else {
          Modifier
        }
      )
      .clip(artShape)
      .drawWithCache {
        val stripes = Brush.linearGradient(
          0f to Color.Transparent,
          22f / 24f to Color.Transparent,
          22f / 24f to Color.White.a(0.03f),
          1f to Color.White.a(0.03f),
          start = Offset.Zero,
          end = Offset(24.dp.toPx() / SQRT2, -24.dp.toPx() / SQRT2),
          tileMode = TileMode.Repeated
        )
        val heartTile = if (mini) MiniHeartTile else 44.dp
        val heart = heartPath(heartTile.toPx())
        val wash = if (foil) {
          cssLinearGradient(160f, size, 0f to goldPale.a(0.15f), 1f to cards.shade(0.35f))
        } else {
          cssLinearGradient(160f, size, 0f to tint.a(0.2f), 1f to cards.shade(0.25f))
        }
        val glow = cssRadialGradient(Offset(0.5f, 0.45f), size, if (foil) goldPale.a(0.35f) else tint.a(0.4f), 0.7f)
        onDrawBehind {
          drawRect(wash)
          drawRect(glow)
          drawRect(stripes)
          // The mini layer travels nine tiles by six in its loop, the full one three by two.
          if (foil) drawHearts(heart, if (mini) hearts.value * 3f else hearts.value, heartTile)
          val ring = if (foil) 1.5.dp.toPx() else 1.dp.toPx()
          drawRoundRect(
            color = cards.gold.a(if (foil) 0.75f else 0.35f),
            topLeft = Offset(ring / 2, ring / 2),
            size = Size(size.width - ring, size.height - ring),
            cornerRadius = CornerRadius(artRadius.toPx() - ring / 2),
            style = Stroke(ring)
          )
        }
      }
      .innerShadow(
        artShape,
        androidx.compose.ui.graphics.shadow.Shadow(
          radius = 10.dp,
          color = cards.shade(if (foil) 0.4f else 0.35f),
          offset = DpOffset(0.dp, 2.dp)
        )
      ),
    contentAlignment = Alignment.Center
  ) {
    if (mini) {
      // A grid of blurred shadows would cost a render layer per tile: the
      // small emoji goes without.
      EmojiImage(slug = slug, modifier = Modifier.size(36.dp))
    } else {
      ShadowedEmoji(slug, shadow = cards.shade(0.5f), size = emojiSize)
    }
  }
}

/** The emoji at the web's `--icon-xl` size, with its soft drop shadow. */
@Composable
private fun BoxScope.ShadowedEmoji(slug: String, shadow: Color, size: Dp = 88.dp) {
  // Blur needs RenderEffect (Android 12); older phones get the emoji alone.
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    EmojiImage(
      slug = slug,
      modifier = Modifier
        .align(Alignment.Center)
        .offset(y = 6.dp)
        .size(size)
        .blur(14.dp, BlurredEdgeTreatment.Unbounded),
      colorFilter = ColorFilter.tint(shadow)
    )
  }
  EmojiImage(slug = slug, modifier = Modifier.align(Alignment.Center).size(size))
}


@Composable
private fun Divider(foil: Boolean, modifier: Modifier, heartSize: Dp = 16.dp, gap: Dp = 10.dp) {
  val line = Brush.horizontalGradient(
    listOf(Color.Transparent, appColors.cards.gold.a(if (foil) 0.8f else 0.55f), Color.Transparent)
  )
  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(heartSize),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(Modifier.weight(1f).height(1.dp).background(line))
    Image(
      painter = painterResource(R.drawable.ic_heart_gold),
      contentDescription = null,
      modifier = Modifier.padding(horizontal = gap).size(heartSize)
    )
    Box(Modifier.weight(1f).height(1.dp).background(line))
  }
}

private class SparkleSpot(val x: Float, val y: Float, val fromRight: Boolean, val sizeDp: Float, val delay: Float)

// Positions and delays of the six sparkles of `.foil-sparkle:nth-child(n)`.
private val SparkleSpots = listOf(
  SparkleSpot(0.12f, 0.09f, false, 14f, 0f),
  SparkleSpot(0.16f, 0.06f, true, 12f, 1.3f),
  SparkleSpot(0.05f, 0.44f, true, 10f, 0.7f),
  SparkleSpot(0.07f, 0.56f, false, 14f, 2.2f),
  SparkleSpot(0.22f, 0.82f, true, 11f, 1.7f),
  SparkleSpot(0.14f, 0.88f, false, 9f, 0.4f)
)

private val SparkleColor = Color(0xFFFFF5D0)

@Composable
private fun Sparkles(clock: State<Float>, reduced: Boolean) {
  Canvas(Modifier.fillMaxSize()) {
    val star = starPath()
    for (spot in SparkleSpots) {
      val s = spot.sizeDp.dp.toPx()
      val left = if (spot.fromRight) size.width * (1f - spot.x) - s else size.width * spot.x
      val top = size.height * spot.y
      // foil-twinkle: hidden, then grows and turns half a turn to full
      // brightness between 42 % and 58 % of its 2.6 s loop.
      val (alpha, scale, turn) = if (reduced) {
        Triple(0.6f, 1f, 0f)
      } else {
        val t = ((clock.value * 2.6f - spot.delay) / 2.6f).mod(1f)
        when {
          t < 0.42f -> EaseInOut.transform(t / 0.42f).let { Triple(it, 0.3f + 0.7f * it, 180f * it) }
          t < 0.58f -> Triple(1f, 1f, 180f)
          else -> EaseInOut.transform((1f - t) / 0.42f).let { Triple(it, 0.3f + 0.7f * it, 180f * it) }
        }
      }
      if (alpha <= 0.01f) continue
      val center = Offset(left + s / 2, top + s / 2)
      drawCircle(
        brush = Brush.radialGradient(
          listOf(goldPale.a(0.9f * alpha), Color.Transparent),
          center = center,
          radius = s
        ),
        radius = s,
        center = center
      )
      translate(center.x, center.y) {
        rotate(turn, Offset.Zero) {
          scale(scale * s / 20f, scale * s / 20f, Offset.Zero) {
            translate(-10f, -10f) {
              drawPath(star, SparkleColor.a(alpha))
            }
          }
        }
      }
    }
  }
}

/** The idle glint that sweeps across the face every 6.5 seconds. */
@Composable
private fun BoxScope.Shine(progress: State<Float>, holoAlpha: () -> Float) {
  Canvas(Modifier.matchParentSize()) {
    val p = progress.value
    // The tilt reflections take over from the idle glint while they show.
    val alpha = 1f - holoAlpha()
    if (p <= 0f || p >= 1f || alpha <= 0f) return@Canvas
    val bandWidth = size.width * 0.55f
    drawSkewedBand(
      left = bandWidth * (-1.8f + 4.4f * p),
      bandWidth = bandWidth,
      lean = SKEW_14,
      alpha = alpha,
      stops = arrayOf(
        0f to Color.Transparent,
        0.28f to Color.White.a(0.05f),
        0.44f to goldPale.a(0.14f),
        0.5f to gold.a(0.30f),
        0.56f to goldPale.a(0.14f),
        0.72f to Color.White.a(0.05f),
        1f to Color.Transparent
      )
    )
  }
}

/** The light streak that sweeps the face as the card turns over. */
@Composable
private fun BoxScope.Streak(progress: () -> Float) {
  Canvas(Modifier.matchParentSize()) {
    val p = progress()
    if (p < 0f || p >= 1f) return@Canvas
    val bandWidth = size.width * 0.45f
    drawSkewedBand(
      left = size.width * (-0.6f + 1.9f * p),
      bandWidth = bandWidth,
      lean = SKEW_12,
      alpha = 1f,
      stops = arrayOf(
        0f to Color.Transparent,
        0.45f to Color.White.a(0.28f),
        0.5f to goldPale.a(0.5f),
        0.55f to Color.White.a(0.28f),
        1f to Color.Transparent
      ),
      screen = false
    )
  }
}

/**
 * The reflections that follow the tilt: a gold glare under the light point
 * and an iridescent band whose angle turns with it.
 */
@Composable
private fun BoxScope.Holo(point: () -> Offset, alpha: () -> Float) {
  Canvas(Modifier.matchParentSize()) {
    val a = alpha()
    if (a <= 0f) return@Canvas
    val p = point()
    val center = Offset(p.x * size.width, p.y * size.height)
    val reach = max(
      max(hypot(center.x, center.y), hypot(size.width - center.x, center.y)),
      max(hypot(center.x, size.height - center.y), hypot(size.width - center.x, size.height - center.y))
    )
    drawRect(
      Brush.radialGradient(
        0f to gold.a(0.22f * a),
        0.2f to gold.a(0.11f * a),
        0.38f to gold.a(0.04f * a),
        0.58f to Color.Transparent,
        center = center,
        radius = reach
      )
    )
    drawRect(
      cssLinearGradient(
        p.x * 100f - 45f,
        size,
        0f to Color.Transparent,
        0.28f to Color.Transparent,
        0.45f to gold.a(0.22f * a),
        0.55f to accent2.a(0.20f * a),
        0.62f to violet.a(0.15f * a),
        0.78f to Color.Transparent,
        1f to Color.Transparent
      ),
      blendMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) BlendMode.Overlay else BlendMode.SrcOver
    )
  }
}

/** A band skewed around the vertical center, overshooting the top and bottom. */
private fun DrawScope.drawSkewedBand(
  left: Float,
  bandWidth: Float,
  lean: Float,
  alpha: Float,
  stops: Array<Pair<Float, Color>>,
  screen: Boolean = true
) {
  val top = -0.2f * size.height
  val bottom = 1.2f * size.height
  val cy = size.height / 2
  // skewX(-n deg): the top leans right, the bottom left.
  val path = Path().apply {
    moveTo(left - lean * (top - cy), top)
    lineTo(left + bandWidth - lean * (top - cy), top)
    lineTo(left + bandWidth - lean * (bottom - cy), bottom)
    lineTo(left - lean * (bottom - cy), bottom)
    close()
  }
  drawPath(
    path,
    Brush.horizontalGradient(*stops, startX = left, endX = left + bandWidth),
    alpha = alpha,
    blendMode = if (screen && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) BlendMode.Screen else BlendMode.SrcOver
  )
}

private val SKEW_14 = kotlin.math.tan(14.0 * PI / 180.0).toFloat()
private val SKEW_12 = kotlin.math.tan(12.0 * PI / 180.0).toFloat()
private const val SQRT2 = 1.4142135f

@Composable
private fun androidx.compose.animation.core.InfiniteTransition.loopOrStill(
  still: Boolean,
  durationMillis: Int,
  label: String
): State<Float> = if (still) {
  remember { mutableFloatStateOf(0f) }
} else {
  animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(durationMillis, easing = LinearEasing)),
    label = label
  )
}

/** The three inset rings of `.card-face`: gold, a band, then gold again. */
private fun DrawScope.drawFaceRim(cards: CardPalette, cornerRadius: Dp = 22.dp) {
  val radius = cornerRadius.toPx()
  fun ring(inset: Float, width: Float, color: Color) {
    val half = width / 2
    drawRoundRect(
      color = color,
      topLeft = Offset(inset + half, inset + half),
      size = Size(size.width - 2 * (inset + half), size.height - 2 * (inset + half)),
      cornerRadius = CornerRadius(max(0f, radius - inset - half)),
      style = Stroke(width)
    )
  }
  ring(0f, 1.5.dp.toPx(), cards.gold.a(0.4f))
  ring(1.5.dp.toPx(), 2.5.dp.toPx(), cards.rim)
  ring(4.dp.toPx(), 1.5.dp.toPx(), cards.gold.a(0.6f))
}

private val FoilBorderStops = arrayOf(
  0f to gold,
  0.25f to goldPale,
  0.4f to gold,
  0.55f to homePileGradient[0],
  0.7f to gold,
  0.85f to goldPale,
  1f to gold
)

private fun DrawScope.drawFrame(cards: CardPalette, foil: Boolean, borderClock: Float, cornerRadius: Dp = 8.dp) {
  val radius = CornerRadius(cornerRadius.toPx())
  drawRoundRect(
    Brush.verticalGradient(
      0f to cards.gold.a(0.04f),
      0.25f to Color.Transparent,
      0.8f to Color.Transparent,
      1f to cards.gold.a(0.04f)
    ),
    cornerRadius = radius
  )
  val width = if (foil) 2.dp.toPx() else 1.dp.toPx()
  val brush = if (foil) {
    // The web slides a 200 % gradient along its 130 degree axis every 4 s.
    val length = cssGradientLength(130f, size) * 2f
    val dir = cssDirection(130f)
    val start = Offset(size.width / 2, size.height / 2) - dir * (length / 4) - dir * (borderClock * length)
    Brush.linearGradient(*FoilBorderStops, start = start, end = start + dir * length, tileMode = TileMode.Repeated)
  } else {
    Brush.verticalGradient(
      0f to cards.gold.a(0.45f),
      0.08f to cards.gold.a(0.15f),
      0.92f to cards.gold.a(0.10f),
      1f to cards.gold.a(0.45f)
    )
  }
  drawRoundRect(
    brush = brush,
    topLeft = Offset(width / 2, width / 2),
    size = Size(size.width - width, size.height - width),
    cornerRadius = CornerRadius(radius.x - width / 2),
    style = Stroke(width)
  )
}

private fun DrawScope.drawHearts(heart: Path, clock: Float, tileSize: Dp = 44.dp) {
  val tile = tileSize.toPx()
  // The web layer travels 132 by 88 px in 20 s: three tiles across, two down,
  // so the pattern loops seamlessly.
  val dx = (clock * 3f * tile) % tile
  val dy = (clock * 2f * tile) % tile
  val blend = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) BlendMode.Overlay else BlendMode.SrcOver
  val color = if (blend == BlendMode.Overlay) Color.White.a(0.35f) else Color.White.a(0.16f)
  val inset = 2.dp.toPx()
  clipRect(inset, inset, size.width - inset, size.height - inset) {
    var y = dy - tile
    while (y < size.height) {
      var x = dx - tile
      while (x < size.width) {
        translate(x, y) { drawPath(heart, color, blendMode = blend) }
        x += tile
      }
      y += tile
    }
  }
}

/** The heart of the web's foil pattern, in a [tile] by [tile] square. */
private fun heartPath(tile: Float): Path {
  val k = tile / 44f
  return Path().apply {
    moveTo(22f * k, 33f * k)
    cubicTo(11f * k, 26f * k, 5f * k, 18f * k, 12f * k, 12f * k)
    cubicTo(16f * k, 8f * k, 21f * k, 10f * k, 22f * k, 15f * k)
    cubicTo(23f * k, 10f * k, 28f * k, 8f * k, 32f * k, 12f * k)
    cubicTo(39f * k, 18f * k, 33f * k, 26f * k, 22f * k, 33f * k)
    close()
  }
}

/** Four-pointed sparkle in a 20 by 20 box. */
private fun starPath() = Path().apply {
  moveTo(10f, 0f)
  lineTo(11f, 9f)
  lineTo(20f, 10f)
  lineTo(11f, 11f)
  lineTo(10f, 20f)
  lineTo(9f, 11f)
  lineTo(0f, 10f)
  lineTo(9f, 9f)
  close()
}

// CSS angles: 0 deg points up, 90 deg right, measured clockwise.
private fun cssDirection(angle: Float): Offset {
  val r = angle * PI.toFloat() / 180f
  return Offset(sin(r), -cos(r))
}

private fun cssGradientLength(angle: Float, size: Size): Float {
  val r = angle * PI.toFloat() / 180f
  return abs(size.width * sin(r)) + abs(size.height * cos(r))
}

/** `linear-gradient(<angle>deg, ...)` over [size], with CSS geometry. */
internal fun cssLinearGradient(angle: Float, size: Size, vararg stops: Pair<Float, Color>): Brush {
  val dir = cssDirection(angle)
  val half = cssGradientLength(angle, size) / 2f
  val center = Offset(size.width / 2, size.height / 2)
  return Brush.linearGradient(*stops, start = center - dir * half, end = center + dir * half)
}

/**
 * `radial-gradient(circle at x% y%, color, transparent <fade>)`: a circle
 * reaching the farthest corner, fading out at [fade] of that radius.
 */
internal fun cssRadialGradient(at: Offset, size: Size, color: Color, fade: Float): Brush {
  val center = Offset(at.x * size.width, at.y * size.height)
  val radius = max(
    max(hypot(center.x, center.y), hypot(size.width - center.x, center.y)),
    max(hypot(center.x, size.height - center.y), hypot(size.width - center.x, size.height - center.y))
  )
  return Brush.radialGradient(
    0f to color,
    fade to color.copy(alpha = 0f),
    center = center,
    radius = radius.coerceAtLeast(1f)
  )
}

private var grainImage: ImageBitmap? = null

/**
 * The web's film grain (`--grain`): sparse dark specks on a 200 px tile,
 * generated once with a fixed seed so every card shows the same texture.
 */
internal fun grainBrush(): Brush {
  val image = grainImage ?: run {
    val side = 200
    val pixels = IntArray(side * side)
    val random = Random(11)
    for (i in pixels.indices) {
      val noise = random.nextFloat()
      // feColorMatrix alpha = 0.9 * noise - 0.36 keeps only the darker specks.
      val alpha = (0.9f * noise - 0.36f).coerceIn(0f, 1f) * 0.35f
      pixels[i] = ((alpha * 255).toInt() shl 24)
    }
    android.graphics.Bitmap.createBitmap(pixels, side, side, android.graphics.Bitmap.Config.ARGB_8888)
      .asImageBitmap()
      .also { grainImage = it }
  }
  return ShaderBrush(ImageShader(image, TileMode.Repeated, TileMode.Repeated))
}
