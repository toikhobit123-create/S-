package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.BoardSide
import com.example.ui.components.BenchBar
import com.example.ui.components.BoardSpecsDialog
import com.example.ui.components.ChampionRosterDrawer
import com.example.ui.components.ChampionStatsDialog
import com.example.ui.components.FullRosterBottomSheet
import com.example.ui.components.HexBattlefield
import com.example.ui.components.UnitControlPanel
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaSlate
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.EnemyZoneBorder
import com.example.ui.theme.HextechCyan
import com.example.ui.theme.PlayerZoneBorder
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.BoardSimulatorUiState
import com.example.ui.viewmodel.BoardSimulatorViewModel

@Composable
fun BoardSimulatorScreen(
  viewModel: BoardSimulatorViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    containerColor = ArenaObsidian,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TacticalTopBar(
        uiState = uiState,
        onCastAllSkills = viewModel::castAllBoardSkills,
        onLoadSample = viewModel::loadSampleMatchup,
        onShowSpecs = { viewModel.setShowSpecsDialog(true) },
        onClearSide = viewModel::clearSide,
        onClearBench = viewModel::clearBench,
        onClearAll = viewModel::clearAll,
      )
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
    ) {
      // Atmospheric arena stone backdrop
      Image(
        painter = painterResource(id = R.drawable.img_arena_backdrop_1797518304879),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().alpha(0.26f),
      )

      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    ArenaObsidian.copy(alpha = 0.72f),
                    Color.Transparent,
                    ArenaObsidian.copy(alpha = 0.85f),
                  ),
              ),
            ),
      )

      val isDeployOrMoveTarget =
        uiState.armedChampion != null || (uiState.selectedUnit != null && !uiState.isSwapMode)
      val isSwapTargetActive = uiState.isSwapMode && uiState.selectedUnit != null

      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight || maxWidth >= 600.dp

        if (isLandscape) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // Left/Center Main Arena: 56-hex Battlefield + 9-slot Bench underneath
            Column(
              modifier = Modifier.weight(1.48f).fillMaxHeight(),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              HexBattlefield(
                boardUnits = uiState.boardUnits,
                activeBuffs = uiState.activeBuffs,
                activeCasts = uiState.activeCasts,
                selectedSlot = uiState.selectedSlot,
                isDeployOrMoveTarget = isDeployOrMoveTarget,
                isSwapTargetActive = isSwapTargetActive,
                onHexTapped = viewModel::onSlotTapped,
                isLandscape = true,
                modifier = Modifier.weight(1f),
              )
              BenchBar(
                benchUnits = uiState.benchUnits,
                selectedSlot = uiState.selectedSlot,
                isDeployOrMoveTarget = isDeployOrMoveTarget,
                isSwapTargetActive = isSwapTargetActive,
                onBenchSlotTapped = viewModel::onSlotTapped,
                compactLandscape = true,
              )
            }

            // Right Tactical Dock: Unit Inspector/Controls + Vertical Champion Shop Grid
            Column(
              modifier = Modifier.weight(1.0f).fillMaxHeight(),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              UnitControlPanel(
                selectedSlot = uiState.selectedSlot,
                selectedUnit = uiState.selectedUnit,
                activeBuff = uiState.selectedUnit?.let { uiState.activeBuffs[it.instanceId] },
                armedChampion = uiState.armedChampion,
                spawnStarLevel = uiState.spawnStarLevel,
                isSwapMode = uiState.isSwapMode,
                onSelectStarLevel = viewModel::setSelectedStarLevel,
                onCastSkill = viewModel::castSelectedUnitSkill,
                onToggleSwapMode = viewModel::toggleSwapMode,
                onRemoveSelected = viewModel::removeSelectedUnit,
                onInspectChampion = viewModel::openStatsForChampion,
                onCancelSelection = viewModel::clearSelectionAndArm,
                compact = true,
              )

              ChampionRosterDrawer(
                champions = uiState.filteredRoster,
                armedChampion = uiState.armedChampion,
                spawnStarLevel = uiState.spawnStarLevel,
                costFilter = uiState.costFilter,
                searchQuery = uiState.searchQuery,
                onSelectChampion = viewModel::onChampionSelected,
                onSelectSpawnStar = viewModel::setSpawnStarLevel,
                onSelectCostFilter = viewModel::setCostFilter,
                onSearchQueryChange = viewModel::setSearchQuery,
                onOpenFullRoster = { viewModel.setShowFullRosterSheet(true) },
                useVerticalGrid = true,
                modifier = Modifier.weight(1f),
              )
            }
          }
        } else {
          val compactPortraitPanel = maxHeight < 960.dp
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            HexBattlefield(
              boardUnits = uiState.boardUnits,
              activeBuffs = uiState.activeBuffs,
              activeCasts = uiState.activeCasts,
              selectedSlot = uiState.selectedSlot,
              isDeployOrMoveTarget = isDeployOrMoveTarget,
              isSwapTargetActive = isSwapTargetActive,
              onHexTapped = viewModel::onSlotTapped,
              modifier =
                Modifier
                  .weight(1f)
                  .padding(horizontal = 6.dp),
            )

            BenchBar(
              benchUnits = uiState.benchUnits,
              selectedSlot = uiState.selectedSlot,
              isDeployOrMoveTarget = isDeployOrMoveTarget,
              isSwapTargetActive = isSwapTargetActive,
              onBenchSlotTapped = viewModel::onSlotTapped,
              compactLandscape = compactPortraitPanel,
              modifier = Modifier.padding(horizontal = 8.dp),
            )

            UnitControlPanel(
              selectedSlot = uiState.selectedSlot,
              selectedUnit = uiState.selectedUnit,
              activeBuff = uiState.selectedUnit?.let { uiState.activeBuffs[it.instanceId] },
              armedChampion = uiState.armedChampion,
              spawnStarLevel = uiState.spawnStarLevel,
              isSwapMode = uiState.isSwapMode,
              onSelectStarLevel = viewModel::setSelectedStarLevel,
              onCastSkill = viewModel::castSelectedUnitSkill,
              onToggleSwapMode = viewModel::toggleSwapMode,
              onRemoveSelected = viewModel::removeSelectedUnit,
              onInspectChampion = viewModel::openStatsForChampion,
              onCancelSelection = viewModel::clearSelectionAndArm,
              compact = compactPortraitPanel,
              modifier = Modifier.padding(horizontal = 8.dp),
            )

            ChampionRosterDrawer(
              champions = uiState.filteredRoster,
              armedChampion = uiState.armedChampion,
              spawnStarLevel = uiState.spawnStarLevel,
              costFilter = uiState.costFilter,
              searchQuery = uiState.searchQuery,
              onSelectChampion = viewModel::onChampionSelected,
              onSelectSpawnStar = viewModel::setSpawnStarLevel,
              onSelectCostFilter = viewModel::setCostFilter,
              onSearchQueryChange = viewModel::setSearchQuery,
              onOpenFullRoster = { viewModel.setShowFullRosterSheet(true) },
            )
          }
        }
      }
    }

    if (uiState.showSpecsDialog) {
      BoardSpecsDialog(onDismiss = { viewModel.setShowSpecsDialog(false) })
    }

    if (uiState.showFullRosterSheet) {
      FullRosterBottomSheet(
        champions = uiState.filteredRoster,
        armedChampion = uiState.armedChampion,
        costFilter = uiState.costFilter,
        searchQuery = uiState.searchQuery,
        onSelectChampion = viewModel::onChampionSelected,
        onInspectChampion = viewModel::openStatsForChampion,
        onSelectCostFilter = viewModel::setCostFilter,
        onSearchQueryChange = viewModel::setSearchQuery,
        onDismiss = { viewModel.setShowFullRosterSheet(false) },
      )
    }

    val inspecting = uiState.inspectingChampion
    if (inspecting != null) {
      val selectedMatchingUnit = uiState.selectedUnit?.takeIf { it.champion.id == inspecting.id }
      ChampionStatsDialog(
        champion = inspecting,
        initialStar = selectedMatchingUnit?.clampedStar ?: uiState.spawnStarLevel,
        initialModifiers = selectedMatchingUnit?.modifiers ?: com.example.model.UnitModifiers(),
        canEditSelectedStar = selectedMatchingUnit != null,
        canEditSelectedModifiers = selectedMatchingUnit != null,
        onStarChanged = viewModel::setSelectedStarLevel,
        onModifiersChanged = { mods -> viewModel.updateSelectedUnitModifiers { mods } },
        onResetModifiers = viewModel::resetSelectedUnitModifiers,
        onDismiss = viewModel::dismissChampionStats,
      )
    }
  }
}

