# Sorting Visualizer

An Android application that animates five classic sorting algorithms in real time, built entirely with **Jetpack Compose** and **Compose Canvas**. Watch bars change colour as elements are compared, swapped, and finally sorted — at a speed you control.

---

## Features

| Feature | Detail |
|---|---|
| **5 algorithms** | Bubble, Selection, Insertion, Merge, Quick Sort |
| **Live canvas animation** | Bars drawn each frame via `Canvas` composable |
| **Colour-coded states** | Default · Comparing · Swapping · Sorted · Pivot |
| **Speed control** | Slider from 460 ms/step down to 10 ms/step |
| **Array size control** | 10 → 80 elements |
| **Shuffle / Reset** | Shuffle makes a new random array; Reset stops the sort and restores the array it started from |
| **Compare algorithms** | Switching algorithm after a sort restores the same array, so each one gets the same input |
| **Pause / Resume** | Suspend mid-sort and continue from the same point |
| **Live statistics** | Comparison count, swap count, animation time (excluding pauses) |
| **Algorithm info** | Time & space complexity shown for the selected algorithm |
| **Landscape** | Chart and controls sit side by side; the controls scroll |
| **Dark mode** | Follows system theme via Material 3 dynamic colour |

---

## System Design

### High-Level Architecture

The project follows **Clean Architecture** with **MVVM** in the presentation layer, enforcing a strict dependency rule: outer layers depend inward, never outward.

```
┌─────────────────────────────────────────────────────┐
│                  Presentation Layer                  │
│   SortingScreen ──► SortingViewModel                │
│   (Compose UI)       (StateFlow<UiState>)            │
└────────────────────────┬────────────────────────────┘
                         │ collects Flow<SortingStep>
┌────────────────────────▼────────────────────────────┐
│                    Domain Layer                      │
│   SortingAlgorithm (interface)                       │
│   BubbleSort · SelectionSort · InsertionSort         │
│   MergeSort · QuickSort                              │
└─────────────────────────────────────────────────────┘
```

### Package Structure

```
com.vivek.sortingvisualiser/
├── domain/
│   ├── model/
│   │   ├── AlgorithmType.kt      ← enum with display name & complexity
│   │   ├── ArrayElement.kt       ← value + ElementState
│   │   ├── ElementState.kt       ← DEFAULT | COMPARING | SWAPPING | SORTED | PIVOT
│   │   └── SortingStep.kt        ← snapshot emitted by each algorithm
│   └── algorithm/
│       ├── SortingAlgorithm.kt   ← interface: sort(IntArray): Flow<SortingStep>
│       ├── BubbleSort.kt
│       ├── SelectionSort.kt
│       ├── InsertionSort.kt
│       ├── MergeSort.kt
│       └── QuickSort.kt
└── presentation/
    ├── model/
    │   └── SortingUiState.kt     ← all UI data in one immutable data class
    ├── viewmodel/
    │   └── SortingViewModel.kt   ← collects algorithm flow, drives StateFlow
    └── ui/
        ├── theme/
        │   ├── Color.kt          ← Material 3 + bar-state colours
        │   ├── Theme.kt
        │   └── Type.kt
        ├── components/
        │   ├── SortingCanvas.kt  ← Canvas composable, draws bars
        │   ├── AlgorithmSelector.kt ← LazyRow of FilterChips
        │   ├── ControlPanel.kt   ← Sort/Pause/Reset/Shuffle + sliders
        │   ├── StatsPanel.kt     ← comparisons, swaps, time, description
        │   └── Legend.kt         ← colour legend row
        └── screen/
            └── SortingScreen.kt  ← root screen, assembles all components
```

---

### Data Flow

```
User interaction
      │
      ▼
SortingViewModel
      │  calls createAlgorithm().sort(inputArray)
      │  which returns a cold Flow<SortingStep>
      ▼
Algorithm (e.g. BubbleSort)
      │  emits one SortingStep per visual event
      │  (comparison, swap, placement, completion)
      ▼
ViewModel.collect { step →
      delay(speedToDelayMs)       ← controls animation speed
      _uiState.update { ... }     ← updates StateFlow
}
      │
      ▼
SortingScreen (collectAsStateWithLifecycle)
      │
      ▼
SortingCanvas.Canvas { … drawRoundRect per element … }
```

Each `SortingStep` is a **pure value** — an immutable snapshot of the array at a single moment in the algorithm, together with the states of every element (which bar colour to use) and running stats.

---

### Key Design Decisions

