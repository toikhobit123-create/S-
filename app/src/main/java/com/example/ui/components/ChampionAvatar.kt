package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChampionDef
import com.example.ui.theme.TextPrimary

@Composable
fun ChampionAvatar(
  champion: ChampionDef,
  size: Dp,
  monogramFontSize: TextUnit = 10.sp,
  borderWidth: Dp = 1.5.dp,
  modifier: Modifier = Modifier,
) {
  val costColor = champion.costColor
  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(costColor.copy(alpha = 0.28f))
        .border(borderWidth, costColor.copy(alpha = 0.9f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    val portraitId = champion.portraitResId
    if (portraitId != null) {
      Image(
        painter = painterResource(id = portraitId),
        contentDescription = champion.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Text(
        text = champion.monogram,
        color = TextPrimary,
        fontSize = monogramFontSize,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
      )
    }
  }
}
