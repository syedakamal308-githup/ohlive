package com.example

import com.example.data.AnimeAvatarCatalog
import com.example.data.RealBackendRepository
import com.example.model.AccountState
import com.example.model.CompleteRegistrationResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StrictAuthenticationGateTest {

  @Before
  fun setUp() {
    RealBackendRepository.resetToDefaultState()
  }

  @Test
  fun testUnregisteredPhoneCannotLogin_ReturnsFalse() = runTest {
    val unregisteredPhone = "+92 345 9998877"
    val isRegistered = RealBackendRepository.checkPhoneRegistered(unregisteredPhone)
    assertFalse("Unregistered phone must return false", isRegistered)
  }

  @Test
  fun testCompleteRegistration_PersistsAccountAndSession() = runTest {
    val uid = "test_uid_hamza_123"
    val newPhone = "+92 311 4455667"
    val newName = "Hamza Malik"
    val newUsername = "@hamza_malik"
    val avatar = AnimeAvatarCatalog.avatars.first()

    // Complete Registration with verified Firebase UID
    val completeResult = RealBackendRepository.completeRegistration(
      uid = uid,
      name = newName,
      rawPhone = newPhone,
      username = newUsername,
      avatar = avatar,
    )
    assertTrue("Registration must succeed", completeResult is CompleteRegistrationResult.Success)
    val success = completeResult as CompleteRegistrationResult.Success

    assertEquals(uid, success.user.id)
    assertEquals(newName, success.user.name)
    assertEquals(newUsername, success.user.username)
    assertEquals(AccountState.ACTIVE, success.user.accountState)
    assertNotNull(success.session)
    assertNotNull(success.session.token)

    // Verify account in backend repository
    val registeredUser = RealBackendRepository.registeredAccounts.value[uid]
    assertNotNull(registeredUser)
    assertEquals(AccountState.ACTIVE, registeredUser?.accountState)

    // Session validation
    val validated = RealBackendRepository.validateSession(success.session.token, uid)
    assertNotNull("Session must be valid", validated)
    assertEquals(uid, validated?.id)

    // Terminate session
    RealBackendRepository.terminateSession(success.session.token, uid)
    val terminatedUser = RealBackendRepository.validateSession(success.session.token, uid)
    assertNull("Terminated session must be invalid", terminatedUser)
  }

  @Test
  fun testDuplicateUsernameCannotRegister() = runTest {
    val uid1 = "user_one"
    val uid2 = "user_two"
    val phone1 = "+92 322 8887766"
    val phone2 = "+92 322 8887767"

    RealBackendRepository.completeRegistration(
      uid = uid1,
      name = "User One",
      rawPhone = phone1,
      username = "@chosen_handle",
      avatar = AnimeAvatarCatalog.avatars.first(),
    )

    // Attempting to register another user with the identical username
    val duplicateResult = RealBackendRepository.completeRegistration(
      uid = uid2,
      name = "User Two",
      rawPhone = phone2,
      username = "@chosen_handle",
      avatar = AnimeAvatarCatalog.avatars[1],
    )
    assertTrue("Duplicate username must be rejected", duplicateResult is CompleteRegistrationResult.Error)
    assertTrue((duplicateResult as CompleteRegistrationResult.Error).message.contains("already taken"))
  }

  @Test
  fun testUnauthenticatedOrBlockedCannotAccessPrivateData() {
    val fakeId = "unauthenticated_intruder"
    val eligible = RealBackendRepository.getEligibleContactsFor(fakeId)
    assertTrue("Unregistered user must have zero eligible contacts", eligible.isEmpty())

    val isAuth = RealBackendRepository.isChatAuthorized(fakeId, "user_ali")
    assertFalse("Unregistered user cannot chat with anyone", isAuth)

    val msgs = RealBackendRepository.getMessagesForConversation(fakeId, "user_ali")
    assertTrue("Unregistered user cannot get messages", msgs.isEmpty())
  }
}
