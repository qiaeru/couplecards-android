package com.qiaeru.couplecards.ui.collection

import androidx.compose.animation.core.Animatable
import com.qiaeru.couplecards.ui.theme.appColors
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.deck.textFor
import com.qiaeru.couplecards.draw.discoveredIds
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.card.MiniCardFront
import com.qiaeru.couplecards.ui.common.EmptyState
import com.qiaeru.couplecards.ui.common.cardLanguage
import com.qiaeru.couplecards.ui.common.FilterChips
import com.qiaeru.couplecards.ui.common.SurfaceBorder
import com.qiaeru.couplecards.ui.common.TabScreen
import com.qiaeru.couplecards.ui.common.TextColor
import com.qiaeru.couplecards.ui.common.TextMuted
import com.qiaeru.couplecards.ui.common.TextSoft
import com.qiaeru.couplecards.ui.common.rememberPressScale
import com.qiaeru.couplecards.ui.feedback.rememberReducedMotion
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.CardPalette
import com.qiaeru.couplecards.ui.theme.FrauncesDisplay
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.accent2
import com.qiaeru.couplecards.ui.theme.gold
import com.qiaeru.couplecards.ui.theme.primary
import kotlin.random.Random
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.shadow.Shadow as ShadowSpec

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
  val language = cardLanguage()
  val discovered = discoveredIds(uiState.playerState.history)
  val banned = uiState.bannedIds
  val scoped = scopeCards(uiState.cards, filter, discovered, banned)
  val progress = collectionProgress(scoped, discovered)
  val results = searchCards(scoped, query, discovered, language)

  // The card drawn last pulses once the user arrives, so it is easy to find.
  val freshId = remember { uiState.playerState.history.firstOrNull()?.cardId }

  TabScreen(title = stringResource(R.string.collection_title), onBack = onBack) { contentPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(contentPadding)
        .padding(horizontal = 16.dp)
    ) {
      Column(
        modifier = Modifier.padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Counter(seen = progress.seen, total = progress.total)
        ProgressBar(if (progress.total == 0) 0f else progress.seen.toFloat() / progress.total)
        SearchField(query = query, onQueryChange = { query = it })
        if (query.isNotBlank()) {
          val count = results.size
          Text(
            text = pluralStringResource(R.plurals.collection_search_results, count, count),
            style = TextStyle(fontFamily = Inter, fontSize = 12.sp, color = TextMuted),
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
      }
      if (results.isEmpty()) {
        if (query.isNotBlank()) {
          EmptyState(
            title = stringResource(R.string.collection_search_empty_title),
            hint = stringResource(R.string.collection_search_empty_hint),
            icon = "🎴",
            actionLabel = stringResource(R.string.collection_search_clear),
            onAction = { query = "" }
          )
        } else {
          EmptyState(
            title = stringResource(R.string.collection_empty_filter_title),
            hint = stringResource(R.string.collection_empty_filter_hint),
            icon = "🎴",
            actionLabel = stringResource(R.string.common_showAll),
            onAction = { viewModel.setCollectionFilter(CollectionFilter.ALL) }
          )
        }
      } else {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 108.dp),
          modifier = Modifier.weight(1f),
          // Room for the halos and the fresh ring, which draw past the tiles.
          contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(results, key = { it.id }) { card ->
            CollectionTile(
              card = card,
              discovered = card.id in discovered,
              banned = card.id in banned,
              fresh = card.id == freshId,
              language = language,
              onClick = { onOpenPreview(card.id) }
            )
          }
        }
      }
    }
  }
}

/** "12 / 80 discovered", with a slot-machine roll of the count on arrival. */
@Composable
private fun Counter(seen: Int, total: Int) {
  val reduced = rememberReducedMotion()
  var shown by remember { mutableStateOf(seen.toString()) }
  LaunchedEffect(seen) {
    if (!reduced) {
      val digits = maxOf(seen, 1).toString().length
      val end = System.nanoTime() + 600_000_000L
      while (System.nanoTime() < end) {
        shown = (1..digits).joinToString("") { Random.nextInt(10).toString() }
        delay(45)
      }
    }
    shown = seen.toString()
  }
  val label = stringResource(R.string.collection_counter_label)
  Row(
    modifier = Modifier.clearAndSetSemantics { contentDescription = "$seen / $total $label" },
    verticalAlignment = Alignment.Bottom
  ) {
    Text(
      text = shown,
      modifier = Modifier.alignByBaseline(),
      style = TextStyle(
        fontFamily = FrauncesDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = (-0.01).em,
        color = primary,
        fontFeatureSettings = "tnum",
        shadow = Shadow(primary.copy(alpha = 0.35f), blurRadius = 28f)
      )
    )
    Text(
      text = "/",
      modifier = Modifier.alignByBaseline().padding(horizontal = 5.dp).alpha(0.5f),
      style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Light, fontSize = 18.sp, color = TextSoft)
    )
    Text(
      text = total.toString(),
      modifier = Modifier.alignByBaseline().alpha(0.85f),
      style = TextStyle(
        fontFamily = FrauncesDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = TextColor,
        fontFeatureSettings = "tnum"
      )
    )
    Text(
      text = label.uppercase(),
      modifier = Modifier.alignByBaseline().padding(start = 10.dp),
      style = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 0.18.em,
        color = TextSoft
      )
    )
  }
}

