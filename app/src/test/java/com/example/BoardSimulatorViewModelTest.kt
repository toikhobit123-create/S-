package com.example

import com.example.data.Set19Roster
import com.example.model.BoardSide
import com.example.model.BoardSlotId
import com.example.model.BoardSpecs
import com.example.model.ChampionRole
import com.example.model.PlacedUnit
import com.example.model.UnitModifiers
import com.example.ui.viewmodel.BoardSimulatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardSimulatorViewModelTest {
  @Test
  fun boardSpecsMatchTftStandardDimensions() {
    assertEquals(7, BoardSpecs.COLUMNS)
    assertEquals(4, BoardSpecs.ROWS_PER_SIDE)
    assertEquals(28, BoardSpecs.CELLS_PER_SIDE)
    assertEquals(56, BoardSpecs.TOTAL_BATTLEFIELD_CELLS)
    assertEquals(9, BoardSpecs.BENCH_SIZE)

    val allHexes =
      (0 until BoardSpecs.TOTAL_ROWS).flatMap { r ->
        (0 until BoardSpecs.COLUMNS).map { c -> BoardSlotId.Hex(r, c) }
      }
    assertEquals(56, allHexes.size)
    assertEquals(28, allHexes.count { it.side == BoardSide.ENEMY })
    assertEquals(28, allHexes.count { it.side == BoardSide.PLAYER })
  }

  @Test
  fun oneCostRosterMatchesPatch192BaseStatsAndStarHpScaling() {
    val oneCosts = Set19Roster.champions.filter { it.cost == 1 }
    assertEquals(15, oneCosts.size)

    assertEquals(5, oneCosts.count { it.role == ChampionRole.MAGIC_TANK })
    assertEquals(2, oneCosts.count { it.role == ChampionRole.ATTACK_TANK })
    assertEquals(1, oneCosts.count { it.role == ChampionRole.MAGIC_FIGHTER })
    assertEquals(1, oneCosts.count { it.role == ChampionRole.ATTACK_FIGHTER })
    assertEquals(2, oneCosts.count { it.role == ChampionRole.MAGIC_CASTER })
    assertEquals(1, oneCosts.count { it.role == ChampionRole.ATTACK_CASTER })
    assertEquals(1, oneCosts.count { it.role == ChampionRole.ATTACK_MARKSMAN })
    assertEquals(1, oneCosts.count { it.role == ChampionRole.MAGIC_MARKSMAN })
    assertEquals(1, oneCosts.count { it.role == ChampionRole.HYBRID_SPECIALIST })

    // Verify Varus 19.2 mana buff (30/65) and skill 1-3 star scaling (275/415/660)
    val varus = Set19Roster.findById("varus_19")
    assertEquals(30, varus.startMana)
    assertEquals(65, varus.maxMana)
    assertEquals(4, varus.range)
    assertEquals("Một Ngàn Mũi Tên", varus.skill?.name)
    assertEquals("275", varus.skill?.statLines?.first()?.valueForStar(1))
    assertEquals("415", varus.skill?.statLines?.first()?.valueForStar(2))
    assertEquals("660", varus.skill?.statLines?.first()?.valueForStar(3))

    // All 15 1-cost champions have skill definitions and 12 pictured champions have portraits
    assertEquals(15, oneCosts.count { it.skill != null && it.skill.statLines.isNotEmpty() })
    assertEquals(12, oneCosts.count { it.portraitResId != null })

    val gnar = Set19Roster.findById("gnar_19")
    assertEquals(0, gnar.startMana)
    assertEquals(3, gnar.maxMana)

    // Verify Taric HP star scaling: 700 -> 1260 -> 2268
    val taric = Set19Roster.findById("taric_19")
    assertEquals(700, PlacedUnit("t1", taric, starLevel = 1).scaledHp)
    assertEquals(1260, PlacedUnit("t2", taric, starLevel = 2).scaledHp)
    assertEquals(2268, PlacedUnit("t3", taric, starLevel = 3).scaledHp)
  }

  @Test
  fun placeMoveSwapAndEditStarLevel() {
    val vm = BoardSimulatorViewModel()
    val elise = Set19Roster.findById("elise_19")
    val varus = Set19Roster.findById("varus_19")

    // Place Elise on player hex (row 4, col 3) with default 2-star
    vm.setSpawnStarLevel(2)
    vm.onChampionSelected(elise)
    val playerFront = BoardSlotId.Hex(4, 3)
    vm.onSlotTapped(playerFront)

    assertEquals(1, vm.uiState.value.playerCount)
    assertEquals(2, vm.uiState.value.boardUnits[playerFront]?.clampedStar)
    assertEquals(1260, vm.uiState.value.boardUnits[playerFront]?.scaledHp)

    // Upgrade Elise to 3-star -> 2268 HP
    vm.setSelectedStarLevel(3)
    assertEquals(3, vm.uiState.value.boardUnits[playerFront]?.clampedStar)
    assertEquals(2268, vm.uiState.value.boardUnits[playerFront]?.scaledHp)

    // Move Elise to Bench slot 0
    val bench0 = BoardSlotId.Bench(0)
    vm.onSlotTapped(bench0)
    assertNull(vm.uiState.value.boardUnits[playerFront])
    assertEquals("elise_19", vm.uiState.value.benchUnits[bench0]?.champion?.id)

    // Deselect Elise, select empty enemy hex (row 0, col 6), then pick Varus
    vm.onSlotTapped(bench0)
    val enemyCorner = BoardSlotId.Hex(0, 6)
    vm.onSlotTapped(enemyCorner)
    vm.onChampionSelected(varus)
    assertEquals(1, vm.uiState.value.enemyCount)
    assertEquals("varus_19", vm.uiState.value.boardUnits[enemyCorner]?.champion?.id)

    // Swap Varus (enemyCorner) with Elise (bench0)
    vm.toggleSwapMode()
    vm.onSlotTapped(bench0)
    assertEquals("elise_19", vm.uiState.value.boardUnits[enemyCorner]?.champion?.id)
    assertEquals("varus_19", vm.uiState.value.benchUnits[bench0]?.champion?.id)
  }

  @Test
  fun dynamicSkillScalingAndChampionPassivesWorkCorrectly() {
    // 1. Kobuko: 1★ base = 42, 3★ base HP 2268 -> 60*1 + 22.68 = 83;
    //    with +100 AP (total 200%), +1000 HP, +200 Hyperpop Hype (+150 HP) -> totalHp 3418 -> 60*2 + 34.18 = 154
    val kobuko = Set19Roster.findById("kobuko_19")
    val kobuko1 = PlacedUnit("k1", kobuko, starLevel = 1)
    assertEquals("42", kobuko.skill?.statLines?.first()?.evaluateDynamic(kobuko1))

    val kobuko3 = PlacedUnit("k3", kobuko, starLevel = 3)
    assertEquals(2268, kobuko3.totalHp)
    assertEquals("83", kobuko.skill?.statLines?.first()?.evaluateDynamic(kobuko3))

    val kobukoBuffed =
      kobuko3.copy(
        modifiers = UnitModifiers(bonusAp = 100, bonusHp = 1000, hyperpopHype = 200),
      )
    assertEquals(150, kobukoBuffed.passiveBonusHp)
    assertEquals(3418, kobukoBuffed.totalHp)
    assertEquals(200, kobukoBuffed.totalAp)
    assertEquals("154", kobuko.skill?.statLines?.first()?.evaluateDynamic(kobukoBuffed))

    // 2. Varus: 1★ base = 275; with +35 AD (200% AD) +100 AP (200% AP) + 20% Damage Amp -> (30*2 + 245*2)*1.2 = 660
    val varus = Set19Roster.findById("varus_19")
    val varusBuffed =
      PlacedUnit(
        "v1",
        varus,
        starLevel = 1,
        modifiers = UnitModifiers(bonusAtk = 35, bonusAp = 100, bonusDamageAmp = 20),
      )
    assertEquals("660", varus.skill?.statLines?.first()?.evaluateDynamic(varusBuffed))

    // 3. Gnar: 0.09 * AP + 1 attack speed bonus -> 1.09 at 100% AP, 1.18 at 200% AP
    val gnar = Set19Roster.findById("gnar_19")
    val gnarBase = PlacedUnit("g1", gnar, starLevel = 1)
    val gnarAp = PlacedUnit("g2", gnar, starLevel = 1, modifiers = UnitModifiers(bonusAp = 100))
    assertEquals("1.09", gnar.skill?.statLines?.get(1)?.evaluateDynamic(gnarBase))
    assertEquals("1.18", gnar.skill?.statLines?.get(1)?.evaluateDynamic(gnarAp))

    // 4. Neeko passive: +1% AP per stack scales Fan Club K/DA damage
    val neeko = Set19Roster.findById("neeko_19")
    val neekoStacked = PlacedUnit("n1", neeko, starLevel = 1, modifiers = UnitModifiers(neekoStacks = 50))
    assertEquals(50, neekoStacked.passiveBonusAp)
    assertEquals(150, neekoStacked.totalAp)
    assertEquals("111", neeko.skill?.statLines?.first()?.evaluateDynamic(neekoStacked))

    // 5. Olaf passive: 50% missing HP at 3★ (1.2% per 1%) -> +60% AS -> 0.60 * 1.60 = 0.96
    val olaf = Set19Roster.findById("olaf_19")
    val olafLowHp = PlacedUnit("o1", olaf, starLevel = 3, modifiers = UnitModifiers(olafMissingHpPct = 50))
    assertEquals(60f, olafLowHp.passiveBonusAttackSpeedPct, 0.01f)
    assertEquals(0.96f, olafLowHp.totalAttackSpeed, 0.01f)
  }

  @Test
  fun viewModelUpdatesAndResetsUnitModifiers() {
    val vm = BoardSimulatorViewModel()
    val kobuko = Set19Roster.findById("kobuko_19")
    val hex = BoardSlotId.Hex(4, 3)

    vm.setSpawnStarLevel(3)
    vm.onChampionSelected(kobuko)
    vm.onSlotTapped(hex)

    vm.updateSelectedUnitModifiers { it.copy(bonusAp = 80, hyperpopHype = 400) }
    val modified = vm.uiState.value.boardUnits[hex]!!
    assertTrue(modified.modifiers.hasAnyBonus)
    assertEquals(180, modified.totalAp)
    assertEquals(300, modified.passiveBonusHp)
    assertEquals(2568, modified.totalHp)

    vm.resetSelectedUnitModifiers()
    val reset = vm.uiState.value.boardUnits[hex]!!
    assertFalse(reset.modifiers.hasAnyBonus)
    assertEquals(100, reset.totalAp)
    assertEquals(2268, reset.totalHp)
  }

  @Test
  fun lilliaSkillScalingMatchesUserExamples() {
    val lillia = Set19Roster.findById("lillia_19")
    val healLine = lillia.skill!!.statLines[0]
    val dmgLine = lillia.skill!!.statLines[1]

    // 1★ / 2★ / 3★ base values
    assertEquals("330", healLine.star1)
    assertEquals("400", healLine.star2)
    assertEquals("600", healLine.star3)
    assertEquals("120", dmgLine.star1)
    assertEquals("180", dmgLine.star2)
    assertEquals("270", dmgLine.star3)

    // 2★ at +0% AP -> 400 heal, 180 dmg
    val lillia2Base = PlacedUnit("l0", lillia, starLevel = 2)
    assertEquals("400", healLine.evaluateDynamic(lillia2Base))
    assertEquals("180", dmgLine.evaluateDynamic(lillia2Base))

    // 2★ at +50% AP -> 600 heal, 270 dmg
    val lillia2Ap50 = lillia2Base.copy(modifiers = UnitModifiers(bonusAp = 50))
    assertEquals("600", healLine.evaluateDynamic(lillia2Ap50))
    assertEquals("270", dmgLine.evaluateDynamic(lillia2Ap50))

    // 2★ at +100% AP -> 800 heal, 360 dmg
    val lillia2Ap100 = lillia2Base.copy(modifiers = UnitModifiers(bonusAp = 100))
    assertEquals("800", healLine.evaluateDynamic(lillia2Ap100))
    assertEquals("360", dmgLine.evaluateDynamic(lillia2Ap100))

    // Damage Amp (+25%) boosts magic damage (180 * 1.25 = 225) without affecting heal (400)
    val lillia2Amp = lillia2Base.copy(modifiers = UnitModifiers(bonusDamageAmp = 25))
    assertEquals("400", healLine.evaluateDynamic(lillia2Amp))
    assertEquals("225", dmgLine.evaluateDynamic(lillia2Amp))
  }

  @Test
  fun skillCastGrantsScaledWhiteShieldAndBoardAnimations() {
    val vm = BoardSimulatorViewModel()
    val taric = Set19Roster.findById("taric_19")
    val varus = Set19Roster.findById("varus_19")

    val playerHex = BoardSlotId.Hex(4, 3)
    val enemyHex = BoardSlotId.Hex(0, 6)

    // Place Taric 2★ on player frontline and Varus on enemy corner
    vm.setSpawnStarLevel(2)
    vm.onChampionSelected(taric)
    vm.onSlotTapped(playerHex)

    vm.setSpawnStarLevel(1)
    vm.onChampionSelected(varus)
    vm.onSlotTapped(enemyHex)

    // Select Taric and boost AP by +50% -> base 320 shield scales to 480
    vm.onSlotTapped(playerHex)
    vm.updateSelectedUnitModifiers { it.copy(bonusAp = 50) }
    vm.castSelectedUnitSkill()

    val taricUnit = vm.uiState.value.boardUnits[playerHex]!!
    val taricBuff = vm.uiState.value.activeBuffs[taricUnit.instanceId]!!
    assertEquals(480, taricBuff.shieldAmount)
    assertTrue(taricBuff.isCasting)
    assertEquals(1, vm.uiState.value.activeCasts.size)
    assertEquals("+480 Khiên", vm.uiState.value.activeCasts.first().floatingLabel)

    // Load sample matchup (11 board units) and cast all board skills
    vm.loadSampleMatchup()
    assertTrue(vm.uiState.value.activeBuffs.isEmpty())
    vm.castAllBoardSkills()
    assertEquals(11, vm.uiState.value.activeCasts.size)
    assertEquals(11, vm.uiState.value.activeBuffs.size)

    // Every 1-cost champion maps to a valid SkillVfxStyle
    val oneCosts = Set19Roster.champions.filter { it.cost == 1 }
    assertEquals(15, oneCosts.map { it.vfxStyle() }.size)
  }

  @Test
  fun allMeleeChampionsMatchSkillDescriptionsAndTriggerAnimations() {
    val vm = BoardSimulatorViewModel()
    val meleeChamps = Set19Roster.champions.filter { it.range == 1 }
    assertEquals(14, meleeChamps.size) // 9 one-cost + 5 higher-cost melee

    // Place a melee target and a high-DPS ranged target on enemy side
    val enemyFront = BoardSlotId.Hex(3, 3)
    val enemyBackHighDps = BoardSlotId.Hex(0, 6)
    vm.setSpawnStarLevel(1)
    vm.onChampionSelected(Set19Roster.findById("taric_19"))
    vm.onSlotTapped(enemyFront)
    vm.setSpawnStarLevel(3)
    vm.onChampionSelected(Set19Roster.findById("yunara_19"))
    vm.onSlotTapped(enemyBackHighDps)

    val playerSlot = BoardSlotId.Hex(4, 3)

    // 1. Elise: first cast transforms (+280 HP & 90 dmg, targets highest DPS enemy = Yunara at (0,6));
    //    second cast heals (+230 HP & 90 dmg) while retaining Spider Form +280 HP
    vm.clearSelectionAndArm()
    vm.setSpawnStarLevel(1)
    vm.onSlotTapped(playerSlot)
    vm.onChampionSelected(Set19Roster.findById("elise_19"))
    vm.castSelectedUnitSkill()

    val eliseUnit = vm.uiState.value.boardUnits[playerSlot]!!
    val eliseFirstBuff = vm.uiState.value.activeBuffs[eliseUnit.instanceId]!!
    val eliseFirstCast = vm.uiState.value.activeCasts.last()
    assertEquals(280, eliseFirstBuff.bonusHpActive)
    assertEquals(0, eliseFirstCast.healAmount)
    assertEquals(90, eliseFirstCast.damageAmount)
    assertEquals(enemyBackHighDps, eliseFirstCast.targetSlot)
    assertEquals("+280 Máu • 90 ST", eliseFirstCast.floatingLabel)

    vm.castSelectedUnitSkill()
    val eliseSecondBuff = vm.uiState.value.activeBuffs[eliseUnit.instanceId]!!
    val eliseSecondCast = vm.uiState.value.activeCasts.last()
    assertEquals(280, eliseSecondBuff.bonusHpActive)
    assertEquals(230, eliseSecondCast.healAmount)
    assertEquals("+230 Máu • 90 ST", eliseSecondCast.floatingLabel)

    // 2. Katarina: AoE 120 + Target 240 = 360 total ST
    vm.removeSelectedUnit()
    vm.onSlotTapped(playerSlot)
    vm.onChampionSelected(Set19Roster.findById("katarina_19"))
    vm.castSelectedUnitSkill()
    val kataCast = vm.uiState.value.activeCasts.last()
    assertEquals(360, kataCast.damageAmount)
    assertEquals("120+240 ST", kataCast.floatingLabel)
    assertEquals(enemyFront, kataCast.targetSlot)

    // 3. Kayn: base 120 ST, Shadow Assassin adds +35% = 162 ST
    vm.removeSelectedUnit()
    vm.onSlotTapped(playerSlot)
    vm.onChampionSelected(Set19Roster.findById("kayn_19"))
    vm.castSelectedUnitSkill()
    val kaynNormalCast = vm.uiState.value.activeCasts.last()
    assertEquals(120, kaynNormalCast.damageAmount)
    assertFalse(kaynNormalCast.isShadowKayn)

    vm.updateSelectedUnitModifiers { it.copy(kaynShadowForm = true) }
    vm.castSelectedUnitSkill()
    val kaynShadowCast = vm.uiState.value.activeCasts.last()
    assertEquals(162, kaynShadowCast.damageAmount)
    assertTrue(kaynShadowCast.isShadowKayn)

    // 4. Every melee champion (1-5 cost) produces a valid non-blank cast animation and positive effect
    for (champ in meleeChamps) {
      val slot = BoardSlotId.Hex(4, 2)
      vm.clearSelectionAndArm()
      vm.onSlotTapped(slot)
      if (vm.uiState.value.boardUnits[slot] != null) vm.removeSelectedUnit()
      vm.onSlotTapped(slot)
      vm.onChampionSelected(champ)
      vm.castSelectedUnitSkill()
      val cast = vm.uiState.value.activeCasts.last()
      assertEquals(champ.id, cast.championId)
      assertEquals(champ.vfxStyle(), cast.vfxStyle)
      assertTrue("Expected positive effect for ${champ.id}", cast.damageAmount > 0 || cast.shieldAmount > 0 || cast.healAmount > 0 || cast.bonusHpActive > 0)
      assertTrue("Expected label for ${champ.id}", cast.floatingLabel.isNotBlank())
    }
  }

  @Test
  fun allRangedChampionsMatchSkillDescriptionsAndTriggerAnimations() {
    val vm = BoardSimulatorViewModel()
    val rangedChamps = Set19Roster.champions.filter { it.range > 1 }
    assertEquals(11, rangedChamps.size) // 6 one-cost + 5 higher-cost ranged

    // Enemy frontline at (3,2) and enemy farthest corner at (0,6)
    val enemyNear = BoardSlotId.Hex(3, 2)
    val enemyFar = BoardSlotId.Hex(0, 6)
    vm.setSpawnStarLevel(1)
    vm.onChampionSelected(Set19Roster.findById("taric_19"))
    vm.onSlotTapped(enemyNear)
    vm.clearSelectionAndArm()
    vm.onChampionSelected(Set19Roster.findById("yunara_19"))
    vm.onSlotTapped(enemyFar)

    val playerCorner = BoardSlotId.Hex(7, 0)

    // 1. Zoe: targets FARTHEST enemy (0,6), 470 ST at 1★, BOUNCE_STAR
    vm.clearSelectionAndArm()
    vm.onSlotTapped(playerCorner)
    vm.onChampionSelected(Set19Roster.findById("zoe_19"))
    vm.castSelectedUnitSkill()
    val zoeCast = vm.uiState.value.activeCasts.last()
    assertEquals(enemyFar, zoeCast.targetSlot)
    assertEquals(470, zoeCast.damageAmount)
    assertEquals("470 ST", zoeCast.floatingLabel)

    // 2. Ziggs: active bomb deals 155 ST (not passive 33), summary prefers active bomb
    vm.removeSelectedUnit()
    vm.onSlotTapped(playerCorner)
    val ziggs = Set19Roster.findById("ziggs_19")
    vm.onChampionSelected(ziggs)
    vm.castSelectedUnitSkill()
    val ziggsCast = vm.uiState.value.activeCasts.last()
    assertEquals(enemyNear, ziggsCast.targetSlot)
    assertEquals(155, ziggsCast.damageAmount)
    assertEquals("155 ST", ziggsCast.floatingLabel)
    assertEquals("ST Phép (Bom chính): 155", ziggs.skill?.summaryForUnit(vm.uiState.value.boardUnits[playerCorner]!!))

    // 3. Neeko: 3 ribbons × 74 = 222 ST
    vm.removeSelectedUnit()
    vm.onSlotTapped(playerCorner)
    vm.onChampionSelected(Set19Roster.findById("neeko_19"))
    vm.castSelectedUnitSkill()
    val neekoCast = vm.uiState.value.activeCasts.last()
    assertEquals(222, neekoCast.damageAmount)
    assertEquals("74×3 ST", neekoCast.floatingLabel)

    // 4. Varus: 275 ST at 1★, 415 at 2★, 660 at 3★
    vm.removeSelectedUnit()
    vm.onSlotTapped(playerCorner)
    vm.onChampionSelected(Set19Roster.findById("varus_19"))
    vm.castSelectedUnitSkill()
    assertEquals(275, vm.uiState.value.activeCasts.last().damageAmount)
    vm.setSelectedStarLevel(2)
    vm.castSelectedUnitSkill()
    assertEquals(415, vm.uiState.value.activeCasts.last().damageAmount)
    vm.setSelectedStarLevel(3)
    vm.castSelectedUnitSkill()
    assertEquals(660, vm.uiState.value.activeCasts.last().damageAmount)

    // 5. Gnar: 120 ST boulder at 1★
    vm.removeSelectedUnit()
    vm.setSpawnStarLevel(1)
    vm.onSlotTapped(playerCorner)
    vm.onChampionSelected(Set19Roster.findById("gnar_19"))
    vm.castSelectedUnitSkill()
    assertEquals(120, vm.uiState.value.activeCasts.last().damageAmount)

    // 6. Yunara: 17 ST orb at 1★
    vm.removeSelectedUnit()
    vm.onSlotTapped(playerCorner)
    vm.onChampionSelected(Set19Roster.findById("yunara_19"))
    vm.castSelectedUnitSkill()
    assertEquals(17, vm.uiState.value.activeCasts.last().damageAmount)

    // 7. Every ranged champion (1-5 cost) produces a valid cast animation and damage
    for (champ in rangedChamps) {
      val slot = BoardSlotId.Hex(7, 1)
      vm.clearSelectionAndArm()
      vm.onSlotTapped(slot)
      if (vm.uiState.value.boardUnits[slot] != null) vm.removeSelectedUnit()
      vm.onSlotTapped(slot)
      vm.onChampionSelected(champ)
      vm.castSelectedUnitSkill()
      val cast = vm.uiState.value.activeCasts.last()
      assertEquals(champ.id, cast.championId)
      assertEquals(champ.vfxStyle(), cast.vfxStyle)
      assertTrue("Expected damage > 0 for ${champ.id}", cast.damageAmount > 0)
      assertTrue("Expected floating label for ${champ.id}", cast.floatingLabel.isNotBlank())
    }
  }
}
