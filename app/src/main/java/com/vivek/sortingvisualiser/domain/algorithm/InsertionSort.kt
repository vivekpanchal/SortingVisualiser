package com.vivek.sortingvisualiser.domain.algorithm

import com.vivek.sortingvisualiser.domain.model.ArrayElement
import com.vivek.sortingvisualiser.domain.model.ElementState
import com.vivek.sortingvisualiser.domain.model.SortingStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class InsertionSort : SortingAlgorithm {

    override fun sort(array: IntArray): Flow<SortingStep> = flow {
        val arr = array.copyOf()
        val n = arr.size
        var comparisons = 0
        var swaps = 0

        for (i in 1 until n) {
            // Move the new element left by adjacent swaps, so no value is ever hidden mid-insertion
            var j = i
            while (j > 0) {
                comparisons++
                emit(buildStep(arr, comparisons, swaps,
                    active = setOf(j - 1, j),
                    activeState = ElementState.COMPARING,
                    description = "Inserting [${arr[j]}]: comparing with [${arr[j - 1]}]"
                ))
                if (arr[j - 1] <= arr[j]) break

                val key = arr[j]
                arr[j] = arr[j - 1]
                arr[j - 1] = key
                swaps++
                emit(buildStep(arr, comparisons, swaps,
                    active = setOf(j - 1, j),
                    activeState = ElementState.SWAPPING,
                    description = "Moving [$key] left past [${arr[j]}]"
                ))
                j--
            }
        }

        emit(SortingStep(
            elements = arr.map { ArrayElement(it, ElementState.SORTED) },
            comparisons = comparisons,
            swaps = swaps,
            description = "Sorted!",
            isComplete = true
        ))
    }

    // Nothing is marked SORTED before the end: a later insertion can still shift any element
    private fun buildStep(
        arr: IntArray,
        comparisons: Int,
        swaps: Int,
        active: Set<Int>,
        activeState: ElementState,
        description: String
    ) = SortingStep(
        elements = arr.mapIndexed { index, value ->
            ArrayElement(value, if (index in active) activeState else ElementState.DEFAULT)
        },
        comparisons = comparisons,
        swaps = swaps,
        description = description
    )
}
