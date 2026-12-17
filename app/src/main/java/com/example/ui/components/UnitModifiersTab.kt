package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ChampionDef
import com.example.model.PlacedUnit
import com.example.model.UnitModifiers
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnitModifiersTab(
  champion: ChampionDef,
  unitSnapshot: PlacedUnit,
  modifiers: UnitModifiers,
  onUpdateModifiers: (UnitModifiers) -> Unit,
  onResetModifiers: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    // Live impact summary banner + Reset button
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = ArenaSurfaceElevated,
      border = BorderStroke(1.dp, HextechCyan.copy(alpha = 0.45f)),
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
            text = "Tùy chỉnh chỉ số & Nội tại",
            style = MaterialTheme.typography.titleSmall,
            color = HextechCyan,
            fontWeight = FontWeight.Bold,
          )
          Surface(
            onClick = onResetModifiers,
            enabled = modifiers.hasAnyBonus,
            shape = RoundedCornerShape(8.dp),
            color = if (modifiers.hasAnyBonus) EnemyZoneBorder.copy(alpha = 0.16f) else ArenaObsidian.copy(alpha = 0.45f),
            border =
              BorderStroke(
                1.dp,
                if (modifiers.hasAnyBonus) EnemyZoneBorder.copy(alpha = 0.7f) else ArenaOutline.copy(alpha = 0.35f),
              ),
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .testTag("reset_modifiers_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.RestartAlt,
                contentDescription = "Đặt lại chỉ số cộng thêm",
                tint = if (modifiers.hasAnyBonus) EnemyZoneBorder else TextSecondary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Đặt lại",
                style = MaterialTheme.typography.labelMedium,
                color = if (modifiers.hasAnyBonus) EnemyZoneBorder else TextSecondary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        val liveSkill = champion.skill?.summaryForUnit(unitSnapshot)
        if (liveSkill != null) {
          Text(
            text = "Hiệu lực kỹ năng (${unitSnapshot.clampedStar}★): $liveSkill",
            style = MaterialTheme.typography.labelMedium,
            color = SovereignGold,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }

    // Champion-specific passive mechanics card (when applicable)
    ChampionPassiveControls(
      champion = champion,
      unitSnapshot = unitSnapshot,
      modifiers = modifiers,
      onUpdateModifiers = onUpdateModifiers,
    )

    // Core Scaling Stats (HP, SMPT, SMCK, AS, KĐST, Hút máu, Giáp/KP, Chí mạng, Giảm ST)
    ModifierStepperRow(
      label = "Máu cộng thêm",
      displayValue = "${unitSnapshot.totalHp} (+${modifiers.bonusHp + unitSnapshot.passiveBonusHp})",
      accentColor = Cost2Color,
      stepSmall = 100,
      stepLarge = 500,
      currentValue = modifiers.bonusHp,
      onValueChange = { next -> onUpdateModifiers(modifiers.copy(bonusHp = next.coerceAtLeast(0))) },
      tagPrefix = "mod_hp",
    )

    ModifierStepperRow(
      label = "Sức Mạnh Phép Thuật (SMPT)",
      displayValue = "${unitSnapshot.totalAp}% (+${modifiers.bonusAp + unitSnapshot.passiveBonusAp}%)",
      accentColor = HextechCyan,
      stepSmall = 10,
      stepLarge = 50,
      currentValue = modifiers.bonusAp,
      onValueChange = { next -> onUpdateModifiers(modifiers.copy(bonusAp = next.coerceAtLeast(0))) },
      tagPrefix = "mod_ap",
    )

    ModifierStepperRow(
      label = "Sức Mạnh Công Kích (SMCK)",
      displayValue = "${unitSnapshot.totalAtk} (+${modifiers.bonusAtk})",
      accentColor = SovereignGold,
      stepSmall = 10,
      stepLarge = 30,
      currentValue = modifiers.bonusAtk,
      onValueChange = { next -> onUpdateModifiers(modifiers.copy(bonusAtk = next.coerceAtLeast(0))) },
      tagPrefix = "mod_atk",
    )

    ModifierStepperRow(
      label = "Khuếch Đại Sát Thương",
      displayValue = "${unitSnapshot.totalDamageAmp}% (+${modifiers.bonusDamageAmp}%)",
      accentColor = EnemyZoneBorder,
      stepSmall = 5,
      stepLarge = 15,
      currentValue = modifiers.bonusDamageAmp,
      onValueChange = { next -> onUpdateModifiers(modifiers.copy(bonusDamageAmp = next.coerceAtLeast(0))) },
      tagPrefix = "mod_amp",
    )

    ModifierStepperRow(
      label = "Tốc Độ Đánh cộng thêm",
      displayValue =
        String.format(
          Locale.US,
          "%.2f (+%d%%)",
          unitSnapshot.totalAttackSpeed,
          modifiers.bonusAttackSpeedPct,
        ),
      accentColor = TextPrimary,
      stepSmall = 15,
      stepLarge = 50,
      currentValue = modifiers.bonusAttackSpeedPct,
      onValueChange = { next ->
        onUpdateModifiers(modifiers.copy(bonusAttackSpeedPct = next.coerceAtLeast(0)))
      },
      tagPrefix = "mod_as",
    )

    ModifierStepperRow(
      label = "Hút Máu Toàn Phần",
      displayValue = "${unitSnapshot.totalOmnivamp}% (+${modifiers.bonusOmnivamp}%)",
      accentColor = Cost2Color,
      stepSmall = 5,
      stepLarge = 15,
      currentValue = modifiers.bonusOmnivamp,
      onValueChange = { next ->
        onUpdateModifiers(modifiers.copy(bonusOmnivamp = next.coerceIn(0, 100)))
      },
      tagPrefix = "mod_vamp",
    )

    ModifierStepperRow(
      label = "Giáp cộng thêm",
      displayValue = "${unitSnapshot.totalArmor} (+${modifiers.bonusArmor})",
      accentColor = TextPrimary,
      stepSmall = 10,
      stepLarge = 30,
      currentValue = modifiers.bonusArmor,
      onValueChange = { next -> onUpdateModifiers(modifiers.copy(bonusArmor = next.coerceAtLeast(0))) },
      tagPrefix = "mod_armor",
    )

    ModifierStepperRow(
      label = "Kháng Phép cộng thêm",
      displayValue = "${unitSnapshot.totalMagicResist} (+${modifiers.bonusMagicResist})",
      accentColor = Cost4Color,
      stepSmall = 10,
      stepLarge = 30,
      currentValue = modifiers.bonusMagicResist,
      onValueChange = { next ->
        onUpdateModifiers(modifiers.copy(bonusMagicResist = next.coerceAtLeast(0)))
      },
      tagPrefix = "mod_mr",
    )

    ModifierStepperRow(
      label = "Giảm Sát Thương (%)",
      displayValue = "${unitSnapshot.totalDamageReduction}% (+${modifiers.bonusDamageReduction}%)",
      accentColor = HextechCyan,
      stepSmall = 5,
      stepLarge = 10,
      currentValue = modifiers.bonusDamageReduction,
      onValueChange = { next ->
        onUpdateModifiers(modifiers.copy(bonusDamageReduction = next.coerceIn(0, 90)))
      },
      tagPrefix = "mod_dr",
    )

    ModifierStepperRow(
      label = "Tỉ Lệ Chí Mạng (%)",
      displayValue = "${unitSnapshot.totalCritRate}% (+${modifiers.bonusCritRate}%)",
      accentColor = SovereignGold,
      stepSmall = 10,
      stepLarge = 25,
      currentValue = modifiers.bonusCritRate,
      onValueChange = { next ->
        onUpdateModifiers(modifiers.copy(bonusCritRate = next.coerceIn(0, 75)))
      },
      tagPrefix = "mod_crit",
    )
  }
}

@Composable
private fun ChampionPassiveControls(
  champion: ChampionDef,
  unitSnapshot: PlacedUnit,
  modifiers: UnitModifiers,
  onUpdateModifiers: (UnitModifiers) -> Unit,
) {
  when (champion.id) {
    "kobuko_19" -> {
      ModifierStepperRow(
        label = "Nội tại Hyperpop: Phấn Khích (tăng +75% thành Máu)",
        displayValue = "${modifiers.hyperpopHype} → +${unitSnapshot.passiveBonusHp} Máu",
        accentColor = SovereignGold,
        stepSmall = 50,
        stepLarge = 200,
        currentValue = modifiers.hyperpopHype,
        onValueChange = { next ->
          onUpdateModifiers(modifiers.copy(hyperpopHype = next.coerceAtLeast(0)))
        },
        tagPrefix = "passive_kobuko",
      )
    }

    "neeko_19" -> {
      ModifierStepperRow(
        label = "Nội tại Fan Club K/DA: Số mạng hạ gục (+1% SMPT/mạng)",
        displayValue = "${modifiers.neekoStacks} mạng → +${unitSnapshot.passiveBonusAp}% SMPT",
        accentColor = HextechCyan,
        stepSmall = 1,
        stepLarge = 5,
        currentValue = modifiers.neekoStacks,
        onValueChange = { next ->
          onUpdateModifiers(modifiers.copy(neekoStacks = next.coerceAtLeast(0)))
        },
        tagPrefix = "passive_neeko",
      )
    }

    "kayn_19" -> {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = ArenaSurfaceElevated,
        border =
          BorderStroke(
            1.dp,
            if (modifiers.kaynShadowForm) Cost4Color.copy(alpha = 0.8f) else ArenaOutline.copy(alpha = 0.45f),
          ),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
              text = "Sát Thủ Bóng Tối (< 70% Máu)",
              style = MaterialTheme.typography.labelMedium,
              color = Cost4Color,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Kích hoạt +35% sát thương phép cộng thêm từ chiêu",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
          Switch(
            checked = modifiers.kaynShadowForm,
            onCheckedChange = { checked ->
              onUpdateModifiers(modifiers.copy(kaynShadowForm = checked))
            },
            colors =
              SwitchDefaults.colors(
                checkedThumbColor = ArenaObsidian,
                checkedTrackColor = Cost4Color,
              ),
            modifier = Modifier.testTag("passive_kayn_switch"),
          )
        }
      }
    }

    "olaf_19" -> {
      ModifierStepperRow(
        label = "Cuồng Nộ: % Máu đã mất (tăng Tốc đánh)",
        displayValue = "${modifiers.olafMissingHpPct}% mất → +${unitSnapshot.passiveBonusAttackSpeedPct.toInt()}% TĐ",
        accentColor = EnemyZoneBorder,
        stepSmall = 10,
        stepLarge = 25,
        currentValue = modifiers.olafMissingHpPct,
        onValueChange = { next ->
          onUpdateModifiers(modifiers.copy(olafMissingHpPct = next.coerceIn(0, 99)))
        },
        tagPrefix = "passive_olaf",
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModifierStepperRow(
  label: String,
  displayValue: String,
  accentColor: Color,
  stepSmall: Int,
  stepLarge: Int,
  currentValue: Int,
  onValueChange: (Int) -> Unit,
  tagPrefix: String,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = ArenaSurfaceElevated,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = TextPrimary,
          modifier = Modifier.weight(1f).padding(end = 6.dp),
        )
        Text(
          text = displayValue,
          style = MaterialTheme.typography.labelMedium,
          color = accentColor,
          fontWeight = FontWeight.Bold,
        )
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        StepChipButton(
          text = "-$stepLarge",
          enabled = currentValue > 0,
          accent = EnemyZoneBorder,
          onClick = { onValueChange(currentValue - stepLarge) },
          modifier = Modifier.testTag("${tagPrefix}_minus_large"),
        )
        StepChipButton(
          text = "-$stepSmall",
          enabled = currentValue > 0,
          accent = EnemyZoneBorder,
          onClick = { onValueChange(currentValue - stepSmall) },
          modifier = Modifier.testTag("${tagPrefix}_minus_small"),
        )
        StepChipButton(
          text = "+$stepSmall",
          enabled = true,
          accent = accentColor,
          onClick = { onValueChange(currentValue + stepSmall) },
          modifier = Modifier.testTag("${tagPrefix}_plus_small"),
        )
        StepChipButton(
          text = "+$stepLarge",
          enabled = true,
          accent = accentColor,
          onClick = { onValueChange(currentValue + stepLarge) },
          modifier = Modifier.testTag("${tagPrefix}_plus_large"),
        )
      }
    }
  }
}

@Composable
private fun StepChipButton(
  text: String,
  enabled: Boolean,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(8.dp),
    color = if (enabled) ArenaSurfaceHigh else ArenaObsidian.copy(alpha = 0.4f),
    border =
      BorderStroke(
        1.dp,
        if (enabled) accent.copy(alpha = 0.6f) else ArenaOutline.copy(alpha = 0.3f),
      ),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .heightIn(min = 48.dp)
        .semantics { contentDescription = "Điều chỉnh $text" },
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 12.dp),
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = if (enabled) accent else TextSecondary.copy(alpha = 0.5f),
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
