package com.qiaeru.couplecards.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.ui.theme.FrauncesLogo
import com.qiaeru.couplecards.ui.theme.primary

/** The Couplecards wordmark: the pink logo mark and the name in Fraunces. Decorative. */
@Composable
internal fun Logo(modifier: Modifier = Modifier, fontSize: TextUnit = 36.sp, glow: Boolean = false) {
  Row(
    modifier = modifier.clearAndSetSemantics {},
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // In dp from the sp size, so the mark grows with the system font scale.
    val iconSize = with(LocalDensity.current) { (fontSize * 1.05f).toDp() }
    Image(
      painter = painterResource(R.drawable.ic_logo),
      contentDescription = null,
      modifier = Modifier.size(iconSize)
    )
    Text(
      text = stringResource(R.string.app_name),
      style = TextStyle(
        fontFamily = FrauncesLogo,
        fontSize = fontSize,
        lineHeight = 1.em,
        letterSpacing = (-0.025).em,
        color = primary,
        // The home title carries a soft pink glow; the draw title does not.
        shadow = if (glow) Shadow(primary.copy(alpha = 0.3f), Offset(0f, 2f), 8f) else null
      )
    )
  }
}