@Composable
private fun TacticalTopBar(
  uiState: BoardSimulatorUiState,
  onCastAllSkills: () -> Unit,
  onLoadSample: () -> Unit,
  onShowSpecs: () -> Unit,
  onClearSide: (BoardSide) -> Unit,
  onClearBench: () -> Unit,
  onClearAll: () -> Unit,
) {
  var clearMenuExpanded by remember { mutableStateOf(false) }

  Surface(
    color = ArenaSlate.copy(alpha = 0.94f),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      BoxWithConstraints(modifier = Modifier.weight(1f)) {
        val inlineStats = maxWidth >= 330.dp
        if (inlineStats) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(R.string.title_set_19),
              style = MaterialTheme.typography.titleLarge,
              color = SovereignGold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CountPill(text = "Bạn: ${uiState.playerCount}", color = PlayerZoneBorder)
              CountPill(text = "Đối thủ: ${uiState.enemyCount}", color = EnemyZoneBorder)
              CountPill(text = "Dự bị: ${uiState.benchCount}/9", color = HextechCyan)
            }
          }
        } else {
          Column {
            Text(
              text = stringResource(R.string.title_set_19),
              style = MaterialTheme.typography.headlineSmall,
              color = SovereignGold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CountPill(text = "Bạn: ${uiState.playerCount}", color = PlayerZoneBorder)
              CountPill(text = "Đối thủ: ${uiState.enemyCount}", color = EnemyZoneBorder)
              CountPill(text = "Dự bị: ${uiState.benchCount}/9", color = HextechCyan)
            }
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onCastAllSkills,
          enabled = uiState.boardUnits.isNotEmpty(),
          modifier = Modifier.testTag("cast_all_skills_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = "Diễn hoạt ảnh kỹ năng toàn sân",
            tint = if (uiState.boardUnits.isNotEmpty()) com.example.ui.theme.Cost2Color else TextSecondary.copy(alpha = 0.4f),
            modifier = Modifier.size(24.dp),
          )
        }

        IconButton(
          onClick = onLoadSample,
          modifier = Modifier.testTag("sample_comp_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.AutoFixHigh,
            contentDescription = stringResource(R.string.cd_sample_comp),
            tint = SovereignGold,
            modifier = Modifier.size(22.dp),
          )
        }

        IconButton(
          onClick = onShowSpecs,
          modifier = Modifier.testTag("board_specs_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = stringResource(R.string.cd_board_specs),
            tint = HextechCyan,
            modifier = Modifier.size(22.dp),
          )
        }

        Box {
          IconButton(
            onClick = { clearMenuExpanded = true },
            modifier = Modifier.testTag("clear_menu_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteSweep,
              contentDescription = stringResource(R.string.cd_clear_menu),
              tint = TextPrimary,
              modifier = Modifier.size(22.dp),
            )
          }

          DropdownMenu(
            expanded = clearMenuExpanded,
            onDismissRequest = { clearMenuExpanded = false },
            containerColor = ArenaSurfaceElevated,
          ) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_clear_player), color = PlayerZoneBorder) },
              onClick = {
                clearMenuExpanded = false
                onClearSide(BoardSide.PLAYER)
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_clear_enemy), color = EnemyZoneBorder) },
              onClick = {
                clearMenuExpanded = false
                onClearSide(BoardSide.ENEMY)
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_clear_bench), color = TextSecondary) },
              onClick = {
                clearMenuExpanded = false
                onClearBench()
              },
            )
            HorizontalDivider()
            DropdownMenuItem(
              text = {
                Text(
                  text = stringResource(R.string.action_clear_all),
                  color = SovereignGold,
                  fontWeight = FontWeight.Bold,
                )
              },
              onClick = {
                clearMenuExpanded = false
                onClearAll()
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CountPill(
  text: String,
  color: Color,
) {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = color.copy(alpha = 0.14f),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = color,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
    )
  }
}
