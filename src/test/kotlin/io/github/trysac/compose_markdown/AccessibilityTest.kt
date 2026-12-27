package io.github.trysac.compose_markdown

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AccessibilityTest {
    @Test
    fun `heading is prefixed appropriately`() {
        val blocks = Markdown.parse("## Title")
        val text = accessibilityText(blocks)
        assertEquals("Heading level 2: Title", text)
    }

    @Test
    fun `link is rendered as text comma link`() {
        val blocks = Markdown.parse("[example](https://example.com)")
        val text = accessibilityText(blocks)
        assertEquals("example, link", text)
    }

    @Test
    fun `mailto link is kept and read as text comma link`() {
        val blocks = Markdown.parse("[text](mailto:someone@example.com)")
        val p = blocks[0] as Paragraph
        assertEquals("text", p.text)
        assertEquals(1, p.spans.size)
        assertEquals(Link("mailto:someone@example.com"), p.spans[0].style)
        assertEquals("text, link", accessibilityText(blocks))
    }

    @Test
    fun `image renders alt text comma image`() {
        val blocks = Markdown.parse("![Alt text](https://img.com/a.png)")
        val text = accessibilityText(blocks)
        assertEquals("Alt text, image", text)
    }

    @Test
    fun `mixed block document`() {
        val input = "# Heading\nSome **bold** and [link](https://x.com)\n- item1\n- item2"
        val blocks = Markdown.parse(input)
        val text = accessibilityText(blocks)
        val expected = "Heading level 1: Heading\nSome bold and link, link\n• item1\n• item2"
        assertEquals(expected, text)
    }
}
