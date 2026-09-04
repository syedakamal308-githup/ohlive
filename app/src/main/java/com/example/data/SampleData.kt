package com.example.data

import com.example.model.ChatMessage
import com.example.model.LoungeNotification
import com.example.model.Room
import com.example.model.User

object SampleData {

  // Hotlinked avatars from HTML
  const val AVATAR_ONLINE_1 =
    "https://lh3.googleusercontent.com/aida-public/AB6AXuB40GC2TUkrJDd18z0c9mVXUTgiKAO4ajHEjjfuy5GouBG1S-7uph-ZZO11gLYGC0AmIU3WL__6CnYCKvuczk5iKBEegUms6ebx-xwGwXBig3YxWI9B6L83nnefuXG5kgQvVV41euOR7HPSpV5Ig7dE9ngTfHuawF_Jjo7vVJPUee-uNqvMOQ_bAqCpeKdTYXiTmWAdw-VK8D7zW0z0mPuYiCU89_KFwScjZjF-VjsGg_s1G-ptXzkX"

  const val AVATAR_ONLINE_2 =
    "https://lh3.googleusercontent.com/aida-public/AB6AXuDMY1VdM281im4JzLnLmpxeKkY9uQ1Bj0SbNeGoS_dqA_BKgNVDI9x778IVh7ucBJlPEzsW9pAj7RRTXMglkZ5hSAL8zFuPqrpCw48imGxvWhp3fWCie5rcPtHUb323szpLgs_ce0pkKujSApcbbxwlWhvp7aaa7vzJLhSVRFa-xcuaAJRdfXpvvZw1sZwUNcbUZViZtDghOpYwgaaf7LpmUruUt_ux7UpR1n0dsXt8xVOMN46bjim_"

  const val AVATAR_ONLINE_3 =
    "https://lh3.googleusercontent.com/aida-public/AB6AXuD4FsFv4Ey2uW6Ds8bFcHCgUfVfP8hyxDvDBY3wRoHFHjItSK6osQKw0tkDXbhLXSXEUD9e4t7c0pSEBkx4JXKg9shkmJpbuAAajiWDqC7X5624SRxPxkJExtqr66s8W7cdv6e7WfTZxJB8q1lSBR8D1NHT-xfZGhogq7vUxpOliaOIRrsySnr3cu6NTUXIGtcJEu9-zPwesdbRpb0qPfP-oqw81F_qObKKBJGAUmPkG6cwckffy1au"

  const val AVATAR_ONLINE_4 =
    "https://lh3.googleusercontent.com/aida-public/AB6AXuDgcgpHUCTXqFjKOuZY5mFro8ClJWAHykAOEX2SmSRuRh7lti9PaiMLIjrPTlBP-X38KgZ4AHoUE6bcvpeEVY1arKeUniyaTxj7e2LN323SCKmpD3FCP7d2cyAFjAtMtjcWSbNqtUVrzclXwVPWrMxlVYqgBPpw4CrIT2xGmHsTpgAEKc5TU-C7exK4Rj8XoWe01fDMoNIlOIQ4lgbvOUpbw80n4J9EoQY5WU-bVlOVXapjhd431rZC"

  const val AVATAR_SARAH =
    "https://lh3.googleusercontent.com/aida-public/AB6AXuAZZIqrSkiB9yRdWvhv0SPvG3TOjfa3-32akd1MU9Z1_gI7oRV5lMu_Ir_btyqAEaO34DsPaYJGJ6lH4QhQb7F-20ZvAR9qB3NVVdMXQYhNjb1-GnadvtqFmMhN_9pU1eG9rWTxq7NwV5EzITPPdS37Ma3mN9mNxvOLbIWmE67EGNLDdS9MOuFTGS2fOUKdKsGQMw4w6mnjE4WSYbkctoYi0j_ra84jPdvGSmiFOgKULVVvp5Z4Qrrq"

  const val AVATAR_AHMED =
    "https://lh3.googleusercontent.com/aida-public/AB6AXuB43pEMgBVHHtew4eNWoLNUJVUzvpclIHGbNfZNPkvZGAI5fGrZJ_qwsPIr8Ucf7TAsKZL_eqjSXig3hzfDT3Km3IZlm07ZEyRrMX0oOJ9qanzZAbR1Cg9WtUpGrpitBFSgHzo9zxK-E75Q5QgdtzNtQS_8kBY_VsVN1kwIZmOxLSbxx5QZmuiBi3Q8AwalyojdhiTW3ScOX_vBXvGtXIfU2pd30IRKxT4jgm3ltjru08VRmjP-ZhQ_"

  const val AVATAR_MARIA =
    "https://lh3.googleusercontent.com/aida-public/AB6AXuCwLt38NzQFzkOgcjRw8zf-oK5NffDjaUup0notvyLyNeYP7Z5tW28I_BuSBr-1mVXEjPpKrXEQI22gIgrhw5wRJoiAAozBbMGnXgxsX1J05cCM5YeNM9lCPmQp20C9Cnojb8AYUKYPiRRefgDHoKJu2ifoXEQ-vA3a5q2QvjDFjL4h61ZQJrpdc2DCoM-tkNY-fahgO42JogOmxLcFtcXm2uk---m1FOVUDbzt9GrAjmsBPr-sjrgJ"

