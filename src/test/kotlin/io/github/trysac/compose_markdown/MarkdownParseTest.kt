package io.github.trysac.compose_markdown

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class MarkdownParseTest {
    @Test
    fun `parses headings`() {
        val blocks = Markdown.parse("# Title\n## Subtitle")
        assertEquals(2, blocks.size)
        val h1 = blocks[0] as Heading
        assertEquals(1, h1.level)
        assertEquals("Title", h1.text)
        val h2 = blocks[1] as Heading
        assertEquals(2, h2.level)
        assertEquals("Subtitle", h2.text)
    }

    @Test
    fun `parses paragraph with bold span`() {
        val blocks = Markdown.parse("**a** b")
        assertEquals(1, blocks.size)
        val p = blocks[0] as Paragraph
        assertEquals("a b", p.text)
        assertEquals(1, p.spans.size)
        val span = p.spans[0]
        assertEquals(0, span.start)
        assertEquals(1, span.end)
        assertEquals(Bold, span.style)
    }

    @Test
    fun `parses all inline styles`() {
        val input = "**bold** *italic* ~~strike~~ `code` [link](https://example.com) ![alt](https://img.com/x.png)"
        val blocks = Markdown.parse(input)
        val p = blocks[0] as Paragraph
        assertEquals("bold italic strike code link alt", p.text)
        // expected spans: bold, italic, strike, code, link, image (with alt as text)
        assertEquals(6, p.spans.size)
        assertTrue(p.spans.any { it.style == Bold })
        assertTrue(p.spans.any { it.style == Italic })
        assertTrue(p.spans.any { it.style == Strikethrough })
        assertTrue(p.spans.any { it.style == InlineCode })
        assertTrue(p.spans.any { it.style is Link })
        assertTrue(p.spans.any { it.style is Image })
    }

    @Test
    fun `raw HTML is shown as text`() {
        val blocks = Markdown.parse("<b>a</b>")
        val p = blocks[0] as Paragraph
        assertEquals("<b>a</b>", p.text)
        assertTrue(p.spans.isEmpty())
    }

    @Test
    fun `unsafe links become plain text`() {
        val input = "[x](javascript:alert(1)) [y](JaVaScRiPt:alert(1)) [z]( javascript : alert(1) )"
        val blocks = Markdown.parse(input)
        val p = blocks[0] as Paragraph
        assertEquals("x y z", p.text)
        assertTrue(p.spans.isEmpty())
    }

    @Test
    fun `nested formatting up to maxNesting`() {
        val input = "**bold *italic* bold**"
        val p = Markdown.parse(input)[0] as Paragraph
        assertEquals("bold italic bold", p.text)
        // There should be a bold span containing the whole text, and an italic span inside
        assertEquals(2, p.spans.size)
        assertTrue(p.spans.any { it.style == Bold })
        assertTrue(p.spans.any { it.style == Italic })
    }

    @Test
    fun `exceeding maxNesting treats markers as literal`() {
        val input = "**a *b* c**"
        val p = Markdown.parse(input, maxNesting = 1)[0] as Paragraph
        assertEquals("**a *b* c**", p.text)
        assertTrue(p.spans.isEmpty())
    }

    @Test
    fun `parses fenced code block with language`() {
        val input = "```kotlin\nval x = 1\n```"
        val blocks = Markdown.parse(input)
        assertEquals(1, blocks.size)
        val codeBlock = blocks[0] as CodeBlock
        assertEquals("kotlin", codeBlock.language)
        assertEquals("val x = 1", codeBlock.code)
    }

    @Test
    fun `parses bullet list`() {
        val input = "- item1\n- item2\n* item3"
        val blocks = Markdown.parse(input)
        assertEquals(1, blocks.size)
        val list = blocks[0] as BulletList
        assertEquals(3, list.items.size)
        assertEquals("item1", (list.items[0][0] as Paragraph).text)
        assertEquals("item2", (list.items[1][0] as Paragraph).text)
        assertEquals("item3", (list.items[2][0] as Paragraph).text)
    }

    @Test
    fun `parses ordered list with start number`() {
        val input = "3. item1\n4. item2"
        val blocks = Markdown.parse(input)
        val list = blocks[0] as OrderedList
        assertEquals(3, list.start)
        assertEquals(2, list.items.size)
        assertEquals("item1", (list.items[0][0] as Paragraph).text)
    }

    @Test
    fun `parses block quote`() {
        val input = "> quoted text\n> more"
        val blocks = Markdown.parse(input)
        val quote = blocks[0] as Quote
        val inner = quote.content[0] as Paragraph
        assertEquals("quoted text more", inner.text)
    }

    @Test
    fun `parses thematic break`() {
        val input = "before\n---\nafter"
        val blocks = Markdown.parse(input)
        assertEquals(3, blocks.size)
        assertTrue(blocks[1] is Rule)
    }

    @Test
    fun `parses table`() {
        val input = "| Name | Age |\n| --- | --- |\n| Alice | 30 |\n| Bob | 25 |"
        val blocks = Markdown.parse(input)
        assertEquals(1, blocks.size)
        val table = blocks[0] as Table
        assertEquals(2, table.headers.size)
        assertEquals("Name", table.headers[0].text)
        assertEquals("Age", table.headers[1].text)
        assertEquals(2, table.rows.size)
        assertEquals("Alice", table.rows[0][0].text)
        assertEquals("30", table.rows[0][1].text)
    }

    @Test
    fun `empty input returns empty list`() {
        assertEquals(emptyList<Block>(), Markdown.parse(""))
    }

    @Test
    fun `malformed constructs are rendered as text`() {
        val input = "**unclosed *still unclosed ~~unclosed `unclosed [unclosed"
        val blocks = Markdown.parse(input)
        val p = blocks[0] as Paragraph
        assertTrue(p.spans.isEmpty())
        assertEquals(input, p.text)
    }

    @Test
    fun `deeply nested block quotes do not overflow the stack`() {
        val input = ">".repeat(100_000)
        val blocks = Markdown.parse(input)
        assertTrue(blocks.isNotEmpty())
    }

    @Test
    fun `long marker runs finish in linear time`() {
        val input = "*".repeat(100000)
        val start = System.nanoTime()
        val blocks = Markdown.parse(input)
        val elapsed = (System.nanoTime() - start) / 1_000_000 // ms
        assertEquals(1, blocks.size)
        assertTrue(elapsed < 2000, "Parsing took $elapsed ms")
    }

    private fun assertTrue(
        condition: Boolean,
        message: String? = null,
    ) {
        org.junit.jupiter.api.Assertions
            .assertTrue(condition, message)
    }
}
