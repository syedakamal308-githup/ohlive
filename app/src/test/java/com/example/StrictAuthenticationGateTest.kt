package com.example

import com.example.data.AnimeAvatarCatalog
import com.example.data.RealBackendRepository
import com.example.model.AccountState
import com.example.model.CompleteRegistrationResult
import com.example.model.OtpRequestResult
import com.example.model.VerifyOtpResult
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
  fun testUnregisteredPhoneCannotLogin_ReturnsAccountNotFound() {
    val unregisteredPhone = "+92 345 9998877"

    // 1. Direct phone check
    val isRegistered = RealBackendRepository.checkPhoneRegistered(unregisteredPhone)
    assertFalse("Unregistered phone must return false", isRegistered)

    // 2. Request OTP for login
    val otpResult = RealBackendRepository.requestOtp(rawPhone = unregisteredPhone, isLogin = true)
    assertTrue("Unregistered phone login must return AccountNotFound", otpResult is OtpRequestResult.AccountNotFound)

    // 3. Attempt verify OTP for unregistered phone
    val verifyResult = RealBackendRepository.verifyOtp(rawPhone = unregisteredPhone, inputOtp = "123456")
    assertTrue("Verify on unregistered phone must fail with AccountNotFound", verifyResult is VerifyOtpResult.AccountNotFound)
  }

  @Test
  fun testRegistrationFlow_EndToEnd() {
    val newPhone = "+92 311 4455667"
    val newName = "Hamza Malik"
    val newUsername = "@hamza_malik"
    val avatar = AnimeAvatarCatalog.avatars.first()

    // Step 1: Ensure not registered initially
    assertFalse(RealBackendRepository.checkPhoneRegistered(newPhone))

    // Step 2: Request OTP for registration
    val otpReq = RealBackendRepository.requestOtp(rawPhone = newPhone, isLogin = false, name = newName)
    assertTrue("OTP request should succeed", otpReq is OtpRequestResult.Success)
    val generatedOtp = (otpReq as OtpRequestResult.Success).generatedOtp
    assertEquals("Generated OTP must be 6 digits", 6, generatedOtp.length)

    // Step 3: Verify with incorrect OTP must fail
    val wrongOtpResult = RealBackendRepository.verifyOtp(rawPhone = newPhone, inputOtp = "000000")
    assertTrue("Incorrect OTP must return InvalidOtp", wrongOtpResult is VerifyOtpResult.InvalidOtp)

    // Step 4: Verify with correct OTP succeeds
    val correctOtpResult = RealBackendRepository.verifyOtp(rawPhone = newPhone, inputOtp = generatedOtp)
    assertTrue("Correct OTP must return RegistrationVerified", correctOtpResult is VerifyOtpResult.RegistrationVerified)

    // Step 5: Complete Registration
    val completeResult = RealBackendRepository.completeRegistration(
      name = newName,
      rawPhone = newPhone,
      username = newUsername,
      avatar = avatar,
    )
    assertTrue("Registration must succeed", completeResult is CompleteRegistrationResult.Success)
    val success = completeResult as CompleteRegistrationResult.Success

    assertEquals(newName, success.user.name)
    assertEquals(newUsername, success.user.username)
    assertEquals(AccountState.ACTIVE, success.user.accountState)
    assertNotNull(success.session)
    assertNotNull(success.session.token)

    // Step 6: Verify account is now registered and active in backend
    assertTrue(RealBackendRepository.checkPhoneRegistered(newPhone))
    val registeredUser = RealBackendRepository.registeredAccounts.value[success.user.id]
    assertNotNull(registeredUser)
    assertEquals(AccountState.ACTIVE, registeredUser?.accountState)

    // Step 7: Session validation
    val validated = RealBackendRepository.validateSession(success.session.token, success.user.id)
    assertNotNull("Session must be valid", validated)
    assertEquals(success.user.id, validated?.id)
  }

  @Test
  fun testExistingUserLoginFlow() {
    // Ali is already a registered user in default backend state (+92 300 1234567)
    val aliPhone = "+92 300 1234567"
    assertTrue("Ali must be registered", RealBackendRepository.checkPhoneRegistered(aliPhone))

    // Request login OTP
    val otpReq = RealBackendRepository.requestOtp(rawPhone = aliPhone, isLogin = true)
    assertTrue("Login OTP request must succeed", otpReq is OtpRequestResult.Success)
    val generatedOtp = (otpReq as OtpRequestResult.Success).generatedOtp

    // Wrong OTP fails
    val wrongVerify = RealBackendRepository.verifyOtp(rawPhone = aliPhone, inputOtp = "999999")
    assertTrue("Wrong OTP must return InvalidOtp", wrongVerify is VerifyOtpResult.InvalidOtp)

    // Correct OTP succeeds and returns user + session
    val validVerify = RealBackendRepository.verifyOtp(rawPhone = aliPhone, inputOtp = generatedOtp)
    assertTrue("Valid OTP must return LoginSuccess", validVerify is VerifyOtpResult.LoginSuccess)
    val loginSuccess = validVerify as VerifyOtpResult.LoginSuccess
    assertEquals("user_ali", loginSuccess.user.id)
    assertNotNull(loginSuccess.session)

    // Validate session
    val sessionUser = RealBackendRepository.validateSession(loginSuccess.session.token, loginSuccess.user.id)
    assertNotNull("Session must validate for Ali", sessionUser)
    assertEquals("Ali", sessionUser?.name)

    // Terminate session (Logout)
    RealBackendRepository.terminateSession(loginSuccess.session.token, loginSuccess.user.id)
    val terminatedUser = RealBackendRepository.validateSession(loginSuccess.session.token, loginSuccess.user.id)
    assertNull("Terminated session must be invalid", terminatedUser)
  }

  @Test
  fun testDuplicatePhoneCannotRegisterAgain() {
    // Attempting to register an already registered phone (e.g. Ali's phone) must be rejected
    val aliPhone = "+92 300 1234567"
    val req = RealBackendRepository.requestOtp(rawPhone = aliPhone, isLogin = false, name = "Imposter")
    assertTrue("Duplicate phone registration must return PhoneAlreadyRegistered", req is OtpRequestResult.PhoneAlreadyRegistered)
  }

  @Test
  fun testDuplicateUsernameCannotRegister() {
    val newPhone = "+92 322 8887766"
    val otpReq = RealBackendRepository.requestOtp(rawPhone = newPhone, isLogin = false, name = "Zain Copy")
    val code = (otpReq as OtpRequestResult.Success).generatedOtp
    RealBackendRepository.verifyOtp(rawPhone = newPhone, inputOtp = code)

    // Attempting to register with existing username @ali_khan
    val duplicateResult = RealBackendRepository.completeRegistration(
      name = "Zain Copy",
      rawPhone = newPhone,
      username = "@ali_khan", // Already taken by Ali Khan
      avatar = AnimeAvatarCatalog.avatars.first(),
    )
    assertTrue("Duplicate username must be rejected", duplicateResult is CompleteRegistrationResult.Error)
    assertTrue((duplicateResult as CompleteRegistrationResult.Error).message.contains("already taken"))
  }

  @Test
  fun testUnauthenticatedOrBlockedCannotAccessPrivateData() {
    // Unauthenticated fake user id
    val fakeId = "unauthenticated_intruder"
    val eligible = RealBackendRepository.getEligibleContactsFor(fakeId)
    assertTrue("Unregistered user must have zero eligible contacts", eligible.isEmpty())

    val isAuth = RealBackendRepository.isChatAuthorized(fakeId, "user_ali")
    assertFalse("Unregistered user cannot chat with Ali", isAuth)

    val msgs = RealBackendRepository.getMessagesForConversation(fakeId, "user_ali")
    assertTrue("Unregistered user cannot get messages", msgs.isEmpty())
  }
}
