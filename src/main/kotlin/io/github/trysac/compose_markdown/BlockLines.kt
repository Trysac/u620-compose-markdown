package io.github.trysac.compose_markdown

internal fun headingLevel(line: String): Int {
    var i = 0
    while (i < line.length && line[i] == '#' && i < MAX_HEADING_LEVEL) i++
    return i
}

internal fun digitEnd(text: String): Int {
    var i = 0
    while (i < text.length && text[i].isDigit()) i++
    return i
}

internal fun orderedStartNumber(line: String): Int {
    val trimmed = line.trimStart()
    val end = digitEnd(trimmed)
    return if (end == 0) 1 else trimmed.substring(0, end).toIntOrNull() ?: 1
}

internal fun listItemContent(
    line: String,
    isOrdered: Boolean,
): String {
    val trimmed = line.trimStart()
    if (!isOrdered) return trimmed.substring(BULLET_CONTENT_OFFSET).trimEnd()
    var i = digitEnd(trimmed) + 1
    while (i < trimmed.length && trimmed[i].isWhitespace()) i++
    return trimmed.substring(i).trimEnd()
}

internal fun isContinuationLine(line: String): Boolean {
    val indented = line.startsWith(LIST_INDENT_STRING) && line.isNotBlank()
    val itemStart = isBulletList(line) || isOrderedList(line)
    return indented && !itemStart
}

internal fun startsNewBlock(
    lines: List<String>,
    index: Int,
): Boolean = startsInlineBlock(lines[index]) || isTableStart(lines, index)

private fun startsInlineBlock(line: String): Boolean {
    val first = isHeading(line) || isCodeFence(line)
    val second = isBulletList(line) || isOrderedList(line)
    val third = isQuote(line) || isRule(line)
    return first || second || third
}

internal fun isParagraphBreak(
    hasContent: Boolean,
    lines: List<String>,
    index: Int,
): Boolean = hasContent && startsNewBlock(lines, index)

internal fun isSeparatorCell(cell: String): Boolean {
    val cleaned = cell.replace(':', ' ').trim()
    return cleaned.isNotEmpty() && cleaned.all { it == '-' }
}

internal fun isClosingFence(
    line: String,
    fence: String,
    fenceLength: Int,
): Boolean {
    val trimmed = line.trimStart()
    return trimmed.startsWith(fence) && trimmed.substring(fenceLength).trim().isEmpty()
}
