package com.vivek.sortingvisualiser.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vivek.sortingvisualiser.domain.algorithm.BubbleSort
import com.vivek.sortingvisualiser.domain.algorithm.InsertionSort
import com.vivek.sortingvisualiser.domain.algorithm.MergeSort
import com.vivek.sortingvisualiser.domain.algorithm.QuickSort
import com.vivek.sortingvisualiser.domain.algorithm.SelectionSort
import com.vivek.sortingvisualiser.domain.algorithm.SortingAlgorithm
import com.vivek.sortingvisualiser.domain.model.AlgorithmType
import com.vivek.sortingvisualiser.domain.model.ArrayElement
import com.vivek.sortingvisualiser.presentation.model.SortingUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.TimeSource

class SortingViewModel(
    private val timeSource: TimeSource = TimeSource.Monotonic
) : ViewModel() {

    private val _uiState = MutableStateFlow(SortingUiState())
    val uiState: StateFlow<SortingUiState> = _uiState.asStateFlow()

    private var sortingJob: Job? = null

    /** The array as it was before sorting, so Reset and switching algorithm can bring it back. */
    private var unsortedElements = _uiState.value.elements

    fun setAlgorithm(algorithm: AlgorithmType) {
        val state = _uiState.value
        if (state.isRunning || algorithm == state.selectedAlgorithm) return
        if (state.isComplete) showUnsorted(unsortedElements)
        _uiState.update { it.copy(selectedAlgorithm = algorithm) }
    }

    fun setSpeed(speed: Float) {
        _uiState.update { it.copy(speed = speed) }
    }

    fun setArraySize(size: Int) {
        val state = _uiState.value
        if (state.isRunning || size == state.arraySize) return
        showUnsorted(SortingUiState.generateElements(size))
    }

    /** Replaces the array with a new random one of the same size. */
    fun shuffle() {
        if (_uiState.value.isRunning) return
        showUnsorted(SortingUiState.generateElements(_uiState.value.arraySize))
    }

    /** Stops any sort and restores the array it started from. */
    fun reset() {
        sortingJob?.cancel()
        showUnsorted(unsortedElements)
    }

    fun startSort() {
        val initial = _uiState.value
        if (initial.isRunning || initial.isComplete) return

        val algorithm = createAlgorithm(initial.selectedAlgorithm)
        val input = initial.elements.map { it.value }.toIntArray()
        _uiState.update { it.copy(isRunning = true, isPaused = false) }

        sortingJob = viewModelScope.launch {
            var elapsed = Duration.ZERO
            algorithm.sort(input).collect { step ->
                val frameStart = timeSource.markNow()
                delay(speedToDelayMs(_uiState.value.speed))
                elapsed += frameStart.elapsedNow()

                // Wait after the delay, so a pause pressed during it still holds back this frame
                _uiState.first { !it.isPaused }

                _uiState.update {
                    it.copy(
                        elements = step.elements,
                        comparisons = step.comparisons,
                        swaps = step.swaps,
                        elapsedTimeMs = elapsed.inWholeMilliseconds,
                        currentDescription = step.description,
                        isComplete = step.isComplete,
                        isRunning = !step.isComplete
                    )
                }
            }
        }
    }

    fun pauseResume() {
        if (!_uiState.value.isRunning) return
        _uiState.update { it.copy(isPaused = !it.isPaused) }
    }

    private fun showUnsorted(elements: List<ArrayElement>) {
        unsortedElements = elements
        _uiState.update {
            SortingUiState(
                elements = elements,
                arraySize = elements.size,
                selectedAlgorithm = it.selectedAlgorithm,
                speed = it.speed
            )
        }
    }

    private fun createAlgorithm(type: AlgorithmType): SortingAlgorithm = when (type) {
        AlgorithmType.BUBBLE_SORT -> BubbleSort()
        AlgorithmType.SELECTION_SORT -> SelectionSort()
        AlgorithmType.INSERTION_SORT -> InsertionSort()
        AlgorithmType.MERGE_SORT -> MergeSort()
        AlgorithmType.QUICK_SORT -> QuickSort()
    }

    // Speed 1 = 460ms delay (slowest), Speed 10 = 10ms delay (fastest)
    private fun speedToDelayMs(speed: Float): Long =
        (510f - speed * 50f).toLong().coerceAtLeast(10L)
}
