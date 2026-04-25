package com.sudokustudio.domain

enum class SudokuDifficulty(
    val label: String,
    val clueRange: IntRange,
    val playerDescription: String,
    val generationGoal: String,
) {
    Easy(
        label = "Easy",
        clueRange = 40..46,
        playerDescription = "A generous grid with many anchors and low-pressure solving.",
        generationGoal = "40-46 clues with a single verified solution.",
    ),
    Medium(
        label = "Medium",
        clueRange = 34..39,
        playerDescription = "Balanced progress with more scanning and candidate work.",
        generationGoal = "34-39 clues with a single verified solution.",
    ),
    Hard(
        label = "Hard",
        clueRange = 29..33,
        playerDescription = "Fewer givens, tighter deductions, and more note-driven play.",
        generationGoal = "29-33 clues with a single verified solution.",
    ),
    Expert(
        label = "Expert",
        clueRange = 25..28,
        playerDescription = "Sparse starts for careful solvers who want a demanding board.",
        generationGoal = "25-28 clues with a single verified solution.",
    ),
    ;

    val emptyCellRange: IntRange
        get() = (ClassicSudokuRules.CellCount - clueRange.last)..(ClassicSudokuRules.CellCount - clueRange.first)

    fun acceptsClueCount(clueCount: Int): Boolean = clueCount in clueRange
}

data class SudokuPuzzle(
    val id: String,
    val difficulty: SudokuDifficulty,
    val ruleSetId: String,
    val givens: List<Int>,
    val solution: List<Int>,
) {
    init {
        require(givens.size == ClassicSudokuRules.CellCount) { "Puzzle givens must contain 81 cells." }
        require(solution.size == ClassicSudokuRules.CellCount) { "Puzzle solution must contain 81 cells." }
        require(ruleSetId == ClassicSudokuRules.id) { "Unsupported rule set: $ruleSetId." }
        require(givens.all { it in 0..ClassicSudokuRules.Size }) { "Givens must use digits 0..9." }
        require(solution.all { it in 1..ClassicSudokuRules.Size }) { "Solution must use digits 1..9." }
        require(ClassicSudokuRules.isSolved(solution)) { "Puzzle solution must be a solved classic Sudoku grid." }
        require(ClassicSudokuRules.conflictingIndices(givens).isEmpty()) { "Puzzle givens must not conflict." }
        require(
            givens.indices.all { index ->
                givens[index] == 0 || givens[index] == solution[index]
            }
        ) {
            "Every given clue must match the puzzle solution."
        }
    }

    val clueCount: Int
        get() = givens.count { it != 0 }

    fun isGiven(index: Int): Boolean = givens[index] != 0
}
