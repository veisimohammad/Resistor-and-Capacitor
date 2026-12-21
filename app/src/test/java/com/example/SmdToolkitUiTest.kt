package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.data.preferences.UserPreferencesState
import com.example.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class SmdToolkitUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun resistor_decode_and_clear_journey() {
        composeRule.setContent {
            SmdToolkitApp(
                preferences = UserPreferencesState(language = AppLanguage.ENGLISH),
                onToggleLanguage = {},
                onSelectLanguage = {},
                onSelectTheme = {},
                onSelectPalette = {},
                onRecordRecent = { _, _, _ -> },
                onClearHistory = {}
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("dashboard_resistor_card").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("resistor_decoded_value").assertTextEquals("10 kΩ")

        composeRule.onNodeWithTag("resistor_clear_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("resistor_code_input").performTextInput("4701")
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("resistor_decoded_value").assertTextEquals("4.7 kΩ")

        composeRule.onNodeWithTag("resistor_code_input").performTextClearance()
        composeRule.onNodeWithTag("resistor_code_input").performTextInput("01C")
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("resistor_decoded_value").assertTextEquals("10 kΩ")
    }

    @Test
    fun capacitor_decode_and_manual_journey() {
        composeRule.setContent {
            SmdToolkitApp(
                preferences = UserPreferencesState(language = AppLanguage.ENGLISH),
                onToggleLanguage = {},
                onSelectLanguage = {},
                onSelectTheme = {},
                onSelectPalette = {},
                onRecordRecent = { _, _, _ -> },
                onClearHistory = {}
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("dashboard_capacitor_card").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("cap_decoded_value").performScrollTo().assertTextEquals("100 nF")

        composeRule.onNodeWithTag("cap_example_105").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cap_decoded_value").performScrollTo().assertTextEquals("1 µF")

        composeRule.onNodeWithTag("cap_conv_manual_unmarked").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cap_manual_input").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun language_toggle_and_persian_rtl_rendering() {
        var toggledCount = 0
        composeRule.setContent {
            SmdToolkitApp(
                preferences = UserPreferencesState(language = AppLanguage.PERSIAN),
                onToggleLanguage = { toggledCount++ },
                onSelectLanguage = {},
                onSelectTheme = {},
                onSelectPalette = {},
                onRecordRecent = { _, _, _ -> },
                onClearHistory = {}
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lang_toggle_button").assertIsDisplayed().performClick()
        assertEquals(1, toggledCount)
        composeRule.onNodeWithTag("dashboard_resistor_card").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_capacitor_card").assertIsDisplayed()
    }
}
