package com.example.assignment01.logic

import com.example.assignment01.model.Cell
import com.example.assignment01.utilities.Constants

class GameManager(private val lifeCount: Int = 3) {

    // road[row][lane] - what is in that cell.
    // row 0 is the top of the road, the car drives below the last row.
    private val road: Array<Array<Cell>> =
        Array(Constants.GameLogic.ROWS) { emptyRow() }

    // number of steps since the game started:
    var ticks: Int = 0
        private set

    var carLane: Int = Constants.GameLogic.START_LANE
        private set

    var crashes: Int = 0
        private set

    var coins: Int = 0
        private set

    val livesLeft: Int
        get() = lifeCount - crashes

    val isGameOver: Boolean
        get() = crashes == lifeCount

    // odometer, in meters:
    val distance: Int
        get() = ticks * Constants.GameLogic.METERS_PER_TICK

    val score: Int
        get() = distance + coins * Constants.GameLogic.COIN_VALUE

    // flat copy of the matrix, row after row (for onSaveInstanceState):
    val roadState: IntArray
        get() = road.flatMap { row -> row.map { it.ordinal } }.toIntArray()

    fun getCell(row: Int, lane: Int): Cell = road[row][lane]

    fun moveLeft() {
        if (carLane > 0)
            carLane--
    }

    fun moveRight() {
        if (carLane < Constants.GameLogic.LANES - 1)
            carLane++
    }

    /**
     * Moves the road one step down.
     * @return what the car met in this step.
     */
    fun tick(): Cell {
        val lastRow = Constants.GameLogic.ROWS - 1
        ticks++

        // the last row now reaches the car row:
        val hit = road[lastRow][carLane]
        when (hit) {
            Cell.OBSTACLE -> crashes++
            Cell.COIN -> coins++
            Cell.EMPTY -> {}
        }

        // every row moves one row down, a new row enters on top:
        for (row in lastRow downTo 1)
            road[row] = road[row - 1]
        road[0] = generateRow()

        return hit
    }

    private fun emptyRow(): Array<Cell> = Array(Constants.GameLogic.LANES) { Cell.EMPTY }

    // At most one obstacle and one coin in a row, so there is always a way to pass.
    private fun generateRow(): Array<Cell> {
        val row = emptyRow()
        // the first two lanes of a shuffled list are random and never the same:
        val lanes = (0 until Constants.GameLogic.LANES).shuffled()

        if (ticks % Constants.GameLogic.OBSTACLE_INTERVAL == 0)
            row[lanes[0]] = Cell.OBSTACLE
        if (ticks % Constants.GameLogic.COIN_INTERVAL == 0)
            row[lanes[1]] = Cell.COIN

        return row
    }

    fun restore(carLane: Int, crashes: Int, coins: Int, ticks: Int, roadState: IntArray?) {
        this.carLane = carLane.coerceIn(0, Constants.GameLogic.LANES - 1)
        this.crashes = crashes.coerceIn(0, lifeCount)
        this.coins = coins
        this.ticks = ticks
        if (roadState == null || roadState.size != Constants.GameLogic.ROWS * Constants.GameLogic.LANES)
            return // nothing saved, keep an empty road
        for (row in 0 until Constants.GameLogic.ROWS)
            for (lane in 0 until Constants.GameLogic.LANES)
                road[row][lane] = Cell.entries[roadState[row * Constants.GameLogic.LANES + lane]]
    }
}
