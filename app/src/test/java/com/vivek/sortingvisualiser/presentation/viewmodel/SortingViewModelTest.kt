package com.vivek.sortingvisualiser.presentation.viewmodel

import com.vivek.sortingvisualiser.domain.model.AlgorithmType
import com.vivek.sortingvisualiser.presentation.model.SortingUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SortingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scheduler = testDispatcher.scheduler
    private lateinit var viewModel: SortingViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = SortingViewModel(scheduler.timeSource)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has Bubble Sort selected`() {
        assertEquals(AlgorithmType.BUBBLE_SORT, viewModel.uiState.value.selectedAlgorithm)
    }

    @Test
    fun `initial state is not running`() {
        assertFalse(viewModel.uiState.value.isRunning)
    }

    @Test
    fun `initial state is not paused`() {
        assertFalse(viewModel.uiState.value.isPaused)
    }

    @Test
    fun `initial state is not complete`() {
        assertFalse(viewModel.uiState.value.isComplete)
    }

    @Test
    fun `initial comparisons are zero`() {
        assertEquals(0, viewModel.uiState.value.comparisons)
    }

    @Test
    fun `initial swaps are zero`() {
        assertEquals(0, viewModel.uiState.value.swaps)
    }

    @Test
    fun `setAlgorithm updates selected algorithm when not running`() {
        viewModel.setAlgorithm(AlgorithmType.MERGE_SORT)
        assertEquals(AlgorithmType.MERGE_SORT, viewModel.uiState.value.selectedAlgorithm)
    }

    @Test
    fun `setAlgorithm does not change algorithm when running`() {
        startAndRunFor(1_000)
        viewModel.setAlgorithm(AlgorithmType.QUICK_SORT)
        assertTrue(state.isRunning)
        assertEquals(AlgorithmType.BUBBLE_SORT, state.selectedAlgorithm)
    }

    @Test
    fun `setSpeed updates speed value`() {
        viewModel.setSpeed(8f)
        assertEquals(8f, viewModel.uiState.value.speed)
    }

    @Test
    fun `setArraySize updates arraySize`() {
        viewModel.setArraySize(50)
        assertEquals(50, viewModel.uiState.value.arraySize)
    }

    @Test
    fun `setArraySize generates elements of matching count`() {
        viewModel.setArraySize(50)
        assertEquals(50, viewModel.uiState.value.elements.size)
    }

    @Test
    fun `setArraySize resets comparisons and swaps`() {
        viewModel.setArraySize(20)
        assertEquals(0, viewModel.uiState.value.comparisons)
        assertEquals(0, viewModel.uiState.value.swaps)
    }

    @Test
    fun `setArraySize marks state as not complete`() {
        viewModel.setArraySize(20)
        assertFalse(viewModel.uiState.value.isComplete)
    }

    @Test
    fun `shuffle generates fresh elements with correct count`() {
        viewModel.shuffle()
        assertEquals(viewModel.uiState.value.arraySize, viewModel.uiState.value.elements.size)
    }

    @Test
    fun `shuffle resets comparisons to zero`() {
        viewModel.shuffle()
        assertEquals(0, viewModel.uiState.value.comparisons)
    }

    @Test
    fun `shuffle resets swaps to zero`() {
        viewModel.shuffle()
        assertEquals(0, viewModel.uiState.value.swaps)
    }

    @Test
    fun `shuffle marks state as not complete`() {
        viewModel.shuffle()
        assertFalse(viewModel.uiState.value.isComplete)
    }

    @Test
    fun `reset sets isRunning to false`() {
        viewModel.reset()
        assertFalse(viewModel.uiState.value.isRunning)
    }

    @Test
    fun `reset sets isPaused to false`() {
        viewModel.reset()
        assertFalse(viewModel.uiState.value.isPaused)
    }

    @Test
    fun `reset clears comparisons`() {
        viewModel.reset()
        assertEquals(0, viewModel.uiState.value.comparisons)
    }

    @Test
    fun `reset clears swaps`() {
        viewModel.reset()
        assertEquals(0, viewModel.uiState.value.swaps)
    }

    @Test
    fun `reset generates elements of correct size`() {
        viewModel.reset()
        assertEquals(viewModel.uiState.value.arraySize, viewModel.uiState.value.elements.size)
    }

    @Test
    fun `generated elements contain values 1 to arraySize`() {
        val size = viewModel.uiState.value.arraySize
        val values = viewModel.uiState.value.elements.map { it.value }.sorted()
        assertEquals((1..size).toList(), values)
    }

    @Test
    fun `setArraySize generates values 1 to new size`() {
        val newSize = 15
        viewModel.setArraySize(newSize)
        val values = viewModel.uiState.value.elements.map { it.value }.sorted()
        assertEquals((1..newSize).toList(), values)
    }

    @Test
    fun `pauseResume toggles isPaused while running`() {
        startAndRunFor(1_000)
        viewModel.pauseResume()
        assertTrue(state.isPaused)
        viewModel.pauseResume()
        assertFalse(state.isPaused)
    }

    @Test
    fun `pauseResume does nothing when no sort is running`() {
        viewModel.pauseResume()
        assertFalse(state.isPaused)
    }

    @Test
    fun `sort runs to completion for every algorithm`() {
        AlgorithmType.entries.forEach { algorithm ->
            viewModel.shuffle()
            viewModel.setAlgorithm(algorithm)
            sortToCompletion()
            assertTrue(state.isComplete)
            assertFalse(state.isRunning)
            assertEquals((1..state.arraySize).toList(), values())
        }
    }

    @Test
    fun `controls that change the array are ignored while running`() {
        startAndRunFor(1_000)
        val before = state
        viewModel.setArraySize(50)
        viewModel.shuffle()
        assertEquals(before, state)
    }

    @Test
    fun `no frame is shown while paused, and the sort finishes after resuming`() {
        startAndRunFor(1_000)
        viewModel.pauseResume()
        val paused = state
        scheduler.advanceTimeBy(10_000)
        assertEquals(paused, state)
        viewModel.pauseResume()
        scheduler.advanceUntilIdle()
        assertTrue(state.isComplete)
    }

    @Test
    fun `elapsed time excludes time spent paused`() {
        // Speed 5 shows one frame every 260 ms
        startAndRunFor(1_100)
        assertEquals(1_040L, state.elapsedTimeMs)
        viewModel.pauseResume()
        scheduler.advanceTimeBy(60_000)
        viewModel.pauseResume()
        scheduler.runCurrent()
        assertEquals(1_300L, state.elapsedTimeMs)
    }

    @Test
    fun `reset restores the array the sort started from`() {
        val original = values()
        sortToCompletion()
        viewModel.reset()
        assertEquals(original, values())
        assertFalse(state.isComplete)
        assertEquals(0, state.comparisons)
    }

    @Test
    fun `reset stops a running sort`() {
        val original = values()
        startAndRunFor(5_000)
        viewModel.reset()
        scheduler.advanceUntilIdle()
        assertFalse(state.isRunning)
        assertEquals(original, values())
    }

    @Test
    fun `switching algorithm after a sort restores the same array ready to sort`() {
        val original = values()
        sortToCompletion()
        viewModel.setAlgorithm(AlgorithmType.QUICK_SORT)
        assertEquals(AlgorithmType.QUICK_SORT, state.selectedAlgorithm)
        assertFalse(state.isComplete)
        assertEquals(0, state.comparisons)
        assertEquals("", state.currentDescription)
        assertEquals(original, values())
        viewModel.startSort()
        assertTrue(state.isRunning)
    }

    @Test
    fun `setting the current array size keeps the array`() {
        val original = values()
        viewModel.setArraySize(state.arraySize)
        assertEquals(original, values())
    }

    @Test
    fun `default arraySize equals SortingUiState DEFAULT_SIZE`() {
        assertEquals(SortingUiState.DEFAULT_SIZE, viewModel.uiState.value.arraySize)
    }

    private val state get() = viewModel.uiState.value

    private fun values() = state.elements.map { it.value }

    private fun startAndRunFor(millis: Long) {
        viewModel.startSort()
        scheduler.advanceTimeBy(millis)
    }

    private fun sortToCompletion() {
        viewModel.startSort()
        scheduler.advanceUntilIdle()
    }
}
