package com.zerolooksgood

import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.math.ceil
import kotlin.math.pow

fun main() {
    val stopwatch = Stopwatch()
    val start = 1
    val end = Int.MAX_VALUE

    stopwatch.start()
    val workers = maxOf(1, Runtime.getRuntime().availableProcessors() - 1)
    println ("Found $workers available workers")
    val chunks = splitWorkload(start, end, workers * 8)
    val executor = Executors.newFixedThreadPool(workers)
    val setupTime = stopwatch.timeElapsedNanoseconds()
    var result: Int

    try {

        val tasks = chunks.map { chunk ->
            Callable {
                countPrimes(chunk.first, chunk.last)
            }
        }

        val results = executor.invokeAll(tasks)

        result = results.sumOf { it.get() }

    } finally {
        executor.shutdown()
    }

    stopwatch.stop()
    println("Counted all primes between $start and $end in ${stopwatch.timeElapsed(stopwatch.timeElapsedNanoseconds() - setupTime)}, found $result")
    println("Total time elapsed: ${stopwatch.timeElapsed()}")
}

fun isPrime(number: Int): Boolean {

    if (number < 2) return false
    if (number == 2 || number == 3) return true
    if (number % 2 == 0 || number % 3 == 0) return false

    var currentNumber = 5

    while (currentNumber <= number / currentNumber) {

        if (number % currentNumber == 0 ||
            number % (currentNumber + 2) == 0) {
            return false
        }

        currentNumber += 6
    }

    return true
}


fun countPrimes(startNumber: Int, endNumber: Int): Int {
    val stopwatch = Stopwatch()
    stopwatch.start()

    var totalPrimes = 0

    for (i in startNumber..endNumber) {
        if (isPrime(i)) {
            totalPrimes++
        }
    }

    stopwatch.stop()
    println("Counted all primes between $startNumber and $endNumber in ${stopwatch.timeElapsed()}, found $totalPrimes")

    return totalPrimes
}

fun splitWorkload(start: Int, end: Int, chunks: Int): List<IntRange> {
    val stopwatch = Stopwatch()
    stopwatch.start()

    if (start > end) return emptyList()
    if (end < 2) return listOf(start..end)

    val totalNumbers = end.toLong() - start + 1
    val chunkCount = minOf(chunks.toLong(), totalNumbers).toInt()

    val startWork = (2.0 / 3.0) * maxOf(start.toDouble(), 2.0).pow(1.5)
    val endWork = (2.0 / 3.0) * (end.toDouble() + 1).pow(1.5)

    val totalWork = endWork - startWork

    val result = mutableListOf<IntRange>()
    var chunkStart = start.toLong()

    for (i in 1 until chunkCount) {

        val targetWork = startWork + totalWork * i / chunkCount

        var boundary = ceil((1.5 * targetWork).pow(2.0 / 3.0)).toLong()

        boundary = boundary.coerceIn(
            chunkStart + 1,
            end.toLong() + 1 - (chunkCount - i)
        )

        result.add(chunkStart.toInt()..(boundary - 1).toInt())

        chunkStart = boundary
    }

    result.add(chunkStart.toInt()..end)

    stopwatch.stop()
    println("Calculated and balanced workload in ${stopwatch.timeElapsed()}, total chunks: $chunks")

    return result
}