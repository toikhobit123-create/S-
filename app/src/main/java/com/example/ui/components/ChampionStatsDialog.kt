package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BoardSpecs
import com.example.model.ChampionDef
import com.example.model.PlacedUnit
import com.example.model.SkillDamageType
import com.example.model.SkillStatLine
import com.example.model.UnitModifiers
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSlate
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaSurfaceHigh
import com.example.ui.theme.Cost2Color
import com.example.ui.theme.Cost4Color
import com.example.ui.theme.EnemyZoneBorder
import com.example.ui.theme.HextechCyan
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChampionStatsDialog(
  champion: ChampionDef,
  initialStar: Int,
  initialModifiers: UnitModifiers = UnitModifiers(),
  canEditSelectedStar: Boolean,
  canEditSelectedModifiers: Boolean = false,
  onStarChanged: (Int) -> Unit,
  onModifiersChanged: (UnitModifiers) -> Unit = {},
  onResetModifiers: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  var previewStar by remember(champion.id, initialStar) { mutableIntStateOf(initialStar.coerceIn(1, 4)) }
  var previewModifiers by remember(champion.id, initialModifiers) { mutableStateOf(initialModifiers) }
  var activeTab by remember(champion.id) { mutableIntStateOf(0) } // 0 = Kỹ Năng, 1 = Số Liệu, 2 = Cộng Chỉ Số

  val unitSnapshot =
    remember(champion, previewStar, previewModifiers) {
      PlacedUnit(
        instanceId = "preview",
        champion = champion,
        starLevel = previewStar,
        modifiers = previewModifiers,
      )
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ArenaSlate,
    titleContentColor = TextPrimary,
    textContentColor = TextPrimary,
    title = {
      // Portrait Banner Header matching Set 19 Champion Card
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ArenaSurfaceElevated),
      ) {
        val portraitId = champion.portraitResId
        if (portraitId != null) {
          Image(
            painter = painterResource(id = portraitId),
            contentDescription = champion.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  colors =
                    listOf(
                      ArenaObsidian.copy(alpha = 0.94f),
                      ArenaObsidian.copy(alpha = 0.72f),
                      ArenaObsidian.copy(alpha = 0.18f),
                    ),
                ),
              ),
        )
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ChampionAvatar(
            champion = champion,
            size = 46.dp,
            monogramFontSize = 15.sp,
            borderWidth = 2.dp,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = champion.name,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
              )
              Text(
                text = "${champion.cost}G",
                style = MaterialTheme.typography.labelMedium,
                color = champion.costColor,
                fontWeight = FontWeight.Bold,
                modifier =
                  Modifier
                    .background(ArenaObsidian.copy(alpha = 0.75f), RoundedCornerShape(5.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
            Text(
              text = champion.role.labelVi,
              style = MaterialTheme.typography.labelMedium,
              color = HextechCyan,
            )
            Text(
              text = champion.traits.joinToString(" • "),
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
        }
      }
    },
    text = {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Tab Switcher: Kỹ Năng | Số Liệu | Cộng Chỉ Số
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(ArenaObsidian.copy(alpha = 0.7f))
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          DialogTabButton(
            label = "Kỹ Năng",
            selected = activeTab == 0,
            onClick = { activeTab = 0 },
            modifier = Modifier.weight(1f).testTag("tab_skill"),
          )
          DialogTabButton(
            label = "Số Liệu",
            selected = activeTab == 1,
            onClick = { activeTab = 1 },
            modifier = Modifier.weight(1f).testTag("tab_stats"),
          )
          DialogTabButton(
            label = "+Chỉ Số",
            selected = activeTab == 2,
            onClick = { activeTab = 2 },
            modifier = Modifier.weight(1f).testTag("tab_modifiers"),
          )
        }

        // Star switcher (1★..4★) updating both Skill values & Combat Stats
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          for (star in BoardSpecs.MIN_STAR..BoardSpecs.MAX_STAR) {
            val selected = previewStar == star
            val starColor = PlacedUnit.starColor(star)
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(
                    if (selected) starColor.copy(alpha = 0.22f) else ArenaObsidian.copy(alpha = 0.6f),
                  )
                  .clickable(role = Role.RadioButton) {
                    previewStar = star
                    if (canEditSelectedStar) {
                      onStarChanged(star)
                    }
                  },
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                color = Color.Transparent,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) starColor else ArenaOutline),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = PlacedUnit.starText(star),
                    color = if (selected) starColor else TextSecondary,
                    fontSize = if (star == 4) 10.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }

        when (activeTab) {
          0 ->
            SkillDetailSection(
              champion = champion,
              unitSnapshot = unitSnapshot,
            )
          1 ->
            StatsDetailSection(
              champion = champion,
              unitSnapshot = unitSnapshot,
            )
          else ->
            UnitModifiersTab(
              champion = champion,
              unitSnapshot = unitSnapshot,
              modifiers = previewModifiers,
              onUpdateModifiers = { next ->
                previewModifiers = next
                if (canEditSelectedModifiers) {
                  onModifiersChanged(next)
                }
              },
              onResetModifiers = {
                previewModifiers = UnitModifiers()
                if (canEditSelectedModifiers) {
                  onResetModifiers()
                }
              },
            )
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("close_stats_dialog_button"),
      ) {
        Text("Đóng", color = HextechCyan, fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun DialogTabButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    color = if (selected) ArenaSurfaceHigh else Color.Transparent,
    border = if (selected) BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)) else null,
    modifier = modifier.minimumInteractiveComponentSize().heightIn(min = 48.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = if (selected) SovereignGold else TextSecondary,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SkillDetailSection(
  champion: ChampionDef,
  unitSnapshot: PlacedUnit,
) {
  val skill = champion.skill
  val clampedSkillStar = unitSnapshot.clampedStar.coerceIn(1, 3)

  if (skill == null) {
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = ArenaSurfaceElevated,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = "Chưa có dữ liệu kỹ năng chi tiết cho tướng bậc ${champion.cost} vàng này.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        modifier = Modifier.padding(12.dp),
      )
    }
    return
  }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    // Skill Name + Mana + Hero badge
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = ArenaSurfaceElevated,
      border = BorderStroke(1.dp, ArenaOutline.copy(alpha = 0.5f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = skill.name,
            style = MaterialTheme.typography.titleMedium,
            color = SovereignGold,
            modifier = Modifier.weight(1f),
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.WaterDrop,
              contentDescription = "Mana",
              tint = HextechCyan,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = champion.manaText(),
              style = MaterialTheme.typography.labelMedium,
              color = HextechCyan,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        if (skill.hasHeroVariant) {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = SovereignGold.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.5f)),
            ) {
              Text(
                text = "Kỹ năng Mặc định • Có nâng cấp Anh Hùng",
                style = MaterialTheme.typography.labelSmall,
                color = SovereignGold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }

        Text(
          text = skill.description,
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
        )

        if (skill.extraNote != null) {
          Text(
            text = skill.extraNote,
            style = MaterialTheme.typography.labelSmall,
            fontStyle = FontStyle.Italic,
            color = TextSecondary,
          )
        }

        if (champion.unlockNote != null) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = SovereignGold.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = champion.unlockNote,
              style = MaterialTheme.typography.labelMedium,
              color = SovereignGold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            )
          }
        }
      }
    }

    val passiveNote = unitSnapshot.passiveStatusNoteVi()
    if (passiveNote != null) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = SovereignGold.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = passiveNote,
          style = MaterialTheme.typography.labelMedium,
          color = SovereignGold,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        )
      }
    }

    // 1★ - 2★ - 3★ Skill Scaling Table + Live Dynamic Values
    if (skill.statLines.isNotEmpty()) {
      Text(
        text = "Thay đổi kỹ năng theo cấp sao & chỉ số (${unitSnapshot.clampedStar}★)",
        style = MaterialTheme.typography.labelMedium,
        color = PlacedUnit.starColor(unitSnapshot.clampedStar),
      )

      skill.statLines.forEach { line ->
        SkillScalingCard(
          line = line,
          activeStar = clampedSkillStar,
          unitSnapshot = unitSnapshot,
        )
      }
    }
  }
}

