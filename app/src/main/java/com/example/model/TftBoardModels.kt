package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.Cost1Color
import com.example.ui.theme.Cost2Color
import com.example.ui.theme.Cost3Color
import com.example.ui.theme.Cost4Color
import com.example.ui.theme.Cost5Color
import com.example.ui.theme.Star1Color
import com.example.ui.theme.Star2Color
import com.example.ui.theme.Star3Color
import com.example.ui.theme.Star4Color
import java.util.Locale
import kotlin.math.roundToInt

object BoardSpecs {
  const val COLUMNS = 7
  const val ROWS_PER_SIDE = 4
  const val TOTAL_ROWS = ROWS_PER_SIDE * 2 // 8 rows: 0..3 Enemy, 4..7 Player
  const val CELLS_PER_SIDE = COLUMNS * ROWS_PER_SIDE // 28
  const val TOTAL_BATTLEFIELD_CELLS = CELLS_PER_SIDE * 2 // 56
  const val BENCH_SIZE = 9
  const val MIN_STAR = 1
  const val MAX_STAR = 4
}

enum class BoardSide(val labelVi: String) {
  ENEMY("Đối thủ"),
  PLAYER("Bạn"),
}

enum class ChampionRole(val labelVi: String) {
  MAGIC_TANK("Đỡ Đòn Phép"),
  ATTACK_TANK("Đỡ Đòn Vật Lý"),
  MAGIC_FIGHTER("Đấu Sĩ Phép"),
  ATTACK_FIGHTER("Đấu Sĩ Vật Lý"),
  MAGIC_CASTER("Thuật Sư Phép"),
  ATTACK_CASTER("Thuật Sư Vật Lý"),
  ATTACK_MARKSMAN("Xạ Thủ Vật Lý"),
  MAGIC_MARKSMAN("Xạ Thủ Phép"),
  HYBRID_SPECIALIST("Đặc Thủ Hỗn Hợp"),
  ASSASSIN("Sát Thủ"),
  SUPPORT("Hỗ Trợ"),
}

enum class SkillDamageType {
  PHYSICAL,
  MAGIC,
  UTILITY,
}

enum class SkillVfxStyle {
  SHIELD_BURST,    // Taric, Leona, Braum: white shield dome + expanding ring
  SHIELD_CONE,     // Sett: white shield + golden cone shockwave
  HEAL_PULSE,      // Kobuko: green healing rings + musical hype notes
  KDA_BLOOM,       // Lillia: pink/cyan K/DA petal burst + green heal
  WEB_STUN,        // Elise: spider silk projectile + stun ring + heal
  LIGHTNING_RING,  // Kennen: electric arcs pulsing 1 hex around
  BLADE_WHIRL,     // Katarina: spinning crimson/purple blades + slash
  SHADOW_DASH,     // Kayn: 2-hex dash slash (crimson or shadow purple)
  BERSERK_AURA,    // Olaf: fiery red rage pulse + heal spark
  ARROW_RAIN,      // Varus: volley of arrows raining on target + slow ring
  ORB_DUO,         // Yunara: glowing twin orbs flying to target
  RAINBOW_BOMB,    // Ziggs: arcing bomb + splash blast
  BOUNCE_STAR,     // Zoe: star-bubble bouncing across enemy zone
  CONFETTI_BARRAGE,// Neeko: 3 K/DA confetti ribbons to target
  BOULDER_TOSS,    // Gnar: giant stone projectile + impact shockwave
}

data class ActiveUnitBuff(
  val unitInstanceId: String,
  val shieldAmount: Int = 0,
  val maxShieldAmount: Int = 0,
  val healingPerSec: Int = 0,
  val bonusHpActive: Int = 0,
  val isCasting: Boolean = false,
  val vfxStyle: SkillVfxStyle = SkillVfxStyle.SHIELD_BURST,
  val expiresAtMs: Long = 0L,
)

data class ActiveSkillCast(
  val id: String,
  val championId: String,
  val casterSlot: BoardSlotId.Hex,
  val targetSlot: BoardSlotId.Hex,
  val vfxStyle: SkillVfxStyle,
  val isEnemySide: Boolean,
  val isShadowKayn: Boolean = false,
  val damageAmount: Int = 0,
  val healAmount: Int = 0,
  val shieldAmount: Int = 0,
  val bonusHpActive: Int = 0,
  val floatingLabel: String = "",
  val startedAtMs: Long,
  val durationMs: Long = 1350L,
)

