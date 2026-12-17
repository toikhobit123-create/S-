package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import com.example.model.ChampionDef
import com.example.model.PlacedUnit
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaSurfaceHigh
import com.example.ui.theme.EnemyZoneBorder
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Color
import com.example.model.ActiveUnitBuff
import com.example.ui.theme.Cost2Color
import com.example.ui.theme.HextechCyan
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun UnitControlPanel(
  selectedSlot: BoardSlotId?,
  selectedUnit: PlacedUnit?,
  activeBuff: ActiveUnitBuff? = null,
  armedChampion: ChampionDef?,
  spawnStarLevel: Int,
  isSwapMode: Boolean,
  onSelectStarLevel: (Int) -> Unit,
  onCastSkill: (() -> Unit)? = null,
  onToggleSwapMode: () -> Unit,
  onRemoveSelected: () -> Unit,
  onInspectChampion: (ChampionDef) -> Unit,
  onCancelSelection: () -> Unit,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("unit_control_panel"),
    shape = RoundedCornerShape(14.dp),
    color = ArenaSurfaceElevated,
    border =
      BorderStroke(
        1.dp,
        when {
          selectedUnit != null -> selectedUnit.champion.costColor.copy(alpha = 0.65f)
          armedChampion != null -> HextechCyan.copy(alpha = 0.7f)
          selectedSlot != null -> SovereignGold.copy(alpha = 0.6f)
          else -> ArenaOutline.copy(alpha = 0.5f)
        },
      ),
  ) {
    AnimatedContent(
      targetState = Triple(selectedUnit, armedChampion, selectedSlot),
      label = "controlPanelContent",
    ) { (unit, armed, slot) ->
      when {
        unit != null && slot != null -> {
          SelectedUnitEditor(
            slot = slot,
            unit = unit,
            activeBuff = activeBuff,
            isSwapMode = isSwapMode,
            compact = compact,
            onSelectStarLevel = onSelectStarLevel,
            onCastSkill = if (slot is BoardSlotId.Hex) onCastSkill else null,
            onToggleSwapMode = onToggleSwapMode,
            onRemoveSelected = onRemoveSelected,
            onInspectStats = { onInspectChampion(unit.champion) },
          )
        }
        armed != null -> {
          ArmedChampionBanner(
            champion = armed,
            spawnStarLevel = spawnStarLevel,
            onInspectStats = { onInspectChampion(armed) },
            onCancel = onCancelSelection,
          )
        }
        slot != null -> {
          EmptySlotSelectedBanner(
            slot = slot,
            onCancel = onCancelSelection,
          )
        }
        else -> {
          IdleInstructionBanner()
        }
      }
    }
  }
}

