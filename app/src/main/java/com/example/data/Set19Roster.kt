package com.example.data

import com.example.R
import com.example.model.BoardSlotId
import com.example.model.ChampionDef
import com.example.model.ChampionRole
import com.example.model.PlacedUnit
import com.example.model.SkillDamageType
import com.example.model.SkillDef
import com.example.model.SkillFormula
import com.example.model.SkillStatLine

object Set19Roster {
  val champions: List<ChampionDef> =
    listOf(
      // =====================================================================
      // 1-COST CHAMPIONS — All 15 official Set 19 (Patch 19.2) 1-Cost Units
      // =====================================================================

      // Đỡ Đòn Phép (Magic Tank) — 5 tướng
      ChampionDef(
        id = "elise_19",
        name = "Elise",
        shortName = "Elise",
        monogram = "EL",
        cost = 1,
        traits = listOf("Ionic Spark", "Hát Chính"),
        role = ChampionRole.MAGIC_TANK,
        baseHp = 700,
        baseAtk = 50,
        armor = 40,
        magicResist = 40,
        attackSpeed = 0.60f,
        range = 1,
        startMana = 60,
        maxMana = 120,
        portraitResId = R.drawable.champ_elise,
        skill =
          SkillDef(
            name = "Kén Nhện",
            description =
              "Biến thành Dạng Nhện, nhận 280/330/400 Máu. Sau đó, bắn tơ nhện vào kẻ địch gây nhiều sát thương nhất trong vòng này, Làm Choáng kẻ địch đầu tiên trúng đòn trong 1.5 giây và gây 90/135/200 sát thương phép.\n\nNhững lần tung kỹ năng tiếp theo sẽ hồi 230/300/350 máu, sau đó bắn tơ.",
            statLines =
              listOf(
                SkillStatLine(
                  "Máu cộng thêm",
                  "280",
                  "330",
                  "400",
                  "280/330/400 × SMPT",
                  SkillDamageType.UTILITY,
                  SkillFormula(ap1 = 280f, ap2 = 330f, ap3 = 400f, isDamage = false),
                ),
                SkillStatLine(
                  "Sát thương phép",
                  "90",
                  "135",
                  "200",
                  "90/135/200 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 90f, ap2 = 135f, ap3 = 200f, isDamage = true),
                ),
                SkillStatLine(
                  "Hồi máu lần sau",
                  "230",
                  "300",
                  "350",
                  "230/300/350 × SMPT",
                  SkillDamageType.UTILITY,
                  SkillFormula(ap1 = 230f, ap2 = 300f, ap3 = 350f, isDamage = false),
                ),
              ),
          ),
      ),
      ChampionDef(
        id = "kennen_19",
        name = "Kennen",
        shortName = "Kennen",
        monogram = "KN",
        cost = 1,
        traits = listOf("True Damage", "Vệ Sĩ"),
        role = ChampionRole.MAGIC_TANK,
        baseHp = 700,
        baseAtk = 45,
        armor = 45,
        magicResist = 45,
        attackSpeed = 0.65f,
        range = 1,
        startMana = 0,
        maxMana = 0,
        manaNote = "Nội tại",
        portraitResId = R.drawable.champ_kennen,
        skill =
          SkillDef(
            name = "Điện Giật",
            description =
              "Nội Tại: Giảm tất cả sát thương nhận vào đi 13/16/21. Mỗi giây, giật sét những kẻ địch liền kề, gây 12/18/30 sát thương phép.",
            hasHeroVariant = true,
            statLines =
              listOf(
                SkillStatLine(
                  "Giảm sát thương",
                  "13",
                  "16",
                  "21",
                  "7 + 6/9/14 × SMPT",
                  SkillDamageType.UTILITY,
                  SkillFormula(flat1 = 7f, flat2 = 7f, flat3 = 7f, ap1 = 6f, ap2 = 9f, ap3 = 14f, isDamage = false),
                ),
                SkillStatLine(
                  "Sát thương phép/giây",
                  "12",
                  "18",
                  "30",
                  "12/18/30 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 12f, ap2 = 18f, ap3 = 30f, isDamage = true),
                ),
              ),
          ),
      ),
      ChampionDef(
        id = "kobuko_19",
        name = "Kobuko",
        shortName = "Kobuko",
        monogram = "KB",
        cost = 1,
        traits = listOf("Hyperpop", "Hát Chính"),
        role = ChampionRole.MAGIC_TANK,
        baseHp = 700,
        baseAtk = 65,
        armor = 40,
        magicResist = 40,
        attackSpeed = 0.60f,
        range = 1,
        startMana = 40,
        maxMana = 90,
        unlockNote = "Mở khóa: Ziggs 2★ cầm 1 trang bị",
        portraitResId = R.drawable.champ_kobuko,
        skill =
          SkillDef(
            name = "Khuấy Động Nào!",
            description =
              "Nội Tại: Kobuko mạnh nhất của bạn nhận Máu cộng thêm bằng 75% lượng Phấn Khích Hyperpop của bạn.\n\nKích Hoạt: Tăng Cường Sức Mạnh trong 8 giây, hồi 42/52/67 máu mỗi giây.",
            statLines =
              listOf(
                SkillStatLine(
                  "Hồi máu mỗi giây",
                  "42",
                  "52",
                  "67",
                  "35/45/60 × SMPT + 1% × Máu",
                  SkillDamageType.UTILITY,
                  SkillFormula(ap1 = 35f, ap2 = 45f, ap3 = 60f, hpRatio = 0.01f, isDamage = false),
                ),
              ),
          ),
      ),
      ChampionDef(
        id = "lillia_19",
        name = "Lillia",
        shortName = "Lillia",
        monogram = "LL",
        cost = 1,
        traits = listOf("K/DA", "Vệ Sĩ"),
        role = ChampionRole.MAGIC_TANK,
        baseHp = 700,
        baseAtk = 45,
        armor = 40,
        magicResist = 40,
        attackSpeed = 0.60f,
        range = 1,
        startMana = 40,
        maxMana = 100,
        portraitResId = R.drawable.champ_lillia,
        skill =
          SkillDef(
            name = "Chúng Tôi Yêu K/DA",
            description =
              "Hồi 330/400/600 Máu và tấn công mục tiêu, gây 120/180/270 sát thương phép lên kẻ địch trong bán kính 1 ô và gây Suy Yếu 10% lên chúng trong 5 giây.",
            extraNote = "Suy Yếu: giảm Khuếch Đại Sát Thương",
            hasHeroVariant = true,
            statLines =
              listOf(
                SkillStatLine(
                  "Hồi máu",
                  "330",
                  "400",
                  "600",
                  "330/400/600 × SMPT",
                  SkillDamageType.UTILITY,
                  SkillFormula(ap1 = 330f, ap2 = 400f, ap3 = 600f, isDamage = false),
                ),
                SkillStatLine(
                  "Sát thương phép (1 ô)",
                  "120",
                  "180",
                  "270",
                  "120/180/270 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 120f, ap2 = 180f, ap3 = 270f, isDamage = true),
                ),
              ),
          ),
      ),
      ChampionDef(
        id = "taric_19",
        name = "Taric",
        shortName = "Taric",
        monogram = "TR",
        cost = 1,
        traits = listOf("Beach Pop", "Juggernaut"),
        role = ChampionRole.MAGIC_TANK,
        baseHp = 700,
        baseAtk = 65,
        armor = 40,
        magicResist = 40,
        attackSpeed = 0.65f,
        range = 1,
        startMana = 30,
        maxMana = 90,
        skill =
          SkillDef(
            name = "Quả Cầu Ánh Sáng",
            description =
              "Tạo lá chắn 250/320/420 cho bản thân trong 4 giây và tỏa năng lượng, gây 100/150/225 sát thương phép lên kẻ địch liền kề.",
            statLines =
              listOf(
                SkillStatLine(
                  "Lá chắn",
                  "250",
                  "320",
                  "420",
                  "250/320/420 × SMPT",
                  SkillDamageType.UTILITY,
                  SkillFormula(ap1 = 250f, ap2 = 320f, ap3 = 420f, isDamage = false),
                ),
                SkillStatLine(
                  "Sát thương phép",
                  "100",
                  "150",
                  "225",
                  "100/150/225 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 100f, ap2 = 150f, ap3 = 225f, isDamage = true),
                ),
              ),
          ),
      ),

      // Đỡ Đòn Vật Lý (Attack Tank) — 2 tướng
      ChampionDef(
        id = "olaf_19",
        name = "Olaf",
        shortName = "Olaf",
        monogram = "OL",
        cost = 1,
        traits = listOf("Pentakill", "Rock", "Juggernaut"),
        role = ChampionRole.ATTACK_TANK,
        baseHp = 650,
        baseAtk = 60,
        armor = 40,
        magicResist = 40,
        attackSpeed = 0.60f,
        range = 1,
        startMana = 0,
        maxMana = 0,
        manaNote = "Nội tại",
        skill =
          SkillDef(
            name = "Cuồng Nộ Chiến Binh",
            description =
              "Nội Tại: Mỗi 1% Máu đã mất giúp Olaf tăng tốc độ đánh thêm 0.8%/1.0%/1.2% và đòn đánh hồi lại 20/28/40 Máu.",
            statLines =
              listOf(
                SkillStatLine(
                  "Hồi máu mỗi đòn đánh",
                  "20",
                  "28",
                  "40",
                  "20/28/40 × SMPT",
                  SkillDamageType.UTILITY,
                  SkillFormula(ap1 = 20f, ap2 = 28f, ap3 = 40f, isDamage = false),
                ),
                SkillStatLine(
                  "Tốc đánh / 1% máu mất",
                  "0.8%",
                  "1.0%",
                  "1.2%",
                  null,
                  SkillDamageType.PHYSICAL,
                  SkillFormula(flat1 = 0.8f, flat2 = 1.0f, flat3 = 1.2f, isDamage = false, decimals = 1, suffix = "%"),
                ),
              ),
          ),
      ),
      ChampionDef(
        id = "sett_19",
        name = "Sett",
        shortName = "Sett",
        monogram = "ST",
        cost = 1,
        traits = listOf("Heartsteel", "Hát Chính"),
        role = ChampionRole.ATTACK_TANK,
        baseHp = 700,
        baseAtk = 45,
        armor = 30,
        magicResist = 30,
        attackSpeed = 0.60f,
        range = 1,
        startMana = 30,
        maxMana = 90,
        skill =
          SkillDef(
            name = "Cú Đấm Huy Hoàng",
            description =
              "Nhận lá chắn 220/280/360 và tung cú đấm hình nón trước mặt, gây 140/210/315 sát thương vật lý lên kẻ địch trúng chiêu.",
            statLines =
              listOf(
                SkillStatLine(
                  "Sát thương vật lý",
                  "140",
                  "210",
                  "315",
                  "140/210/315 × SMCK",
                  SkillDamageType.PHYSICAL,
                  SkillFormula(ad1 = 140f, ad2 = 210f, ad3 = 315f, isDamage = true),
                ),
                SkillStatLine(
                  "Lá chắn",
                  "220",
                  "280",
                  "360",
                  "220/280/360 × SMPT",
                  SkillDamageType.UTILITY,
                  SkillFormula(ap1 = 220f, ap2 = 280f, ap3 = 360f, isDamage = false),
                ),
              ),
          ),
      ),

      // Đấu Sĩ Phép (Magic Fighter) — 1 tướng
      ChampionDef(
        id = "katarina_19",
        name = "Katarina",
        shortName = "Kata",
        monogram = "KT",
        cost = 1,
        traits = listOf("Cổ Điển", "Đồ Tể"),
        role = ChampionRole.MAGIC_FIGHTER,
        baseHp = 650,
        baseAtk = 30,
        armor = 35,
        magicResist = 35,
        attackSpeed = 0.75f,
        range = 1,
        startMana = 0,
        maxMana = 40,
        portraitResId = R.drawable.champ_katarina,
        skill =
          SkillDef(
            name = "Bản Sonata Lưỡi Kiếm",
            description =
              "Xoay tròn, chém những kẻ địch liền kề gây 120/180/285 sát thương phép. Sau đó, xé thịt mục tiêu hiện tại, gây 240/360/610 sát thương phép lên chúng. Kẻ địch trúng chiêu bị Mê Hoặc trong 8 giây.",
            extraNote = "Kẻ địch bị Mê Hoặc sẽ trao hiệu ứng thưởng cho tướng Cổ Điển.",
            statLines =
              listOf(
                SkillStatLine(
                  "Sát thương phép (Xoay AoE)",
                  "120",
                  "180",
                  "285",
                  "120/180/285 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 120f, ap2 = 180f, ap3 = 285f, isDamage = true),
                ),
                SkillStatLine(
                  "Sát thương phép (Mục tiêu)",
                  "240",
                  "360",
                  "610",
                  "240/360/610 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 240f, ap2 = 360f, ap3 = 610f, isDamage = true),
                ),
              ),
          ),
      ),

      // Đấu Sĩ Vật Lý (Attack Fighter) — 1 tướng
      ChampionDef(
        id = "kayn_19",
        name = "Kayn",
        shortName = "Kayn",
        monogram = "KY",
        cost = 1,
        traits = listOf("Heartsteel", "Đồ Tể"),
        role = ChampionRole.ATTACK_FIGHTER,
        baseHp = 650,
        baseAtk = 42,
        armor = 35,
        magicResist = 35,
        attackSpeed = 0.75f,
        range = 1,
        startMana = 0,
        maxMana = 30,
        portraitResId = R.drawable.champ_kayn,
        skill =
          SkillDef(
            name = "Bóng Đêm Huyền Bí",
            description =
              "Lướt tới và chém, gây 120/185/285 sát thương vật lý lên kẻ địch trong một đường thẳng 2 ô.\n\nNâng Cấp Heartsteel: Ở mức 70% Máu, biến thành Sát Thủ Bóng Tối, trở nên không thể bị chỉ định trong thoáng chốc và gây thêm 35% sát thương phép cho đến hết giao tranh.",
            statLines =
              listOf(
                SkillStatLine(
                  "Sát thương vật lý (2 ô)",
                  "120",
                  "185",
                  "285",
                  "105/160/240 × SMCK + 15/25/45 × SMPT",
                  SkillDamageType.PHYSICAL,
                  SkillFormula(ad1 = 105f, ad2 = 160f, ad3 = 240f, ap1 = 15f, ap2 = 25f, ap3 = 45f, isDamage = true),
                ),
              ),
          ),
      ),

      // Thuật Sư Phép (Magic Caster) — 2 tướng
      ChampionDef(
        id = "neeko_19",
        name = "Neeko",
        shortName = "Neeko",
        monogram = "NK",
        cost = 1,
        traits = listOf("K/DA", "Encore", "Phi Thường"),
        role = ChampionRole.MAGIC_CASTER,
        baseHp = 500,
        baseAtk = 30,
        armor = 25,
        magicResist = 25,
        attackSpeed = 0.70f,
        range = 4,
        startMana = 0,
        maxMana = 40,
        portraitResId = R.drawable.champ_neeko,
        skill =
          SkillDef(
            name = "Fan Club K/DA",
            description =
              "Triệu tập câu lạc bộ người hâm mộ K/DA, ném 3 dải hoa giấy vào mục tiêu, mỗi dải gây 74/110/165 sát thương phép. Nếu chúng hạ gục kẻ địch, vĩnh viễn nhận 1% Sức Mạnh Phép Thuật.",
            statLines =
              listOf(
                SkillStatLine(
                  "Sát thương phép / dải (×3)",
                  "74",
                  "110",
                  "165",
                  "74/110/165 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 74f, ap2 = 110f, ap3 = 165f, isDamage = true),
                ),
              ),
          ),
      ),
      ChampionDef(
        id = "zoe_19",
        name = "Zoe",
        shortName = "Zoe",
        monogram = "ZO",
        cost = 1,
        traits = listOf("Beach Pop", "Pháp Sư"),
        role = ChampionRole.MAGIC_CASTER,
        baseHp = 500,
        baseAtk = 30,
        armor = 25,
        magicResist = 25,
        attackSpeed = 0.70f,
        range = 4,
        startMana = 15,
        maxMana = 90,
        portraitResId = R.drawable.champ_zoe,
        skill =
          SkillDef(
            name = "Nghịch Bóng",
            description =
              "Bắn một quả bóng nảy về phía sau và chuyển hướng nó về phía kẻ địch xa nhất, gây 470/705/1200 sát thương phép lên kẻ địch đầu tiên trúng phải. Nếu mục tiêu bị hạ gục, bóng sẽ nảy đi, gây sát thương phụ trội lên kẻ địch tiếp theo trúng đòn.",
            statLines =
              listOf(
                SkillStatLine(
                  "Sát thương phép",
                  "470",
                  "705",
                  "1200",
                  "470/705/1200 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 470f, ap2 = 705f, ap3 = 1200f, isDamage = true),
                ),
              ),
          ),
      ),

      // Thuật Sư Vật Lý (Attack Caster) — 1 tướng
      ChampionDef(
        id = "varus_19",
        name = "Varus",
        shortName = "Varus",
        monogram = "VR",
        cost = 1,
        traits = listOf("Rock", "Encore"),
        role = ChampionRole.ATTACK_CASTER,
        baseHp = 500,
        baseAtk = 35,
        armor = 25,
        magicResist = 25,
        attackSpeed = 0.70f,
        range = 4,
        startMana = 30,
        maxMana = 65,
        portraitResId = R.drawable.champ_varus,
        skill =
          SkillDef(
            name = "Một Ngàn Mũi Tên",
            description =
              "Bắn một cơn mưa tên, gây 275/415/660 sát thương vật lý lên mục tiêu và 137.5/207.5/330 sát thương lên các kẻ địch liền kề. Làm Chậm chúng đi 20% trong 4 giây.",
            extraNote = "Làm Chậm: Giảm Tốc Độ Đánh",
            statLines =
              listOf(
                SkillStatLine(
                  "ST Vật Lý (Mục tiêu)",
                  "275",
                  "415",
                  "660",
                  "30/45/70 × SMPT + 245/370/590 × SMCK",
                  SkillDamageType.PHYSICAL,
                  SkillFormula(ap1 = 30f, ap2 = 45f, ap3 = 70f, ad1 = 245f, ad2 = 370f, ad3 = 590f, isDamage = true),
                ),
                SkillStatLine(
                  "ST Vật Lý (Liền kề)",
                  "137.5",
                  "207.5",
                  "330",
                  "50% × (275/415/660)",
                  SkillDamageType.PHYSICAL,
                  SkillFormula(ap1 = 15f, ap2 = 22.5f, ap3 = 35f, ad1 = 122.5f, ad2 = 185f, ad3 = 295f, isDamage = true, decimals = 1),
                ),
              ),
          ),
      ),

      // Xạ Thủ Vật Lý (Attack Marksman) — 1 tướng
      ChampionDef(
        id = "yunara_19",
        name = "Yunara",
        shortName = "Yunara",
        monogram = "YN",
        cost = 1,
        traits = listOf("Ionic Spark", "Tốc Kích"),
        role = ChampionRole.ATTACK_MARKSMAN,
        baseHp = 500,
        baseAtk = 50,
        armor = 25,
        magicResist = 25,
        attackSpeed = 0.70f,
        range = 4,
        startMana = 50,
        maxMana = 80,
        portraitResId = R.drawable.champ_yunara,
        skill =
          SkillDef(
            name = "Kết Linh Thiếu Nữ",
            description =
              "Trong phần còn lại của giao tranh, các đòn đánh bắn ra thêm 1 quả cầu gây 17/26/40 sát thương vật lý.",
            statLines =
              listOf(
                SkillStatLine(
                  "ST Vật Lý mỗi quả cầu",
                  "17",
                  "26",
                  "40",
                  "14/21/33 × SMCK + 3/5/7 × SMPT",
                  SkillDamageType.PHYSICAL,
                  SkillFormula(ad1 = 14f, ad2 = 21f, ad3 = 33f, ap1 = 3f, ap2 = 5f, ap3 = 7f, isDamage = true),
                ),
              ),
          ),
      ),

      // Xạ Thủ Phép (Magic Marksman) — 1 tướng
      ChampionDef(
        id = "ziggs_19",
        name = "Ziggs",
        shortName = "Ziggs",
        monogram = "ZG",
        cost = 1,
        traits = listOf("Hyperpop", "Pháp Sư", "Tốc Kích"),
        role = ChampionRole.MAGIC_MARKSMAN,
        baseHp = 500,
        baseAtk = 10,
        armor = 25,
        magicResist = 25,
        attackSpeed = 0.70f,
        range = 4,
        startMana = 0,
        maxMana = 50,
        portraitResId = R.drawable.champ_ziggs,
        skill =
          SkillDef(
            name = "GlitterBOM3S",
            description =
              "Nội Tại: Đòn đánh gây 33/50/75 sát thương phép cộng thêm.\n\nKích Hoạt: Ném một quả bom vào mục tiêu gây 155/235/355 sát thương phép lên kẻ đó và 70/105/160 sát thương phép lên những kẻ địch liền kề.",
            statLines =
              listOf(
                SkillStatLine(
                  "ST Phép (Nội tại đòn đánh)",
                  "33",
                  "50",
                  "75",
                  "33/50/75 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 33f, ap2 = 50f, ap3 = 75f, isDamage = true),
                ),
                SkillStatLine(
                  "ST Phép (Bom chính)",
                  "155",
                  "235",
                  "355",
                  "155/235/355 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 155f, ap2 = 235f, ap3 = 355f, isDamage = true),
                ),
                SkillStatLine(
                  "ST Phép (Lan liền kề)",
                  "70",
                  "105",
                  "160",
                  "70/105/160 × SMPT",
                  SkillDamageType.MAGIC,
                  SkillFormula(ap1 = 70f, ap2 = 105f, ap3 = 160f, isDamage = true),
                ),
              ),
          ),
      ),

      // Đặc Thủ Hỗn Hợp / Chuyên Gia Đa Dụng (Hybrid Specialist) — 1 tướng
      ChampionDef(
        id = "gnar_19",
        name = "Gnar",
        shortName = "Gnar",
        monogram = "GN",
        cost = 1,
        traits = listOf("Pentakill", "Xạ Thuật Sư"),
        role = ChampionRole.HYBRID_SPECIALIST,
        baseHp = 500,
        baseAtk = 40,
        armor = 25,
        magicResist = 25,
        attackSpeed = 0.70f,
        range = 4,
        startMana = 0,
        maxMana = 3,
        manaNote = "Tích theo đòn đánh",
        portraitResId = R.drawable.champ_gnar,
        skill =
          SkillDef(
            name = "Rock Căng Cực",
            description =
              "Nội Tại: Mỗi đòn đánh thứ 3 sẽ được thay thế bằng một tảng đá gây 120/180/270 sát thương vật lý và trao cho Gnar 1.09 Tốc Độ Đánh.",
            statLines =
              listOf(
                SkillStatLine(
                  "ST Vật Lý (Tảng đá)",
                  "120",
                  "180",
                  "270",
                  "120/180/270 × SMCK",
                  SkillDamageType.PHYSICAL,
                  SkillFormula(ad1 = 120f, ad2 = 180f, ad3 = 270f, isDamage = true),
                ),
                SkillStatLine(
                  "Tốc Độ Đánh cộng thêm",
                  "1.09",
                  "1.09",
                  "1.09",
                  "0.09 × SMPT + 1",
                  SkillDamageType.UTILITY,
                  SkillFormula(ap1 = 0.09f, ap2 = 0.09f, ap3 = 0.09f, flat1 = 1f, flat2 = 1f, flat3 = 1f, isDamage = false, decimals = 2),
                ),
              ),
          ),
      ),

      // =====================================================================
      // 2-5 COST SAMPLE CHAMPIONS (for multi-tier board planning)
      // =====================================================================
      ChampionDef(
        id = "leona_19",
        name = "Leona",
        shortName = "Leona",
        monogram = "LE",
        cost = 2,
        traits = listOf("Beach Pop", "Vệ Sĩ"),
        role = ChampionRole.MAGIC_TANK,
        baseHp = 840,
        baseAtk = 54,
        armor = 45,
        magicResist = 45,
        attackSpeed = 0.60f,
        range = 1,
        startMana = 30,
        maxMana = 80,
      ),
      ChampionDef(
        id = "ekko_19",
        name = "Ekko",
        shortName = "Ekko",
        monogram = "EK",
        cost = 2,
        traits = listOf("True Damage", "Đồ Tể"),
        role = ChampionRole.ASSASSIN,
        baseHp = 700,
        baseAtk = 55,
        armor = 35,
        magicResist = 35,
        attackSpeed = 0.75f,
        range = 1,
        startMana = 20,
        maxMana = 70,
      ),
      ChampionDef(
        id = "tristana_19",
        name = "Tristana",
        shortName = "Trist",
        monogram = "TS",
        cost = 2,
        traits = listOf("Rock", "Tốc Kích"),
        role = ChampionRole.ATTACK_MARKSMAN,
        baseHp = 580,
        baseAtk = 60,
        armor = 25,
        magicResist = 25,
        attackSpeed = 0.75f,
        range = 4,
        startMana = 0,
        maxMana = 60,
      ),
      ChampionDef(
        id = "yasuo_19",
        name = "Yasuo",
        shortName = "Yasuo",
        monogram = "YS",
        cost = 3,
        traits = listOf("True Damage", "Đồ Tể"),
        role = ChampionRole.ATTACK_FIGHTER,
        baseHp = 880,
        baseAtk = 72,
        armor = 40,
        magicResist = 40,
        attackSpeed = 0.80f,
        range = 1,
        startMana = 0,
        maxMana = 45,
      ),
      ChampionDef(
        id = "syndra_19",
        name = "Syndra",
        shortName = "Syndra",
        monogram = "SY",
        cost = 3,
        traits = listOf("K/DA", "Pháp Sư"),
        role = ChampionRole.MAGIC_CASTER,
        baseHp = 660,
        baseAtk = 45,
        armor = 25,
        magicResist = 25,
        attackSpeed = 0.75f,
        range = 4,
        startMana = 20,
        maxMana = 65,
      ),
      ChampionDef(
        id = "braum_19",
        name = "Braum",
        shortName = "Braum",
        monogram = "BR",
        cost = 3,
        traits = listOf("Rock", "Juggernaut"),
        role = ChampionRole.ATTACK_TANK,
        baseHp = 1050,
        baseAtk = 58,
        armor = 55,
        magicResist = 55,
        attackSpeed = 0.60f,
        range = 1,
        startMana = 40,
        maxMana = 100,
      ),
      ChampionDef(
        id = "ahri_19",
        name = "Ahri",
        shortName = "Ahri",
        monogram = "AH",
        cost = 4,
        traits = listOf("K/DA", "Pháp Sư"),
        role = ChampionRole.MAGIC_CASTER,
        baseHp = 790,
        baseAtk = 55,
        armor = 30,
        magicResist = 30,
        attackSpeed = 0.75f,
        range = 4,
        startMana = 0,
        maxMana = 45,
      ),
      ChampionDef(
        id = "kai_sa_19",
        name = "Kai'Sa",
        shortName = "KaiSa",
        monogram = "KS",
        cost = 4,
        traits = listOf("K/DA", "Tốc Kích"),
        role = ChampionRole.ATTACK_MARKSMAN,
        baseHp = 760,
        baseAtk = 78,
        armor = 30,
        magicResist = 30,
        attackSpeed = 0.85f,
        range = 4,
        startMana = 30,
        maxMana = 75,
      ),
      ChampionDef(
        id = "yone_19",
        name = "Yone",
        shortName = "Yone",
        monogram = "YO",
        cost = 4,
        traits = listOf("Heartsteel", "Đồ Tể"),
        role = ChampionRole.ATTACK_FIGHTER,
        baseHp = 980,
        baseAtk = 82,
        armor = 45,
        magicResist = 45,
        attackSpeed = 0.85f,
        range = 1,
        startMana = 20,
        maxMana = 70,
      ),
      ChampionDef(
        id = "aurelion_19",
        name = "Aurelion Sol",
        shortName = "ASol",
        monogram = "AS",
        cost = 5,
        traits = listOf("Hyperpop", "Phi Thường"),
        role = ChampionRole.MAGIC_CASTER,
        baseHp = 960,
        baseAtk = 60,
        armor = 35,
        magicResist = 35,
        attackSpeed = 0.80f,
        range = 4,
        startMana = 40,
        maxMana = 100,
      ),
    )

