package com.example

import android.app.Application
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.ui.TaxCalendarScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.TaxViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun tax_calendar_screen_full_interactive_flow() {
    val application = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = TaxViewModel(application)

    composeTestRule.setContent {
      MyApplicationTheme {
        TaxCalendarScreen(viewModel = viewModel)
      }
    }

    composeTestRule.waitForIdle()

    // 1. Click the FAB button to open the "Add Tax" dialog
    composeTestRule.onNodeWithTag("add_tax_fab").performClick()
    composeTestRule.waitForIdle()

    // 2. Fill the form fields inside the open dialog
    composeTestRule.onNodeWithTag("tax_name_field").performTextInput("Impuesto Extra")
    composeTestRule.onNodeWithTag("tax_amount_field").performTextInput("1500")
    composeTestRule.onNodeWithTag("tax_note_field").performTextInput("Nota de prueba")
    composeTestRule.waitForIdle()

    // Save the tax we filled in
    composeTestRule.onNodeWithTag("save_tax_button").performClick()
    composeTestRule.waitForIdle()

    // 3. Find one of the list item checkbox toggles and click it
    val toggleMatcher = SemanticsMatcher("starts with toggle_paid_") { node ->
      val tag = node.config.getOrNull(SemanticsProperties.TestTag) ?: ""
      tag.startsWith("toggle_paid_")
    }

    composeTestRule.onAllNodes(toggleMatcher)
      .onFirst()
      .performClick()
    composeTestRule.waitForIdle()

    // Switch to tab 1 (Impuestos) to see all taxes
    composeTestRule.onNodeWithTag("tab_taxes").performClick()
    composeTestRule.waitForIdle()

    // 4. Test Editing a tax
    composeTestRule.onNodeWithTag("edit_tax_1").performClick()
    composeTestRule.waitForIdle()

    // Modify the fields
    composeTestRule.onNodeWithTag("edit_tax_name_field").performTextReplacement("Servicio Eléctrico Modificado")
    composeTestRule.onNodeWithTag("edit_tax_amount_field").performTextReplacement("9500.50")
    composeTestRule.waitForIdle()

    // Save the changes
    composeTestRule.onNodeWithTag("edit_save_button").performClick()
    composeTestRule.waitForIdle()

    // 5. Test customizing user initials
    // Open initials dialog
    composeTestRule.onNodeWithTag("avatar_box").performClick()
    composeTestRule.waitForIdle()

    // Update the initials to ME
    composeTestRule.onNodeWithTag("edit_initials_field").performTextReplacement("ME")
    composeTestRule.waitForIdle()

    // Save initials
    composeTestRule.onNodeWithTag("save_initials_button").performClick()
    composeTestRule.waitForIdle()

    // 6. Capture single final screenshot to verify result
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/final_screenshot.png")
  }
}
