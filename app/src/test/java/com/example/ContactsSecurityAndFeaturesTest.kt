package com.example

import com.example.data.AddContactResult
import com.example.data.AnimeAvatarCatalog
import com.example.data.RealBackendRepository
import com.example.model.GameType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ContactsSecurityAndFeaturesTest {

  @Before
  fun setUp() = runTest {
    RealBackendRepository.resetToDefaultState()

    // Register test fixtures explicitly in the test harness
    RealBackendRepository.completeRegistration(
      uid = "test_user_ali",
      name = "Ali Khan",
      rawPhone = "+92 300 1234567",
      username = "@ali_test",
      avatar = AnimeAvatarCatalog.avatars[0],
    )
    RealBackendRepository.completeRegistration(
      uid = "test_user_sara",
      name = "Sara Ahmed",
      rawPhone = "+92 321 9876543",
      username = "@sara_test",
      avatar = AnimeAvatarCatalog.avatars[1],
    )
    RealBackendRepository.completeRegistration(
      uid = "test_user_zain",
      name = "Zain Malik",
      rawPhone = "+92 333 5551234",
      username = "@zain_test",
      avatar = AnimeAvatarCatalog.avatars[2],
    )

    // Ali and Sara save each other (mutual contact)
    RealBackendRepository.addContactByPhone("test_user_ali", "+92 321 9876543")
    RealBackendRepository.addContactByPhone("test_user_sara", "+92 300 1234567")
  }

  @Test
  fun testAnimeAvatarCatalogContains100Avatars() {
    val avatars = AnimeAvatarCatalog.avatars
    assertEquals(100, avatars.size)
    avatars.forEach { avatar ->
      assertTrue("Avatar id should not be empty", avatar.id.isNotBlank())
      assertTrue("Avatar name should not be empty", avatar.name.isNotBlank())
      assertTrue("Avatar series should not be empty", avatar.series.isNotBlank())
      assertTrue("Avatar category should not be empty", avatar.category.isNotBlank())
      assertTrue("Avatar url should not be empty", avatar.avatarUrl.isNotBlank())
    }

    val luffyResults = AnimeAvatarCatalog.avatars.filter { it.name.contains("Luffy", ignoreCase = true) }
    assertTrue(luffyResults.isNotEmpty())

    val onePieceSeries = AnimeAvatarCatalog.avatars.filter { it.series == "One Piece" }
    assertEquals(10, onePieceSeries.size)
  }

  @Test
  fun testPhoneNumberNormalization() {
    val raw1 = "+92 (300) 123-4567"
    val raw2 = "+92 300 1234567"
    val raw3 = "+923001234567"
    assertEquals("+923001234567", RealBackendRepository.normalizePhone(raw1))
    assertEquals("+923001234567", RealBackendRepository.normalizePhone(raw2))
    assertEquals("+923001234567", RealBackendRepository.normalizePhone(raw3))
  }

  @Test
  fun testMutualContactsChatGatekeeper() {
    // Ali and Sara have mutual contact saved
    val isAliSaraAuthorized = RealBackendRepository.isChatAuthorized("test_user_ali", "test_user_sara")
    assertTrue("Ali and Sara should be authorized because they have mutual contact", isAliSaraAuthorized)

    // Ali and Zain: Zain has not been saved by Ali and Zain hasn't saved Ali
    val isAliZainAuthorized = RealBackendRepository.isChatAuthorized("test_user_ali", "test_user_zain")
    assertFalse("Ali and Zain should NOT be authorized for chat yet (Awaiting Mutual)", isAliZainAuthorized)
  }

  @Test
  fun testAddContactByPhoneFlow() {
    // Adding own phone number should return SelfPhone
    val selfResult = RealBackendRepository.addContactByPhone("test_user_ali", "+92 300 1234567")
    assertEquals(AddContactResult.SelfPhone, selfResult)

    // Adding an unregistered phone number should return NotRegistered
    val unregResult = RealBackendRepository.addContactByPhone("test_user_ali", "+1 999 0001122")
    assertEquals(AddContactResult.NotRegistered, unregResult)

    // Step 1: Zain (+92 333 5551234) saves Ali (+92 300 1234567).
    val step1Result = RealBackendRepository.addContactByPhone("test_user_zain", "+92 300 1234567")
    assertTrue(
      "Zain adding Ali should return SavedNotMutualYet",
      step1Result is AddContactResult.SavedNotMutualYet,
    )
    assertFalse(RealBackendRepository.isChatAuthorized("test_user_ali", "test_user_zain"))

    // Step 2: Now Ali saves Zain (+92 333 5551234).
    val step2Result = RealBackendRepository.addContactByPhone("test_user_ali", "+92 333 5551234")
    assertTrue(
      "Ali adding Zain back should unlock mutual contact",
      step2Result is AddContactResult.MutualUnlocked,
    )

    val isAuthorizedNow = RealBackendRepository.isChatAuthorized("test_user_ali", "test_user_zain")
    assertTrue("Ali and Zain must now be authorized for chat", isAuthorizedNow)
  }

  @Test
  fun testVoiceCallRequiresMutualContact() {
    val (session, errorMsg) = RealBackendRepository.startVoiceCall("test_user_sara", "test_user_zain")
    assertNull("Voice call session must be null when non-mutual", session)
    assertTrue("Error message must indicate mutual contacts requirement", errorMsg.contains("mutual contacts"))

    // Mutual contacts can start voice call
    val (callSession, callMsg) = RealBackendRepository.startVoiceCall("test_user_ali", "test_user_sara")
    assertNotNull("Voice call session should be created for mutual contacts", callSession)
    assertTrue(callMsg.contains("Calling Sara"))

    // End the call
    RealBackendRepository.endVoiceCall(callSession!!.callId)
  }

  @Test
  fun testTemporaryGameRoomCreationAndCodeValidation() {
    val room = RealBackendRepository.createGameRoom("test_user_ali", GameType.CHESS)
    assertNotNull(room)
    assertEquals(6, room.roomCode.length)
    assertTrue("Room code must be all numeric digits", room.roomCode.all { it.isDigit() })
    assertTrue("Room expires in the future", room.expiresAtMillis > System.currentTimeMillis())

    // Sara is a mutual contact of Ali, so she can join with the 6-digit code
    val (joinedRoom, joinMsg) = RealBackendRepository.joinGameRoom("test_user_sara", room.roomCode)
    assertNotNull("Sara should join Ali's room", joinedRoom)
    assertTrue(joinMsg.contains("Joined lobby"))

    // Clean up
    RealBackendRepository.leaveGameRoom(room.roomId, "test_user_ali")
  }
}