@Composable
private fun SkillScalingCard(
  line: SkillStatLine,
  activeStar: Int,
  unitSnapshot: PlacedUnit,
) {
  val accentColor =
    when (line.damageType) {
      SkillDamageType.PHYSICAL -> SovereignGold
      SkillDamageType.MAGIC -> HextechCyan
      SkillDamageType.UTILITY -> Cost2Color
    }
  val dynamicFormula = line.dynamicFormula
  val liveRawValue =
    dynamicFormula?.evaluate(
      champion = unitSnapshot.champion,
      starLevel = unitSnapshot.clampedStar,
      totalAp = unitSnapshot.totalAp,
      totalAtk = unitSnapshot.totalAtk,
      totalHp = unitSnapshot.totalHp,
      totalDamageAmp = unitSnapshot.totalDamageAmp,
    )
  val liveFormatted = liveRawValue?.let { dynamicFormula.formatValue(it) }

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = ArenaSurfaceElevated,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = line.label,
          style = MaterialTheme.typography.labelMedium,
          color = accentColor,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.weight(1f),
        )
        if (liveFormatted != null) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = accentColor.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
          ) {
            Text(
              text = "Thực tế: $liveFormatted",
              style = MaterialTheme.typography.labelMedium,
              color = accentColor,
              fontWeight = FontWeight.ExtraBold,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
        } else {
          Text(
            text = line.formattedTriplet(),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        StarValuePill(
          star = 1,
          value = line.star1,
          isActive = activeStar == 1,
          modifier = Modifier.weight(1f),
        )
        StarValuePill(
          star = 2,
          value = line.star2,
          isActive = activeStar == 2,
          modifier = Modifier.weight(1f),
        )
        StarValuePill(
          star = 3,
          value = line.star3,
          isActive = activeStar == 3,
          modifier = Modifier.weight(1f),
        )
      }

      if (line.formula != null) {
        Text(
          text = "Công thức: ${line.formula}",
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
      }

      if (unitSnapshot.champion.id == "kobuko_19" && liveRawValue != null) {
        val total8s = (liveRawValue * 8f).roundToInt()
        Text(
          text = "Tổng hồi trong 8 giây (với ${unitSnapshot.totalHp} Máu, ${unitSnapshot.totalAp}% SMPT): $total8s Máu",
          style = MaterialTheme.typography.labelSmall,
          color = Cost2Color,
          fontWeight = FontWeight.SemiBold,
        )
      }

      if (
        unitSnapshot.champion.id == "kayn_19" &&
        unitSnapshot.modifiers.kaynShadowForm &&
        dynamicFormula?.isDamage == true &&
        liveRawValue != null
      ) {
        val bonusMagic = (liveRawValue * 0.35f).roundToInt()
        Text(
          text = "Sát Thủ Bóng Tối (+35% ST phép): +$bonusMagic ST phép (Tổng: ${liveRawValue.roundToInt() + bonusMagic})",
          style = MaterialTheme.typography.labelSmall,
          color = Cost4Color,
          fontWeight = FontWeight.SemiBold,
        )
      }

      if (dynamicFormula?.isDamage == true && unitSnapshot.totalOmnivamp > 0 && liveRawValue != null) {
        val vampHeal = (liveRawValue * unitSnapshot.totalOmnivamp / 100f).roundToInt()
        Text(
          text = "Hút máu (${unitSnapshot.totalOmnivamp}%): hồi ~$vampHeal Máu / mục tiêu",
          style = MaterialTheme.typography.labelSmall,
          color = Cost2Color,
        )
      }
    }
  }
}

