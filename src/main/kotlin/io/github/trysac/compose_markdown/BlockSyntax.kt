package io.github.trysac.compose_markdown

internal fun isHeading(line: String): Boolean {
    val level = headingLevel(line)
    return level > 0 && level < line.length && line[level].isWhitespace()
}

internal fun isCodeFence(line: String): Boolean {
    val trimmed = line.trimStart()
    return trimmed.startsWith("```") || trimmed.startsWith("~~~")
}

internal fun isBulletList(line: String): Boolean {
    val trimmed = line.trimStart()
    if (trimmed.length <= 1) return false
    val marker = trimmed[0]
    val isMarker = marker == '-' || marker == '+' || marker == '*'
    return isMarker && trimmed[1].isWhitespace()
}

internal fun isOrderedList(line: String): Boolean {
    val trimmed = line.trimStart()
    val i = digitEnd(trimmed)
    if (i == 0 || i >= trimmed.length) return false
    val delimiter = trimmed[i] == '.' || trimmed[i] == ')'
    return delimiter && i + 1 < trimmed.length && trimmed[i + 1].isWhitespace()
}

internal fun isListItem(
    line: String,
    isOrdered: Boolean,
): Boolean = if (isOrdered) isOrderedList(line) else isBulletList(line)

internal fun isQuote(line: String): Boolean = line.trimStart().startsWith(">")

internal fun isRule(line: String): Boolean {
    val trimmed = line.trim()
    if (trimmed.length < MIN_RULE_LENGTH) return false
    val marker = trimmed[0]
    val validMarker = marker == '-' || marker == '*' || marker == '_'
    return validMarker && trimmed.all { it == marker || it.isWhitespace() }
}

internal fun isTableStart(
    lines: List<String>,
    index: Int,
): Boolean {
    if (index + 1 >= lines.size) return false
    val header = lines[index]
    return header.contains('|') && isTableSeparator(lines[index + 1])
}

internal fun isTableSeparator(line: String): Boolean {
    val trimmed = line.trim()
    val cells = trimmed.split('|').filter { it.isNotEmpty() }
    return cells.isNotEmpty() && cells.all { cell -> isSeparatorCell(cell) }
}

internal fun splitTableCells(line: String): List<String> {
    val trimmed = line.trim()
    return if (trimmed.startsWith("|") && trimmed.endsWith("|")) {
        trimmed.substring(1, trimmed.length - 1).split('|')
    } else {
        trimmed.split('|')
    }
}
