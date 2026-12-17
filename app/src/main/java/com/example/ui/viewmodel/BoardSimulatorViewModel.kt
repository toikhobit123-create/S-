package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Set19Roster
import com.example.model.ActiveSkillCast
import com.example.model.ActiveUnitBuff
import com.example.model.BoardSide
import com.example.model.BoardSlotId
import com.example.model.BoardSpecs
import com.example.model.ChampionDef
import com.example.model.PlacedUnit
import com.example.model.UnitModifiers
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BoardSimulatorUiState(
  val boardUnits: Map<BoardSlotId.Hex, PlacedUnit> = emptyMap(),
  val benchUnits: Map<BoardSlotId.Bench, PlacedUnit> = emptyMap(),
  val activeBuffs: Map<String, ActiveUnitBuff> = emptyMap(),
  val activeCasts: List<ActiveSkillCast> = emptyList(),
  val selectedSlot: BoardSlotId? = null,
  val armedChampion: ChampionDef? = null,
  val spawnStarLevel: Int = 1,
  val costFilter: Int? = null,
  val searchQuery: String = "",
  val isSwapMode: Boolean = false,
  val showSpecsDialog: Boolean = false,
  val showFullRosterSheet: Boolean = false,
  val inspectingChampion: ChampionDef? = null,
) {
  val playerCount: Int
    get() = boardUnits.keys.count { it.side == BoardSide.PLAYER }

  val enemyCount: Int
    get() = boardUnits.keys.count { it.side == BoardSide.ENEMY }

  val benchCount: Int
    get() = benchUnits.size

  val selectedUnit: PlacedUnit?
    get() =
      when (val slot = selectedSlot) {
        is BoardSlotId.Hex -> boardUnits[slot]
        is BoardSlotId.Bench -> benchUnits[slot]
        null -> null
      }

  val filteredRoster: List<ChampionDef>
    get() {
      val query = searchQuery.trim().lowercase()
      return Set19Roster.champions.filter { champ ->
        val matchesCost = costFilter == null || champ.cost == costFilter
        val matchesQuery =
          query.isEmpty() ||
            champ.name.lowercase().contains(query) ||
            champ.traits.any { it.lowercase().contains(query) } ||
            champ.role.labelVi.lowercase().contains(query)
        matchesCost && matchesQuery
      }
    }

  fun unitAt(slot: BoardSlotId): PlacedUnit? =
    when (slot) {
      is BoardSlotId.Hex -> boardUnits[slot]
      is BoardSlotId.Bench -> benchUnits[slot]
    }
}

class BoardSimulatorViewModel : ViewModel() {
  private val idCounter = AtomicLong(1L)
  private var vfxCleanupJob: Job? = null

  private val _uiState = MutableStateFlow(BoardSimulatorUiState())
  val uiState: StateFlow<BoardSimulatorUiState> = _uiState.asStateFlow()

  private fun nextUnitId(): String = "unit_${idCounter.getAndIncrement()}"
  private fun nextCastId(): String = "cast_${idCounter.getAndIncrement()}"

  fun onSlotTapped(slot: BoardSlotId) {
    _uiState.update { state ->
      val tappedUnit = state.unitAt(slot)
      val currentSelectedSlot = state.selectedSlot
      val currentSelectedUnit = state.selectedUnit
      val armed = state.armedChampion

      // 1. If a champion from the roster is armed and user taps an empty slot -> deploy immediately
      if (armed != null && tappedUnit == null) {
        val newUnit =
          PlacedUnit(
            instanceId = nextUnitId(),
            champion = armed,
            starLevel = state.spawnStarLevel,
          )
        return@update placeUnitAt(state, slot, newUnit).copy(
          selectedSlot = slot,
          armedChampion = null,
          isSwapMode = false,
        )
      }

      // 2. If swap mode is active and user taps another occupied unit -> swap them
      if (
        state.isSwapMode &&
          currentSelectedSlot != null &&
          currentSelectedUnit != null &&
          tappedUnit != null &&
          currentSelectedSlot != slot
      ) {
        var nextState = placeUnitAt(state, currentSelectedSlot, tappedUnit)
        nextState = placeUnitAt(nextState, slot, currentSelectedUnit)
        return@update nextState.copy(
          selectedSlot = slot,
          isSwapMode = false,
          armedChampion = null,
        )
      }

      // 3. If a placed unit is already selected and user taps an empty slot -> move it there
      if (currentSelectedSlot != null && currentSelectedUnit != null && tappedUnit == null && armed == null) {
        val cleared = removeUnitAt(state, currentSelectedSlot)
        return@update placeUnitAt(cleared, slot, currentSelectedUnit).copy(
          selectedSlot = slot,
          isSwapMode = false,
        )
      }

      // 4. Tapping an occupied slot when tapping the same slot again -> deselect
      if (currentSelectedSlot == slot && tappedUnit != null) {
        return@update state.copy(
          selectedSlot = null,
          isSwapMode = false,
          armedChampion = null,
        )
      }

      // 5. Otherwise select the tapped slot (whether occupied or empty target slot)
      state.copy(
        selectedSlot = slot,
        armedChampion = if (tappedUnit != null) null else state.armedChampion,
        isSwapMode = false,
      )
    }
  }

