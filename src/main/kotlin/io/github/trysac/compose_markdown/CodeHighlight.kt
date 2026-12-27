package io.github.trysac.compose_markdown

/**
 * A token produced by [highlight].
 *
 * @property type the token category
 * @property text the exact source text of the token
 */
public data class CodeToken(
    val type: TokenType,
    val text: String,
)

/**
 * Categories of tokens recognized by the highlighter.
 */
public enum class TokenType {
    /** A language keyword such as `fun` or `val`. */
    KEYWORD,

    /** A string or character literal. */
    STRING,

    /** A line or block comment. */
    COMMENT,

    /** A numeric literal. */
    NUMBER,

    /** Any other source text, including whitespace and punctuation. */
    PLAIN,
}

/**
 * Highlights source code of [language] into a list of [CodeToken]s.
 *
 * The highlighter recognizes keywords, string literals, comments, and numeric literals.
 * It is deterministic, never throws, and the concatenation of all token texts equals the
 * original [code]. The keyword set depends on [language] for a few common JVM languages.
 *
 * @param language the programming language used to pick the keyword set
 * @param code the source code to highlight
 * @return a list of tokens covering the entire code
 */
public fun highlight(
    language: String,
    code: String,
): List<CodeToken> {
    val keywords = keywordsFor(language)
    val tokens = mutableListOf<CodeToken>()
    var position = 0
    while (position < code.length) {
        val slice = nextToken(code, position, keywords)
        tokens.add(slice.token)
        position = slice.next
    }
    return tokens
}

/** A token together with the position right after it. */
internal data class TokenSlice(
    val token: CodeToken,
    val next: Int,
)

internal fun nextToken(
    code: String,
    start: Int,
    keywords: Set<String>,
): TokenSlice {
    val ch = code[start]
    return when {
        code.startsWith("//", start) -> sliceToken(code, start, lineCommentEnd(code, start), TokenType.COMMENT)
        code.startsWith("/*", start) -> sliceToken(code, start, blockCommentEnd(code, start), TokenType.COMMENT)
        ch == '"' -> sliceString(code, start, '"')
        ch == '\'' -> sliceString(code, start, '\'')
        ch.isDigit() -> sliceNumber(code, start)
        isWordStart(ch) -> sliceWord(code, start, keywords)
        else -> sliceToken(code, start, start + 1, TokenType.PLAIN)
    }
}

private fun isWordStart(ch: Char): Boolean = ch.isLetter() || ch == '_'

private fun lineCommentEnd(
    code: String,
    start: Int,
): Int {
    val newline = code.indexOf('\n', start)
    return if (newline == -1) code.length else newline
}

private fun blockCommentEnd(
    code: String,
    start: Int,
): Int {
    val close = code.indexOf("*/", start + 2)
    return if (close == -1) code.length else close + 2
}

private fun sliceString(
    code: String,
    start: Int,
    quote: Char,
): TokenSlice {
    var i = start + 1
    while (i < code.length) {
        val ch = code[i]
        if (ch == quote) {
            i++
            break
        }
        i += if (ch == '\\' && i + 1 < code.length) 2 else 1
    }
    return sliceToken(code, start, i.coerceAtMost(code.length), TokenType.STRING)
}

private fun sliceNumber(
    code: String,
    start: Int,
): TokenSlice {
    var i = start
    while (i < code.length && isNumberChar(code[i])) i++
    return sliceToken(code, start, i, TokenType.NUMBER)
}

private fun isNumberChar(ch: Char): Boolean {
    val simple = ch.isDigit() || ch == '.' || ch == '_'
    val hex = ch in 'a'..'f' || ch in 'A'..'F'
    val prefix = ch == 'x' || ch == 'X'
    return simple || hex || prefix
}

private fun sliceWord(
    code: String,
    start: Int,
    keywords: Set<String>,
): TokenSlice {
    var i = start
    while (i < code.length && (code[i].isLetterOrDigit() || code[i] == '_')) i++
    val word = code.substring(start, i)
    val type = if (word in keywords) TokenType.KEYWORD else TokenType.PLAIN
    return TokenSlice(CodeToken(type, word), i)
}

private fun sliceToken(
    code: String,
    start: Int,
    end: Int,
    type: TokenType,
): TokenSlice = TokenSlice(CodeToken(type, code.substring(start, end)), end)
