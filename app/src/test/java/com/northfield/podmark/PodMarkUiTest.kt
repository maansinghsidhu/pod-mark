package com.northfield.podmark

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class PodMarkUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun cueDeck_stampsCueAndUpdatesTimelineBadge() {
        composeRule.waitUntil(5000L) {
            runCatching {
                composeRule.onNodeWithTag("screen_cue_deck").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("screen_cue_deck").performScrollToNode(hasTestTag("badge_cue_count"))
        composeRule.onNodeWithTag("badge_cue_count").assertTextContains("3 cues")
        composeRule.onNodeWithTag("screen_cue_deck").performScrollToNode(hasTestTag("input_cue_label"))
        composeRule.onNodeWithTag("input_cue_label").performTextInput("Deep Dive Hook")
        composeRule.onNodeWithTag("screen_cue_deck").performScrollToNode(hasTestTag("pad_cue_chapter"))
        composeRule.onNodeWithTag("pad_cue_chapter").performClick()

        composeRule.onNodeWithTag("screen_cue_deck").performScrollToNode(hasTestTag("badge_cue_count"))
        composeRule.waitUntil(5000L) {
            runCatching {
                composeRule.onNodeWithTag("badge_cue_count").assertTextContains("4 cues")
                true
            }.getOrDefault(false)
        }
    }

    @Test
    fun bottomNavigation_switchesAcrossAllFourStudioWorkbenches() {
        composeRule.onNodeWithTag("nav_sponsor").performClick()
        composeRule.onNodeWithTag("screen_sponsor").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_sponsor_start_pause").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_thumb_ab").performClick()
        composeRule.onNodeWithTag("screen_thumb_ab").assertIsDisplayed()
        composeRule.onNodeWithTag("canvas_thumbnail_safe_zone").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_studio").performClick()
        composeRule.onNodeWithTag("screen_studio").assertIsDisplayed()
        composeRule.onNodeWithTag("screen_studio").performScrollToNode(hasTestTag("switch_pro_preview"))
        composeRule.onNodeWithTag("switch_pro_preview").performClick()

        composeRule.waitUntil(5000L) {
            runCatching {
                composeRule.onNodeWithTag("btn_header_tier_badge").assertTextContains("PRO")
                true
            }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("btn_header_tier_badge").performClick()
        composeRule.onNodeWithTag("sheet_paywall").assertIsDisplayed()
        composeRule.onNodeWithTag("plan_yearly").assertIsDisplayed()
    }
}
