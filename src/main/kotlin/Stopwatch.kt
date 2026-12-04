package com.zerolooksgood

import kotlin.time.Duration.Companion.nanoseconds

class Stopwatch {

    private var startTime: Long = 0
    private var endTime: Long = 0
    private var running = false

    fun start() {
        startTime = System.nanoTime()
        running = true
    }

    fun stop() {
        endTime = System.nanoTime()
        running = false
    }

    fun timeElapsedNanoseconds(): Long {
        return (if (running) System.nanoTime() else endTime) - startTime
    }

    fun timeElapsed(timeToConvert: Long = timeElapsedNanoseconds()): String {
        val timeElapsed = timeToConvert.nanoseconds

        val hoursElapsed = timeElapsed.inWholeHours
        val minutesElapsed = timeElapsed.inWholeMinutes % 60
        val secondsElapsed = timeElapsed.inWholeSeconds % 60
        val millisecondsElapsed = timeElapsed.inWholeMilliseconds % 1000

        return when {
            hoursElapsed > 0 -> "%02dh %02dm %02ds %03dms".format(hoursElapsed, minutesElapsed, secondsElapsed, millisecondsElapsed)
            minutesElapsed > 0 -> "%02dm %02ds %03dms".format(minutesElapsed, secondsElapsed, millisecondsElapsed)
            secondsElapsed > 0 -> "%02ds %03dms".format(secondsElapsed, millisecondsElapsed)
            millisecondsElapsed > 0 -> "%03dms".format(millisecondsElapsed)
            else -> "<0.5ms"
        }

    }
}