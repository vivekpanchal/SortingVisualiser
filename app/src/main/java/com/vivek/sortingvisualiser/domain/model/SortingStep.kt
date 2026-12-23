package com.vivek.sortingvisualiser.domain.model

/**
 * One animation frame. [elements] always holds exactly the input values, and an element is only
 * [ElementState.SORTED] once it is in its final position.
 *
 * [swaps] counts the times a value moved ahead of others: an exchange of two elements, or in
 * Merge Sort a value from the right half inserted in front of the rest of the left half.
 */
data class SortingStep(
    val elements: List<ArrayElement>,
    val comparisons: Int,
    val swaps: Int,
    val description: String = "",
    val isComplete: Boolean = false
)
