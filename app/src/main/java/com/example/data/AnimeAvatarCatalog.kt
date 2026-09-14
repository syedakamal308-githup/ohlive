package com.example.data

import com.example.model.AnimeAvatar
import com.example.model.User

/**
 * Authoritative Catalog of EXACTLY 100 Famous Anime Character Profile Pictures
 * Conforms to OLIVE Anime Profile Pictures PRD:
 * 1. Naruto / Boruto (1-10)
 * 2. One Piece (11-20)
 * 3. Dragon Ball (21-30)
 * 4. Demon Slayer (31-40)
 * 5. Jujutsu Kaisen (41-50)
 * 6. Attack on Titan (51-60)
 * 7. My Hero Academia (61-70)
 * 8. Hunter × Hunter (71-75)
 * 9. Death Note (76-80)
 * 10. Bleach (81-85)
 * 11. Sailor Moon (86-90)
 * 12. Fullmetal Alchemist (91-95)
 * 13. Spy × Family (96-98)
 * 14. Pokémon (99-100)
 */
object AnimeAvatarCatalog {

  val seriesFilters: List<String> = listOf(
    "All",
    "Naruto",
    "One Piece",
    "Dragon Ball",
    "Demon Slayer",
    "Jujutsu Kaisen",
    "Attack on Titan",
    "My Hero Academia",
    "Hunter × Hunter",
    "Death Note",
    "Bleach",
    "Sailor Moon",
    "Fullmetal Alchemist",
    "Spy × Family",
    "Pokémon",
  )

  // Backward compatibility alias for UI components
  val seriesList: List<String> get() = seriesFilters

  private fun avatarUrl(seed: String, bgHex: String): String =
    "https://api.dicebear.com/7.x/lorelei/png?seed=$seed&backgroundColor=$bgHex"

