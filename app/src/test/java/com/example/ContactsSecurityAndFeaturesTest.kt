package com.example

import com.example.data.AddContactResult
import com.example.data.AnimeAvatarCatalog
import com.example.data.RealBackendRepository
import com.example.model.GameType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ContactsSecurityAndFeaturesTest {

  @Before
  fun setUp() {
    RealBackendRepository.resetToDefaultState()
  }

  @Test
  fun testAnimeAvatarCatalogContains100Avatars() {
    val avatars = AnimeAvatarCatalog.avatars
    assertEquals(100, avatars.size)
    // Verify each avatar has id, name, series, category, and avatarUrl
    avatars.forEach { avatar ->
      assertTrue("Avatar id should not be empty", avatar.id.isNotBlank())
      assertTrue("Avatar name should not be empty", avatar.name.isNotBlank())
      assertTrue("Avatar series should not be empty", avatar.series.isNotBlank())
      assertTrue("Avatar category should not be empty", avatar.category.isNotBlank())
      assertTrue("Avatar url should not be empty", avatar.avatarUrl.isNotBlank())
    }

    // Verify search and category filtering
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
    // In RealBackendRepository default test data:
    // Ali and Sara have mutual contact saved
    val isAliSaraAuthorized = RealBackendRepository.isChatAuthorized("user_ali", "user_sara")
    assertTrue("Ali and Sara should be authorized because they have mutual contact", isAliSaraAuthorized)

    // Ali and Zain: Ali has Zain's contact saved (+923331112233), but Zain has not saved Ali's contact (+923001234567)
    val isAliZainAuthorized = RealBackendRepository.isChatAuthorized("user_ali", "user_zain")
    assertFalse("Ali and Zain should NOT be authorized for chat yet (Awaiting Mutual)", isAliZainAuthorized)
  }

  @Test
  fun testAddContactByPhoneFlow() {
    // Adding own phone number should return SelfPhone
    val selfResult = RealBackendRepository.addContactByPhone("user_ali", "+92 300 1234567")
    assertEquals(AddContactResult.SelfPhone, selfResult)

    // Adding an unregistered phone number should return NotRegistered
    val unregResult = RealBackendRepository.addContactByPhone("user_ali", "+1 999 0001122")
    assertEquals(AddContactResult.NotRegistered, unregResult)

    // Step 1: Zain (+92 333 5551234) saves Ali (+92 300 1234567).
    // Because Ali hasn't saved Zain yet, this returns SavedNotMutualYet ("This person isn't available for chat yet")
    val step1Result = RealBackendRepository.addContactByPhone("user_zain", "+92 300 1234567")
    assertTrue(
      "Zain adding Ali should return SavedNotMutualYet",
      step1Result is AddContactResult.SavedNotMutualYet,
    )
    // Chat is STILL not authorized
    assertFalse(RealBackendRepository.isChatAuthorized("user_ali", "user_zain"))

    // Step 2: Now Ali saves Zain (+92 333 5551234).
    // Because both now have each other saved, this unlocks mutual contact!
    val step2Result = RealBackendRepository.addContactByPhone("user_ali", "+92 333 5551234")
    assertTrue(
      "Ali adding Zain back should unlock mutual contact",
      step2Result is AddContactResult.MutualUnlocked,
    )

    // Now chat between Ali and Zain is authorized
    val isAuthorizedNow = RealBackendRepository.isChatAuthorized("user_ali", "user_zain")
    assertTrue("Ali and Zain must now be authorized for chat", isAuthorizedNow)
  }

  @Test
  fun testVoiceCallRequiresMutualContact() {
    // Attempting to start call between non-mutual contacts should fail
    // Create non-mutual situation with unlinked user
    val (session, errorMsg) = RealBackendRepository.startVoiceCall("user_sara", "user_zain")
    assertNull("Voice call session must be null when non-mutual", session)
    assertTrue("Error message must indicate mutual contacts requirement", errorMsg.contains("mutual contacts"))

    // Mutual contacts can start voice call
    val (callSession, callMsg) = RealBackendRepository.startVoiceCall("user_ali", "user_sara")
    assertNotNull("Voice call session should be created for mutual contacts", callSession)
    assertTrue(callMsg.contains("Calling Sara"))

    // End the call
    RealBackendRepository.endVoiceCall(callSession!!.callId)
  }

  @Test
  fun testTemporaryGameRoomCreationAndCodeValidation() {
    val room = RealBackendRepository.createGameRoom("user_ali", GameType.CHESS)
    assertNotNull(room)
    assertEquals(6, room.roomCode.length)
    assertTrue("Room code must be all numeric digits", room.roomCode.all { it.isDigit() })
    assertTrue("Room expires in the future", room.expiresAtMillis > System.currentTimeMillis())

    // Sara is a mutual contact of Ali, so she can join with the 6-digit code
    val (joinedRoom, joinMsg) = RealBackendRepository.joinGameRoom("user_sara", room.roomCode)
    assertNotNull("Sara should join Ali's room", joinedRoom)
    assertTrue(joinMsg.contains("Joined lobby"))

    // Clean up
    RealBackendRepository.leaveGameRoom(room.roomId, "user_ali")
  }
}
