package io.github.trysac.compose_markdown

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DocumentedDifferencesTest {
    @Test
    fun `documentedDifferences`() {
        // 1. Raw HTML is shown as literal text.
        val htmlParagraph = Markdown.parse("<b>a</b>")[0] as Paragraph
        assertEquals("<b>a</b>", htmlParagraph.text)
        assertTrue(htmlParagraph.spans.isEmpty())

        // 2. Only https, http and mailto links are allowed; others become plain text.
        val safe = Markdown.parse("[a](https://example.com) [b](http://example.com) [c](mailto:x@example.com)")
        val safeParagraph = safe[0] as Paragraph
        assertEquals("a b c", safeParagraph.text)
        assertEquals(3, safeParagraph.spans.size)
        assertTrue(safeParagraph.spans.all { it.style is Link })
        val unsafe =
            listOf(
                "[x](javascript:alert(1))",
                "[x](JaVaScRiPt:alert(1))",
                "[x]( javascript : alert(1) )",
            )
        for (doc in unsafe) {
            val p = Markdown.parse(doc)[0] as Paragraph
            assertEquals("x", p.text)
            assertTrue(p.spans.isEmpty())
        }

        // 3. Images are replaced by their alternative text.
        val image = Markdown.parse("![Alt text](https://img.com/a.png)")[0] as Paragraph
        assertEquals("Alt text", image.text)
        assertEquals(1, image.spans.size)
        assertTrue(image.spans[0].style is Image)

        // 4. Code blocks preserve the exact source.
        val code = Markdown.parse("```kotlin\nval x = 1\n```")[0] as CodeBlock
        assertEquals("kotlin", code.language)
        assertEquals("val x = 1", code.code)
        assertEquals("val x = 1", code.tokens.joinToString("") { it.text })

        // 5. List items are a single paragraph each.
        val bullets = Markdown.parse("- one\n- two")[0] as BulletList
        assertEquals(2, bullets.items.size)
        for (item in bullets.items) {
            assertEquals(1, item.size)
            assertTrue(item[0] is Paragraph)
        }
        val ordered = Markdown.parse("1. one\n2. two")[0] as OrderedList
        assertEquals(2, ordered.items.size)
        for (item in ordered.items) {
            assertEquals(1, item.size)
            assertTrue(item[0] is Paragraph)
        }

        // 6. Table alignment syntax is accepted but ignored.
        val table = Markdown.parse("| a | b |\n| :--- | ---: |\n| 1 | 2 |")[0] as Table
        assertEquals(listOf("a", "b"), table.headers.map { it.text })
        assertEquals(listOf("1", "2"), table.rows[0].map { it.text })

        // 7. Nesting beyond maxNesting is rendered literally.
        val nested = Markdown.parse("**a *b* c**", maxNesting = 1)[0] as Paragraph
        assertEquals("**a *b* c**", nested.text)
        assertTrue(nested.spans.isEmpty())

        // 8. Soft line breaks are joined with a single space.
        val soft = Markdown.parse("line one\nline two")[0] as Paragraph
        assertEquals("line one line two", soft.text)
    }

    @Test
    fun `documentedDifferences - raw HTML shown as text`() {
        val blocks = Markdown.parse("<b>a</b>")
        val p = blocks[0] as Paragraph
        assertEquals("<b>a</b>", p.text)
        assertTrue(p.spans.isEmpty())
    }

    @Test
    fun `documentedDifferences - unsafe links become text`() {
        val unsafe =
            listOf(
                "[x](javascript:alert(1))",
                "[x](JaVaScRiPt:alert(1))",
                "[x]( javascript : alert(1) )",
            )
        for (doc in unsafe) {
            val blocks = Markdown.parse(doc)
            val p = blocks[0] as Paragraph
            assertEquals("x", p.text)
            assertTrue(p.spans.isEmpty())
        }
    }

    @Test
    fun `documentedDifferences - code blocks always preserved exactly`() {
        val input = "```kotlin\nval x = 1\n```"
        val blocks = Markdown.parse(input)
        val cb = blocks[0] as CodeBlock
        assertEquals("kotlin", cb.language)
        assertEquals("val x = 1", cb.code)
        assertEquals("val x = 1", cb.tokens.joinToString("") { it.text })
    }
}