  fun findById(id: String): ChampionDef = champions.first { it.id == id }

  fun sampleBoardMatchup(nextId: () -> String): Pair<Map<BoardSlotId.Hex, PlacedUnit>, Map<BoardSlotId.Bench, PlacedUnit>> {
    val board =
      mapOf(
        // Enemy half (rows 0..3)
        BoardSlotId.Hex(row = 3, col = 2) to PlacedUnit(nextId(), findById("elise_19"), starLevel = 2),
        BoardSlotId.Hex(row = 3, col = 4) to PlacedUnit(nextId(), findById("kennen_19"), starLevel = 2),
        BoardSlotId.Hex(row = 2, col = 3) to PlacedUnit(nextId(), findById("kayn_19"), starLevel = 2),
        BoardSlotId.Hex(row = 0, col = 0) to PlacedUnit(nextId(), findById("zoe_19"), starLevel = 2),
        BoardSlotId.Hex(row = 0, col = 6) to PlacedUnit(nextId(), findById("yunara_19"), starLevel = 3),
        // Player half (rows 4..7)
        BoardSlotId.Hex(row = 4, col = 2) to PlacedUnit(nextId(), findById("lillia_19"), starLevel = 3),
        BoardSlotId.Hex(row = 4, col = 3) to PlacedUnit(nextId(), findById("kobuko_19"), starLevel = 2),
        BoardSlotId.Hex(row = 4, col = 4) to PlacedUnit(nextId(), findById("katarina_19"), starLevel = 2),
        BoardSlotId.Hex(row = 5, col = 1) to PlacedUnit(nextId(), findById("gnar_19"), starLevel = 3),
        BoardSlotId.Hex(row = 7, col = 0) to PlacedUnit(nextId(), findById("varus_19"), starLevel = 2),
        BoardSlotId.Hex(row = 7, col = 6) to PlacedUnit(nextId(), findById("ziggs_19"), starLevel = 3),
      )
    val bench =
      mapOf(
        BoardSlotId.Bench(0) to PlacedUnit(nextId(), findById("neeko_19"), starLevel = 1),
        BoardSlotId.Bench(1) to PlacedUnit(nextId(), findById("taric_19"), starLevel = 2),
        BoardSlotId.Bench(2) to PlacedUnit(nextId(), findById("olaf_19"), starLevel = 1),
      )
    return board to bench
  }
}