  fun onChampionSelected(champion: ChampionDef) {
    _uiState.update { state ->
      val targetSlot = state.selectedSlot
      // If user already tapped an empty slot first, place directly into that slot
      if (targetSlot != null && state.unitAt(targetSlot) == null) {
        val newUnit =
          PlacedUnit(
            instanceId = nextUnitId(),
            champion = champion,
            starLevel = state.spawnStarLevel,
          )
        return@update placeUnitAt(state, targetSlot, newUnit).copy(
          selectedSlot = targetSlot,
          armedChampion = null,
          showFullRosterSheet = false,
        )
      }

      // Otherwise arm/disarm this champion for tap-to-place on any empty hex or bench slot
      val nextArmed = if (state.armedChampion?.id == champion.id) null else champion
      state.copy(
        armedChampion = nextArmed,
        selectedSlot = if (nextArmed != null) null else state.selectedSlot,
        isSwapMode = false,
        showFullRosterSheet = false,
      )
    }
  }

  fun setSelectedStarLevel(star: Int) {
    val clamped = star.coerceIn(BoardSpecs.MIN_STAR, BoardSpecs.MAX_STAR)
    _uiState.update { state ->
      val slot = state.selectedSlot ?: return@update state
      val unit = state.unitAt(slot) ?: return@update state
      placeUnitAt(state, slot, unit.copy(starLevel = clamped))
    }
  }

  fun updateSelectedUnitModifiers(transform: (UnitModifiers) -> UnitModifiers) {
    _uiState.update { state ->
      val slot = state.selectedSlot ?: return@update state
      val unit = state.unitAt(slot) ?: return@update state
      val nextModifiers = transform(unit.modifiers)
      placeUnitAt(state, slot, unit.copy(modifiers = nextModifiers))
    }
  }

  fun resetSelectedUnitModifiers() {
    updateSelectedUnitModifiers { UnitModifiers() }
  }

  fun castSelectedUnitSkill() {
    val slot = _uiState.value.selectedSlot as? BoardSlotId.Hex ?: return
    val unit = _uiState.value.boardUnits[slot] ?: return
    triggerCasts(listOf(slot to unit))
  }

  fun castAllBoardSkills() {
    val entries = _uiState.value.boardUnits.entries.map { it.key to it.value }
    if (entries.isEmpty()) return
    triggerCasts(entries)
  }

