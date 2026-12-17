package com.example.ui.components

import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import com.example.model.ActiveSkillCast
import com.example.model.BoardSlotId
import com.example.model.BoardSpecs
import com.example.model.SkillVfxStyle
import com.example.ui.theme.Cost2Color
import com.example.ui.theme.Cost4Color
import com.example.ui.theme.EnemyZoneBorder
import com.example.ui.theme.HextechCyan
import com.example.ui.theme.SovereignGold
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SkillVfxCanvas(
  activeCasts: List<ActiveSkillCast>,
  hexW: Float,
  hexH: Float,
  hGapPx: Float,
  vGapPx: Float,
  midDividerGapPx: Float,
  modifier: Modifier = Modifier,
) {
  if (activeCasts.isEmpty()) return

  var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(activeCasts) {
    while (true) {
      withFrameMillis {
        nowMs = System.currentTimeMillis()
      }
    }
  }

  val textPaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    }
  val bgPaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
      }
    }

  Canvas(modifier = modifier.fillMaxSize().testTag("skill_vfx_canvas")) {
    val rowStepY = hexH * 0.75f + vGapPx
    val colStepX = hexW + hGapPx

    fun hexCenter(slot: BoardSlotId.Hex): Offset {
      val rowOffsetX = if (slot.row % 2 == 1) colStepX * 0.5f else 0f
      val extraMidOffsetY = if (slot.row >= BoardSpecs.ROWS_PER_SIDE) midDividerGapPx else 0f
      val x = slot.col * colStepX + rowOffsetX + hexW * 0.5f
      val y = slot.row * rowStepY + extraMidOffsetY + hexH * 0.5f
      return Offset(x, y)
    }

    for (cast in activeCasts) {
      val elapsed = (nowMs - cast.startedAtMs).coerceAtLeast(0L)
      val t = (elapsed.toFloat() / cast.durationMs.toFloat()).coerceIn(0f, 1f)
      if (t >= 1f) continue

      val caster = hexCenter(cast.casterSlot)
      val target = hexCenter(cast.targetSlot)
      val alphaFade = if (t < 0.75f) 1f else ((1f - t) / 0.25f).coerceIn(0f, 1f)

      when (cast.vfxStyle) {
        SkillVfxStyle.SHIELD_BURST -> {
          // Crisp white shield dome + expanding gold-white shockwave
          val pulse = sin(t * PI.toFloat()).coerceIn(0f, 1f)
          drawCircle(
            color = Color.White.copy(alpha = 0.34f * alphaFade),
            radius = hexW * (0.58f + 0.14f * pulse),
            center = caster,
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.95f * alphaFade),
            radius = hexW * (0.55f + 0.12f * pulse),
            center = caster,
            style = Stroke(width = 3.2f),
          )
          drawCircle(
            color = HextechCyan.copy(alpha = 0.75f * (1f - t)),
            radius = hexW * (0.45f + t * 1.15f),
            center = caster,
            style = Stroke(width = 2.6f),
          )
        }

        SkillVfxStyle.SHIELD_CONE -> {
          // White shield dome around Sett + golden frontal cone punch toward target
          drawCircle(
            color = Color.White.copy(alpha = 0.3f * alphaFade),
            radius = hexW * 0.58f,
            center = caster,
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.92f * alphaFade),
            radius = hexW * 0.56f,
            center = caster,
            style = Stroke(width = 3f),
          )
          val angle = atan2(target.y - caster.y, target.x - caster.x)
          val coneReach = hexW * (0.6f + 1.45f * t.coerceAtMost(0.75f) / 0.75f)
          val spread = 0.55f
          val p1 = Offset(caster.x + cos(angle - spread) * coneReach, caster.y + sin(angle - spread) * coneReach)
          val p2 = Offset(caster.x + cos(angle + spread) * coneReach, caster.y + sin(angle + spread) * coneReach)
          val conePath =
            Path().apply {
              moveTo(caster.x, caster.y)
              lineTo(p1.x, p1.y)
              lineTo(p2.x, p2.y)
              close()
            }
          drawPath(conePath, color = SovereignGold.copy(alpha = 0.38f * alphaFade))
          drawPath(conePath, color = SovereignGold.copy(alpha = 0.9f * alphaFade), style = Stroke(width = 2.5f))
        }

        SkillVfxStyle.HEAL_PULSE -> {
          // Kobuko: rhythmic emerald + purple heal rings & rising plus sparks
          for (ringIdx in 0..1) {
            val localT = ((t * 2f) - ringIdx * 0.35f).coerceIn(0f, 1f)
            if (localT > 0f) {
              drawCircle(
                color = Cost2Color.copy(alpha = 0.85f * (1f - localT)),
                radius = hexW * (0.38f + localT * 0.8f),
                center = caster,
                style = Stroke(width = 3f),
              )
            }
          }
          drawCircle(
            color = Cost4Color.copy(alpha = 0.25f * alphaFade),
            radius = hexW * 0.56f,
            center = caster,
          )
          drawHealSpark(caster + Offset(-hexW * 0.26f, -hexH * 0.35f * t), hexW * 0.14f, Cost2Color.copy(alpha = alphaFade))
          drawHealSpark(caster + Offset(hexW * 0.24f, -hexH * 0.48f * t), hexW * 0.12f, Color.White.copy(alpha = alphaFade))
        }

        SkillVfxStyle.KDA_BLOOM -> {
          // Lillia: pink/cyan K/DA petal burst around target + green heal aura on Lillia
          drawCircle(
            color = Cost2Color.copy(alpha = 0.85f * alphaFade),
            radius = hexW * (0.4f + 0.3f * sin(t * PI.toFloat())),
            center = caster,
            style = Stroke(width = 2.8f),
          )
          drawHealSpark(caster + Offset(0f, -hexH * 0.45f * t), hexW * 0.14f, Cost2Color.copy(alpha = alphaFade))
          val bloomRadius = hexW * (0.4f + 1.05f * t.coerceAtMost(0.8f) / 0.8f)
          for (i in 0 until 6) {
            val a = i * (PI.toFloat() / 3f) + t * 1.4f
            val petalPos = target + Offset(cos(a) * bloomRadius * 0.55f, sin(a) * bloomRadius * 0.55f)
            drawCircle(
              color = (if (i % 2 == 0) Cost4Color else HextechCyan).copy(alpha = 0.65f * alphaFade),
              radius = hexW * 0.18f,
              center = petalPos,
            )
          }
          drawCircle(
            color = Cost4Color.copy(alpha = 0.8f * alphaFade),
            radius = bloomRadius,
            center = target,
            style = Stroke(width = 2.4f),
          )
        }

        SkillVfxStyle.WEB_STUN -> {
          // Elise: web line shooting to target + golden stun burst + green heal ring
          val flyT = (t / 0.55f).coerceIn(0f, 1f)
          val head = lerpOffset(caster, target, flyT)
          drawLine(
            color = Color.White.copy(alpha = 0.9f * alphaFade),
            start = caster,
            end = head,
            strokeWidth = 2.8f,
            cap = StrokeCap.Round,
          )
          drawCircle(
            color = Cost2Color.copy(alpha = 0.8f * alphaFade),
            radius = hexW * (0.42f + 0.18f * t),
            center = caster,
            style = Stroke(width = 2.4f),
          )
          if (t >= 0.45f) {
            val impactT = ((t - 0.45f) / 0.55f).coerceIn(0f, 1f)
            val webR = hexW * (0.3f + 0.45f * impactT)
            for (i in 0 until 6) {
              val a = i * (PI.toFloat() / 3f)
              drawLine(
                color = Color.White.copy(alpha = 0.85f * alphaFade),
                start = target,
                end = target + Offset(cos(a) * webR, sin(a) * webR),
                strokeWidth = 1.8f,
              )
            }
            drawCircle(
              color = SovereignGold.copy(alpha = 0.9f * alphaFade),
              radius = hexW * 0.42f,
              center = target,
              style = Stroke(width = 2.6f),
            )
          }
        }

        SkillVfxStyle.LIGHTNING_RING -> {
          // Kennen: crackling electric ring 1 hex around caster
          val ringR = hexW * 1.15f
          val phase = (t * 6f).toInt()
          for (i in 0 until 8) {
            val a1 = i * (PI.toFloat() / 4f) + phase * 0.25f
            val a2 = a1 + (PI.toFloat() / 4f)
            val midA = (a1 + a2) * 0.5f
            val jitter = if ((i + phase) % 2 == 0) 1.16f else 0.84f
            val p1 = caster + Offset(cos(a1) * ringR, sin(a1) * ringR)
            val pm = caster + Offset(cos(midA) * ringR * jitter, sin(midA) * ringR * jitter)
            val p2 = caster + Offset(cos(a2) * ringR, sin(a2) * ringR)
            drawLine(HextechCyan.copy(alpha = alphaFade), p1, pm, strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = alphaFade), pm, p2, strokeWidth = 2.2f, cap = StrokeCap.Round)
          }
        }

        SkillVfxStyle.BLADE_WHIRL -> {
          // Katarina: spinning crimson-purple blades + target slash
          val spinR = hexW * 1.05f
          val baseAngle = t * 14f
          for (i in 0 until 4) {
            val a = baseAngle + i * (PI.toFloat() / 2f)
            drawArc(
              color = (if (i % 2 == 0) EnemyZoneBorder else Cost4Color).copy(alpha = 0.9f * alphaFade),
              startAngle = Math.toDegrees(a.toDouble()).toFloat(),
              sweepAngle = 55f,
              useCenter = false,
              topLeft = caster - Offset(spinR, spinR),
              size = Size(spinR * 2f, spinR * 2f),
              style = Stroke(width = 4.2f, cap = StrokeCap.Round),
            )
          }
          if (t > 0.35f) {
            drawLine(
              color = EnemyZoneBorder.copy(alpha = alphaFade),
              start = target + Offset(-hexW * 0.45f, -hexH * 0.35f),
              end = target + Offset(hexW * 0.45f, hexH * 0.35f),
              strokeWidth = 4f,
              cap = StrokeCap.Round,
            )
          }
        }

        SkillVfxStyle.SHADOW_DASH -> {
          // Kayn: 2-hex dash slash (crimson/gold or Shadow Assassin violet)
          val slashColor = if (cast.isShadowKayn) Cost4Color else EnemyZoneBorder
          val dashT = (t / 0.5f).coerceIn(0f, 1f)
          val pos = lerpOffset(caster, target, dashT)
          drawLine(
            brush =
              Brush.linearGradient(
                colors = listOf(Color.Transparent, slashColor.copy(alpha = 0.9f * alphaFade), Color.White.copy(alpha = alphaFade)),
                start = caster,
                end = pos,
              ),
            start = caster,
            end = pos,
            strokeWidth = 7f,
            cap = StrokeCap.Round,
          )
          if (t >= 0.45f) {
            drawArc(
              color = slashColor.copy(alpha = alphaFade),
              startAngle = -50f,
              sweepAngle = 150f,
              useCenter = false,
              topLeft = target - Offset(hexW * 0.55f, hexW * 0.55f),
              size = Size(hexW * 1.1f, hexW * 1.1f),
              style = Stroke(width = 4.5f, cap = StrokeCap.Round),
            )
          }
        }

        SkillVfxStyle.BERSERK_AURA -> {
          // Olaf: fiery red rage pulse + heal spark
          drawCircle(
            color = EnemyZoneBorder.copy(alpha = 0.32f * alphaFade),
            radius = hexW * (0.5f + 0.35f * sin(t * PI.toFloat())),
            center = caster,
          )
          drawCircle(
            color = SovereignGold.copy(alpha = 0.9f * alphaFade),
            radius = hexW * (0.48f + 0.65f * t),
            center = caster,
            style = Stroke(width = 3.2f),
          )
          drawHealSpark(caster + Offset(hexW * 0.25f, -hexH * 0.4f * t), hexW * 0.14f, Cost2Color.copy(alpha = alphaFade))
        }

        SkillVfxStyle.ARROW_RAIN -> {
          // Varus: volley of arrows raining down onto target + slow ring
          drawCircle(
            color = Cost4Color.copy(alpha = 0.3f * alphaFade),
            radius = hexW * 0.95f,
            center = target,
          )
          drawCircle(
            color = SovereignGold.copy(alpha = 0.85f * alphaFade),
            radius = hexW * (0.5f + 0.55f * t),
            center = target,
            style = Stroke(width = 2.5f),
          )
          val arrowOffsets = listOf(Offset(-0.28f, -0.15f), Offset(0f, 0f), Offset(0.28f, -0.1f), Offset(-0.15f, 0.22f), Offset(0.2f, 0.2f))
          for ((idx, frac) in arrowOffsets.withIndex()) {
            val localT = ((t * 1.5f) - idx * 0.08f).coerceIn(0f, 1f)
            val impact = target + Offset(hexW * frac.x, hexH * frac.y)
            val start = impact + Offset(-hexW * 0.25f, -hexH * 1.4f * (1f - localT))
            drawLine(
              color = (if (idx % 2 == 0) SovereignGold else Cost4Color).copy(alpha = alphaFade),
              start = start,
              end = start + Offset(hexW * 0.1f, hexH * 0.42f),
              strokeWidth = 3.2f,
              cap = StrokeCap.Round,
            )
          }
        }

        SkillVfxStyle.ORB_DUO -> {
          // Yunara: twin glowing Ionic Spark orbs flying to target
          val flyT = (t / 0.7f).coerceIn(0f, 1f)
          val mainPos = lerpOffset(caster, target, flyT)
          val perp = perpendicularOffset(caster, target, hexW * 0.18f * sin(flyT * PI.toFloat()))
          drawCircle(HextechCyan.copy(alpha = alphaFade), radius = hexW * 0.14f, center = mainPos + perp)
          drawCircle(Color.White.copy(alpha = alphaFade), radius = hexW * 0.09f, center = mainPos - perp)
          if (flyT > 0.85f) {
            drawCircle(
              color = HextechCyan.copy(alpha = alphaFade),
              radius = hexW * 0.48f * (1f - (1f - t) * 2f).coerceIn(0.3f, 1f),
              center = target,
              style = Stroke(width = 2.6f),
            )
          }
        }

        SkillVfxStyle.RAINBOW_BOMB -> {
          // Ziggs: arcing bomb flying to target then exploding in splash blast
          if (t < 0.6f) {
            val arcT = t / 0.6f
            val base = lerpOffset(caster, target, arcT)
            val arcPos = base + Offset(0f, -hexH * 1.35f * sin(arcT * PI.toFloat()))
            drawCircle(Cost4Color.copy(alpha = 0.95f), radius = hexW * 0.19f, center = arcPos)
            drawCircle(SovereignGold.copy(alpha = 0.95f), radius = hexW * 0.1f, center = arcPos)
          } else {
            val boomT = ((t - 0.6f) / 0.4f).coerceIn(0f, 1f)
            drawCircle(
              color = SovereignGold.copy(alpha = 0.45f * (1f - boomT)),
              radius = hexW * (0.4f + boomT * 1.05f),
              center = target,
            )
            drawCircle(
              color = HextechCyan.copy(alpha = 0.9f * (1f - boomT)),
              radius = hexW * (0.3f + boomT * 1.15f),
              center = target,
              style = Stroke(width = 3.5f),
            )
          }
        }

        SkillVfxStyle.BOUNCE_STAR -> {
          // Zoe: star orb hops backward behind caster, redirects to farthest enemy, then bounces onward
          val dirX = caster.x - target.x
          val dirY = caster.y - target.y
          val len = kotlin.math.hypot(dirX.toDouble(), dirY.toDouble()).toFloat().coerceAtLeast(1f)
          val backHop =
            Offset(
              x = (caster.x + (dirX / len) * hexW * 0.85f).coerceIn(hexW * 0.25f, size.width - hexW * 0.25f),
              y = (caster.y + (dirY / len) * hexH * 0.85f).coerceIn(hexH * 0.25f, size.height - hexH * 0.25f),
            )

          when {
            t < 0.22f -> {
              val hopT = (t / 0.22f).coerceIn(0f, 1f)
              val pos = lerpOffset(caster, backHop, hopT) + Offset(0f, -hexH * 0.45f * sin(hopT * PI.toFloat()))
              drawCircle(Cost4Color.copy(alpha = 0.85f), radius = hexW * 0.16f, center = pos)
              drawCircle(Color.White, radius = hexW * 0.08f, center = pos)
            }
            t < 0.65f -> {
              val shootT = ((t - 0.22f) / 0.43f).coerceIn(0f, 1f)
              val pos = lerpOffset(backHop, target, shootT) + Offset(0f, -hexH * 0.85f * sin(shootT * PI.toFloat()))
              drawLine(
                color = Cost4Color.copy(alpha = 0.55f),
                start = backHop,
                end = pos,
                strokeWidth = 3.2f,
                cap = StrokeCap.Round,
              )
              drawCircle(Cost4Color.copy(alpha = 0.9f), radius = hexW * 0.21f, center = pos)
              drawCircle(Color.White, radius = hexW * 0.11f, center = pos)
            }
            else -> {
              val bounceT = ((t - 0.65f) / 0.35f).coerceIn(0f, 1f)
              val bounceDest = target + Offset(hexW * 0.7f, if (cast.isEnemySide) -hexH * 0.4f else hexH * 0.4f)
              val pos = lerpOffset(target, bounceDest, bounceT) + Offset(0f, -hexH * 0.55f * sin(bounceT * PI.toFloat()))
              drawCircle(HextechCyan.copy(alpha = alphaFade), radius = hexW * 0.18f, center = pos)
              drawCircle(
                color = SovereignGold.copy(alpha = 0.75f * (1f - bounceT)),
                radius = hexW * (0.35f + 0.45f * bounceT),
                center = target,
                style = Stroke(width = 2.5f),
              )
            }
          }
        }

        SkillVfxStyle.CONFETTI_BARRAGE -> {
          // Neeko: 3 K/DA confetti ribbons streaming to target
          val colors = listOf(HextechCyan, Cost4Color, SovereignGold)
          for (i in 0 until 3) {
            val localT = ((t * 1.25f) - i * 0.12f).coerceIn(0f, 1f)
            val spread = (i - 1) * hexW * 0.25f * sin(localT * PI.toFloat())
            val pos = lerpOffset(caster, target, localT) + Offset(spread, 0f)
            drawCircle(colors[i].copy(alpha = alphaFade), radius = hexW * 0.15f, center = pos)
            drawLine(
              color = colors[i].copy(alpha = 0.65f * alphaFade),
              start = lerpOffset(caster, target, (localT - 0.18f).coerceAtLeast(0f)) + Offset(spread * 0.7f, 0f),
              end = pos,
              strokeWidth = 4f,
              cap = StrokeCap.Round,
            )
          }
        }

        SkillVfxStyle.BOULDER_TOSS -> {
          // Gnar: boulder arc + impact shatter + golden AS ring on Gnar
          drawCircle(
            color = SovereignGold.copy(alpha = 0.8f * alphaFade),
            radius = hexW * 0.5f,
            center = caster,
            style = Stroke(width = 2.4f),
          )
          val flyT = (t / 0.65f).coerceIn(0f, 1f)
          if (t < 0.65f) {
            val boulderPos = lerpOffset(caster, target, flyT) + Offset(0f, -hexH * 0.9f * sin(flyT * PI.toFloat()))
            drawCircle(SovereignGold.copy(alpha = 0.95f), radius = hexW * 0.22f, center = boulderPos)
            drawCircle(Color(0xFF78350F), radius = hexW * 0.16f, center = boulderPos)
          } else {
            val smashT = ((t - 0.65f) / 0.35f).coerceIn(0f, 1f)
            drawCircle(
              color = SovereignGold.copy(alpha = 0.85f * (1f - smashT)),
              radius = hexW * (0.35f + smashT * 0.65f),
              center = target,
              style = Stroke(width = 3.2f),
            )
          }
        }
      }

      // Floating result label (+Shield / +Heal / +Bonus HP / Damage)
      if (cast.floatingLabel.isNotBlank()) {
        val isSelfCentered =
          cast.shieldAmount > 0 ||
            cast.healAmount > 0 ||
            cast.bonusHpActive > 0 ||
            cast.vfxStyle == SkillVfxStyle.LIGHTNING_RING ||
            cast.vfxStyle == SkillVfxStyle.SHIELD_BURST ||
            cast.vfxStyle == SkillVfxStyle.HEAL_PULSE ||
            cast.vfxStyle == SkillVfxStyle.BERSERK_AURA
        val anchor = if (isSelfCentered) caster else target
        val floatY = anchor.y - hexH * (0.45f + 0.55f * t)
        val labelColor =
          when {
            cast.shieldAmount > 0 -> Color.White
            cast.healAmount > 0 || cast.bonusHpActive > 0 -> Cost2Color
            else -> SovereignGold
          }
        drawIntoCanvas { canvas ->
          textPaint.textSize = (hexW * 0.22f).coerceIn(22f, 34f)
          textPaint.color = labelColor.copy(alpha = alphaFade).toArgb()
          val textWidth = textPaint.measureText(cast.floatingLabel)
          val padX = 10f
          val boxH = textPaint.textSize + 8f
          val rect =
            RectF(
              anchor.x - textWidth / 2f - padX,
              floatY - textPaint.textSize,
              anchor.x + textWidth / 2f + padX,
              floatY - textPaint.textSize + boxH,
            )
          bgPaint.color = Color(0xFF090E1A).copy(alpha = 0.84f * alphaFade).toArgb()
          canvas.nativeCanvas.drawRoundRect(rect, 10f, 10f, bgPaint)
          canvas.nativeCanvas.drawText(cast.floatingLabel, anchor.x, floatY - 2f, textPaint)
        }
      }
    }
  }
}

private fun DrawScope.drawHealSpark(
  center: Offset,
  arm: Float,
  color: Color,
) {
  drawLine(color, center - Offset(arm, 0f), center + Offset(arm, 0f), strokeWidth = 3f, cap = StrokeCap.Round)
  drawLine(color, center - Offset(0f, arm), center + Offset(0f, arm), strokeWidth = 3f, cap = StrokeCap.Round)
}

private fun lerpOffset(a: Offset, b: Offset, t: Float): Offset =
  Offset(
    x = a.x + (b.x - a.x) * t,
    y = a.y + (b.y - a.y) * t,
  )

private fun perpendicularOffset(a: Offset, b: Offset, mag: Float): Offset {
  val dx = b.x - a.x
  val dy = b.y - a.y
  val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
  return Offset(-dy / len * mag, dx / len * mag)
}
