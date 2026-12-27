package io.github.trysac.compose_markdown

/**
 * A parsed Markdown block element.
 */
public sealed interface Block

/**
 * A heading with a level from 1 to 6.
 *
 * @property level the heading level, from 1 to 6
 * @property text the plain text of the heading
 * @property spans the inline styles applied to the heading text
 */
public data class Heading(
    val level: Int,
    val text: String,
    val spans: List<Span>,
) : Block

/**
 * A paragraph of text with inline formatting spans.
 *
 * @property text the plain text of the paragraph
 * @property spans the inline styles applied to the paragraph text
 */
public data class Paragraph(
    val text: String,
    val spans: List<Span>,
) : Block

/**
 * A fenced code block with optional language and the raw code.
 *
 * @property language the info string language of the fence, or null when absent
 * @property code the exact source code of the block
 */
public data class CodeBlock(
    val language: String?,
    val code: String,
) : Block {
    /**
     * The highlighted tokens for this code block, computed lazily.
     */
    public val tokens: List<CodeToken>
        get() = highlight(language ?: "", code)
}

/**
 * An unordered (bullet) list. Each item is a list of blocks to allow nested content;
 * for simple list items it is a single [Paragraph].
 *
 * @property items the list items, each made of one or more blocks
 */
public data class BulletList(
    val items: List<List<Block>>,
) : Block

/**
 * An ordered list. Items are lists of blocks.
 *
 * @property items the list items, each made of one or more blocks
 * @property start the number of the first item, defaulting to 1
 */
public data class OrderedList(
    val items: List<List<Block>>,
    val start: Int = 1,
) : Block

/**
 * A block quote containing nested blocks.
 *
 * @property content the blocks that make up the quote
 */
public data class Quote(
    val content: List<Block>,
) : Block

/**
 * A thematic break (horizontal rule).
 */
public data object Rule : Block

/**
 * A table cell with parsed inline content.
 *
 * @property text the plain text of the cell
 * @property spans the inline styles applied to the cell text
 */
public data class TableCell(
    val text: String,
    val spans: List<Span>,
)

/**
 * A table with header cells and rows of cells.
 *
 * @property headers the header cells, one per column
 * @property rows the body rows, each holding one cell per column
 */
public data class Table(
    val headers: List<TableCell>,
    val rows: List<List<TableCell>>,
) : Block
