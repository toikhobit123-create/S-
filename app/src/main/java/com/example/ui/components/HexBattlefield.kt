package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActiveSkillCast
import com.example.model.ActiveUnitBuff
import com.example.model.BoardSide
import com.example.model.BoardSlotId
import com.example.model.BoardSpecs
import com.example.model.PlacedUnit
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.Cost2Color
import com.example.ui.theme.EnemyZoneBorder
import com.example.ui.theme.EnemyZoneFill
import com.example.ui.theme.HextechCyan
import com.example.ui.theme.PlayerZoneBorder
import com.example.ui.theme.PlayerZoneFill
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object PointyHexShape : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val path = createPointyHexPath(size.width, size.height)
    return Outline.Generic(path)
  }
}

fun createPointyHexPath(width: Float, height: Float): Path {
  val cx = width / 2f
  val cy = height / 2f
  val rx = width / 2f
  val ry = height / 2f
  val path = Path()
  for (i in 0 until 6) {
    // -90 deg starts at top point for pointy-top hex
    val angleRad = Math.toRadians((-90 + i * 60).toDouble())
    val x = cx + (rx * cos(angleRad)).toFloat()
    val y = cy + (ry * sin(angleRad)).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  return path
}

@Composable
fun HexBattlefield(
  boardUnits: Map<BoardSlotId.Hex, PlacedUnit>,
  activeBuffs: Map<String, ActiveUnitBuff> = emptyMap(),
  activeCasts: List<ActiveSkillCast> = emptyList(),
  selectedSlot: BoardSlotId?,
  isDeployOrMoveTarget: Boolean,
  isSwapTargetActive: Boolean,
  onHexTapped: (BoardSlotId.Hex) -> Unit,
  isLandscape: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top Enemy Zone Badge
    ZoneHeaderStrip(
      label = stringResource(R.string.zone_enemy_label),
      count = boardUnits.keys.count { it.side == BoardSide.ENEMY },
      accentColor = EnemyZoneBorder,
      compact = isLandscape,
      modifier = Modifier.padding(bottom = if (isLandscape) 2.dp else 4.dp),
    )

    // 7x8 Staggered Hexagonal Battlefield (56 cells: 28 Enemy + 28 Player)
    BoxWithConstraints(
      modifier =
        Modifier
          .fillMaxWidth()
          .weight(1f, fill = false),
      contentAlignment = Alignment.Center,
    ) {
      val density = LocalDensity.current
      val maxWidthPx = with(density) { maxWidth.toPx() }
      val maxHeightPx = with(density) { maxHeight.toPx() }

      val hGapPx = with(density) { (if (isLandscape) 2.5.dp else 3.dp).toPx() }
      val vGapPx = with(density) { (if (isLandscape) 1.5.dp else 2.dp).toPx() }
      val midDividerGapPx = with(density) { (if (isLandscape) 6.dp else 10.dp).toPx() }
      // Wide perspective hex proportions in landscape so all 8 rows + bench fit comfortably
      val hexRatio = if (isLandscape) 0.88f else 2f / sqrt(3f)

      // Width needed: 7.5 * hexW + 6.5 * hGap
      val hexWFromWidth = (maxWidthPx - 6.5f * hGapPx) / 7.5f
      // Height needed: 6.25 * hexH + 6 * vGap + midDividerGapPx (rows 0..3, gap, rows 4..7)
      val hexHFromHeight =
        if (maxHeightPx > 0f && maxHeightPx < Float.MAX_VALUE) {
          (maxHeightPx - 6f * vGapPx - midDividerGapPx) / 6.25f
        } else {
          hexWFromWidth * hexRatio
        }
      val hexWFromHeight = hexHFromHeight / hexRatio

      val minHexWPx = with(density) { (if (isLandscape) 22.dp else 24.dp).toPx() }
      val hexW = min(hexWFromWidth, hexWFromHeight).coerceAtLeast(minHexWPx)
      val hexH = hexW * hexRatio
      val rowStepY = hexH * 0.75f + vGapPx
      val colStepX = hexW + hGapPx

      val totalGridWidthPx = BoardSpecs.COLUMNS * hexW + (BoardSpecs.COLUMNS - 1) * hGapPx + colStepX * 0.5f
      val totalGridHeightPx = hexH + (BoardSpecs.TOTAL_ROWS - 1) * rowStepY + midDividerGapPx

      val gridWidthDp = with(density) { totalGridWidthPx.toDp() }
      val gridHeightDp = with(density) { totalGridHeightPx.toDp() }
      val hexWidthDp = with(density) { hexW.toDp() }
      val hexHeightDp = with(density) { hexH.toDp() }

      // Midline Y between row 3 (enemy frontline) and row 4 (player frontline)
      val dividerY = hexH + 3 * rowStepY + midDividerGapPx * 0.5f - hexH * 0.12f

      Box(
        modifier =
          Modifier
            .size(width = gridWidthDp, height = gridHeightDp)
            .testTag("battlefield_hex_grid"),
      ) {
        // Ambient divider rift between Enemy (top 28) and Player (bottom 28)
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawLine(
            brush =
              Brush.horizontalGradient(
                colors =
                  listOf(
                    Color.Transparent,
                    EnemyZoneBorder.copy(alpha = 0.5f),
                    SovereignGold.copy(alpha = 0.85f),
                    PlayerZoneBorder.copy(alpha = 0.5f),
                    Color.Transparent,
                  ),
              ),
            start = Offset(0f, dividerY),
            end = Offset(size.width, dividerY),
            strokeWidth = 2.dp.toPx(),
          )
        }

        for (row in 0 until BoardSpecs.TOTAL_ROWS) {
          val isStaggered = row % 2 == 1
          val rowOffsetX = if (isStaggered) colStepX * 0.5f else 0f
          val extraMidOffsetY = if (row >= BoardSpecs.ROWS_PER_SIDE) midDividerGapPx else 0f
          val yPx = row * rowStepY + extraMidOffsetY

          for (col in 0 until BoardSpecs.COLUMNS) {
            val slot = BoardSlotId.Hex(row = row, col = col)
            val xPx = col * colStepX + rowOffsetX
            val unit = boardUnits[slot]
            val isSelected = selectedSlot == slot
            val isTargetHighlight =
              (isDeployOrMoveTarget && unit == null) ||
                (isSwapTargetActive && unit != null && !isSelected)

            HexCell(
              slot = slot,
              unit = unit,
              activeBuff = unit?.let { activeBuffs[it.instanceId] },
              isSelected = isSelected,
              isTargetHighlight = isTargetHighlight,
              compactToken = hexHeightDp < 42.dp,
              onClick = { onHexTapped(slot) },
              modifier =
                Modifier
                  .offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
                  .minimumInteractiveComponentSize()
                  .size(width = hexWidthDp, height = hexHeightDp),
            )
          }
        }

        SkillVfxCanvas(
          activeCasts = activeCasts,
          hexW = hexW,
          hexH = hexH,
          hGapPx = hGapPx,
          vGapPx = vGapPx,
          midDividerGapPx = midDividerGapPx,
        )
      }
    }

    // Bottom Player Zone Badge
    ZoneHeaderStrip(
      label = stringResource(R.string.zone_player_label),
      count = boardUnits.keys.count { it.side == BoardSide.PLAYER },
      accentColor = PlayerZoneBorder,
      compact = isLandscape,
      modifier = Modifier.padding(top = if (isLandscape) 2.dp else 4.dp),
    )
  }
}

