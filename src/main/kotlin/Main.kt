package com.zerolooksgood

import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.math.sqrt

/*
    !!NOTICE!!
    This is all vibecoded.
    This is purely a display of how fast it could be done, whilst the master branch is how fast I could do it.
    !!NOTICE!!
*/

fun main() {
    val stopwatch = Stopwatch()
    val start = 1
    val end = Int.MAX_VALUE

    stopwatch.start()

    val workers = maxOf(1, Runtime.getRuntime().availableProcessors() - 1)
    println("Found $workers available workers")

    val basePrimes = generateBasePrimes(sqrt(end.toDouble()).toInt())

    println("Generated ${basePrimes.size} base primes")

    val chunks = splitWorkload(start, end, workers * 8)

    val executor = Executors.newFixedThreadPool(workers)

    val setupTime = stopwatch.timeElapsedNanoseconds()

    var result: Int

    try {
        val tasks = chunks.map { chunk ->
            Callable {
                countPrimes(chunk.first, chunk.last, basePrimes)
            }
        }

        val results = executor.invokeAll(tasks)

        result = results.sumOf { it.get() }

    } finally {
        executor.shutdown()
    }

    stopwatch.stop()

    println(
        "Counted all primes between $start and $end in " +
                "${stopwatch.timeElapsed(stopwatch.timeElapsedNanoseconds() - setupTime)}, " +
                "found $result"
    )

    println("Total time elapsed: ${stopwatch.timeElapsed()}")
}

fun generateBasePrimes(limit: Int): IntArray {
    val stopwatch = Stopwatch()
    stopwatch.start()

    val isComposite = BooleanArray(limit + 1)

    for (i in 2..sqrt(limit.toDouble()).toInt()) {
        if (!isComposite[i]) {
            var multiple = i * i

            while (multiple <= limit) {
                isComposite[multiple] = true
                multiple += i
            }
        }
    }

    val primes = (2..limit)
        .filter { !isComposite[it] }
        .toIntArray()

    stopwatch.stop()

    println(
        "Generated base primes up to $limit in ${stopwatch.timeElapsed()}"
    )

    return primes
}

fun countPrimes(
    startNumber: Int,
    endNumber: Int,
    basePrimes: IntArray
): Int {
    val stopwatch = Stopwatch()
    stopwatch.start()

    var totalPrimes = if (startNumber <= 2 && endNumber >= 2) 1 else 0

    val firstOdd = maxOf(startNumber, 3).let {
        if (it % 2 == 0) it + 1 else it
    }

    if (firstOdd <= endNumber) {

        val size = ((endNumber.toLong() - firstOdd) / 2 + 1).toInt()

        val isComposite = BooleanArray(size)

        for (prime in basePrimes) {

            if (prime == 2) continue

            val p = prime.toLong()
            val primeSquared = p * p

            if (primeSquared > endNumber.toLong()) break

            val firstMultiple = maxOf(
                primeSquared,
                ((firstOdd.toLong() + p - 1) / p) * p
            )

            var multiple = if (firstMultiple % 2 == 0L) {
                firstMultiple + p
            } else {
                firstMultiple
            }

            while (multiple <= endNumber.toLong()) {

                val index = ((multiple - firstOdd) / 2).toInt()

                isComposite[index] = true

                multiple += 2 * p
            }
        }

        for (composite in isComposite) {
            if (!composite) {
                totalPrimes++
            }
        }
    }

    stopwatch.stop()

    println(
        "Counted all primes between $startNumber and $endNumber " +
                "in ${stopwatch.timeElapsed()}, found $totalPrimes"
    )

    return totalPrimes
}

fun splitWorkload(
    start: Int,
    end: Int,
    chunks: Int
): List<IntRange> {
    val stopwatch = Stopwatch()
    stopwatch.start()

    if (start > end) return emptyList()

    require(chunks > 0) { "Number of chunks must be positive" }

    val totalNumbers = end.toLong() - start + 1

    val chunkCount = minOf(chunks.toLong(), totalNumbers).toInt()

    val chunkSize = totalNumbers / chunkCount
    val remainder = totalNumbers % chunkCount

    val result = mutableListOf<IntRange>()

    var chunkStart = start.toLong()

    for (i in 0 until chunkCount) {

        val currentSize = chunkSize + if (i < remainder) 1 else 0

        val chunkEnd = chunkStart + currentSize - 1

        result.add(chunkStart.toInt()..chunkEnd.toInt())

        chunkStart = chunkEnd + 1
    }

    stopwatch.stop()

    println(
        "Calculated and balanced workload in ${stopwatch.timeElapsed()}, " +
                "total chunks: ${result.size}"
    )

    return result
}