@Composable
private fun SelectedUnitEditor(
  slot: BoardSlotId,
  unit: PlacedUnit,
  activeBuff: ActiveUnitBuff?,
  isSwapMode: Boolean,
  compact: Boolean = false,
  onSelectStarLevel: (Int) -> Unit,
  onCastSkill: (() -> Unit)?,
  onToggleSwapMode: () -> Unit,
  onRemoveSelected: () -> Unit,
  onInspectStats: () -> Unit,
) {
  val slotLabel =
    when (slot) {
      is BoardSlotId.Hex -> slot.displayLabelVi()
      is BoardSlotId.Bench -> slot.displayLabelVi()
    }

  val baseModifier =
    if (compact) {
      Modifier
        .fillMaxWidth()
        .heightIn(max = 160.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 8.dp, vertical = 6.dp)
    } else {
      Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 8.dp)
    }

  Column(
    modifier = baseModifier,
    verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
  ) {
    // Top row: Unit identity + stats + swap & remove buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ChampionAvatar(
        champion = unit.champion,
        size = 38.dp,
        monogramFontSize = 13.sp,
        borderWidth = 1.5.dp,
      )

      Spacer(modifier = Modifier.width(8.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = unit.champion.name,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${unit.champion.cost}G",
            style = MaterialTheme.typography.labelSmall,
            color = unit.champion.costColor,
            fontWeight = FontWeight.Bold,
            modifier =
              Modifier
                .background(unit.champion.costColor.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp),
          )
        }
        Text(
          text = "$slotLabel • ${unit.champion.role.labelVi}",
          style = MaterialTheme.typography.labelSmall,
          color = HextechCyan,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            buildString {
              append("Máu ${unit.totalHp} • SMCK ${unit.totalAtk} • SMPT ${unit.totalAp}%")
              append(" • Giáp/KP ${unit.totalArmor}/${unit.totalMagicResist}")
              if (unit.modifiers.hasAnyBonus) append(" • +Chỉ số")
            },
          style = MaterialTheme.typography.labelSmall,
          color = if (unit.modifiers.hasAnyBonus) SovereignGold else TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (onCastSkill != null) {
        Surface(
          onClick = onCastSkill,
          shape = RoundedCornerShape(10.dp),
          color = SovereignGold.copy(alpha = 0.2f),
          border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.85f)),
          modifier =
            Modifier
              .heightIn(min = 48.dp)
              .testTag("cast_skill_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = "Tung chiêu tướng đang chọn",
              tint = SovereignGold,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Chiêu",
              style = MaterialTheme.typography.labelMedium,
              color = SovereignGold,
              fontWeight = FontWeight.Bold,
            )
          }
        }
        Spacer(modifier = Modifier.width(4.dp))
      }

      // Inspect full combat stats button
      IconButton(
        onClick = onInspectStats,
        modifier = Modifier.testTag("inspect_stats_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Assessment,
          contentDescription = "Xem toàn bộ chỉ số tướng",
          tint = HextechCyan,
          modifier = Modifier.size(22.dp),
        )
      }

      // Swap Mode Button
      Surface(
        onClick = onToggleSwapMode,
        shape = RoundedCornerShape(10.dp),
        color = if (isSwapMode) HextechCyan.copy(alpha = 0.22f) else ArenaSurfaceHigh,
        border = BorderStroke(1.dp, if (isSwapMode) HextechCyan else ArenaOutline),
        modifier =
          Modifier
            .heightIn(min = 48.dp)
            .testTag("swap_unit_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.SwapHoriz,
            contentDescription = stringResource(R.string.cd_swap_unit),
            tint = if (isSwapMode) HextechCyan else TextPrimary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = stringResource(R.string.action_swap),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSwapMode) HextechCyan else TextPrimary,
          )
        }
      }

      IconButton(
        onClick = onRemoveSelected,
        modifier = Modifier.testTag("remove_unit_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.cd_remove_unit),
          tint = EnemyZoneBorder,
          modifier = Modifier.size(22.dp),
        )
      }
    }

    if (activeBuff != null && (activeBuff.shieldAmount > 0 || activeBuff.bonusHpActive > 0 || activeBuff.healingPerSec > 0)) {
      val baseHp = unit.totalHp
      val bonusHp = activeBuff.bonusHpActive
      val effectiveHp = baseHp + bonusHp
      val shield = activeBuff.shieldAmount
      val total = (effectiveHp + shield).coerceAtLeast(1).toFloat()
      Row(
        modifier = Modifier.fillMaxWidth().testTag("active_buff_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier =
            Modifier
              .weight(1f)
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(ArenaObsidian),
        ) {
          Box(
            modifier =
              Modifier
                .weight(effectiveHp / total)
                .height(8.dp)
                .background(Cost2Color),
          )
          if (shield > 0) {
            Box(
              modifier =
                Modifier
                  .weight(shield / total)
                  .height(8.dp)
                  .background(Color.White),
            )
          }
        }
        val statusText =
          buildString {
            append("Máu $effectiveHp")
            if (bonusHp > 0) append(" (+$bonusHp)")
            if (shield > 0) append(" + Khiên $shield")
            if (activeBuff.healingPerSec > 0) append(" • +${activeBuff.healingPerSec}/s")
          }
        Text(
          text = statusText,
          style = MaterialTheme.typography.labelSmall,
          color = if (shield > 0) Color.White else Cost2Color,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    // Bottom row: Star level selector (1★, 2★, 3★, 4★) + hint
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = "Cấp sao:",
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
      )

      for (star in BoardSpecs.MIN_STAR..BoardSpecs.MAX_STAR) {
        val selected = unit.clampedStar == star
        val starColor = PlacedUnit.starColor(star)
        Box(
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(
                if (selected) starColor.copy(alpha = 0.22f) else ArenaObsidian.copy(alpha = 0.55f),
              )
              .clickable(
                role = Role.RadioButton,
                onClick = { onSelectStarLevel(star) },
              )
              .semantics { contentDescription = "Chỉnh tướng lên $star sao" }
              .testTag("star_button_$star"),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            color = androidx.compose.ui.graphics.Color.Transparent,
            border =
              BorderStroke(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) starColor else ArenaOutline.copy(alpha = 0.6f),
              ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = PlacedUnit.starText(star),
                color = if (selected) starColor else TextSecondary,
                fontSize = if (star == 4) 10.sp else 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }
          }
        }
      }
    }

    val skillSummary =
      unit.champion.skill?.let { sk ->
        val lineSummary = sk.summaryForUnit(unit)
        if (lineSummary != null) "Kỹ năng: ${sk.name} • $lineSummary" else "Kỹ năng: ${sk.name}"
      }

    if (skillSummary != null) {
      Surface(
        onClick = onInspectStats,
        shape = RoundedCornerShape(8.dp),
        color = ArenaObsidian.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, ArenaOutline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth().testTag("skill_summary_chip"),
      ) {
        Text(
          text = skillSummary,
          style = MaterialTheme.typography.labelSmall,
          color = SovereignGold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
        )
      }
    }

    Text(
      text =
        if (isSwapMode) stringResource(R.string.hint_swap_unit)
        else stringResource(R.string.hint_move_unit),
      style = MaterialTheme.typography.labelSmall,
      color = if (isSwapMode) HextechCyan else TextSecondary,
    )
  }
}