@Composable
private fun ZoneHeaderStrip(
  label: String,
  count: Int,
  accentColor: Color,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(if (compact) 6.dp else 8.dp)
            .clip(CircleShape)
            .background(accentColor),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontSize = if (compact) 10.sp else 11.sp,
        color = accentColor,
      )
    }
    Text(
      text = "$count / ${BoardSpecs.CELLS_PER_SIDE} tướng",
      style = MaterialTheme.typography.labelSmall,
      fontSize = if (compact) 10.sp else 11.sp,
      color = TextSecondary,
    )
  }
}

@Composable
private fun HexCell(
  slot: BoardSlotId.Hex,
  unit: PlacedUnit?,
  activeBuff: ActiveUnitBuff?,
  isSelected: Boolean,
  isTargetHighlight: Boolean,
  compactToken: Boolean = false,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isEnemy = slot.side == BoardSide.ENEMY
  val baseFill = if (isEnemy) EnemyZoneFill else PlayerZoneFill
  val baseBorder = if (isEnemy) EnemyZoneBorder else PlayerZoneBorder
  val hasShield = (activeBuff?.shieldAmount ?: 0) > 0
  val isCasting = activeBuff?.isCasting == true

  val strokeColor by
    animateColorAsState(
      targetValue =
        when {
          hasShield -> Color.White
          isSelected -> SovereignGold
          isTargetHighlight -> HextechCyan
          unit != null -> unit.champion.costColor.copy(alpha = 0.9f)
          else -> baseBorder.copy(alpha = 0.42f)
        },
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "hexStrokeColor",
    )

  val fillColor by
    animateColorAsState(
      targetValue =
        when {
          isCasting -> SovereignGold.copy(alpha = 0.28f)
          hasShield -> Color.White.copy(alpha = 0.16f)
          isSelected -> SovereignGold.copy(alpha = 0.24f)
          isTargetHighlight -> HextechCyan.copy(alpha = 0.16f)
          unit != null -> unit.champion.costColor.copy(alpha = 0.22f)
          else -> baseFill.copy(alpha = 0.88f)
        },
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "hexFillColor",
    )

  val scale by
    animateFloatAsState(
      targetValue =
        when {
          isCasting -> 1.11f
          isSelected -> 1.07f
          else -> 1f
        },
      animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
      label = "hexScale",
    )

  val cellDescription =
    if (unit != null) {
      "${slot.displayLabelVi()}: ${unit.champion.name} ${unit.clampedStar} sao"
    } else {
      "${slot.displayLabelVi()}: Ô trống"
    }

  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier =
      modifier
        .scale(scale)
        .clip(PointyHexShape)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true, color = SovereignGold),
          role = Role.Button,
          onClick = onClick,
        )
        .semantics { contentDescription = cellDescription }
        .testTag("hex_${slot.row}_${slot.col}"),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val path = createPointyHexPath(size.width, size.height)
      drawPath(path = path, color = fillColor)
      drawPath(
        path = path,
        color = strokeColor,
        style =
          Stroke(
            width =
              when {
                hasShield || isCasting -> 2.6.dp.toPx()
                isSelected || isTargetHighlight -> 2.5.dp.toPx()
                else -> 1.25.dp.toPx()
              },
          ),
      )
    }

    if (unit != null) {
      UnitHexToken(
        unit = unit,
        isEnemy = isEnemy,
        activeBuff = activeBuff,
        compact = compactToken,
      )
    } else if (isTargetHighlight) {
      Box(
        modifier =
          Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(HextechCyan.copy(alpha = 0.75f)),
      )
    }
  }
}

