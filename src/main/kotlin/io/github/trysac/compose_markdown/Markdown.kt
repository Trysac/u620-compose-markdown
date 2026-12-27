package io.github.trysac.compose_markdown

/**
 * Entry point for parsing Markdown text into a tree of [Block]s.
 *
 * The parser supports a safe subset of CommonMark, including headings, paragraphs,
 * fenced code blocks, bullet and ordered lists, block quotes, thematic breaks, and
 * tables. Inline formatting includes bold, italic, strikethrough, inline code,
 * links (with scheme validation), and images as alternative text. Raw HTML is shown
 * as text.
 *
 * The parser never throws on malformed input; invalid constructs are rendered as
 * plain text. Parsing time is linear in the input length.
 */
public object Markdown {
    /**
     * Parses [text] into a list of [Block] elements.
     *
     * @param text the Markdown source text
     * @param maxNesting the maximum depth of nested inline formatting, defaults to 16
     * @return a list of blocks representing the parsed document
     */
    public fun parse(
        text: String,
        maxNesting: Int = 16,
    ): List<Block> {
        require(maxNesting >= 0) { "maxNesting must be non-negative" }
        val normalized = text.replace("\r\n", "\n").replace('\r', '\n')
        return BlockParser(normalized, maxNesting).parse()
    }
}