  val avatars: List<AnimeAvatar> = listOf(
    // 🍥 1. NARUTO / BORUTO (1-10)
    AnimeAvatar("naruto", "Naruto Uzumaki", "Naruto", "Naruto", "🍥", avatarUrl("NarutoUzumaki", "fed7aa"), 0xFFF77F00),
    AnimeAvatar("sasuke", "Sasuke Uchiha", "Naruto", "Naruto", "⚡", avatarUrl("SasukeUchiha", "e2e8f0"), 0xFF2B2D42),
    AnimeAvatar("sakura", "Sakura Haruno", "Naruto", "Naruto", "🌸", avatarUrl("SakuraHaruno", "fce7f3"), 0xFFFF758F),
    AnimeAvatar("kakashi", "Kakashi Hatake", "Naruto", "Naruto", "⚡", avatarUrl("KakashiHatake", "f1f5f9"), 0xFF8D99AE),
    AnimeAvatar("itachi", "Itachi Uchiha", "Naruto", "Naruto", "👁️", avatarUrl("ItachiUchiha", "fee2e2"), 0xFF9D0208),
    AnimeAvatar("hinata", "Hinata Hyuga", "Naruto", "Naruto", "💜", avatarUrl("HinataHyuga", "f3e8ff"), 0xFF7209B7),
    AnimeAvatar("gaara", "Gaara", "Naruto", "Naruto", "⏳", avatarUrl("GaaraSand", "ffedd5"), 0xFFBA181B),
    AnimeAvatar("madara", "Madara Uchiha", "Naruto", "Naruto", "🌑", avatarUrl("MadaraUchiha", "e2e8f0"), 0xFF370617),
    AnimeAvatar("minato", "Minato Namikaze", "Naruto", "Naruto", "⚡", avatarUrl("MinatoNamikaze", "fef3c7"), 0xFFFFB703),
    AnimeAvatar("jiraiya", "Jiraiya", "Naruto", "Naruto", "🐸", avatarUrl("JiraiyaToad", "fee2e2"), 0xFF6A040F),

    // 🏴‍☠️ 2. ONE PIECE (11-20)
    AnimeAvatar("luffy", "Monkey D. Luffy", "One Piece", "One Piece", "👒", avatarUrl("MonkeyDLuffy", "fee2e2"), 0xFFE63946),
    AnimeAvatar("zoro", "Roronoa Zoro", "One Piece", "One Piece", "⚔️", avatarUrl("RoronoaZoro", "ccfbf1"), 0xFF2A9D8F),
    AnimeAvatar("nami", "Nami", "One Piece", "One Piece", "🍊", avatarUrl("NamiOrange", "ffedd5"), 0xFFF4A261),
    AnimeAvatar("sanji", "Sanji", "One Piece", "One Piece", "🍳", avatarUrl("SanjiChef", "fef9c3"), 0xFFE9C46A),
    AnimeAvatar("robin", "Nico Robin", "One Piece", "One Piece", "📖", avatarUrl("NicoRobin", "e0f2fe"), 0xFF457B9D),
    AnimeAvatar("chopper", "Tony Tony Chopper", "One Piece", "One Piece", "🌸", avatarUrl("TonyTonyChopper", "ffedd5"), 0xFFE07A5F),
    AnimeAvatar("law", "Trafalgar Law", "One Piece", "One Piece", "⚕️", avatarUrl("TrafalgarLaw", "e2e8f0"), 0xFF1D3557),
    AnimeAvatar("ace", "Portgas D. Ace", "One Piece", "One Piece", "🔥", avatarUrl("PortgasDAce", "ffedd5"), 0xFFE76F51),
    AnimeAvatar("shanks", "Shanks", "One Piece", "One Piece", "⚔️", avatarUrl("RedHairShanks", "fee2e2"), 0xFFBA181B),
    AnimeAvatar("hancock", "Boa Hancock", "One Piece", "One Piece", "🐍", avatarUrl("BoaHancock", "f3e8ff"), 0xFF9D4EDD),

    // 🐉 3. DRAGON BALL (21-30)
    AnimeAvatar("goku", "Goku", "Dragon Ball", "Dragon Ball", "🥋", avatarUrl("SonGoku", "fed7aa"), 0xFFF77F00),
    AnimeAvatar("vegeta", "Vegeta", "Dragon Ball", "Dragon Ball", "👑", avatarUrl("PrinceVegeta", "e0f2fe"), 0xFF003049),
    AnimeAvatar("gohan", "Gohan", "Dragon Ball", "Dragon Ball", "⚡", avatarUrl("SonGohan", "f3e8ff"), 0xFF6A040F),
    AnimeAvatar("piccolo", "Piccolo", "Dragon Ball", "Dragon Ball", "🛡️", avatarUrl("PiccoloNamek", "dcfce7"), 0xFF38B000),
    AnimeAvatar("trunks", "Trunks", "Dragon Ball", "Dragon Ball", "🗡️", avatarUrl("FutureTrunks", "ede9fe"), 0xFF7209B7),
    AnimeAvatar("frieza", "Frieza", "Dragon Ball", "Dragon Ball", "🟣", avatarUrl("LordFrieza", "f3e8ff"), 0xFF9D4EDD),
    AnimeAvatar("bulma", "Bulma", "Dragon Ball", "Dragon Ball", "🔬", avatarUrl("BulmaBriefs", "e0f2fe"), 0xFF4CC9F0),
    AnimeAvatar("android_18", "Android 18", "Dragon Ball", "Dragon Ball", "⚡", avatarUrl("AndroidEighteen", "e0f2fe"), 0xFF48CAE4),
    AnimeAvatar("broly", "Broly", "Dragon Ball", "Dragon Ball", "💥", avatarUrl("BrolySaiyan", "dcfce7"), 0xFF70E000),
    AnimeAvatar("beerus", "Beerus", "Dragon Ball", "Dragon Ball", "🪐", avatarUrl("LordBeerus", "ede9fe"), 0xFF5A189A),

    // ⚔️ 4. DEMON SLAYER (31-40)
    AnimeAvatar("tanjiro", "Tanjiro Kamado", "Demon Slayer", "Demon Slayer", "🌊", avatarUrl("TanjiroKamado", "d1fae5"), 0xFF2D6A4F),
    AnimeAvatar("nezuko", "Nezuko Kamado", "Demon Slayer", "Demon Slayer", "🎋", avatarUrl("NezukoKamado", "fce7f3"), 0xFFFF85A1),
    AnimeAvatar("zenitsu", "Zenitsu Agatsuma", "Demon Slayer", "Demon Slayer", "⚡", avatarUrl("ZenitsuAgatsuma", "fef3c7"), 0xFFFFB703),
    AnimeAvatar("inosuke", "Inosuke Hashibira", "Demon Slayer", "Demon Slayer", "🐗", avatarUrl("InosukeHashibira", "e0f2fe"), 0xFF219EBC),
    AnimeAvatar("giyu", "Giyu Tomioka", "Demon Slayer", "Demon Slayer", "💧", avatarUrl("GiyuTomioka", "e0f2fe"), 0xFF1D3557),
    AnimeAvatar("shinobu", "Shinobu Kocho", "Demon Slayer", "Demon Slayer", "🦋", avatarUrl("ShinobuKocho", "f3e8ff"), 0xFF9D4EDD),
    AnimeAvatar("rengoku", "Kyojuro Rengoku", "Demon Slayer", "Demon Slayer", "🔥", avatarUrl("KyojuroRengoku", "ffedd5"), 0xFFD00000),
    AnimeAvatar("tengen", "Tengen Uzui", "Demon Slayer", "Demon Slayer", "✨", avatarUrl("TengenUzui", "e0f2fe"), 0xFF48CAE4),
    AnimeAvatar("mitsuri", "Mitsuri Kanroji", "Demon Slayer", "Demon Slayer", "💖", avatarUrl("MitsuriKanroji", "fce7f3"), 0xFFFF70A6),
    AnimeAvatar("muzan", "Muzan Kibutsuji", "Demon Slayer", "Demon Slayer", "🩸", avatarUrl("MuzanKibutsuji", "fee2e2"), 0xFF2B2D42),

    // 👻 5. JUJUTSU KAISEN (41-50)
    AnimeAvatar("itadori", "Yuji Itadori", "Jujutsu Kaisen", "Jujutsu Kaisen", "👊", avatarUrl("YujiItadori", "fee2e2"), 0xFFE63946),
    AnimeAvatar("megumi", "Megumi Fushiguro", "Jujutsu Kaisen", "Jujutsu Kaisen", "🐺", avatarUrl("MegumiFushiguro", "e2e8f0"), 0xFF1D3557),
    AnimeAvatar("nobara", "Nobara Kugisaki", "Jujutsu Kaisen", "Jujutsu Kaisen", "🔨", avatarUrl("NobaraKugisaki", "fed7aa"), 0xFFF77F00),
    AnimeAvatar("gojo", "Satoru Gojo", "Jujutsu Kaisen", "Jujutsu Kaisen", "👁️", avatarUrl("SatoruGojo", "e0f2fe"), 0xFF48CAE4),
    AnimeAvatar("geto", "Suguru Geto", "Jujutsu Kaisen", "Jujutsu Kaisen", "⛩️", avatarUrl("SuguruGeto", "e2e8f0"), 0xFF283618),
    AnimeAvatar("sukuna", "Ryomen Sukuna", "Jujutsu Kaisen", "Jujutsu Kaisen", "👹", avatarUrl("RyomenSukuna", "fee2e2"), 0xFF9D0208),
    AnimeAvatar("maki", "Maki Zenin", "Jujutsu Kaisen", "Jujutsu Kaisen", "🗡️", avatarUrl("MakiZenin", "d1fae5"), 0xFF2D6A4F),
    AnimeAvatar("inumaki", "Toge Inumaki", "Jujutsu Kaisen", "Jujutsu Kaisen", "🍙", avatarUrl("TogeInumaki", "fef9c3"), 0xFFE9D8A6),
    AnimeAvatar("yuta", "Yuta Okkotsu", "Jujutsu Kaisen", "Jujutsu Kaisen", "💍", avatarUrl("YutaOkkotsu", "e2e8f0"), 0xFF457B9D),
    AnimeAvatar("toji", "Toji Fushiguro", "Jujutsu Kaisen", "Jujutsu Kaisen", "⚔️", avatarUrl("TojiFushiguro", "e2e8f0"), 0xFF343A40),

    // 🧱 6. ATTACK ON TITAN (51-60)
    AnimeAvatar("eren", "Eren Yeager", "Attack on Titan", "Attack on Titan", "🕊️", avatarUrl("ErenYeager", "e2e8f0"), 0xFF2B2D42),
    AnimeAvatar("mikasa", "Mikasa Ackerman", "Attack on Titan", "Attack on Titan", "🧣", avatarUrl("MikasaAckerman", "fee2e2"), 0xFFE63946),
    AnimeAvatar("armin", "Armin Arlert", "Attack on Titan", "Attack on Titan", "🐚", avatarUrl("ArminArlert", "fef9c3"), 0xFF457B9D),
    AnimeAvatar("levi", "Levi Ackerman", "Attack on Titan", "Attack on Titan", "⚔️", avatarUrl("LeviAckerman", "e2e8f0"), 0xFF1D3557),
    AnimeAvatar("erwin", "Erwin Smith", "Attack on Titan", "Attack on Titan", "👑", avatarUrl("ErwinSmith", "fef3c7"), 0xFF40916C),
    AnimeAvatar("hange", "Hange Zoe", "Attack on Titan", "Attack on Titan", "👓", avatarUrl("HangeZoe", "ffedd5"), 0xFFE07A5F),
    AnimeAvatar("reiner", "Reiner Braun", "Attack on Titan", "Attack on Titan", "🛡️", avatarUrl("ReinerBraun", "fef3c7"), 0xFFB08968),
    AnimeAvatar("annie", "Annie Leonhart", "Attack on Titan", "Attack on Titan", "🥋", avatarUrl("AnnieLeonhart", "f1f5f9"), 0xFF7D8597),
    AnimeAvatar("historia", "Historia Reiss", "Attack on Titan", "Attack on Titan", "👑", avatarUrl("HistoriaReiss", "fef9c3"), 0xFFFFD166),
    AnimeAvatar("jean", "Jean Kirstein", "Attack on Titan", "Attack on Titan", "🐎", avatarUrl("JeanKirstein", "e2e8f0"), 0xFF6C757D),

    // ⚡ 7. MY HERO ACADEMIA (61-70)
    AnimeAvatar("deku", "Izuku Midoriya", "My Hero Academia", "My Hero Academia", "🥦", avatarUrl("IzukuMidoriya", "d1fae5"), 0xFF38B000),
    AnimeAvatar("bakugo", "Katsuki Bakugo", "My Hero Academia", "My Hero Academia", "💥", avatarUrl("KatsukiBakugo", "ffedd5"), 0xFFFF9E00),
    AnimeAvatar("todoroki", "Shoto Todoroki", "My Hero Academia", "My Hero Academia", "❄️", avatarUrl("ShotoTodoroki", "e0f2fe"), 0xFF0077B6),
    AnimeAvatar("uraraka", "Ochaco Uraraka", "My Hero Academia", "My Hero Academia", "🌸", avatarUrl("OchacoUraraka", "fce7f3"), 0xFFFF99C8),
    AnimeAvatar("allmight", "All Might", "My Hero Academia", "My Hero Academia", "⭐", avatarUrl("AllMightSymbol", "fef3c7"), 0xFFFFD166),
    AnimeAvatar("shigaraki", "Shigaraki Tomura", "My Hero Academia", "My Hero Academia", "🖐️", avatarUrl("ShigarakiTomura", "e2e8f0"), 0xFF6C757D),
    AnimeAvatar("dabi", "Dabi", "My Hero Academia", "My Hero Academia", "🔥", avatarUrl("DabiFlames", "e0f2fe"), 0xFF0077B6),
    AnimeAvatar("toga", "Himiko Toga", "My Hero Academia", "My Hero Academia", "💉", avatarUrl("HimikoToga", "fce7f3"), 0xFFFF758F),
    AnimeAvatar("endeavor", "Endeavor", "My Hero Academia", "My Hero Academia", "🔥", avatarUrl("FlameEndeavor", "fee2e2"), 0xFFDC2F02),
    AnimeAvatar("kirishima", "Eijiro Kirishima", "My Hero Academia", "My Hero Academia", "🪨", avatarUrl("EijiroKirishima", "fee2e2"), 0xFFDC2F02),

    // 🎣 8. HUNTER × HUNTER (71-75)
    AnimeAvatar("gon", "Gon Freecss", "Hunter × Hunter", "Hunter × Hunter", "🎣", avatarUrl("GonFreecss", "d1fae5"), 0xFF38B000),
    AnimeAvatar("killua", "Killua Zoldyck", "Hunter × Hunter", "Hunter × Hunter", "⚡", avatarUrl("KilluaZoldyck", "e0f2fe"), 0xFF4CC9F0),
    AnimeAvatar("kurapika", "Kurapika", "Hunter × Hunter", "Hunter × Hunter", "⛓️", avatarUrl("KurapikaChain", "fef9c3"), 0xFFFFD166),
    AnimeAvatar("leorio", "Leorio Paradinight", "Hunter × Hunter", "Hunter × Hunter", "💼", avatarUrl("LeorioDoctor", "e2e8f0"), 0xFF1D3557),
    AnimeAvatar("hisoka", "Hisoka", "Hunter × Hunter", "Hunter × Hunter", "🃏", avatarUrl("HisokaMagician", "f3e8ff"), 0xFF9D4EDD),

    // 🍎 9. DEATH NOTE (76-80)
    AnimeAvatar("light", "Light Yagami", "Death Note", "Death Note", "🍎", avatarUrl("LightYagami", "fee2e2"), 0xFF370617),
    AnimeAvatar("l", "L", "Death Note", "Death Note", "🍰", avatarUrl("LawlietDetective", "e2e8f0"), 0xFF1D3557),
    AnimeAvatar("misa", "Misa Amane", "Death Note", "Death Note", "🎀", avatarUrl("MisaAmane", "fce7f3"), 0xFFFF758F),
    AnimeAvatar("ryuk", "Ryuk", "Death Note", "Death Note", "📓", avatarUrl("RyukShinigami", "e2e8f0"), 0xFF2B2D42),
    AnimeAvatar("near", "Near", "Death Note", "Death Note", "🎲", avatarUrl("NearNateRiver", "f1f5f9"), 0xFF8D99AE),

    // 💀 10. BLEACH (81-85)
    AnimeAvatar("ichigo", "Ichigo Kurosaki", "Bleach", "Bleach", "⚔️", avatarUrl("IchigoKurosaki", "fed7aa"), 0xFFF77F00),
    AnimeAvatar("rukia", "Rukia Kuchiki", "Bleach", "Bleach", "❄️", avatarUrl("RukiaKuchiki", "e0f2fe"), 0xFF457B9D),
    AnimeAvatar("byakuya", "Byakuya Kuchiki", "Bleach", "Bleach", "🌸", avatarUrl("ByakuyaKuchiki", "f3e8ff"), 0xFF9D4EDD),
    AnimeAvatar("urahara", "Kisuke Urahara", "Bleach", "Bleach", "👒", avatarUrl("KisukeUrahara", "d1fae5"), 0xFF2D6A4F),
    AnimeAvatar("kenpachi", "Kenpachi Zaraki", "Bleach", "Bleach", "⚡", avatarUrl("KenpachiZaraki", "fee2e2"), 0xFF9D0208),

    // 🌙 11. SAILOR MOON (86-90)
    AnimeAvatar("sailor_moon", "Usagi Tsukino", "Sailor Moon", "Sailor Moon", "🌙", avatarUrl("UsagiTsukino", "fef9c3"), 0xFFFFD166),
    AnimeAvatar("sailor_mars", "Sailor Mars", "Sailor Moon", "Sailor Moon", "🔥", avatarUrl("SailorMarsRei", "fee2e2"), 0xFFE63946),
    AnimeAvatar("sailor_mercury", "Sailor Mercury", "Sailor Moon", "Sailor Moon", "💧", avatarUrl("SailorMercuryAmi", "e0f2fe"), 0xFF0077B6),
    AnimeAvatar("sailor_jupiter", "Sailor Jupiter", "Sailor Moon", "Sailor Moon", "⚡", avatarUrl("SailorJupiterMakoto", "d1fae5"), 0xFF2D6A4F),
    AnimeAvatar("sailor_venus", "Sailor Venus", "Sailor Moon", "Sailor Moon", "⭐", avatarUrl("SailorVenusMinako", "fef3c7"), 0xFFF77F00),

    // 🦾 12. FULLMETAL ALCHEMIST (91-95)
    AnimeAvatar("edward", "Edward Elric", "Fullmetal Alchemist", "Fullmetal Alchemist", "🦾", avatarUrl("EdwardElric", "fee2e2"), 0xFFD00000),
    AnimeAvatar("alphonse", "Alphonse Elric", "Fullmetal Alchemist", "Fullmetal Alchemist", "🛡️", avatarUrl("AlphonseElricArmor", "e2e8f0"), 0xFF6C757D),
    AnimeAvatar("mustang", "Roy Mustang", "Fullmetal Alchemist", "Fullmetal Alchemist", "🔥", avatarUrl("RoyMustangFlame", "e0f2fe"), 0xFF1D3557),
    AnimeAvatar("winry", "Winry Rockbell", "Fullmetal Alchemist", "Fullmetal Alchemist", "🔧", avatarUrl("WinryRockbellAuto", "fef9c3"), 0xFFFFB703),
    AnimeAvatar("hawkeye", "Riza Hawkeye", "Fullmetal Alchemist", "Fullmetal Alchemist", "🎯", avatarUrl("RizaHawkeyeSniper", "d1fae5"), 0xFF40916C),

    // 🥜 13. SPY × FAMILY (96-98)
    AnimeAvatar("anya", "Anya Forger", "Spy × Family", "Spy × Family", "🥜", avatarUrl("AnyaForgerPeanut", "fce7f3"), 0xFFFF758F),
    AnimeAvatar("loid", "Loid Forger", "Spy × Family", "Spy × Family", "🎩", avatarUrl("LoidForgerTwilight", "ccfbf1"), 0xFF2A9D8F),
    AnimeAvatar("yor", "Yor Forger", "Spy × Family", "Spy × Family", "🌹", avatarUrl("YorForgerBriar", "fee2e2"), 0xFFBA181B),

    // ⚡ 14. POKÉMON (99-100)
    AnimeAvatar("ash", "Ash Ketchum", "Pokémon", "Pokémon", "🧢", avatarUrl("AshKetchumPallet", "e0f2fe"), 0xFF0077B6),
    AnimeAvatar("pikachu", "Pikachu", "Pokémon", "Pokémon", "⚡", avatarUrl("PikachuThunder", "fef9c3"), 0xFFFFD166),
  )

