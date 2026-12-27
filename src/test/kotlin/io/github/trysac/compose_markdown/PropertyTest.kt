package io.github.trysac.compose_markdown

import net.jqwik.api.ForAll
import net.jqwik.api.Property
import net.jqwik.api.constraints.AlphaChars
import net.jqwik.api.constraints.StringLength
import org.commonmark.node.AbstractVisitor
import org.commonmark.node.Node
import org.commonmark.parser.Parser
import org.junit.jupiter.api.Assertions.assertEquals
import org.commonmark.node.Heading as CMHeading
import org.commonmark.node.Paragraph as CMParagraph
import org.commonmark.node.Text as CMText

class PropertyTest {
    private val commonmarkParser = Parser.builder().build()

    @Property(tries = 100)
    fun `text and headings match commonmark for supported subset`(
        @ForAll @AlphaChars @StringLength(max = 50) text: String,
    ) {
        val supportedDoc =
            if (text.isEmpty()) {
                text
            } else {
                "# $text\n\n**$text** *$text* [link](https://example.com)"
            }
        val blocks = Markdown.parse(supportedDoc)
        val cmDoc = commonmarkParser.parse(supportedDoc)

        val myHeadings = blocks.filterIsInstance<Heading>().map { it.text }
        val myParagraphs = blocks.filterIsInstance<Paragraph>().map { it.text }

        val cmHeadings = mutableListOf<String>()
        val cmParagraphs = mutableListOf<String>()
        cmDoc.accept(
            object : AbstractVisitor() {
                override fun visit(heading: CMHeading) {
                    cmHeadings.add(plainText(heading))
                    visitChildren(heading)
                }

                override fun visit(paragraph: CMParagraph) {
                    cmParagraphs.add(plainText(paragraph))
                    visitChildren(paragraph)
                }
            },
        )

        assertEquals(cmHeadings, myHeadings)
        assertEquals(cmParagraphs, myParagraphs)
    }

    private fun plainText(node: Node): String {
        val sb = StringBuilder()
        node.accept(
            object : AbstractVisitor() {
                override fun visit(text: CMText) {
                    sb.append(text.literal)
                }
            },
        )
        return sb.toString()
    }
}