  // Online now users
  val onlineUsers = listOf(
    User(
      id = "user_1",
      name = "Elena",
      countryFlag = "🇫🇷",
      avatarUrl = AVATAR_ONLINE_1,
      status = "Online",
      isOnline = true,
      bio = "Visual designer & traveler based in Paris",
      location = "Paris, France",
    ),
    User(
      id = "user_2",
      name = "Kenji",
      countryFlag = "🇯🇵",
      avatarUrl = AVATAR_ONLINE_2,
      status = "Online",
      isOnline = true,
      bio = "Sound architect and ambient lo-fi producer",
      location = "Kyoto, Japan",
    ),
    User(
      id = "user_3",
      name = "Lucas",
      countryFlag = "🇧🇷",
      avatarUrl = AVATAR_ONLINE_3,
      status = "Online",
      isOnline = true,
      bio = "Tech enthusiast & coffee lover",
      location = "São Paulo, Brazil",
    ),
    User(
      id = "user_4",
      name = "Amina",
      countryFlag = "🇪🇬",
      avatarUrl = AVATAR_ONLINE_4,
      status = "Online",
      isOnline = true,
      bio = "Writer & language explorer",
      location = "Cairo, Egypt",
    ),
  )

  // Besties from the carousel
  val sarah = User(
    id = "bestie_sarah",
    name = "Sarah",
    countryFlag = "🇬🇧",
    avatarUrl = AVATAR_SARAH,
    status = "Active 2h ago",
    isOnline = false,
    isBestie = true,
    bio = "Architect, museum hopper, and matcha lover in London.",
    location = "London, United Kingdom",
  )

  val ahmed = User(
    id = "bestie_ahmed",
    name = "Ahmed",
    countryFlag = "🇵🇰",
    avatarUrl = AVATAR_AHMED,
    status = "Online",
    isOnline = true,
    isBestie = true,
    bio = "Software engineer building decentralized audio experiences.",
    location = "Lahore, Pakistan",
  )

  val maria = User(
    id = "bestie_maria",
    name = "Maria",
    countryFlag = "🇺🇸",
    avatarUrl = AVATAR_MARIA,
    status = "In a room",
    isOnline = true,
    isBestie = true,
    currentRoom = "Global Lounge",
    bio = "Podcast host & community builder in San Francisco.",
    location = "San Francisco, USA",
  )

  val besties = listOf(sarah, ahmed, maria)

  // Popular rooms from the HTML bento grid
  val globalLounge = Room(
    id = "room_global",
    title = "Global Lounge",
    iconType = "public",
    memberCount = 1204,
    description = "Chill conversations covering art, tech, and daily life across the globe.",
    tags = listOf("Casual", "English"),
    speakers = listOf(maria, ahmed),
  )

  val gamingZone = Room(
    id = "room_gaming",
    title = "Gaming Zone",
    iconType = "sports_esports",
    memberCount = 842,
    description = "LFG, strategy discussions, and casual co-op sessions.",
    tags = listOf("Gaming", "Co-op"),
    speakers = listOf(ahmed),
  )

  val coffeeAndCode = Room(
    id = "room_tech",
    title = "Coffee & Code",
    iconType = "code",
    memberCount = 530,
    description = "Sharing project builds, debugging coffee talk, and tech stacks.",
    tags = listOf("Tech", "Design"),
    speakers = listOf(sarah, ahmed),
  )

  val acousticVibes = Room(
    id = "room_music",
    title = "Acoustic Vibes",
    iconType = "music_note",
    memberCount = 689,
    description = "Late-night listening session & indie tunes from around the world.",
    tags = listOf("Music", "Live"),
    speakers = listOf(maria),
  )

  val rooms = listOf(globalLounge, gamingZone, coffeeAndCode, acousticVibes)

  // Initial chat threads with besties
  val initialChats: Map<String, List<ChatMessage>> = mapOf(
    sarah.id to listOf(
      ChatMessage("1", sarah.id, "Sarah", "Hey there! Did you catch that live lounge session yesterday?", "2:15 PM"),
      ChatMessage("2", "me", "You", "Yes! Loved the acoustic breakdown Kenji played.", "2:18 PM", isFromMe = true),
      ChatMessage("3", sarah.id, "Sarah", "Right? We should host our own room this weekend!", "2:20 PM"),
    ),
    ahmed.id to listOf(
      ChatMessage("10", ahmed.id, "Ahmed", "Are you joining the Gaming Zone later?", "4:30 PM"),
      ChatMessage("11", "me", "You", "Definitely, around 8 PM after dinner.", "4:42 PM", isFromMe = true),
      ChatMessage("12", ahmed.id, "Ahmed", "Awesome, see you on stage! 🔥", "4:45 PM"),
    ),
    maria.id to listOf(
      ChatMessage("20", maria.id, "Maria", "Global Lounge is popping right now, jump in!", "5:01 PM"),
      ChatMessage("21", "me", "You", "On my way! 🎙️", "5:02 PM", isFromMe = true),
    ),
  )

  // Notifications
  val initialNotifications = listOf(
    LoungeNotification(
      id = "n1",
      title = "Ahmed went live",
      message = "Ahmed started speaking in Gaming Zone",
      timeAgo = "10m ago",
      isUnread = true,
      userAvatar = AVATAR_AHMED,
    ),
    LoungeNotification(
      id = "n2",
      title = "Maria invited you",
      message = "Invited you to co-host Global Lounge",
      timeAgo = "45m ago",
      isUnread = true,
      userAvatar = AVATAR_MARIA,
    ),
    LoungeNotification(
      id = "n3",
      title = "New Bestie Activity",
      message = "Sarah added 2 new recordings to her profile",
      timeAgo = "2h ago",
      isUnread = false,
      userAvatar = AVATAR_SARAH,
    ),
  )
}
