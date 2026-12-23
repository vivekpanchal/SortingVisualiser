package com.vivek.sortingvisualiser.domain.algorithm

import com.vivek.sortingvisualiser.domain.model.ArrayElement
import com.vivek.sortingvisualiser.domain.model.ElementState
import com.vivek.sortingvisualiser.domain.model.SortingStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MergeSort : SortingAlgorithm {

    override fun sort(array: IntArray): Flow<SortingStep> = flow {
        val arr = array.copyOf()
        var comparisons = 0
        var swaps = 0
        // Only the last merge puts elements in their final position; everything before this index is done
        var sortedUntil = 0

        suspend fun snapshot(
            comparing: Set<Int> = emptySet(),
            swapping: Set<Int> = emptySet(),
            description: String
        ) {
            emit(SortingStep(
                elements = arr.mapIndexed { idx, v ->
                    ArrayElement(v, when {
                        idx in swapping -> ElementState.SWAPPING
                        idx in comparing -> ElementState.COMPARING
                        idx < sortedUntil -> ElementState.SORTED
                        else -> ElementState.DEFAULT
                    })
                },
                comparisons = comparisons,
                swaps = swaps,
                description = description
            ))
        }

        /**
         * Merges [left..mid] and [mid+1..right]. A textbook merge writes into a buffer; here a value
         * taken from the right half is inserted in front of the remaining left half instead, so
         * every frame still shows the whole array. Comparisons and result are the same.
         */
        suspend fun merge(left: Int, mid: Int, right: Int) {
            val isFinalMerge = left == 0 && right == arr.lastIndex
            var leftHead = left
            var rightHead = mid + 1

            while (leftHead < rightHead && rightHead <= right) {
                comparisons++
                snapshot(
                    comparing = setOf(leftHead, rightHead),
                    description = "Merging: [${arr[leftHead]}] vs [${arr[rightHead]}]"
                )
                if (arr[leftHead] > arr[rightHead]) {
                    val value = arr[rightHead]
                    arr.copyInto(arr, leftHead + 1, leftHead, rightHead)
                    arr[leftHead] = value
                    swaps++
                    rightHead++
                    snapshot(
                        swapping = setOf(leftHead),
                        description = "Moved [$value] to position $leftHead"
                    )
                }
                leftHead++
                if (isFinalMerge) sortedUntil = leftHead
            }

            snapshot(description = "Merged subarray [$left..$right]")
        }

        suspend fun mergeSort(left: Int, right: Int) {
            if (left >= right) return
            val mid = (left + right) / 2
            mergeSort(left, mid)
            mergeSort(mid + 1, right)
            merge(left, mid, right)
        }

        mergeSort(0, arr.size - 1)

        emit(SortingStep(
            elements = arr.map { ArrayElement(it, ElementState.SORTED) },
            comparisons = comparisons,
            swaps = swaps,
            description = "Sorted!",
            isComplete = true
        ))
    }
}