| Decision | Rationale |
|---|---|
| `Flow<SortingStep>` per algorithm | Cold flow → no resources wasted until collected; cancellable; testable with `flow.toList()` in `runTest` |
| `StateFlow<SortingUiState>` in ViewModel | Single source of truth; `collectAsStateWithLifecycle` ensures no updates while the screen is in background |
| Immutable `SortingStep` & `ArrayElement` | Compose state comparison works correctly; no shared mutable state between coroutine and UI thread |
| `Canvas` composable for drawing | Full pixel-level control; no custom View subclassing; runs in the Compose rendering pipeline |
| No DI framework | Keeps the project self-contained; the ViewModel creates algorithm instances itself — easy to swap in tests by directly instantiating the class under test |
| Pause via `uiState.first { !it.isPaused }` | Suspends the collector without polling; the underlying flow is not cancelled |
| Every frame holds exactly the input values | Insertion Sort moves values by adjacent swaps and Merge Sort inserts in place, so no bar vanishes or shows twice |
| `TimeSource` passed to the ViewModel | Tests use the coroutine scheduler's virtual clock, so timing is exact and instant |

---

### Sorting Algorithms

| Algorithm | Best | Average | Worst | Space |
|---|---|---|---|---|
| Bubble Sort | O(n) | O(n²) | O(n²) | O(1) |
| Selection Sort | O(n²) | O(n²) | O(n²) | O(1) |
| Insertion Sort | O(n) | O(n²) | O(n²) | O(1) |
| Merge Sort | O(n log n) | O(n log n) | O(n log n) | O(n) |
| Quick Sort | O(n log n) | O(n log n) | O(n²) | O(log n) |

The table describes the textbook algorithms. To keep the whole array visible, Merge Sort's animation shifts values in place instead of using its O(n) buffer; the comparisons are the same.

**Swaps** counts the times a value moved ahead of others: an exchange of two elements or, in Merge Sort, a value from the right half inserted in front of the rest of the left half. **Animation time** depends mostly on the speed slider, so compare algorithms by comparisons and swaps instead.

Each algorithm emits coloured visual states:

- **Orange** — two elements being compared
- **Red** — elements that just moved
- **Purple** — the current pivot (Quick Sort only)
- **Green** — element in its final position. Insertion Sort has none until it finishes, and Merge Sort none until its last merge
- **Blue** — untouched element

---

### Animation Speed

```
Speed slider value (1–10) → delay per step
Speed 1  → 460 ms   (very slow, educational)
Speed 5  → 260 ms   (medium)
Speed 10 →  10 ms   (fast, 100 steps/s)

formula: delayMs = 510 - (speed × 50), floored at 10 ms
```

---

## Tech Stack

| Component | Library / Version |
|---|---|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose (BOM 2024.09.00) |
| Design system | Material 3 |
| Architecture | MVVM + Clean Architecture |
| Async | Kotlin Coroutines 1.8.1 + Flow |
| State | `StateFlow` / `collectAsStateWithLifecycle` |
| Build | Android Gradle Plugin 8.5.2 · Gradle 8.9 |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 35 (Android 15) |

---

## Testing

### Unit Tests (`src/test`) — 105 cases

| Test class | Cases | Coverage |
|---|---|---|
| `SortingAlgorithmContractTest` | 20 | 4 rules × 5 algorithms, over fixed and random arrays: ends sorted, every frame holds the input values, green means final, no swaps on sorted input |
| `BubbleSortTest` | 12 | Correctness, states, edge cases, early exit |
| `SelectionSortTest` | 8 | Correctness, states, edge cases |
| `InsertionSortTest` | 10 | Correctness, edge cases, exact counts |
| `MergeSortTest` | 11 | Correctness, edge cases, highlighted bars match the caption, swap count |
| `QuickSortTest` | 9 | Correctness, pivot state, edge cases |
| `SortingViewModelTest` | 35 | Full sorts, pause, reset, timer, algorithm switching, guards while running |

Algorithm tests collect the whole flow with `toList()`; ViewModel tests run on a virtual clock, so none of them wait for real delays.

### Instrumented Tests (`src/androidTest`)

`SortingScreenTest` has Compose UI tests for the algorithm chips, buttons, size slider, legend, stats and the chart's screen reader description.

### Run Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests (requires connected device / emulator)
./gradlew connectedAndroidTest
```

---

## Build & Run

```bash
git clone https://github.com/vivekpanchal/sortingvisualiser.git
cd sortingvisualiser
./gradlew assembleDebug
# or open in Android Studio and click Run
```

Requires **Android Studio Ladybug** (2024.2+) or later with Kotlin 2.0 plugin support.

---

## Project Structure at a Glance

```
SortingVisualiser/
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/vivek/sortingvisualiser/
│       │   │   ├── MainActivity.kt
│       │   │   ├── domain/
│       │   │   │   ├── model/          (4 files)
│       │   │   │   └── algorithm/      (6 files)
│       │   │   └── presentation/
│       │   │       ├── model/          (1 file)
│       │   │       ├── viewmodel/      (1 file)
│       │   │       └── ui/
│       │   │           ├── theme/      (3 files)
│       │   │           ├── components/ (5 files)
│       │   │           └── screen/     (1 file)
│       │   └── res/values/
│       ├── test/                       (7 unit test files)
│       └── androidTest/                (2 instrumented test files)
├── build.gradle
└── settings.gradle
```
