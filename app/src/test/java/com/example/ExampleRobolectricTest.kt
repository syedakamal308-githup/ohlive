package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.OliveViewModel
import com.example.ui.components.OliveTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("OLIVE", appName)
  }

  @Test
  fun `verify OliveViewModel initial state`() {
    val viewModel = OliveViewModel()
    val state = viewModel.uiState.value
    assertEquals(OliveTab.HOME, state.currentTab)
    assertEquals(4, state.onlineUsers.size)
    assertEquals(3, state.besties.size)
    assertEquals(4, state.rooms.size)
  }
}

