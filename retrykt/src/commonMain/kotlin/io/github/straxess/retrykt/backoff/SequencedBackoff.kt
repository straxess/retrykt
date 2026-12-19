package io.github.straxess.retrykt.backoff

import io.github.straxess.retrykt.internal.requireFiniteNonNegative
import kotlin.time.Duration

/**
 * Uses the configured delays in order, starting with the first element before the first retry.
 *
 * After the last delay, [Mode.REPEAT_LAST] keeps using it (the default),
 * while [Mode.CYCLE] starts again from the first element.
 *
 * @param delays A non-empty list of delays in retry order. The list is copied during construction.
 * @throws IllegalArgumentException if the list is empty or any delay is negative or infinite.
 */
public class SequencedBackoff(
    delays: List<Duration>,
    public val mode: Mode = Mode.REPEAT_LAST,
) : Backoff {

    public val delays: List<Duration> = delays.toList()

    override fun calculateDelay(context: BackoffContext): Duration {
        val index = context.attempt - 1
        return delays.getOrElse(index) {
            when (mode) {
                Mode.REPEAT_LAST -> delays.last()
                Mode.CYCLE -> delays[index % delays.size]
            }
        }
    }

    init {
        require(this.delays.isNotEmpty()) { "delays must not be empty." }
        this.delays.forEachIndexed { index, duration ->
            requireFiniteNonNegative(duration, "delay at index $index")
        }
    }

    public enum class Mode {
        REPEAT_LAST,
        CYCLE,
    }
}
