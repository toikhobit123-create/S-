package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BoardSlotId
import com.example.model.BoardSpecs
import com.example.model.PlacedUnit
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.BenchSlotBorder
import com.example.ui.theme.BenchSlotFill
import com.example.ui.theme.HextechCyan
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BenchBar(
  benchUnits: Map<BoardSlotId.Bench, PlacedUnit>,
  selectedSlot: BoardSlotId?,
  isDeployOrMoveTarget: Boolean,
  isSwapTargetActive: Boolean,
  onBenchSlotTapped: (BoardSlotId.Bench) -> Unit,
  compactLandscape: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("bench_container"),
    shape = RoundedCornerShape(if (compactLandscape) 10.dp else 14.dp),
    color = ArenaSurfaceElevated.copy(alpha = 0.88f),
    border = BorderStroke(1.dp, SovereignGold.copy(alpha = if (compactLandscape) 0.45f else 0.35f)),
  ) {
    Column(
      modifier =
        Modifier.padding(
          horizontal = if (compactLandscape) 5.dp else 8.dp,
          vertical = if (compactLandscape) 4.dp else 6.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(if (compactLandscape) 2.dp else 5.dp),
    ) {
      if (!compactLandscape) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.bench_label),
            style = MaterialTheme.typography.labelMedium,
            color = SovereignGold,
          )
          Text(
            text = "${benchUnits.size} / ${BoardSpecs.BENCH_SIZE}",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (compactLandscape) 3.dp else 4.dp),
      ) {
        for (index in 0 until BoardSpecs.BENCH_SIZE) {
          val slot = BoardSlotId.Bench(index)
          val unit = benchUnits[slot]
          val isSelected = selectedSlot == slot
          val isTargetHighlight =
            (isDeployOrMoveTarget && unit == null) ||
              (isSwapTargetActive && unit != null && !isSelected)

          BenchSlotCell(
            slot = slot,
            unit = unit,
            isSelected = isSelected,
            isTargetHighlight = isTargetHighlight,
            compact = compactLandscape,
            onClick = { onBenchSlotTapped(slot) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun BenchSlotCell(
  slot: BoardSlotId.Bench,
  unit: PlacedUnit?,
  isSelected: Boolean,
  isTargetHighlight: Boolean,
  compact: Boolean = false,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor by
    animateColorAsState(
      targetValue =
        when {
          isSelected -> SovereignGold
          isTargetHighlight -> HextechCyan
          unit != null -> unit.champion.costColor.copy(alpha = 0.9f)
          else -> if (compact) SovereignGold.copy(alpha = 0.42f) else BenchSlotBorder.copy(alpha = 0.55f)
        },
      label = "benchBorderColor",
    )

  val fillColor by
    animateColorAsState(
      targetValue =
        when {
          isSelected -> SovereignGold.copy(alpha = 0.22f)
          isTargetHighlight -> HextechCyan.copy(alpha = 0.14f)
          unit != null -> unit.champion.costColor.copy(alpha = 0.2f)
          else -> BenchSlotFill
        },
      label = "benchFillColor",
    )

  val cellDesc =
    if (unit != null) {
      "${slot.displayLabelVi()}: ${unit.champion.name} ${unit.clampedStar} sao"
    } else {
      "${slot.displayLabelVi()}: Ô trống"
    }

  val interactionSource = remember { MutableInteractionSource() }

  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(if (compact) 6.dp else 8.dp))
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true, color = SovereignGold),
          role = Role.Button,
          onClick = onClick,
        )
        .semantics { contentDescription = cellDesc }
        .testTag("bench_${slot.index}"),
    shape = RoundedCornerShape(if (compact) 6.dp else 8.dp),
    color = fillColor,
    border = BorderStroke(if (isSelected || isTargetHighlight) 2.dp else 1.dp, borderColor),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(2.dp)) {
      if (unit != null) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
          Box(contentAlignment = Alignment.TopCenter) {
            ChampionAvatar(
              champion = unit.champion,
              size = if (compact) 20.dp else 22.dp,
              monogramFontSize = 7.5.sp,
              borderWidth = 1.dp,
              modifier = Modifier.padding(top = 4.dp),
            )
            Text(
              text = PlacedUnit.starText(unit.clampedStar),
              style = MaterialTheme.typography.labelSmall,
              color = PlacedUnit.starColor(unit.clampedStar),
              fontSize = if (unit.clampedStar >= 4) 5.5.sp else 6.5.sp,
              lineHeight = 7.sp,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
              softWrap = false,
              modifier =
                Modifier
                  .background(ArenaObsidian.copy(alpha = 0.88f), RoundedCornerShape(4.dp))
                  .padding(horizontal = 2.dp),
            )
          }
          Text(
            text = unit.champion.shortName,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            fontSize = if (compact) 6.5.sp else 7.5.sp,
            lineHeight = 8.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
      } else {
        Text(
          text = "${slot.index + 1}",
          style = MaterialTheme.typography.labelSmall,
          color = if (isTargetHighlight) HextechCyan else TextMuted,
        )
      }
    }
  }
}
