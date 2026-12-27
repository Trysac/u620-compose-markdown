package io.github.trysac.compose_markdown

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HighlightTest {
    @Test
    fun `highlights kotlin code`() {
        val code = "fun main() {\n    val x = 1\n    // comment\n    val s = \"hello\"\n}"
        val tokens = highlight("kotlin", code)
        assertEquals(code, tokens.joinToString("") { it.text })
        assertTrue(tokens.any { it.type == TokenType.KEYWORD && it.text == "fun" })
        assertTrue(tokens.any { it.type == TokenType.KEYWORD && it.text == "val" })
        assertTrue(tokens.any { it.type == TokenType.NUMBER && it.text == "1" })
        assertTrue(tokens.any { it.type == TokenType.COMMENT && it.text.startsWith("//") })
        assertTrue(tokens.any { it.type == TokenType.STRING && it.text == "\"hello\"" })
    }

    @Test
    fun `handles block comments and multi-line strings`() {
        val code = "/* multi\nline */\nval s = \"\"\"triple\nstring\"\"\""
        val tokens = highlight("kotlin", code)
        assertEquals(code, tokens.joinToString("") { it.text })
        assertTrue(tokens.any { it.type == TokenType.COMMENT && it.text.startsWith("/*") })
        assertTrue(tokens.any { it.type == TokenType.STRING })
    }

    @Test
    fun `unknown language still tokenizes plain and basic`() {
        val code = "var x = 42"
        val tokens = highlight("", code)
        assertEquals(code, tokens.joinToString("") { it.text })
        assertTrue(tokens.any { it.type == TokenType.PLAIN && it.text == "x" })
        assertTrue(tokens.any { it.type == TokenType.NUMBER })
    }

    private fun assertTrue(condition: Boolean) {
        org.junit.jupiter.api.Assertions
            .assertTrue(condition)
    }
}
