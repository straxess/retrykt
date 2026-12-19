package io.github.straxess.retrykt.backoff

import io.github.straxess.retrykt.backoff.SequencedBackoff.Mode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Duration.Companion.seconds

class SequencedBackoffTest {

    @Test
    fun `returns configured delays in order`() {
        val backoff = SequencedBackoff(listOf(Duration.ZERO, 100.milliseconds, 1.seconds))

        assertDelays(backoff, listOf(Duration.ZERO, 100.milliseconds, 1.seconds))
    }

    @Test
    fun `repeats the last delay by default`() {
        val backoff = SequencedBackoff(listOf(1.seconds, 10.nanoseconds))

        assertDelays(backoff, listOf(1.seconds, 10.nanoseconds, 10.nanoseconds, 10.nanoseconds))
    }

    @Test
    fun `cycles through the delays when configured`() {
        val backoff = SequencedBackoff(listOf(1.days, 2.days, 1.days), Mode.CYCLE)

        assertDelays(backoff, listOf(1.days, 2.days, 1.days, 1.days, 2.days, 1.days, 1.days, 2.days, 1.days))
    }

    @Test
    fun `repeats a single configured delay`() {
        val backoff = SequencedBackoff(listOf(1.seconds))

        assertDelays(backoff, listOf(1.seconds, 1.seconds))
    }

    @Test
    fun `throws IllegalArgumentException for negative delays`() {
        assertFailsWith<IllegalArgumentException> {
            SequencedBackoff(listOf((-10).days, 1.days))
        }
        assertFailsWith<IllegalArgumentException> {
            SequencedBackoff(listOf(1.days, (-10).days))
        }
    }

    @Test
    fun `throws IllegalArgumentException for infinite delays`() {
        assertFailsWith<IllegalArgumentException> {
            SequencedBackoff(listOf(Duration.INFINITE, 1.days))
        }
        assertFailsWith<IllegalArgumentException> {
            SequencedBackoff(listOf(1.days, Duration.INFINITE))
        }
    }

    @Test
    fun `throws IllegalArgumentException for an empty sequence`() {
        assertFailsWith<IllegalArgumentException> {
            SequencedBackoff(emptyList())
        }
    }

    @Test
    fun `copies the configured delays`() {
        val delays = mutableListOf(1.seconds, 2.seconds)
        val backoff = SequencedBackoff(delays)
        delays.clear()

        assertDelays(backoff, listOf(1.seconds, 2.seconds, 2.seconds))
    }

    private fun assertDelays(backoff: SequencedBackoff, expectedDelays: List<Duration>) {
        expectedDelays.forEachIndexed { index, expectedDelay ->
            val attempt = index + 1
            val context = BackoffContext(attempt, expectedDelays.getOrNull(index - 1))
            assertEquals(expectedDelay, backoff.calculateDelay(context), "Delay after attempt $attempt")
        }
    }
}