  private fun triggerCasts(casters: List<Pair<BoardSlotId.Hex, PlacedUnit>>) {
    val nowMs = System.currentTimeMillis()
    _uiState.update { state ->
      val nextBuffs = state.activeBuffs.toMutableMap()
      val newCasts = mutableListOf<ActiveSkillCast>()

      for ((casterSlot, unit) in casters) {
        val targetSlot = resolveSkillTarget(casterSlot, unit, state.boardUnits)
        val existingBuff = nextBuffs[unit.instanceId]
        val isSubsequentCast = existingBuff != null && existingBuff.bonusHpActive > 0
        val outcome = unit.evaluateCastOutcome(isSubsequentCast = isSubsequentCast)
        val effectiveBonusHp =
          if (unit.champion.id == "elise_19" && isSubsequentCast) {
            existingBuff.bonusHpActive
          } else {
            outcome.bonusHpActive
          }
        val vfxStyle = unit.champion.vfxStyle()
        val castDurationMs =
          when (vfxStyle) {
            com.example.model.SkillVfxStyle.HEAL_PULSE -> 2200L
            com.example.model.SkillVfxStyle.BOUNCE_STAR -> 1600L
            else -> 1350L
          }
        val buffDurationMs =
          when {
            unit.champion.id == "kobuko_19" && outcome.healAmount > 0 -> 8000L
            effectiveBonusHp > 0 -> 8000L
            outcome.shieldAmount > 0 -> 4500L
            outcome.healAmount > 0 -> 3000L
            else -> castDurationMs
          }

        nextBuffs[unit.instanceId] =
          ActiveUnitBuff(
            unitInstanceId = unit.instanceId,
            shieldAmount = outcome.shieldAmount,
            maxShieldAmount = outcome.shieldAmount,
            healingPerSec = if (unit.champion.id == "kobuko_19") outcome.healAmount else 0,
            bonusHpActive = effectiveBonusHp,
            isCasting = true,
            vfxStyle = vfxStyle,
            expiresAtMs = nowMs + buffDurationMs,
          )

        newCasts +=
          ActiveSkillCast(
            id = nextCastId(),
            championId = unit.champion.id,
            casterSlot = casterSlot,
            targetSlot = targetSlot,
            vfxStyle = vfxStyle,
            isEnemySide = casterSlot.side == BoardSide.ENEMY,
            isShadowKayn = unit.champion.id == "kayn_19" && unit.modifiers.kaynShadowForm,
            damageAmount = outcome.damageAmount,
            healAmount = outcome.healAmount,
            shieldAmount = outcome.shieldAmount,
            bonusHpActive = if (isSubsequentCast) 0 else outcome.bonusHpActive,
            floatingLabel = outcome.floatingLabel,
            startedAtMs = nowMs,
            durationMs = castDurationMs,
          )
      }

      val retainedCasts = state.activeCasts.filter { it.startedAtMs + it.durationMs > nowMs }
      state.copy(
        activeBuffs = nextBuffs,
        activeCasts = retainedCasts + newCasts,
      )
    }

    scheduleVfxCleanup()
  }

  private fun resolveSkillTarget(
    casterSlot: BoardSlotId.Hex,
    unit: PlacedUnit,
    boardUnits: Map<BoardSlotId.Hex, PlacedUnit>,
  ): BoardSlotId.Hex {
    val opposingSide = if (casterSlot.side == BoardSide.PLAYER) BoardSide.ENEMY else BoardSide.PLAYER
    val opposingUnits = boardUnits.keys.filter { it.side == opposingSide }
    if (opposingUnits.isNotEmpty()) {
      return when (unit.champion.id) {
        // Zoe targets farthest enemy
        "zoe_19" -> opposingUnits.maxBy { hexDistance(casterSlot, it) }
        // Elise targets highest-damage-dealing enemy (approximated by highest DPS, tie-break nearest)
        "elise_19" ->
          opposingUnits.maxWith(
            compareBy<BoardSlotId.Hex> { boardUnits[it]?.scaledDps ?: 0 }
              .thenByDescending { hexDistance(casterSlot, it) },
          )
        else -> opposingUnits.minBy { hexDistance(casterSlot, it) }
      }
    }
    // Fallback target across the frontline divider when opposing board is empty
    val targetRow = if (casterSlot.side == BoardSide.PLAYER) 3 else 4
    return BoardSlotId.Hex(row = targetRow, col = casterSlot.col)
  }

  private fun hexDistance(a: BoardSlotId.Hex, b: BoardSlotId.Hex): Int {
    // Convert odd-r offset coordinates (odd rows shifted +0.5 col) to axial (q, r)
    val aq = a.col - (a.row - (a.row and 1)) / 2
    val bq = b.col - (b.row - (b.row and 1)) / 2
    val dq = aq - bq
    val dr = a.row - b.row
    return (abs(dq) + abs(dq + dr) + abs(dr)) / 2
  }

  private fun scheduleVfxCleanup() {
    vfxCleanupJob?.cancel()
    vfxCleanupJob =
      viewModelScope.launch {
        while (true) {
          delay(120L)
          val now = System.currentTimeMillis()
          var hasActive = false
          _uiState.update { state ->
            val remainingCasts = state.activeCasts.filter { it.startedAtMs + it.durationMs > now }
            val remainingBuffs =
              state.activeBuffs
                .filterValues { it.expiresAtMs > now }
                .mapValues { (_, buff) ->
                  val stillCasting = remainingCasts.any { it.casterSlot.let { s -> state.boardUnits[s]?.instanceId == buff.unitInstanceId } }
                  buff.copy(isCasting = stillCasting)
                }
            hasActive = remainingCasts.isNotEmpty() || remainingBuffs.isNotEmpty()
            state.copy(activeCasts = remainingCasts, activeBuffs = remainingBuffs)
          }
          if (!hasActive) break
        }
      }
  }

