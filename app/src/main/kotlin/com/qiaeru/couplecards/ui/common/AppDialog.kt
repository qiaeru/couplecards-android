package com.qiaeru.couplecards.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.qiaeru.couplecards.ui.theme.FrauncesDisplay
import com.qiaeru.couplecards.ui.theme.appColors

/**
 * A dialog in the app's own finish rather than Material's grey sheet: the
 * parchment tile, a Fraunces title over the gold heart divider, then the
 * content (scrolling when tall) and the actions on the end side.
 */
@Composable
internal fun AppDialog(
  title: String,
  onDismiss: () -> Unit,
  actions: (@Composable RowScope.() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .widthIn(max = 420.dp)
        .fillMaxWidth()
        .tileSurface(RadiusLg, ShadowLg, appColors.surfaceSolid)
        .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
      Text(
        text = title,
        modifier = Modifier
          .fillMaxWidth()
          .semantics { heading() },
        style = TextStyle(
          fontFamily = FrauncesDisplay,
          fontWeight = FontWeight.SemiBold,
          fontSize = 24.sp,
          color = TextColor,
          textAlign = TextAlign.Center
        )
      )
      HeartDivider()
      Column(
        modifier = Modifier
          .weight(1f, fill = false)
          .verticalScroll(rememberScrollState()),
        content = content
      )
      if (actions != null) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
          verticalAlignment = Alignment.CenterVertically,
          content = actions
        )
      }
    }
  }
}
