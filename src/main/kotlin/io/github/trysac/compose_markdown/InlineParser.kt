package io.github.trysac.compose_markdown

/** Internal parser for inline formatting. */
internal class InlineParser(
    private val input: String,
    private val maxNesting: Int,
) {
    private var pos = 0
    private val textBuilder = StringBuilder()
    private val spans = mutableListOf<Span>()
    private var budgetExceeded = false
    private val exhaustedClosers = mutableSetOf<String>()

    private val nextClosingBracket: IntArray by lazy { computeNextClosingBracket(input) }
    private val matchingParen: IntArray by lazy { computeMatchingParen(input) }

    fun parse(): InlineResult {
        while (pos < input.length) {
            val markerStart = findNextMarker(input, pos)
            if (markerStart < 0) {
                textBuilder.append(input, pos, input.length)
                pos = input.length
            } else {
                textBuilder.append(input, pos, markerStart)
                pos = markerStart
                if (!parseMarker()) appendMarkerRun()
            }
        }
        return InlineResult(textBuilder.toString(), spans, budgetExceeded)
    }

    private fun parseMarker(): Boolean {
        val char = input[pos]
        val strong = pos + 1 < input.length && input[pos + 1] == '*'
        val image = pos + 1 < input.length && input[pos + 1] == '['
        return when (char) {
            '*' -> if (strong) parseDelimited("**", Bold) else parseDelimited("*", Italic)
            '~' -> if (input.startsWith("~~", pos)) parseDelimited("~~", Strikethrough) else false
            '`' -> parseInlineCode()
            '[' -> parseBracketed(pos, isImage = false)
            '!' -> image && parseBracketed(pos + 1, isImage = true)
            else -> false
        }
    }

    private fun appendMarkerRun() {
        val marker = input[pos]
        while (pos < input.length && input[pos] == marker) {
            textBuilder.append(input[pos])
            pos++
        }
    }

    private fun parseDelimited(
        delimiter: String,
        style: SpanStyle,
    ): Boolean {
        val start = pos
        val contentStart = start + delimiter.length
        val end =
            if (delimiter in exhaustedClosers) {
                -1
            } else {
                val found = findClosing(input, delimiter, contentStart)
                if (found < 0) exhaustedClosers.add(delimiter)
                found
            }
        if (end < 0 || maxNesting <= 0) {
            if (end >= 0) budgetExceeded = true
            return false
        }
        val inner = InlineParser(input.substring(contentStart, end), maxNesting - 1).parse()
        if (inner.exceeded) {
            appendLiteral(start, end + delimiter.length)
        } else {
            appendSpan(inner, style)
            pos = end + delimiter.length
        }
        return true
    }

    private fun parseInlineCode(): Boolean {
        val start = pos
        val end = input.indexOf('`', start + 1)
        if (end < 0 || maxNesting <= 0) {
            if (end >= 0) budgetExceeded = true
            return false
        }
        val spanStart = textBuilder.length
        textBuilder.append(input, start + 1, end)
        spans.add(Span(spanStart, textBuilder.length, InlineCode))
        pos = end + 1
        return true
    }

    private fun parseBracketed(
        openBracket: Int,
        isImage: Boolean,
    ): Boolean {
        val target = parseBracketTarget(input, openBracket, nextClosingBracket, matchingParen)
        val budgetOk = maxNesting > 0
        if (target != null && !budgetOk) budgetExceeded = true
        if (target != null && budgetOk) finishBracketed(target, isImage)
        return target != null && budgetOk
    }

    private fun finishBracketed(
        target: BracketTarget,
        isImage: Boolean,
    ) {
        val inner = InlineParser(target.text, maxNesting - 1).parse()
        if (inner.exceeded) {
            appendLiteral(pos, target.nextPos)
            return
        }
        val style =
            if (!isSafeLink(target.url)) {
                null
            } else if (isImage) {
                Image(target.text, target.url)
            } else {
                Link(target.url)
            }
        if (style == null) {
            appendInner(inner)
        } else {
            appendSpan(inner, style)
        }
        pos = target.nextPos
    }

    private fun appendLiteral(
        start: Int,
        end: Int,
    ) {
        textBuilder.append(input, start, end)
        pos = end
    }

    private fun appendInner(inner: InlineResult) {
        val offset = textBuilder.length
        textBuilder.append(inner.text)
        for (span in inner.spans) {
            spans.add(Span(span.start + offset, span.end + offset, span.style))
        }
    }

    private fun appendSpan(
        inner: InlineResult,
        style: SpanStyle,
    ) {
        val spanStart = textBuilder.length
        appendInner(inner)
        val spanEnd = textBuilder.length
        spans.add(Span(spanStart, spanEnd, style))
    }
}