@Composable
private fun ArmedChampionBanner(
  champion: ChampionDef,
  spawnStarLevel: Int,
  onInspectStats: () -> Unit,
  onCancel: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    ChampionAvatar(
      champion = champion,
      size = 32.dp,
      monogramFontSize = 11.sp,
      borderWidth = 1.5.dp,
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = "Sẵn sàng đặt: ${champion.name} (${PlacedUnit.starText(spawnStarLevel)})",
        style = MaterialTheme.typography.titleSmall,
        color = TextPrimary,
      )
      Text(
        text = "${champion.role.labelVi} • Máu ${champion.baseHp} • SMCK ${champion.baseAtk}",
        style = MaterialTheme.typography.labelSmall,
        color = HextechCyan,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    IconButton(
      onClick = onInspectStats,
      modifier = Modifier.testTag("inspect_armed_stats_button"),
    ) {
      Icon(
        imageVector = Icons.Outlined.Assessment,
        contentDescription = "Xem chỉ số cơ bản tướng",
        tint = HextechCyan,
        modifier = Modifier.size(20.dp),
      )
    }
    IconButton(
      onClick = onCancel,
      modifier = Modifier.testTag("cancel_armed_button"),
    ) {
      Icon(
        imageVector = Icons.Outlined.Close,
        contentDescription = stringResource(R.string.cd_cancel_selection),
        tint = TextSecondary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
private fun EmptySlotSelectedBanner(
  slot: BoardSlotId,
  onCancel: () -> Unit,
) {
  val label =
    when (slot) {
      is BoardSlotId.Hex -> slot.displayLabelVi()
      is BoardSlotId.Bench -> slot.displayLabelVi()
    }
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.TouchApp,
      contentDescription = null,
      tint = SovereignGold,
      modifier = Modifier.size(20.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = "Đã chọn ô trống: $label",
        style = MaterialTheme.typography.titleSmall,
        color = SovereignGold,
      )
      Text(
        text = "Chạm vào một tướng trong danh sách bên dưới để đặt ngay",
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
      )
    }
    IconButton(onClick = onCancel) {
      Icon(
        imageVector = Icons.Outlined.Close,
        contentDescription = stringResource(R.string.cd_cancel_selection),
        tint = TextSecondary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
private fun IdleInstructionBanner() {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.TouchApp,
      contentDescription = null,
      tint = TextSecondary,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = stringResource(R.string.hint_tap_hex),
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
    )
  }
}
