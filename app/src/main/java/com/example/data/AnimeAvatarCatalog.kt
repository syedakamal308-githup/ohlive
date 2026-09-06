package com.example.data

import com.example.model.AnimeAvatar

/**
 * Authoritative Catalog of 100 Anime Character Profile Pictures
 * Organized by 10 anime series per Anime Profile Picture PRD:
 * 1. One Piece (1-10)
 * 2. Naruto (11-20)
 * 3. Demon Slayer (21-30)
 * 4. My Hero Academia (31-40)
 * 5. Jujutsu Kaisen (41-50)
 * 6. Dragon Ball (51-60)
 * 7. Haikyuu!! (61-70)
 * 8. Attack on Titan (71-80)
 * 9. Bleach (81-90)
 * 10. Other Famous Anime (91-100)
 */
object AnimeAvatarCatalog {

  val seriesList = listOf(
    "⭐ Popular",
    "🔥 Trending",
    "One Piece",
    "Naruto",
    "Demon Slayer",
    "Jujutsu Kaisen",
    "My Hero Academia",
    "Dragon Ball",
    "Haikyuu!!",
    "Attack on Titan",
    "Bleach",
    "Other Anime",
  )

  val avatars: List<AnimeAvatar> = listOf(
    // 🏴‍☠️ One Piece (1-10)
    AnimeAvatar("op_01", "Monkey D. Luffy", "One Piece", "Popular", "👒", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFFE63946),
    AnimeAvatar("op_02", "Roronoa Zoro", "One Piece", "Popular", "⚔️", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFF2A9D8F),
    AnimeAvatar("op_03", "Nami", "One Piece", "Trending", "🍊", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFFF4A261),
    AnimeAvatar("op_04", "Sanji", "One Piece", "One Piece", "🍳", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFFE9C46A),
    AnimeAvatar("op_05", "Nico Robin", "One Piece", "One Piece", "📖", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&auto=format&fit=crop&q=80", 0xFF457B9D),
    AnimeAvatar("op_06", "Tony Tony Chopper", "One Piece", "One Piece", "🌸", "https://images.unsplash.com/photo-1563089145-599997674d42?w=400&auto=format&fit=crop&q=80", 0xFFE07A5F),
    AnimeAvatar("op_07", "Usopp", "One Piece", "One Piece", "🎯", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFFD4A373),
    AnimeAvatar("op_08", "Trafalgar Law", "One Piece", "Trending", "⚕️", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF1D3557),
    AnimeAvatar("op_09", "Portgas D. Ace", "One Piece", "Popular", "🔥", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFFE76F51),
    AnimeAvatar("op_10", "Boa Hancock", "One Piece", "One Piece", "🐍", "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400&auto=format&fit=crop&q=80", 0xFF9D4EDD),

    // 🍥 Naruto (11-20)
    AnimeAvatar("nar_11", "Naruto Uzumaki", "Naruto", "Popular", "🍥", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFFF77F00),
    AnimeAvatar("nar_12", "Sasuke Uchiha", "Naruto", "Popular", "⚡", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFF2B2D42),
    AnimeAvatar("nar_13", "Sakura Haruno", "Naruto", "Naruto", "🌸", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&auto=format&fit=crop&q=80", 0xFFFF758F),
    AnimeAvatar("nar_14", "Kakashi Hatake", "Naruto", "Popular", "⚡", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF8D99AE),
    AnimeAvatar("nar_15", "Itachi Uchiha", "Naruto", "Trending", "👁️", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFF9D0208),
    AnimeAvatar("nar_16", "Hinata Hyuga", "Naruto", "Naruto", "💜", "https://images.unsplash.com/photo-1563089145-599997674d42?w=400&auto=format&fit=crop&q=80", 0xFF7209B7),
    AnimeAvatar("nar_17", "Gaara", "Naruto", "Naruto", "⏳", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFFBA181B),
    AnimeAvatar("nar_18", "Shikamaru Nara", "Naruto", "Naruto", "☁️", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFF40916C),
    AnimeAvatar("nar_19", "Jiraiya", "Naruto", "Naruto", "🐸", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFF6A040F),
    AnimeAvatar("nar_20", "Madara Uchiha", "Naruto", "Trending", "🌑", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFF370617),

    // ⚔️ Demon Slayer (21-30)
    AnimeAvatar("ds_21", "Tanjiro Kamado", "Demon Slayer", "Popular", "🌊", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFF2D6A4F),
    AnimeAvatar("ds_22", "Nezuko Kamado", "Demon Slayer", "Popular", "🎋", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&auto=format&fit=crop&q=80", 0xFFFF85A1),
    AnimeAvatar("ds_23", "Zenitsu Agatsuma", "Demon Slayer", "Trending", "⚡", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFFFFB703),
    AnimeAvatar("ds_24", "Inosuke Hashibira", "Demon Slayer", "Demon Slayer", "🐗", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFF219EBC),
    AnimeAvatar("ds_25", "Giyu Tomioka", "Demon Slayer", "Popular", "💧", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF1D3557),
    AnimeAvatar("ds_26", "Shinobu Kocho", "Demon Slayer", "Demon Slayer", "🦋", "https://images.unsplash.com/photo-1563089145-599997674d42?w=400&auto=format&fit=crop&q=80", 0xFF9D4EDD),
    AnimeAvatar("ds_27", "Kyojuro Rengoku", "Demon Slayer", "Popular", "🔥", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFFD00000),
    AnimeAvatar("ds_28", "Tengen Uzui", "Demon Slayer", "Trending", "✨", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFF48CAE4),
    AnimeAvatar("ds_29", "Mitsuri Kanroji", "Demon Slayer", "Demon Slayer", "💖", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFFFF70A6),
    AnimeAvatar("ds_30", "Muichiro Tokito", "Demon Slayer", "Demon Slayer", "🌫️", "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400&auto=format&fit=crop&q=80", 0xFF52B788),

    // ⚡ My Hero Academia (31-40)
    AnimeAvatar("mha_31", "Izuku Midoriya", "My Hero Academia", "Popular", "🥦", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFF38B000),
    AnimeAvatar("mha_32", "Katsuki Bakugo", "My Hero Academia", "Popular", "💥", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFFFF9E00),
    AnimeAvatar("mha_33", "Shoto Todoroki", "My Hero Academia", "Popular", "❄️", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF0077B6),
    AnimeAvatar("mha_34", "Ochaco Uraraka", "My Hero Academia", "My Hero Academia", "🌸", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&auto=format&fit=crop&q=80", 0xFFFF99C8),
    AnimeAvatar("mha_35", "All Might", "My Hero Academia", "Popular", "⭐", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFFFFD166),
    AnimeAvatar("mha_36", "Eijiro Kirishima", "My Hero Academia", "My Hero Academia", "🪨", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFFDC2F02),
    AnimeAvatar("mha_37", "Tsuyu Asui", "My Hero Academia", "My Hero Academia", "🐸", "https://images.unsplash.com/photo-1563089145-599997674d42?w=400&auto=format&fit=crop&q=80", 0xFF70E000),
    AnimeAvatar("mha_38", "Momo Yaoyorozu", "My Hero Academia", "My Hero Academia", "📚", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFF9381FF),
    AnimeAvatar("mha_39", "Shota Aizawa", "My Hero Academia", "Trending", "🧣", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF343A40),
    AnimeAvatar("mha_40", "Tomura Shigaraki", "My Hero Academia", "My Hero Academia", "🖐️", "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400&auto=format&fit=crop&q=80", 0xFF6C757D),

    // 👻 Jujutsu Kaisen (41-50)
    AnimeAvatar("jjk_41", "Yuji Itadori", "Jujutsu Kaisen", "Popular", "👊", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFFE63946),
    AnimeAvatar("jjk_42", "Megumi Fushiguro", "Jujutsu Kaisen", "Popular", "🐺", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFF1D3557),
    AnimeAvatar("jjk_43", "Nobara Kugisaki", "Jujutsu Kaisen", "Jujutsu Kaisen", "🔨", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFFF77F00),
    AnimeAvatar("jjk_44", "Satoru Gojo", "Jujutsu Kaisen", "Popular", "👁️", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF48CAE4),
    AnimeAvatar("jjk_45", "Sukuna", "Jujutsu Kaisen", "Trending", "👹", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFF9D0208),
    AnimeAvatar("jjk_46", "Yuta Okkotsu", "Jujutsu Kaisen", "Trending", "💍", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFF457B9D),
    AnimeAvatar("jjk_47", "Maki Zenin", "Jujutsu Kaisen", "Jujutsu Kaisen", "🗡️", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&auto=format&fit=crop&q=80", 0xFF2D6A4F),
    AnimeAvatar("jjk_48", "Toge Inumaki", "Jujutsu Kaisen", "Jujutsu Kaisen", "🍙", "https://images.unsplash.com/photo-1563089145-599997674d42?w=400&auto=format&fit=crop&q=80", 0xFFE9D8A6),
    AnimeAvatar("jjk_49", "Kento Nanami", "Jujutsu Kaisen", "Trending", "👔", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF0A9396),
    AnimeAvatar("jjk_50", "Suguru Geto", "Jujutsu Kaisen", "Jujutsu Kaisen", "⛩️", "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400&auto=format&fit=crop&q=80", 0xFF283618),

    // 🐉 Dragon Ball (51-60)
    AnimeAvatar("db_51", "Goku", "Dragon Ball", "Popular", "🥋", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFFF77F00),
    AnimeAvatar("db_52", "Vegeta", "Dragon Ball", "Popular", "👑", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFF003049),
    AnimeAvatar("db_53", "Gohan", "Dragon Ball", "Dragon Ball", "⚡", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFF6A040F),
    AnimeAvatar("db_54", "Piccolo", "Dragon Ball", "Dragon Ball", "🛡️", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFF38B000),
    AnimeAvatar("db_55", "Trunks", "Dragon Ball", "Trending", "🗡️", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF7209B7),
    AnimeAvatar("db_56", "Bulma", "Dragon Ball", "Dragon Ball", "🔬", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&auto=format&fit=crop&q=80", 0xFF4CC9F0),
    AnimeAvatar("db_57", "Krillin", "Dragon Ball", "Dragon Ball", "✨", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFFFFB703),
    AnimeAvatar("db_58", "Frieza", "Dragon Ball", "Trending", "🟣", "https://images.unsplash.com/photo-1563089145-599997674d42?w=400&auto=format&fit=crop&q=80", 0xFF9D4EDD),
    AnimeAvatar("db_59", "Broly", "Dragon Ball", "Trending", "💥", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFF70E000),
    AnimeAvatar("db_60", "Android 18", "Dragon Ball", "Dragon Ball", "⚡", "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400&auto=format&fit=crop&q=80", 0xFF48CAE4),

    // 🏀 Haikyuu!! (61-70)
    AnimeAvatar("hq_61", "Shoyo Hinata", "Haikyuu!!", "Popular", "🏐", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFFF77F00),
    AnimeAvatar("hq_62", "Tobio Kageyama", "Haikyuu!!", "Popular", "👑", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFF1D3557),
    AnimeAvatar("hq_63", "Kei Tsukishima", "Haikyuu!!", "Haikyuu!!", "🌙", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFFE9C46A),
    AnimeAvatar("hq_64", "Tetsuro Kuroo", "Haikyuu!!", "Trending", "🐈‍⬛", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFFE63946),
    AnimeAvatar("hq_65", "Kenma Kozume", "Haikyuu!!", "Trending", "🎮", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFFF4A261),
    AnimeAvatar("hq_66", "Toru Oikawa", "Haikyuu!!", "Popular", "✨", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFF2A9D8F),
    AnimeAvatar("hq_67", "Hajime Iwaizumi", "Haikyuu!!", "Haikyuu!!", "💥", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFF457B9D),
    AnimeAvatar("hq_68", "Kotaro Bokuto", "Haikyuu!!", "Trending", "🦉", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFFE07A5F),
    AnimeAvatar("hq_69", "Wakatoshi Ushijima", "Haikyuu!!", "Haikyuu!!", "🦅", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF283618),
    AnimeAvatar("hq_70", "Koshi Sugawara", "Haikyuu!!", "Haikyuu!!", "🕊️", "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400&auto=format&fit=crop&q=80", 0xFF8D99AE),

    // 🧱 Attack on Titan (71-80)
    AnimeAvatar("aot_71", "Eren Yeager", "Attack on Titan", "Popular", "🕊️", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFF2B2D42),
    AnimeAvatar("aot_72", "Mikasa Ackerman", "Attack on Titan", "Popular", "🧣", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&auto=format&fit=crop&q=80", 0xFFE63946),
    AnimeAvatar("aot_73", "Armin Arlert", "Attack on Titan", "Attack on Titan", "🐚", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFF457B9D),
    AnimeAvatar("aot_74", "Levi Ackerman", "Attack on Titan", "Popular", "⚔️", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF1D3557),
    AnimeAvatar("aot_75", "Erwin Smith", "Attack on Titan", "Attack on Titan", "👑", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFF40916C),
    AnimeAvatar("aot_76", "Hange Zoe", "Attack on Titan", "Trending", "👓", "https://images.unsplash.com/photo-1563089145-599997674d42?w=400&auto=format&fit=crop&q=80", 0xFFE07A5F),
    AnimeAvatar("aot_77", "Jean Kirstein", "Attack on Titan", "Attack on Titan", "🐎", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFF6C757D),
    AnimeAvatar("aot_78", "Reiner Braun", "Attack on Titan", "Attack on Titan", "🛡️", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFFB08968),
    AnimeAvatar("aot_79", "Annie Leonhart", "Attack on Titan", "Attack on Titan", "🥋", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&auto=format&fit=crop&q=80", 0xFF7D8597),
    AnimeAvatar("aot_80", "Historia Reiss", "Attack on Titan", "Attack on Titan", "👑", "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400&auto=format&fit=crop&q=80", 0xFFFFD166),

    // 💀 Bleach (81-90)
    AnimeAvatar("bl_81", "Ichigo Kurosaki", "Bleach", "Popular", "⚔️", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFFF77F00),
    AnimeAvatar("bl_82", "Rukia Kuchiki", "Bleach", "Popular", "❄️", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&auto=format&fit=crop&q=80", 0xFF457B9D),
    AnimeAvatar("bl_83", "Orihime Inoue", "Bleach", "Bleach", "🌸", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFFFF99C8),
    AnimeAvatar("bl_84", "Uryu Ishida", "Bleach", "Bleach", "🏹", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF1D3557),
    AnimeAvatar("bl_85", "Byakuya Kuchiki", "Bleach", "Trending", "🌸", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFF9D4EDD),
    AnimeAvatar("bl_86", "Kenpachi Zaraki", "Bleach", "Trending", "⚡", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFF9D0208),
    AnimeAvatar("bl_87", "Kisuke Urahara", "Bleach", "Popular", "👒", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFF2D6A4F),
    AnimeAvatar("bl_88", "Toshiro Hitsugaya", "Bleach", "Popular", "🐉", "https://images.unsplash.com/photo-1563089145-599997674d42?w=400&auto=format&fit=crop&q=80", 0xFF48CAE4),
    AnimeAvatar("bl_89", "Sosuke Aizen", "Bleach", "Trending", "👓", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF3D5A80),
    AnimeAvatar("bl_90", "Yoruichi Shihouin", "Bleach", "Trending", "🐈‍⬛", "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400&auto=format&fit=crop&q=80", 0xFF7209B7),

    // ⚔️ Other Famous Anime (91-100)
    AnimeAvatar("oth_91", "Edward Elric", "Other Anime", "Popular", "🦾", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFFD00000),
    AnimeAvatar("oth_92", "Alphonse Elric", "Other Anime", "Other Anime", "🛡️", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFF6C757D),
    AnimeAvatar("oth_93", "Light Yagami", "Other Anime", "Popular", "🍎", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF370617),
    AnimeAvatar("oth_94", "L", "Other Anime", "Popular", "🍰", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=400&auto=format&fit=crop&q=80", 0xFF1D3557),
    AnimeAvatar("oth_95", "Lelouch Lamperouge", "Other Anime", "Trending", "👁️", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=400&auto=format&fit=crop&q=80", 0xFF5A189A),
    AnimeAvatar("oth_96", "Gon Freecss", "Other Anime", "Popular", "🎣", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=400&auto=format&fit=crop&q=80", 0xFF38B000),
    AnimeAvatar("oth_97", "Killua Zoldyck", "Other Anime", "Popular", "⚡", "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400&auto=format&fit=crop&q=80", 0xFF4CC9F0),
    AnimeAvatar("oth_98", "Saitama", "Other Anime", "Popular", "🥊", "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=400&auto=format&fit=crop&q=80", 0xFFFFB703),
    AnimeAvatar("oth_99", "Rimuru Tempest", "Other Anime", "Trending", "💧", "https://images.unsplash.com/photo-1563089145-599997674d42?w=400&auto=format&fit=crop&q=80", 0xFF48CAE4),
    AnimeAvatar("oth_100", "Anya Forger", "Other Anime", "Popular", "🥜", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", 0xFFFF758F),
  )

  fun search(query: String, selectedCategory: String = "⭐ Popular"): List<AnimeAvatar> {
    val q = query.trim().lowercase()
    return avatars.filter { avatar ->
      val matchesQuery = q.isEmpty() ||
        avatar.name.lowercase().contains(q) ||
        avatar.series.lowercase().contains(q)

      val matchesCategory = if (q.isNotEmpty()) {
        true // When searching by name or series, match across all characters
      } else {
        when (selectedCategory) {
          "⭐ Popular" -> avatar.category == "Popular" || avatar.category == "Trending"
          "🔥 Trending" -> avatar.category == "Trending"
          "All" -> true
          else -> avatar.series.equals(selectedCategory, ignoreCase = true)
        }
      }

      matchesQuery && matchesCategory
    }
  }
}
