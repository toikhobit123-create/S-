package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `melee and ranged skill animations trigger cleanly in UI`() {
    composeTestRule.waitForIdle()

    // Load sample matchup containing melee and ranged units on both halves
    composeTestRule.onNodeWithTag("sample_comp_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("battlefield_hex_grid").assertIsDisplayed()

    // Select melee champion Kobuko at (4, 3) and trigger skill animation
    composeTestRule.onNodeWithTag("hex_4_3").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.onNodeWithTag("cast_skill_button").performClick()
    composeTestRule.mainClock.advanceTimeBy(100L)
    composeTestRule.onNodeWithTag("active_buff_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("skill_vfx_canvas").assertIsDisplayed()
    composeTestRule.onNodeWithTag("battlefield_hex_grid").assertIsDisplayed()
    composeTestRule.mainClock.autoAdvance = true
    composeTestRule.waitForIdle()

    // Select ranged champion Ziggs at (7, 6) and trigger skill animation
    composeTestRule.onNodeWithTag("hex_7_6").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.onNodeWithTag("cast_skill_button").performClick()
    composeTestRule.mainClock.advanceTimeBy(100L)
    composeTestRule.onNodeWithTag("skill_vfx_canvas").assertIsDisplayed()
    composeTestRule.onNodeWithTag("battlefield_hex_grid").assertIsDisplayed()
    composeTestRule.mainClock.autoAdvance = true
    composeTestRule.waitForIdle()

    // Trigger all board skills (both melee and ranged simultaneously)
    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.onNodeWithTag("cast_all_skills_button").performClick()
    composeTestRule.mainClock.advanceTimeBy(100L)
    composeTestRule.onNodeWithTag("skill_vfx_canvas").assertIsDisplayed()
    val gridNode = composeTestRule.onNodeWithTag("battlefield_hex_grid")
    gridNode.assertIsDisplayed()
    val bounds = gridNode.fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected generous battlefield_hex_grid bounds, got $bounds",
      bounds.width > 0f && bounds.height >= 200f,
    )
    composeTestRule.mainClock.autoAdvance = true
    composeTestRule.waitForIdle()
  }
}