@Composable
private fun ProgressBar(fraction: Float) {
  val reduced = rememberReducedMotion()
  val shown by animateFloatAsState(
    targetValue = fraction,
    animationSpec = if (reduced) snap() else tween(600, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)),
    label = "progress"
  )
  Box(
    Modifier
      .fillMaxWidth()
      .height(6.dp)
      .clip(CircleShape)
      .background(appColors.wash.copy(alpha = 0.08f))
  ) {
    if (shown > 0f) {
      Box(
        Modifier
          .fillMaxWidth(shown)
          .fillMaxHeight()
          .dropShadow(CircleShape, ShadowSpec(12.dp, primary.copy(alpha = 0.45f)))
          .clip(CircleShape)
          .background(Brush.horizontalGradient(listOf(primary, accent2)))
      )
    }
  }
}

/** The pill search field with its magnifier (`.collection-search input`). */
@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
  val placeholder = stringResource(R.string.collection_search)
  val textStyle = TextStyle(fontFamily = Inter, fontSize = 16.sp, color = TextColor)
  val wash = appColors.wash
  BasicTextField(
    value = query,
    onValueChange = onQueryChange,
    modifier = Modifier
      .fillMaxWidth()
      .semantics { contentDescription = placeholder },
    singleLine = true,
    textStyle = textStyle,
    cursorBrush = SolidColor(primary),
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    decorationBox = { field ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 44.dp)
          .clip(CircleShape)
          .background(wash.copy(alpha = 0.06f))
          .border(1.dp, SurfaceBorder, CircleShape)
          .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Canvas(Modifier.size(16.dp)) {
          val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
          val unit = size.width / 24f
          val glass = wash.copy(alpha = 0.5f)
          drawCircle(glass, radius = 8f * unit, center = Offset(11f * unit, 11f * unit), style = stroke)
          drawLine(glass, Offset(21f * unit, 21f * unit), Offset(16.65f * unit, 16.65f * unit), stroke.width, StrokeCap.Round)
        }
        Box(Modifier.weight(1f).padding(start = 8.dp, top = 8.dp, bottom = 8.dp)) {
          if (query.isEmpty()) {
            Text(placeholder, style = textStyle.copy(color = TextMuted), maxLines = 1)
          }
          field()
        }
        if (query.isNotEmpty()) {
          ClearSearchButton(onClick = { onQueryChange("") })
        }
      }
    }
  )
}

@Composable
private fun ClearSearchButton(onClick: () -> Unit) {
  val clearLabel = stringResource(R.string.collection_search_clear)
  Box(
    // 40 dp keeps the 44 dp pill from growing; Compose still extends the
    // touch area to 48 dp.
    modifier = Modifier
      .size(40.dp)
      .clip(CircleShape)
      .clickable(role = Role.Button, onClick = onClick)
      .semantics { contentDescription = clearLabel },
    contentAlignment = Alignment.Center
  ) {
    Text("\u00D7", modifier = Modifier.clearAndSetSemantics {}, style = TextStyle(fontSize = 20.sp, color = TextSoft))
  }
}

private val TileShape = RoundedCornerShape(12.dp)
private fun tileShadow(cards: CardPalette) = ShadowSpec(14.dp, cards.shade(0.35f), offset = DpOffset(0.dp, 4.dp))

// The six foil colors of the web, swept from 135 degrees as its conic halo:
// Compose sweeps from three o'clock, so the stops shift by an eighth turn.
private val FoilColors = listOf(
  Color(0xFFFF8AA3), Color(0xFFFFCE8A), Color(0xFFFFF0A3),
  Color(0xFFB3F5C5), Color(0xFFA3D8FF), Color(0xFFD3A3FF)
)
private val FoilHalo: Brush = run {
  val wrap = lerp(FoilColors[5], FoilColors[0], 0.25f)
  val stops = mutableListOf(0f to wrap)
  FoilColors.forEachIndexed { i, color -> stops += (0.125f + i / 6f) to color }
  stops += 1f to wrap
  Brush.sweepGradient(*stops.toTypedArray())
}

