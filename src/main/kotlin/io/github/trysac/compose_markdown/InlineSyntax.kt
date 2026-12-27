package io.github.trysac.compose_markdown

/** Result of inline parsing: plain text and a list of spans. */
internal data class InlineResult(
    val text: String,
    val spans: List<Span>,
    val exceeded: Boolean = false,
)

/** A parsed bracketed target such as a link or an image. */
internal data class BracketTarget(
    val text: String,
    val url: String,
    val nextPos: Int,
)

internal fun findNextMarker(
    input: String,
    fromIndex: Int,
): Int {
    var i = fromIndex
    while (i < input.length) {
        if (isMarkerChar(input[i])) return i
        i++
    }
    return -1
}

private fun isMarkerChar(ch: Char): Boolean {
    val emphasis = ch == '*' || ch == '~' || ch == '`'
    val bracketed = ch == '[' || ch == '!'
    return emphasis || bracketed
}

internal fun findClosing(
    input: String,
    delimiter: String,
    fromIndex: Int,
): Int {
    var i = fromIndex
    while (i < input.length) {
        if (input.startsWith(delimiter, i)) return i
        i++
    }
    return -1
}

internal fun computeNextClosingBracket(input: String): IntArray {
    val result = IntArray(input.length + 1) { -1 }
    var next = -1
    for (i in input.length - 1 downTo 0) {
        if (input[i] == ']') next = i
        result[i] = next
    }
    return result
}

internal fun computeMatchingParen(input: String): IntArray {
    val result = IntArray(input.length) { -1 }
    val stack = IntArray(input.length)
    var top = 0
    for (i in input.indices) {
        val ch = input[i]
        if (ch == '(') {
            stack[top++] = i
        } else if (ch == ')' && top > 0) {
            result[stack[--top]] = i
        }
    }
    return result
}

internal fun parseBracketTarget(
    input: String,
    openBracket: Int,
    nextClosingBracket: IntArray,
    matchingParen: IntArray,
): BracketTarget? {
    val endBracket = nextClosingBracket.getOrElse(openBracket + 1) { -1 }
    val openParen = if (endBracket >= 0) endBracket + 1 else -1
    val hasTarget = endBracket >= 0 && openParen < input.length && input[openParen] == '('
    val urlEnd = if (hasTarget) matchingParen.getOrElse(openParen) { -1 } else -1
    if (!hasTarget || urlEnd < 0) return null
    return BracketTarget(
        text = input.substring(openBracket + 1, endBracket),
        url = input.substring(openParen + 1, urlEnd).trim(),
        nextPos = urlEnd + 1,
    )
}

internal fun isSafeLink(url: String): Boolean {
    val lower = url.trim().lowercase()
    val https = lower.startsWith("https://")
    val http = lower.startsWith("http://")
    val mailto = lower.startsWith("mailto:")
    return https || http || mailto
}