  fun setSpawnStarLevel(star: Int) {
    val clamped = star.coerceIn(BoardSpecs.MIN_STAR, BoardSpecs.MAX_STAR)
    _uiState.update { it.copy(spawnStarLevel = clamped) }
  }

  fun removeSelectedUnit() {
    _uiState.update { state ->
      val slot = state.selectedSlot ?: return@update state
      val removedId = state.unitAt(slot)?.instanceId
      removeUnitAt(state, slot).copy(
        selectedSlot = null,
        isSwapMode = false,
        activeBuffs = if (removedId != null) state.activeBuffs - removedId else state.activeBuffs,
      )
    }
  }

  fun toggleSwapMode() {
    _uiState.update { state ->
      if (state.selectedUnit == null) state
      else state.copy(isSwapMode = !state.isSwapMode, armedChampion = null)
    }
  }

  fun clearSelectionAndArm() {
    _uiState.update {
      it.copy(
        selectedSlot = null,
        armedChampion = null,
        isSwapMode = false,
      )
    }
  }

  fun setCostFilter(cost: Int?) {
    _uiState.update { state ->
      val next = if (state.costFilter == cost) null else cost
      state.copy(costFilter = next)
    }
  }

  fun setSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun clearSide(side: BoardSide) {
    _uiState.update { state ->
      val removedIds = state.boardUnits.filterKeys { it.side == side }.values.map { it.instanceId }.toSet()
      val nextBoard = state.boardUnits.filterKeys { it.side != side }
      val nextSelected =
        when (val sel = state.selectedSlot) {
          is BoardSlotId.Hex -> if (sel.side == side) null else sel
          else -> sel
        }
      state.copy(
        boardUnits = nextBoard,
        activeBuffs = state.activeBuffs - removedIds,
        activeCasts = state.activeCasts.filterNot { it.casterSlot.side == side },
        selectedSlot = nextSelected,
        isSwapMode = false,
      )
    }
  }

  fun clearBench() {
    _uiState.update { state ->
      val nextSelected = if (state.selectedSlot is BoardSlotId.Bench) null else state.selectedSlot
      state.copy(
        benchUnits = emptyMap(),
        selectedSlot = nextSelected,
        isSwapMode = false,
      )
    }
  }

  fun clearAll() {
    vfxCleanupJob?.cancel()
    _uiState.update {
      it.copy(
        boardUnits = emptyMap(),
        benchUnits = emptyMap(),
        activeBuffs = emptyMap(),
        activeCasts = emptyList(),
        selectedSlot = null,
        armedChampion = null,
        isSwapMode = false,
      )
    }
  }

  fun loadSampleMatchup() {
    vfxCleanupJob?.cancel()
    val (board, bench) = Set19Roster.sampleBoardMatchup { nextUnitId() }
    _uiState.update {
      it.copy(
        boardUnits = board,
        benchUnits = bench,
        activeBuffs = emptyMap(),
        activeCasts = emptyList(),
        selectedSlot = null,
        armedChampion = null,
        isSwapMode = false,
      )
    }
  }

  fun setShowSpecsDialog(show: Boolean) {
    _uiState.update { it.copy(showSpecsDialog = show) }
  }

  fun setShowFullRosterSheet(show: Boolean) {
    _uiState.update { it.copy(showFullRosterSheet = show) }
  }

  fun openStatsForChampion(champion: ChampionDef) {
    _uiState.update { it.copy(inspectingChampion = champion) }
  }

  fun dismissChampionStats() {
    _uiState.update { it.copy(inspectingChampion = null) }
  }

  private fun placeUnitAt(
    state: BoardSimulatorUiState,
    slot: BoardSlotId,
    unit: PlacedUnit,
  ): BoardSimulatorUiState =
    when (slot) {
      is BoardSlotId.Hex -> state.copy(boardUnits = state.boardUnits + (slot to unit))
      is BoardSlotId.Bench -> state.copy(benchUnits = state.benchUnits + (slot to unit))
    }

  private fun removeUnitAt(
    state: BoardSimulatorUiState,
    slot: BoardSlotId,
  ): BoardSimulatorUiState =
    when (slot) {
      is BoardSlotId.Hex -> state.copy(boardUnits = state.boardUnits - slot)
      is BoardSlotId.Bench -> state.copy(benchUnits = state.benchUnits - slot)
    }
}
