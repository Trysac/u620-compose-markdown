package io.github.trysac.compose_markdown

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PerformanceTest {
    @Test
    fun `long marker runs finish in linear time`() {
        val input = "*".repeat(100000)
        val start = System.nanoTime()
        val blocks = Markdown.parse(input)
        val elapsedMs = (System.nanoTime() - start) / 1_000_000
        assertTrue(elapsedMs < 2000, "Parsing took $elapsedMs ms")
        assertTrue(blocks.size == 1)
    }

    @Test
    fun `adversarial single marker runs finish in linear time`() {
        val inputs =
            listOf(
                "~".repeat(100_000),
                "[".repeat(100_000),
                "[a".repeat(50_000),
                "[x](".repeat(25_000),
            )
        for (input in inputs) {
            val start = System.nanoTime()
            Markdown.parse(input)
            val elapsedMs = (System.nanoTime() - start) / 1_000_000
            assertTrue(elapsedMs < 2000, "Parsing took $elapsedMs ms for length ${input.length}")
        }
    }
}
