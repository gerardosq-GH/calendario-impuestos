package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.ui.TaxCalendarScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.TaxViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Calendario de Impuestos", appName)
  }

  @Test
  fun testScreenLoadingAndClicking() {
    val application = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = TaxViewModel(application)
    composeTestRule.setContent {
      MyApplicationTheme {
        TaxCalendarScreen(viewModel = viewModel)
      }
    }
    composeTestRule.waitForIdle()
    
    // 1. Click list tab
    composeTestRule.onNodeWithTag("tab_taxes").performClick()
    composeTestRule.waitForIdle()
    
    // 2. Click summary tab
    composeTestRule.onNodeWithTag("tab_summary").performClick()
    composeTestRule.waitForIdle()
    
    // 3. Click back to calendar
    composeTestRule.onNodeWithTag("tab_calendar").performClick()
    composeTestRule.waitForIdle()
  }
}
