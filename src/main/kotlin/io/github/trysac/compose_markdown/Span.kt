package io.github.trysac.compose_markdown

/**
 * A span of styled text within a [Paragraph] or [Heading].
 *
 * @param start the start index in the parent text (inclusive)
 * @param end the end index in the parent text (exclusive)
 * @param style the style applied to this span
 */
public data class Span(
    val start: Int,
    val end: Int,
    val style: SpanStyle,
)

/**
 * The style of a [Span].
 */
public sealed interface SpanStyle

/** Bold text. */
public data object Bold : SpanStyle

/** Italic text. */
public data object Italic : SpanStyle

/** Strikethrough text. */
public data object Strikethrough : SpanStyle

/** Inline code. */
public data object InlineCode : SpanStyle

/**
 * A hyperlink with a safe target URL.
 *
 * @property url the link target; guaranteed to use https, http, or mailto scheme
 */
public data class Link(
    val url: String,
) : SpanStyle

/**
 * An image rendered as its alternative text.
 *
 * @property alt the image's alternative text
 * @property url the image source URL; guaranteed to use https, http, or mailto scheme
 */
public data class Image(
    val alt: String,
    val url: String,
) : SpanStyle