  init {
    require(avatars.size == 100) { "AnimeAvatarCatalog must contain exactly 100 characters. Current size: ${avatars.size}" }
  }

  fun findById(id: String?): AnimeAvatar? {
    if (id.isNullOrBlank()) return null
    return avatars.firstOrNull { it.id.equals(id, ignoreCase = true) }
  }

  fun findByName(name: String?): AnimeAvatar? {
    if (name.isNullOrBlank()) return null
    return avatars.firstOrNull { it.name.equals(name, ignoreCase = true) }
  }

  fun getAvatarForUser(user: User): AnimeAvatar {
    if (user.profilePfpId.isNotBlank()) {
      findById(user.profilePfpId)?.let { return it }
    }
    if (user.profilePfpName.isNotBlank()) {
      findByName(user.profilePfpName)?.let { return it }
    }
    avatars.firstOrNull { it.avatarUrl == user.avatarUrl }?.let { return it }
    return avatars.first()
  }

  fun search(query: String, seriesFilter: String = "All"): List<AnimeAvatar> {
    val q = query.trim().lowercase()
    return avatars.filter { avatar ->
      val matchesQuery = q.isEmpty() ||
        avatar.name.lowercase().contains(q) ||
        avatar.series.lowercase().contains(q)

      val matchesSeries = if (q.isNotEmpty()) {
        // When user types a search query, search across all series
        true
      } else {
        when (seriesFilter) {
          "All" -> true
          else -> avatar.series.equals(seriesFilter, ignoreCase = true)
        }
      }

      matchesQuery && matchesSeries
    }
  }
}