data class UnitModifiers(
  val bonusHp: Int = 0,
  val bonusAtk: Int = 0,
  val bonusAp: Int = 0,
  val bonusArmor: Int = 0,
  val bonusMagicResist: Int = 0,
  val bonusAttackSpeedPct: Int = 0,
  val bonusCritRate: Int = 0,
  val bonusDamageAmp: Int = 0,
  val bonusDamageReduction: Int = 0,
  val bonusOmnivamp: Int = 0,
  // Champion-specific passive triggers / stacks
  val hyperpopHype: Int = 0, // Kobuko: +75% Hyperpop Hype as Max HP
  val neekoStacks: Int = 0, // Neeko: +1% AP per takedown
  val kaynShadowForm: Boolean = false, // Kayn: +35% bonus magic damage below 70% HP
  val olafMissingHpPct: Int = 0, // Olaf: +AS per 1% missing HP
) {
  val hasAnyBonus: Boolean
    get() =
      bonusHp != 0 ||
        bonusAtk != 0 ||
        bonusAp != 0 ||
        bonusArmor != 0 ||
        bonusMagicResist != 0 ||
        bonusAttackSpeedPct != 0 ||
        bonusCritRate != 0 ||
        bonusDamageAmp != 0 ||
        bonusDamageReduction != 0 ||
        bonusOmnivamp != 0 ||
        hyperpopHype != 0 ||
        neekoStacks != 0 ||
        kaynShadowForm ||
        olafMissingHpPct != 0
}

/**
 * Dynamic skill scaling formula evaluated against a champion's star tier and live total stats.
 */
data class SkillFormula(
  val ap1: Float = 0f,
  val ap2: Float = 0f,
  val ap3: Float = 0f,
  val ad1: Float = 0f,
  val ad2: Float = 0f,
  val ad3: Float = 0f,
  val hpRatio: Float = 0f,
  val flat1: Float = 0f,
  val flat2: Float = 0f,
  val flat3: Float = 0f,
  val isDamage: Boolean = true,
  val decimals: Int = 0,
  val suffix: String = "",
) {
  fun evaluate(
    champion: ChampionDef,
    starLevel: Int,
    totalAp: Int,
    totalAtk: Int,
    totalHp: Int,
    totalDamageAmp: Int,
  ): Float {
    val tier = starLevel.coerceIn(1, 3)
    val apBase =
      when (tier) {
        1 -> ap1
        2 -> ap2
        else -> ap3
      }
    val adBase =
      when (tier) {
        1 -> ad1
        2 -> ad2
        else -> ad3
      }
    val flatBase =
      when (tier) {
        1 -> flat1
        2 -> flat2
        else -> flat3
      }

    // Standard TFT star base AD at this star tier so bonus AD scales proportionally
    val starBaseAtk = (champion.baseAtk * PlacedUnit.starAtkMultiplier(tier)).roundToInt().toFloat()
    val adRatio = if (starBaseAtk > 0f) totalAtk.toFloat() / starBaseAtk else 1f
    val apRatio = totalAp / 100f

    val raw = flatBase + (apBase * apRatio) + (adBase * adRatio) + (totalHp * hpRatio)
    return if (isDamage) raw * (1f + totalDamageAmp / 100f) else raw
  }

  fun formatValue(value: Float): String {
    val formatted =
      if (decimals <= 0) {
        value.roundToInt().toString()
      } else {
        val raw = String.format(Locale.US, "%.${decimals}f", value)
        if (decimals == 1 && raw.endsWith(".0")) raw.dropLast(2) else raw
      }
    return "$formatted$suffix"
  }
}

data class SkillStatLine(
  val label: String,
  val star1: String,
  val star2: String,
  val star3: String,
  val formula: String? = null,
  val damageType: SkillDamageType = SkillDamageType.MAGIC,
  val dynamicFormula: SkillFormula? = null,
) {
  fun valueForStar(star: Int): String =
    when (star.coerceIn(1, 3)) {
      1 -> star1
      2 -> star2
      else -> star3
    }

  fun formattedTriplet(): String =
    if (star1 == star2 && star2 == star3) star1 else "$star1 / $star2 / $star3"

  fun evaluateDynamic(unit: PlacedUnit): String? {
    val f = dynamicFormula ?: return null
    val value =
      f.evaluate(
        champion = unit.champion,
        starLevel = unit.clampedStar,
        totalAp = unit.totalAp,
        totalAtk = unit.totalAtk,
        totalHp = unit.totalHp,
        totalDamageAmp = unit.totalDamageAmp,
      )
    return f.formatValue(value)
  }
}