@Composable
private fun CollectionTile(
  card: Card,
  discovered: Boolean,
  banned: Boolean,
  fresh: Boolean,
  language: String,
  onClick: () -> Unit
) {
  val reduced = rememberReducedMotion()
  val colors = appColors
  val cards = colors.cards
  if (!discovered) {
    val lockedLabel = stringResource(R.string.collection_tile_locked_label)
    val breathe = if (card.foil && !reduced) {
      rememberInfiniteTransition(label = "locked").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(tween(3_500, easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)), RepeatMode.Reverse),
        label = "breathe"
      )
    } else {
      null
    }
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(5f / 7f)
        .then(
          if (card.foil) {
            Modifier.dropShadow(RoundedCornerShape(14.dp)) {
              radius = 3.dp.toPx()
              spread = 2.dp.toPx()
              brush = FoilHalo
              alpha = breathe?.value ?: 0.5f
            }
          } else {
            Modifier.border(1.dp, SurfaceBorder, TileShape)
          }
        )
        .dropShadow(TileShape, tileShadow(cards))
        .clip(TileShape)
        .background(Brush.radialGradient(listOf(cards.locked.copy(alpha = 0.85f), cards.locked.copy(alpha = 0.95f))))
        .semantics { contentDescription = lockedLabel },
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = stringResource(R.string.collection_tile_locked_placeholder),
        modifier = Modifier.clearAndSetSemantics {},
        style = TextStyle(
          fontFamily = Inter,
          fontWeight = FontWeight.Bold,
          fontSize = 44.sp,
          color = cards.lockedMark
        )
      )
    }
    return
  }
  val title = card.textFor(language).title
  val tileDescription = stringResource(
    when {
      banned && card.foil -> R.string.collection_tile_bannedRare_label
      banned -> R.string.collection_tile_banned_label
      card.foil -> R.string.collection_tile_drawnRare_label
      else -> R.string.collection_tile_drawn_label
    },
    title
  )
  // Four gold pulses of 2.2 s, then the ring fades out (`.is-fresh`).
  val pulse = remember { Animatable(0f) }
  if (fresh) {
    LaunchedEffect(Unit) {
      if (!reduced) pulse.animateTo(4f, tween(8_800, easing = LinearEasing))
    }
  }
  val interaction = remember { MutableInteractionSource() }
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .aspectRatio(5f / 7f)
      .scale(rememberPressScale(interaction))
      .then(if (fresh) Modifier.freshRing(pulse, reduced) else Modifier)
      .dropShadow(TileShape, tileShadow(cards))
      .clickable(interactionSource = interaction, indication = null, onClick = onClick)
      .clearAndSetSemantics {
        contentDescription = tileDescription
        role = Role.Button
      }
  ) {
    MiniCardFront(
      card = card,
      label = pileLabel(card.pile),
      title = title,
      modifier = Modifier
        .fillMaxSize()
        .then(if (banned) Modifier.graphicsLayer { alpha = 0.55f }.desaturate(0.65f) else Modifier)
    )
    if (banned) {
      Canvas(Modifier.fillMaxSize(0.55f).align(Alignment.Center)) {
        val unit = size.width / 24f
        val stroke = 3f * unit
        for (glow in listOf(true, false)) {
          val color = if (glow) colors.danger.copy(alpha = 0.35f) else colors.dangerBright
          val width = if (glow) stroke * 2.6f else stroke
          drawLine(color, Offset(5f * unit, 5f * unit), Offset(19f * unit, 19f * unit), width, StrokeCap.Round)
          drawLine(color, Offset(19f * unit, 5f * unit), Offset(5f * unit, 19f * unit), width, StrokeCap.Round)
        }
      }
    }
  }
}

/** The gold ring of the freshly drawn tile: its offset and glow breathe with [pulse]. */
private fun Modifier.freshRing(pulse: Animatable<Float, *>, reduced: Boolean): Modifier =
  dropShadow(TileShape) {
    val k = ringPhase(pulse.value, reduced)
    radius = 18.dp.toPx()
    spread = 4.dp.toPx()
    color = gold.copy(alpha = 0.55f)
    alpha = if (reduced || pulse.value >= 4f) 0f else k
  }.drawWithContent {
    drawContent()
    val k = ringPhase(pulse.value, reduced)
    val done = !reduced && pulse.value >= 4f
    if (!done) {
      val offset = if (reduced) 2.dp.toPx() else (1f + 2f * k) * 1.dp.toPx()
      val alpha = if (reduced) 0.85f else 0.55f + 0.4f * k
      val width = 2.dp.toPx()
      val grow = offset + width / 2
      drawRoundRect(
        color = gold.copy(alpha = alpha),
        topLeft = Offset(-grow, -grow),
        size = Size(size.width + 2 * grow, size.height + 2 * grow),
        cornerRadius = CornerRadius(12.dp.toPx() + grow),
        style = Stroke(width)
      )
    }
  }

private val RingEasing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/** 0 at the start and end of each 2.2 s cycle, 1 in the middle, eased. */
private fun ringPhase(pulse: Float, reduced: Boolean): Float {
  if (reduced) return 0f
  val t = pulse % 1f
  val tri = if (t < 0.5f) t * 2f else (1f - t) * 2f
  return RingEasing.transform(tri)
}

/** `filter: saturate(amount)` through a color matrix layer. */
private fun Modifier.desaturate(amount: Float): Modifier = drawWithCache {
  val paint = androidx.compose.ui.graphics.Paint().apply {
    colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(amount) })
  }
  onDrawWithContent {
    drawIntoCanvas { canvas ->
      canvas.saveLayer(Rect(Offset.Zero, size), paint)
      drawContent()
      canvas.restore()
    }
  }
}
