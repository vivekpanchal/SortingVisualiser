package com.vivek.sortingvisualiser.ui

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.vivek.sortingvisualiser.domain.model.AlgorithmType
import com.vivek.sortingvisualiser.presentation.ui.screen.SortingScreen
import com.vivek.sortingvisualiser.presentation.ui.theme.SortingVisualizerTheme
import org.junit.Rule
import org.junit.Test

class SortingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun launchScreen() {
        composeTestRule.setContent {
            SortingVisualizerTheme {
                SortingScreen()
            }
        }
    }

    @Test
    fun topBar_isVisible() {
        launchScreen()
        composeTestRule.onNodeWithText("Sorting Visualizer").assertIsDisplayed()
    }

    @Test
    fun bubbleSortChip_isSelectedByDefault() {
        launchScreen()
        chip("Bubble Sort").assertIsSelected()
    }

    /** The chips are in a lazy row, so ones past the screen edge do not exist until scrolled to. */
    private fun chip(name: String): SemanticsNodeInteraction {
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(name))
        // The stats panel also shows the selected algorithm's name, but only the chip is selectable
        return composeTestRule.onNode(hasText(name) and isSelectable())
    }

    @Test
    fun allAlgorithmChips_areReachable() {
        launchScreen()
        AlgorithmType.entries.forEach { chip(it.displayName).assertIsDisplayed() }
    }

    @Test
    fun sortButton_isVisibleAndEnabled() {
        launchScreen()
        composeTestRule.onNodeWithText("Sort").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sort").assertIsEnabled()
    }

    @Test
    fun resetButton_isVisible() {
        launchScreen()
        composeTestRule.onNodeWithText("Reset").assertIsDisplayed()
    }

    @Test
    fun shuffleButton_isVisible() {
        launchScreen()
        composeTestRule.onNodeWithText("Shuffle").assertIsDisplayed()
    }

    @Test
    fun clickingAlgorithmChip_movesTheSelection() {
        launchScreen()
        chip("Merge Sort").performClick()
        chip("Merge Sort").assertIsSelected()
        chip("Bubble Sort").assertIsNotSelected()
    }

    @Test
    fun chart_isDescribedForScreenReaders() {
        launchScreen()
        composeTestRule
            .onNodeWithContentDescription("Bar chart of 30 values, not sorted yet")
            .assertIsDisplayed()
    }

    @Test
    fun sizeSlider_canSelectEverySize() {
        launchScreen()
        val slider = composeTestRule.onNode(
            hasProgressBarRangeInfo(ProgressBarRangeInfo(30f, 10f..80f, 69))
        )
        // Moving the slider changes what that matcher finds, so keep the action itself
        val setProgress = slider.fetchSemanticsNode().config[SemanticsActions.SetProgress].action!!
        for (size in 10..80) {
            composeTestRule.runOnUiThread { setProgress(size.toFloat()) }
            composeTestRule.onNodeWithText("Size: $size").assertIsDisplayed()
        }
    }

    @Test
    fun legendLabels_areVisible() {
        launchScreen()
        composeTestRule.onNodeWithText("Default").assertIsDisplayed()
        composeTestRule.onNodeWithText("Compare").assertIsDisplayed()
        composeTestRule.onNodeWithText("Swap").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sorted").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pivot").assertIsDisplayed()
    }

    @Test
    fun statsLabels_areVisible() {
        launchScreen()
        composeTestRule.onNodeWithText("Comparisons").assertIsDisplayed()
        composeTestRule.onNodeWithText("Swaps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Animation time").assertIsDisplayed()
    }

    @Test
    fun clickingReset_keepsSortButtonEnabled() {
        launchScreen()
        composeTestRule.onNodeWithText("Reset").performClick()
        composeTestRule.onNodeWithText("Sort").assertIsEnabled()
    }

    @Test
    fun clickingShuffle_keepsSortButtonEnabled() {
        launchScreen()
        composeTestRule.onNodeWithText("Shuffle").performClick()
        composeTestRule.onNodeWithText("Sort").assertIsEnabled()
    }
}
