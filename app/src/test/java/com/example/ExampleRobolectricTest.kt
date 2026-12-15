package com.example

import android.content.Context
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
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
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun readAppNameFromContext() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("PocketKit", appName)
  }

  @Test
  fun calculatorComputesExpressionAndNavigatesTabs() {
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("calc_2_button").performClick()
    composeTestRule.onNodeWithTag("calc_plus_button").performClick()
    composeTestRule.onNodeWithTag("calc_3_button").performClick()
    composeTestRule.onNodeWithTag("calc_multiply_button").performClick()
    composeTestRule.onNodeWithTag("calc_4_button").performClick()
    composeTestRule.onNodeWithTag("calc_equals_button").performClick()

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("calc_display").assertTextEquals("14")

    composeTestRule.onNodeWithTag("nav_converter").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("converter_result_text").assertTextEquals("3.2808")
  }
}