@Composable
fun UnitHexToken(
  unit: PlacedUnit,
  isEnemy: Boolean = false,
  activeBuff: ActiveUnitBuff? = null,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val starColor = PlacedUnit.starColor(unit.clampedStar)
  val shield = activeBuff?.shieldAmount ?: 0
  val maxHp = unit.totalHp + (activeBuff?.bonusHpActive ?: 0)
  val totalBar = (maxHp + shield).coerceAtLeast(1).toFloat()
  val hpFraction = (maxHp.toFloat() / totalBar).coerceIn(0f, 1f)
  val shieldFraction = (shield.toFloat() / totalBar).coerceIn(0f, 1f)
  val manaFraction =
    when {
      activeBuff?.isCasting == true -> 0f
      unit.champion.maxMana > 0 -> (unit.champion.startMana.toFloat() / unit.champion.maxMana.toFloat()).coerceIn(0f, 1f)
      else -> 0f
    }

  Column(
    modifier = modifier.padding(horizontal = 2.dp, vertical = if (compact) 1.dp else 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    // Star badge pill at top of unit token
    Text(
      text = PlacedUnit.starText(unit.clampedStar),
      color = starColor,
      fontSize =
        when {
          compact && unit.clampedStar >= 4 -> 5.5.sp
          compact -> 6.sp
          unit.clampedStar >= 4 -> 6.5.sp
          else -> 7.5.sp
        },
      fontWeight = FontWeight.ExtraBold,
      lineHeight = if (compact) 7.sp else 8.sp,
      maxLines = 1,
      modifier =
        Modifier
          .background(ArenaObsidian.copy(alpha = 0.8f), RoundedCornerShape(5.dp))
          .padding(horizontal = 2.dp, vertical = 0.5.dp),
    )

    // TFT Health + White Shield + Mana bar
    val barWidth = if (compact) 26.dp else 30.dp
    val hpH = if (compact) 3.dp else 3.5.dp
    val manaH = if (compact) 1.5.dp else 2.dp
    Column(
      modifier =
        Modifier
          .padding(top = if (compact) 0.5.dp else 1.dp)
          .size(width = barWidth, height = if (unit.champion.maxMana > 0) hpH + manaH else hpH)
          .clip(RoundedCornerShape(2.dp))
          .background(ArenaObsidian.copy(alpha = 0.92f)),
    ) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(hpH)
            .testTag("unit_hp_shield_bar"),
      ) {
        if (hpFraction > 0f) {
          Box(
            modifier =
              Modifier
                .weight(hpFraction)
                .height(hpH)
                .background(if (isEnemy) EnemyZoneBorder else Cost2Color),
          )
        }
        if (shieldFraction > 0f) {
          Box(
            modifier =
              Modifier
                .weight(shieldFraction)
                .height(hpH)
                .background(Color.White),
          )
        }
      }
      if (unit.champion.maxMana > 0) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(manaH)
              .background(ArenaObsidian),
        ) {
          if (manaFraction > 0f) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(manaFraction)
                  .height(manaH)
                  .background(HextechCyan),
            )
          }
        }
      }
    }

    // Champion portrait or monogram badge
    ChampionAvatar(
      champion = unit.champion,
      size = if (compact) 15.dp else 19.dp,
      monogramFontSize = if (compact) 7.sp else 8.sp,
      borderWidth = 1.dp,
      modifier = Modifier.padding(top = if (compact) 0.5.dp else 1.dp),
    )

    // Champion short name
    Text(
      text = unit.champion.shortName,
      color = TextPrimary,
      fontSize = if (compact) 6.5.sp else 7.5.sp,
      fontWeight = FontWeight.SemiBold,
      lineHeight = if (compact) 7.5.sp else 8.5.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
