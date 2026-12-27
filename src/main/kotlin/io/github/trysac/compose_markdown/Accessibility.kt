package io.github.trysac.compose_markdown

/**
 * Generates a plain text representation of [blocks] suitable for screen readers.
 *
 * The output follows these rules:
 * - Headings are prefixed with `Heading level N: `.
 * - Links are rendered as `text, link`.
 * - Images are rendered as `alt, image`.
 * - All other content is rendered as its plain text.
 * - Blocks are separated by newlines.
 *
 * @param blocks the parsed Markdown blocks
 * @return a plain text string that can be announced by accessibility services
 */
public fun accessibilityText(blocks: List<Block>): String = blocks.joinToString("\n") { blockAccessibilityText(it) }

private fun blockAccessibilityText(block: Block): String =
    when (block) {
        is Heading -> "Heading level ${block.level}: ${block.text}"
        is Paragraph -> paragraphAccessibilityText(block)
        is CodeBlock -> codeBlockAccessibilityText(block)
        is BulletList -> bulletListAccessibilityText(block)
        is OrderedList -> orderedListAccessibilityText(block)
        is Quote -> "Quote: " + accessibilityText(block.content).trimIndent()
        Rule -> "Horizontal rule"
        is Table -> tableAccessibilityText(block)
    }

private fun paragraphAccessibilityText(paragraph: Paragraph): String {
    if (paragraph.spans.isEmpty()) return paragraph.text
    val sb = StringBuilder()
    var lastIndex = 0
    for (span in paragraph.spans.sortedBy { it.start }) {
        if (span.start > lastIndex) {
            sb.append(paragraph.text, lastIndex, span.start)
        }
        sb.append(spanAccessibilityText(paragraph.text, span))
        lastIndex = span.end
    }
    if (lastIndex < paragraph.text.length) {
        sb.append(paragraph.text, lastIndex, paragraph.text.length)
    }
    return sb.toString()
}

private fun spanAccessibilityText(
    text: String,
    span: Span,
): String {
    val spanText = text.substring(span.start, span.end)
    return when (val style = span.style) {
        is Link -> "$spanText, link"
        is Image -> "${style.alt}, image"
        else -> spanText
    }
}

private fun codeBlockAccessibilityText(block: CodeBlock): String {
    val language = block.language
    val header = if (language == null) "Code block" else "Code block in $language"
    return "$header:\n${block.code}"
}

private fun bulletListAccessibilityText(list: BulletList): String =
    list.items.joinToString("\n") { item -> "• ${itemAccessibilityText(item)}" }

private fun orderedListAccessibilityText(list: OrderedList): String {
    val start = list.start
    return list.items
        .mapIndexed { offset, item -> "${start + offset}. ${itemAccessibilityText(item)}" }
        .joinToString("\n")
}

private fun itemAccessibilityText(item: List<Block>): String =
    item.joinToString(" ") { accessibilityText(listOf(it)).trim() }

private fun tableAccessibilityText(table: Table): String {
    val sb = StringBuilder("Table header: ")
    sb.append(table.headers.joinToString(" | ") { it.text })
    for (row in table.rows) {
        sb.append("\nRow: ").append(row.joinToString(" | ") { it.text })
    }
    return sb.toString()
}