data class SkillDef(
  val name: String,
  val description: String,
  val extraNote: String? = null,
  val statLines: List<SkillStatLine> = emptyList(),
  val hasHeroVariant: Boolean = false,
) {
  fun summaryForUnit(unit: PlacedUnit): String? {
    val primary =
      statLines.firstOrNull { !it.label.lowercase().contains("nội tại") }
        ?: statLines.firstOrNull()
        ?: return null
    val liveValue = primary.evaluateDynamic(unit) ?: primary.valueForStar(unit.clampedStar)
    return "${primary.label}: $liveValue"
  }
}

data class ChampionDef(
  val id: String,
  val name: String,
  val shortName: String,
  val monogram: String,
  val cost: Int,
  val traits: List<String>,
  val role: ChampionRole,
  val baseHp: Int,
  val baseAtk: Int,
  val baseAp: Int = 100,
  val armor: Int,
  val magicResist: Int,
  val attackSpeed: Float,
  val critRate: Int = 25,
  val damageAmp: Int = 0,
  val damageReduction: Int = 0,
  val omnivamp: Int = 0,
  val range: Int,
  val startMana: Int,
  val maxMana: Int,
  val manaNote: String? = null,
  val unlockNote: String? = null,
  @DrawableRes val portraitResId: Int? = null,
  val skill: SkillDef? = null,
) {
  val costColor: Color
    get() =
      when (cost) {
        1 -> Cost1Color
        2 -> Cost2Color
        3 -> Cost3Color
        4 -> Cost4Color
        else -> Cost5Color
      }

  val baseDps: Int
    get() = (baseAtk * attackSpeed).roundToInt()

  fun manaText(): String {
    val base = "$startMana/$maxMana"
    return if (manaNote != null) "$base ($manaNote)" else base
  }

  fun vfxStyle(): SkillVfxStyle =
    when (id) {
      "taric_19" -> SkillVfxStyle.SHIELD_BURST
      "sett_19" -> SkillVfxStyle.SHIELD_CONE
      "kobuko_19" -> SkillVfxStyle.HEAL_PULSE
      "lillia_19" -> SkillVfxStyle.KDA_BLOOM
      "elise_19" -> SkillVfxStyle.WEB_STUN
      "kennen_19" -> SkillVfxStyle.LIGHTNING_RING
      "katarina_19" -> SkillVfxStyle.BLADE_WHIRL
      "kayn_19" -> SkillVfxStyle.SHADOW_DASH
      "olaf_19" -> SkillVfxStyle.BERSERK_AURA
      "varus_19" -> SkillVfxStyle.ARROW_RAIN
      "yunara_19" -> SkillVfxStyle.ORB_DUO
      "ziggs_19" -> SkillVfxStyle.RAINBOW_BOMB
      "zoe_19" -> SkillVfxStyle.BOUNCE_STAR
      "neeko_19" -> SkillVfxStyle.CONFETTI_BARRAGE
      "gnar_19" -> SkillVfxStyle.BOULDER_TOSS
      else ->
        when (role) {
          ChampionRole.MAGIC_TANK, ChampionRole.ATTACK_TANK -> SkillVfxStyle.SHIELD_BURST
          ChampionRole.ASSASSIN, ChampionRole.ATTACK_FIGHTER -> SkillVfxStyle.SHADOW_DASH
          ChampionRole.MAGIC_FIGHTER -> SkillVfxStyle.BLADE_WHIRL
          ChampionRole.MAGIC_CASTER, ChampionRole.MAGIC_MARKSMAN -> SkillVfxStyle.CONFETTI_BARRAGE
          else -> SkillVfxStyle.ORB_DUO
        }
    }
}

sealed interface BoardSlotId {
  data class Hex(val row: Int, val col: Int) : BoardSlotId {
    init {
      require(row in 0 until BoardSpecs.TOTAL_ROWS) { "Row out of bounds: $row" }
      require(col in 0 until BoardSpecs.COLUMNS) { "Col out of bounds: $col" }
    }

    val side: BoardSide
      get() = if (row < BoardSpecs.ROWS_PER_SIDE) BoardSide.ENEMY else BoardSide.PLAYER

    val sideRowNumber: Int
      get() = if (side == BoardSide.ENEMY) row + 1 else (row - BoardSpecs.ROWS_PER_SIDE) + 1

    val colNumber: Int
      get() = col + 1

    fun displayLabelVi(): String = "${side.labelVi} • H$sideRowNumber-C$colNumber"
  }