@Composable
private fun StarValuePill(
  star: Int,
  value: String,
  isActive: Boolean,
  modifier: Modifier = Modifier,
) {
  val starColor = PlacedUnit.starColor(star)
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = if (isActive) starColor.copy(alpha = 0.22f) else ArenaObsidian.copy(alpha = 0.55f),
    border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) starColor else ArenaOutline.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = "${star}★",
        color = if (isActive) starColor else TextSecondary,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = value,
        color = if (isActive) TextPrimary else TextSecondary,
        fontSize = 12.sp,
        fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
      )
    }
  }
}

@Composable
private fun StatsDetailSection(
  champion: ChampionDef,
  unitSnapshot: PlacedUnit,
) {
  val extraHp = unitSnapshot.modifiers.bonusHp + unitSnapshot.passiveBonusHp
  val extraAp = unitSnapshot.modifiers.bonusAp + unitSnapshot.passiveBonusAp
  val extraAsPct = unitSnapshot.modifiers.bonusAttackSpeedPct + unitSnapshot.passiveBonusAttackSpeedPct.roundToInt()

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    StatPairRow(
      leftLabel = "Máu tối đa",
      leftValue = if (extraHp > 0) "${unitSnapshot.totalHp} (+$extraHp)" else "${unitSnapshot.totalHp}",
      leftColor = Cost2Color,
      rightLabel = "SMCK (DPS)",
      rightValue =
        if (unitSnapshot.modifiers.bonusAtk > 0) {
          "${unitSnapshot.totalAtk} (+${unitSnapshot.modifiers.bonusAtk}) • DPS ${unitSnapshot.scaledDps}"
        } else {
          "${unitSnapshot.totalAtk} (${unitSnapshot.scaledDps})"
        },
      rightColor = SovereignGold,
    )
    StatPairRow(
      leftLabel = "SMPT",
      leftValue = if (extraAp > 0) "${unitSnapshot.totalAp}% (+$extraAp%)" else "${unitSnapshot.totalAp}%",
      leftColor = HextechCyan,
      rightLabel = "Tốc độ đánh",
      rightValue =
        String.format(Locale.US, "%.2f", unitSnapshot.totalAttackSpeed) +
          if (extraAsPct > 0) " (+$extraAsPct%)" else "",
      rightColor = TextPrimary,
    )
    StatPairRow(
      leftLabel = "Giáp",
      leftValue =
        if (unitSnapshot.modifiers.bonusArmor > 0) "${unitSnapshot.totalArmor} (+${unitSnapshot.modifiers.bonusArmor})"
        else "${unitSnapshot.totalArmor}",
      leftColor = TextPrimary,
      rightLabel = "Kháng phép",
      rightValue =
        if (unitSnapshot.modifiers.bonusMagicResist > 0) {
          "${unitSnapshot.totalMagicResist} (+${unitSnapshot.modifiers.bonusMagicResist})"
        } else {
          "${unitSnapshot.totalMagicResist}"
        },
      rightColor = Cost4Color,
    )
    StatPairRow(
      leftLabel = "Tỉ lệ chí mạng",
      leftValue = "${unitSnapshot.totalCritRate}%",
      leftColor = SovereignGold,
      rightLabel = "Khuếch đại ST",
      rightValue = "${unitSnapshot.totalDamageAmp}%",
      rightColor = EnemyZoneBorder,
    )
    StatPairRow(
      leftLabel = "Giảm sát thương",
      leftValue = "${unitSnapshot.totalDamageReduction}%",
      leftColor = HextechCyan,
      rightLabel = "Hút máu toàn phần",
      rightValue = "${unitSnapshot.totalOmnivamp}%",
      rightColor = Cost2Color,
    )
    StatPairRow(
      leftLabel = "Tầm đánh",
      leftValue = "${champion.range} ô",
      leftColor = TextPrimary,
      rightLabel = "Mana",
      rightValue = champion.manaText(),
      rightColor = HextechCyan,
    )
    unitSnapshot.passiveStatusNoteVi()?.let { note ->
      Text(
        text = note,
        style = MaterialTheme.typography.labelSmall,
        color = SovereignGold,
        fontWeight = FontWeight.SemiBold,
      )
    }
    Text(
      text = "Máu tối đa tăng ×1.8 mỗi cấp sao (1★: ${champion.baseHp} → 2★: ${(champion.baseHp * 1.8f).toInt()} → 3★: ${(champion.baseHp * 3.24f).toInt()}).",
      style = MaterialTheme.typography.labelSmall,
      color = TextSecondary,
    )
  }
}

@Composable
private fun StatPairRow(
  leftLabel: String,
  leftValue: String,
  leftColor: Color,
  rightLabel: String,
  rightValue: String,
  rightColor: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    StatCell(
      label = leftLabel,
      value = leftValue,
      valueColor = leftColor,
      modifier = Modifier.weight(1f),
    )
    StatCell(
      label = rightLabel,
      value = rightValue,
      valueColor = rightColor,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun StatCell(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = ArenaSurfaceElevated,
    border = BorderStroke(1.dp, ArenaOutline.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        color = valueColor,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
