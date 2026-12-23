package com.vivek.sortingvisualiser.domain.algorithm

import com.vivek.sortingvisualiser.domain.model.ElementState
import com.vivek.sortingvisualiser.domain.model.SortingStep
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import kotlin.random.Random

/** Rules every algorithm must obey for the animation to be truthful, whatever the input. */
@RunWith(Parameterized::class)
class SortingAlgorithmContractTest(
    @Suppress("unused") private val name: String,
    private val sut: SortingAlgorithm
) {

    private val inputs: List<IntArray> = buildList {
        add(intArrayOf())
        add(intArrayOf(1))
        add(intArrayOf(2, 3, 1))
        add(IntArray(10) { it })
        add(IntArray(10) { 10 - it })
        add(IntArray(10) { 7 })
        val random = Random(seed = 1)
        repeat(50) { add(IntArray(random.nextInt(2, 30)) { random.nextInt(20) }) }
    }

    private fun forEachRun(check: (input: IntArray, steps: List<SortingStep>) -> Unit) = runTest {
        inputs.forEach { check(it, sut.sort(it).toList()) }
    }

    @Test
    fun `ends sorted and complete`() = forEachRun { input, steps ->
        assertEquals(input.sorted(), steps.last().values())
        assertTrue(steps.last().isComplete)
        assertEquals(1, steps.count { it.isComplete })
    }

    @Test
    fun `every frame shows exactly the input values`() = forEachRun { input, steps ->
        steps.forEach { assertEquals(it.description, input.sorted(), it.values().sorted()) }
    }

    @Test
    fun `an element shown as SORTED is already in its final position`() = forEachRun { input, steps ->
        val expected = input.sorted()
        steps.forEach { step ->
            step.elements.forEachIndexed { index, element ->
                if (element.state == ElementState.SORTED) {
                    assertEquals("${step.description} at $index", expected[index], element.value)
                }
            }
        }
    }

    @Test
    fun `sorted input needs no swaps`() = runTest {
        assertEquals(0, sut.sort(IntArray(10) { it }).toList().last().swaps)
    }

    private fun SortingStep.values() = elements.map { it.value }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun algorithms(): List<Array<Any>> = listOf(
            arrayOf("BubbleSort", BubbleSort()),
            arrayOf("SelectionSort", SelectionSort()),
            arrayOf("InsertionSort", InsertionSort()),
            arrayOf("MergeSort", MergeSort()),
            arrayOf("QuickSort", QuickSort())
        )
    }
}