  data class Bench(val index: Int) : BoardSlotId {
    init {
      require(index in 0 until BoardSpecs.BENCH_SIZE) { "Bench index out of bounds: $index" }
    }

    fun displayLabelVi(): String = "Dự bị • Ô ${index + 1}"
  }
}

data class PlacedUnit(
  val instanceId: String,
  val champion: ChampionDef,
  val starLevel: Int = 1,
  val modifiers: UnitModifiers = UnitModifiers(),
) {
  val clampedStar: Int
    get() = starLevel.coerceIn(BoardSpecs.MIN_STAR, BoardSpecs.MAX_STAR)

  val scaledHp: Int
    get() = (champion.baseHp * starHpMultiplier(clampedStar)).roundToInt()

  val passiveBonusHp: Int
    get() =
      if (champion.id == "kobuko_19") {
        (modifiers.hyperpopHype * 0.75f).roundToInt()
      } else {
        0
      }

  val totalHp: Int
    get() = (scaledHp + modifiers.bonusHp + passiveBonusHp).coerceAtLeast(1)

  val scaledAtk: Int
    get() = (champion.baseAtk * starAtkMultiplier(clampedStar)).roundToInt()

  val totalAtk: Int
    get() = (scaledAtk + modifiers.bonusAtk).coerceAtLeast(0)

  val passiveBonusAp: Int
    get() = if (champion.id == "neeko_19") modifiers.neekoStacks else 0

  val totalAp: Int
    get() = (champion.baseAp + modifiers.bonusAp + passiveBonusAp).coerceAtLeast(0)

  val totalArmor: Int
    get() = (champion.armor + modifiers.bonusArmor).coerceAtLeast(0)

  val totalMagicResist: Int
    get() = (champion.magicResist + modifiers.bonusMagicResist).coerceAtLeast(0)

  val passiveBonusAttackSpeedPct: Float
    get() =
      if (champion.id == "olaf_19") {
        val perPct =
          when (clampedStar.coerceIn(1, 3)) {
            1 -> 0.8f
            2 -> 1.0f
            else -> 1.2f
          }
        modifiers.olafMissingHpPct.coerceIn(0, 99) * perPct
      } else {
        0f
      }

  val totalAttackSpeed: Float
    get() =
      (champion.attackSpeed * (1f + (modifiers.bonusAttackSpeedPct + passiveBonusAttackSpeedPct) / 100f))
        .coerceAtMost(5.0f)

  val totalCritRate: Int
    get() = (champion.critRate + modifiers.bonusCritRate).coerceIn(0, 100)

  val totalDamageAmp: Int
    get() = (champion.damageAmp + modifiers.bonusDamageAmp).coerceAtLeast(0)

  val totalDamageReduction: Int
    get() = (champion.damageReduction + modifiers.bonusDamageReduction).coerceIn(0, 90)

  val totalOmnivamp: Int
    get() = (champion.omnivamp + modifiers.bonusOmnivamp).coerceIn(0, 100)

  val scaledDps: Int
    get() = (totalAtk * totalAttackSpeed * (1f + totalDamageAmp / 100f)).roundToInt()

  fun passiveStatusNoteVi(): String? =
    when (champion.id) {
      "kobuko_19" ->
        if (passiveBonusHp > 0) "Nội tại Hyperpop: +$passiveBonusHp Máu (75% của ${modifiers.hyperpopHype})"
        else "Nội tại Hyperpop: +75% Phấn Khích thành Máu"
      "neeko_19" ->
        if (passiveBonusAp > 0) "Nội tại Fan Club: +$passiveBonusAp% SMPT (${modifiers.neekoStacks} hạ gục)"
        else "Nội tại Fan Club: +1% SMPT mỗi mạng hạ gục"
      "kayn_19" ->
        if (modifiers.kaynShadowForm) "Sát Thủ Bóng Tối kích hoạt: +35% sát thương phép cộng thêm"
        else "Dưới 70% Máu: hóa Sát Thủ Bóng Tối (+35% ST phép)"
      "olaf_19" ->
        if (modifiers.olafMissingHpPct > 0) {
          val pct = passiveBonusAttackSpeedPct.roundToInt()
          "Cuồng Nộ (${modifiers.olafMissingHpPct}% máu mất): +$pct% Tốc đánh"
        } else {
          "Mất 1% Máu tăng 0.8%/1.0%/1.2% Tốc đánh"
        }
      else -> null
    }

  data class CastOutcome(
    val shieldAmount: Int = 0,
    val healAmount: Int = 0,
    val bonusHpActive: Int = 0,
    val damageAmount: Int = 0,
    val floatingLabel: String = "",
  )

  fun evaluateCastOutcome(isSubsequentCast: Boolean = false): CastOutcome {
    val lines = champion.skill?.statLines.orEmpty()
    fun evalLine(line: SkillStatLine): Int {
      val f = line.dynamicFormula ?: return line.valueForStar(clampedStar).toFloatOrNull()?.roundToInt() ?: 0
      return f
        .evaluate(
          champion = champion,
          starLevel = clampedStar,
          totalAp = totalAp,
          totalAtk = totalAtk,
          totalHp = totalHp,
          totalDamageAmp = totalDamageAmp,
        )
        .roundToInt()
    }

    var shield = 0
    var heal = 0
    var bonusHp = 0
    var damage = 0
    var secondaryTargetDamage = 0

    for (line in lines) {
      val lower = line.label.lowercase()
      val value = evalLine(line)
      when {
        lower.contains("lá chắn") -> if (shield == 0) shield = value
        lower.contains("hồi máu lần sau") -> if (isSubsequentCast && heal == 0) heal = value
        lower.contains("hồi máu") -> if (heal == 0) heal = value
        lower.contains("máu cộng thêm") -> if (bonusHp == 0) bonusHp = value
        line.dynamicFormula?.isDamage == true -> {
          val isPassiveLine = lower.contains("nội tại")
          val isAdjacentSplash = lower.contains("liền kề") || lower.contains("lan")
          if (!isPassiveLine && !isAdjacentSplash) {
            if (damage == 0) {
              damage = value
            } else if (champion.id == "katarina_19") {
              secondaryTargetDamage += value
            }
          }
        }
      }
    }

    // Fallback if all damage lines were passive (e.g. Ziggs without active? shouldn't happen, or future passive-only dmg)
    if (damage == 0) {
      val firstDmg = lines.firstOrNull { it.dynamicFormula?.isDamage == true }
      if (firstDmg != null) damage = evalLine(firstDmg)
    }

    if (lines.isEmpty()) {
      when (champion.role) {
        ChampionRole.MAGIC_TANK, ChampionRole.ATTACK_TANK -> shield = (totalHp * 0.25f).roundToInt()
        else -> damage = (totalAtk * 1.8f).roundToInt()
      }
    }

    val kaynBonus =
      if (champion.id == "kayn_19" && modifiers.kaynShadowForm && damage > 0) {
        (damage * 0.35f).roundToInt()
      } else {
        0
      }

    val totalDmg =
      when (champion.id) {
        "neeko_19" -> damage * 3
        "katarina_19" -> damage + secondaryTargetDamage
        else -> damage + kaynBonus
      }

    val label =
      when {
        champion.id == "elise_19" && !isSubsequentCast && bonusHp > 0 ->
          if (totalDmg > 0) "+$bonusHp Máu • $totalDmg ST" else "+$bonusHp Máu"
        champion.id == "elise_19" && isSubsequentCast && heal > 0 ->
          if (totalDmg > 0) "+$heal Máu • $totalDmg ST" else "+$heal Máu"
        shield > 0 -> "+$shield Khiên"
        champion.id == "kobuko_19" && heal > 0 -> "+$heal/s"
        heal > 0 -> "+$heal Máu"
        bonusHp > 0 -> "+$bonusHp Máu"
        champion.id == "neeko_19" && damage > 0 -> "${damage}×3 ST"
        champion.id == "katarina_19" && secondaryTargetDamage > 0 -> "$damage+$secondaryTargetDamage ST"
        totalDmg > 0 -> "$totalDmg ST"
        else -> champion.skill?.name ?: "Kỹ năng"
      }

    return CastOutcome(
      shieldAmount = shield,
      healAmount = heal,
      bonusHpActive = bonusHp,
      damageAmount = totalDmg,
      floatingLabel = label,
    )
  }

  companion object {
    fun starHpMultiplier(star: Int): Float =
      when (star) {
        1 -> 1.0f
        2 -> 1.8f
        3 -> 3.24f
        4 -> 5.832f
        else -> 1.0f
      }

    fun starAtkMultiplier(star: Int): Float =
      when (star) {
        1 -> 1.0f
        2 -> 1.5f
        3 -> 2.25f
        4 -> 3.375f
        else -> 1.0f
      }

    fun starColor(star: Int): Color =
      when (star) {
        1 -> Star1Color
        2 -> Star2Color
        3 -> Star3Color
        else -> Star4Color
      }

    fun starText(star: Int): String = "★".repeat(star.coerceIn(1, 4))
  }
}
