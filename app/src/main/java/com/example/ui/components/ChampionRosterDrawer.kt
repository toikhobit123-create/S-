package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BoardSpecs
import com.example.model.ChampionDef
import com.example.model.PlacedUnit
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSlate
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaSurfaceHigh
import com.example.ui.theme.Cost1Color
import com.example.ui.theme.Cost2Color
import com.example.ui.theme.Cost3Color
import com.example.ui.theme.Cost4Color
import com.example.ui.theme.Cost5Color
import com.example.ui.theme.HextechCyan
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ChampionRosterDrawer(
  champions: List<ChampionDef>,
  armedChampion: ChampionDef?,
  spawnStarLevel: Int,
  costFilter: Int?,
  searchQuery: String,
  onSelectChampion: (ChampionDef) -> Unit,
  onSelectSpawnStar: (Int) -> Unit,
  onSelectCostFilter: (Int?) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onOpenFullRoster: () -> Unit,
  useVerticalGrid: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("champion_roster_drawer"),
    shape = RoundedCornerShape(if (useVerticalGrid) 14.dp else 18.dp),
    color = ArenaSlate,
    border = BorderStroke(1.dp, ArenaOutline.copy(alpha = 0.55f)),
  ) {
    Column(
      modifier =
        Modifier.padding(
          horizontal = if (useVerticalGrid) 8.dp else 10.dp,
          vertical = if (useVerticalGrid) 6.dp else 5.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(if (useVerticalGrid) 4.dp else 3.dp),
    ) {
      // Top row: Default spawn star selector + Expand grid button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        // Default star level picker for newly placed units
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          if (!useVerticalGrid) {
            Text(
              text = stringResource(R.string.default_star_label),
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
          for (star in BoardSpecs.MIN_STAR..BoardSpecs.MAX_STAR) {
            val selected = spawnStarLevel == star
            val starColor = PlacedUnit.starColor(star)
            Surface(
              onClick = { onSelectSpawnStar(star) },
              shape = RoundedCornerShape(8.dp),
              color = if (selected) starColor.copy(alpha = 0.22f) else ArenaSurfaceElevated,
              border = BorderStroke(1.dp, if (selected) starColor else ArenaOutline.copy(alpha = 0.5f)),
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .heightIn(min = 36.dp)
                  .testTag("spawn_star_$star"),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = if (useVerticalGrid) 6.dp else 7.dp),
              ) {
                Text(
                  text = "${star}★",
                  color = if (selected) starColor else TextSecondary,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }

        TextButton(
          onClick = onOpenFullRoster,
          modifier = Modifier.testTag("expand_roster_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.GridView,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.action_expand_roster),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }

      // Cost filter pills row
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        item {
          CostFilterChip(
            label = stringResource(R.string.filter_all_costs),
            selected = costFilter == null,
            accentColor = HextechCyan,
            onClick = { onSelectCostFilter(null) },
          )
        }
        items(listOf(1, 2, 3, 4, 5)) { cost ->
          val color =
            when (cost) {
              1 -> Cost1Color
              2 -> Cost2Color
              3 -> Cost3Color
              4 -> Cost4Color
              else -> Cost5Color
            }
          CostFilterChip(
            label = "${cost}G",
            selected = costFilter == cost,
            accentColor = color,
            onClick = { onSelectCostFilter(cost) },
          )
        }
      }

      if (champions.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxWidth().height(76.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Không tìm thấy tướng phù hợp",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      } else if (useVerticalGrid) {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 108.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
          modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
          items(champions, key = { it.id }) { champ ->
            ChampionPaletteCard(
              champion = champ,
              isArmed = armedChampion?.id == champ.id,
              onClick = { onSelectChampion(champ) },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      } else {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          items(champions, key = { it.id }) { champ ->
            ChampionPaletteCard(
              champion = champ,
              isArmed = armedChampion?.id == champ.id,
              onClick = { onSelectChampion(champ) },
              compact = true,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CostFilterChip(
  label: String,
  selected: Boolean,
  accentColor: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
      )
    },
    colors =
      FilterChipDefaults.filterChipColors(
        containerColor = ArenaSurfaceElevated,
        labelColor = TextSecondary,
        selectedContainerColor = accentColor.copy(alpha = 0.22f),
        selectedLabelColor = accentColor,
      ),
    border =
      FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
        borderColor = ArenaOutline.copy(alpha = 0.6f),
        selectedBorderColor = accentColor,
      ),
  )
}

@Composable
fun ChampionPaletteCard(
  champion: ChampionDef,
  isArmed: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  onInspect: (() -> Unit)? = null,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (isArmed) champion.costColor.copy(alpha = 0.24f) else ArenaSurfaceElevated,
    border =
      BorderStroke(
        width = if (isArmed) 2.dp else 1.dp,
        color = if (isArmed) SovereignGold else champion.costColor.copy(alpha = 0.6f),
      ),
    modifier =
      modifier
        .width(if (compact) 118.dp else 114.dp)
        .heightIn(min = if (compact) 56.dp else 76.dp)
        .testTag("roster_champ_${champion.id}"),
  ) {
    if (compact) {
      Row(
        modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ChampionAvatar(
          champion = champion,
          size = 28.dp,
          monogramFontSize = 9.5.sp,
          borderWidth = 1.25.dp,
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = champion.name,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${champion.cost}G • ${champion.traits.firstOrNull().orEmpty()}",
            style = MaterialTheme.typography.labelSmall,
            color = champion.costColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    } else {
      Column(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ChampionAvatar(
            champion = champion,
            size = 26.dp,
            monogramFontSize = 9.sp,
            borderWidth = 1.25.dp,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "${champion.cost}G",
              color = champion.costColor,
              fontSize = 11.sp,
              fontWeight = FontWeight.ExtraBold,
            )
            if (onInspect != null) {
              IconButton(
                onClick = onInspect,
                modifier = Modifier.testTag("roster_inspect_${champion.id}"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Assessment,
                  contentDescription = "Xem chỉ số ${champion.name}",
                  tint = HextechCyan,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }

        Text(
          text = champion.name,
          style = MaterialTheme.typography.labelMedium,
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Text(
          text = champion.traits.joinToString(" • "),
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Text(
          text = "HP ${champion.baseHp} • ${champion.baseAtk} ATK",
          style = MaterialTheme.typography.labelSmall,
          color = HextechCyan.copy(alpha = 0.9f),
          fontSize = 9.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullRosterBottomSheet(
  champions: List<ChampionDef>,
  armedChampion: ChampionDef?,
  costFilter: Int?,
  searchQuery: String,
  onSelectChampion: (ChampionDef) -> Unit,
  onInspectChampion: (ChampionDef) -> Unit,
  onSelectCostFilter: (Int?) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = ArenaObsidian,
    contentColor = TextPrimary,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Kho tướng TFT Set 19 (${champions.size})",
        style = MaterialTheme.typography.headlineSmall,
        color = SovereignGold,
      )

      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        singleLine = true,
        placeholder = { Text(stringResource(R.string.search_champion_hint)) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
              )
            }
          }
        },
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HextechCyan,
            unfocusedBorderColor = ArenaOutline,
            focusedContainerColor = ArenaSurfaceHigh,
            unfocusedContainerColor = ArenaSurfaceElevated,
          ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
          CostFilterChip(
            label = stringResource(R.string.filter_all_costs),
            selected = costFilter == null,
            accentColor = HextechCyan,
            onClick = { onSelectCostFilter(null) },
          )
        }
        items(listOf(1, 2, 3, 4, 5)) { cost ->
          val color =
            when (cost) {
              1 -> Cost1Color
              2 -> Cost2Color
              3 -> Cost3Color
              4 -> Cost4Color
              else -> Cost5Color
            }
          CostFilterChip(
            label = "${cost}G",
            selected = costFilter == cost,
            accentColor = color,
            onClick = { onSelectCostFilter(cost) },
          )
        }
      }

      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 132.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
      ) {
        items(champions, key = { it.id }) { champ ->
          ChampionPaletteCard(
            champion = champ,
            isArmed = armedChampion?.id == champ.id,
            onClick = { onSelectChampion(champ) },
            onInspect = { onInspectChampion(champ) },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}
