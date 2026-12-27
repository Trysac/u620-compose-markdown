package io.github.trysac.compose_markdown

/** Internal parser for block-level constructs. */
internal class BlockParser(
    text: String,
    private val maxNesting: Int,
    private val depth: Int = maxNesting,
) {
    private val lines: List<String> = text.split('\n')
    private var index = 0

    fun parse(): List<Block> {
        val blocks = mutableListOf<Block>()
        while (index < lines.size) {
            if (lines[index].isBlank()) {
                index++
            } else {
                blocks.add(parseBlock())
            }
        }
        return blocks
    }

    private fun parseBlock(): Block {
        val line = lines[index]
        return when {
            isHeading(line) -> {
                parseHeading()
            }

            isCodeFence(line) -> {
                parseCodeBlock()
            }

            isBulletList(line) -> {
                parseList(isOrdered = false)
            }

            isOrderedList(line) -> {
                parseList(isOrdered = true)
            }

            isQuote(line) -> {
                parseQuote()
            }

            isRule(line) -> {
                index++
                Rule
            }

            isTableStart(lines, index) -> {
                parseTable()
            }

            else -> {
                parseParagraph()
            }
        }
    }

    private fun parseHeading(): Heading {
        val line = lines[index++]
        val level = headingLevel(line)
        val content = line.substring(level).trim()
        val inline = InlineParser(content, maxNesting).parse()
        return Heading(level, inline.text, inline.spans)
    }

    private fun parseCodeBlock(): CodeBlock {
        val trimmed = lines[index].trimStart()
        val fenceChar = if (trimmed.startsWith("```")) '`' else '~'
        val fenceLength = trimmed.takeWhile { it == fenceChar }.length
        val info = trimmed.substring(fenceLength).trim()
        val language = info.split(' ', '\t').firstOrNull()?.takeIf { it.isNotEmpty() }
        val fence = fenceChar.toString().repeat(fenceLength)
        index++
        val code = StringBuilder()
        var closeFound = false
        while (index < lines.size && !closeFound) {
            val current = lines[index]
            closeFound = isClosingFence(current, fence, fenceLength)
            if (!closeFound) {
                code.append(current).append('\n')
                index++
            }
        }
        if (closeFound) index++
        return CodeBlock(language, code.toString().removeSuffix("\n"))
    }

    private fun parseList(isOrdered: Boolean): Block {
        val items = mutableListOf<List<Block>>()
        val startNumber = if (isOrdered) orderedStartNumber(lines[index]) else 1
        while (index < lines.size && isListItem(lines[index], isOrdered)) {
            items.add(parseListItem(isOrdered))
        }
        return if (isOrdered) OrderedList(items, startNumber) else BulletList(items)
    }

    private fun parseListItem(isOrdered: Boolean): List<Block> {
        val parts = mutableListOf(listItemContent(lines[index], isOrdered))
        index++
        while (index < lines.size && isContinuationLine(lines[index])) {
            parts.add(lines[index].substring(LIST_INDENT).trimEnd())
            index++
        }
        val inline = InlineParser(parts.joinToString(" "), maxNesting).parse()
        return listOf(Paragraph(inline.text, inline.spans))
    }

    private fun parseQuote(): Quote {
        val quotedLines = mutableListOf<String>()
        while (index < lines.size && lines[index].isNotBlank() && isQuote(lines[index])) {
            val line = lines[index].trimStart()
            val offset = if (line.length > 1 && line[1] == ' ') 2 else 1
            quotedLines.add(line.substring(offset))
            index++
        }
        val innerText = quotedLines.joinToString("\n")
        if (depth <= 1) {
            val inline = InlineParser(innerText, maxNesting).parse()
            return Quote(listOf(Paragraph(inline.text, inline.spans)))
        }
        return Quote(BlockParser(innerText, maxNesting, depth - 1).parse())
    }

    private fun parseTable(): Table {
        val headerLine = lines[index++]
        index++
        val headers = splitTableCells(headerLine).map { cell -> tableCell(cell) }
        val rows = mutableListOf<List<TableCell>>()
        while (index < lines.size && lines[index].isNotBlank() && lines[index].contains('|')) {
            rows.add(splitTableCells(lines[index++]).map { cell -> tableCell(cell) })
        }
        return Table(headers, rows)
    }

    private fun tableCell(cell: String): TableCell {
        val inline = InlineParser(cell.trim(), maxNesting).parse()
        return TableCell(inline.text, inline.spans)
    }

    private fun parseParagraph(): Paragraph {
        val parts = mutableListOf<String>()
        while (index < lines.size &&
            lines[index].isNotBlank() &&
            !isParagraphBreak(parts.isNotEmpty(), lines, index)
        ) {
            parts.add(lines[index])
            index++
        }
        val inline = InlineParser(parts.joinToString(" "), maxNesting).parse()
        return Paragraph(inline.text, inline.spans)
    }
}
