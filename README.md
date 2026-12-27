# compose-markdown

`compose-markdown` is a Kotlin/JVM library that parses a safe subset of Markdown into `List<Block>` with flat text and inline `Span`s, so a Compose app can draw it without a WebView. It also provides `highlight` for fenced code blocks and `accessibilityText` for screen readers.

See [docs/SECURITY.md](docs/SECURITY.md) for the security model.

## Features

- `Markdown.parse(text, maxNesting = 16)` returns `List<Block>`: `Heading` (level 1..6), `Paragraph`, `CodeBlock`, `BulletList`, `OrderedList`, `Quote`, `Rule`, `Table`.
- `Paragraph` and table cells have `text` and `spans` (`Span(start, end, style)`). Inline styles: `Bold`, `Italic`, `Strikethrough`, `InlineCode`, `Link(url)`, `Image(alt, url)`.
- Links are kept only with `https`, `http` or `mailto` schemes (case-insensitive, surrounding whitespace trimmed); other targets become plain text. Images become alternative text.
- Raw HTML is never parsed; it remains literal text.
- Fenced code blocks store `language` (first token of the info string or `null`) and exact `code`; `CodeBlock.tokens` calls `highlight(language ?: "", code)`.
- `highlight(language, code)` returns `List<CodeToken>` (`TokenType.KEYWORD`, `STRING`, `COMMENT`, `NUMBER`, `PLAIN`); concatenating token texts yields the exact input. The keyword set is Kotlin for `kotlin`/`kt`, Java for `java`, and the union otherwise.
- `accessibilityText(blocks)` renders headings as `Heading level N: text`, links as `text, link`, images as `alt, image`, list items with `•` or numbers, tables as `Table header: ...` / `Row: ...`, and code blocks with a header.
- Limits and errors: `Markdown.parse` requires `maxNesting >= 0` and throws `IllegalArgumentException` otherwise. Malformed Markdown never throws. Inline nesting deeper than `maxNesting` is rendered literally. Soft line breaks in paragraphs are joined with a space. List items are always a single `Paragraph`; continuation lines indented by 4 spaces are joined with a space. Table alignment (`:---`) is accepted and ignored.
- The parser is single-pass over lines and uses no backtracking regular expressions; parsing time is linear in input length.

## Installation

The library is not published to a public repository. Clone the repository and include it as a local Gradle module:

```kotlin
// settings.gradle.kts
include(":compose-markdown")
project(":compose-markdown").projectDir = file("../u620-compose-markdown")
```

```kotlin
// build.gradle.kts
dependencies {
    implementation(project(":compose-markdown"))
}
```

## Usage

```kotlin
import io.github.trysac.compose_markdown.Markdown
import io.github.trysac.compose_markdown.Paragraph
import io.github.trysac.compose_markdown.Bold
import io.github.trysac.compose_markdown.accessibilityText

fun main() {
    val blocks = Markdown.parse("# Title\n**bold** and [link](https://example.com)")
    println(accessibilityText(blocks))          // Heading level 1: Title ...
    println((blocks[1] as Paragraph).spans.any { it.style == Bold })
}
```

### Highlighting code

```kotlin
import io.github.trysac.compose_markdown.CodeToken
import io.github.trysac.compose_markdown.highlight

val tokens: List<CodeToken> = highlight("kotlin", "fun main() { println(\"Hello\") }")
val original = tokens.joinToString("") { it.text } // exact original code
```

### Using with Jetpack Compose

The library is pure Kotlin/JVM and has no Compose or Android dependency. The following shows how to map spans to an `AnnotatedString`; it is illustrative and is **not compiled** in this repository because Compose is not in the build:

```kotlin
// Not compiled here; requires Android/Compose dependencies
@Composable
fun MarkdownText(blocks: List<Block>) {
    val annotated = buildAnnotatedString {
        for (block in blocks) if (block is Paragraph) {
            append(block.text)
            for (span in block.spans) {
                when (val s = span.style) {
                    Bold -> addStyle(SpanStyle(fontWeight = FontWeight.Bold), span.start, span.end)
                    Italic -> addStyle(SpanStyle(fontStyle = FontStyle.Italic), span.start, span.end)
                    is Link -> addStyle(SpanStyle(color = Color.Blue, textDecoration = TextDecoration.Underline), span.start, span.end)
                    else -> {}
                }
            }
        }
    }
    Text(annotated)
}
```

## CommonMark Differences

This library implements only a subset of CommonMark and differs in the following ways:

1. **Raw HTML** is never parsed; it is shown as literal text (`<b>a</b>` gives the text `<b>a</b>`).
2. **Links** are kept only with `https`, `http` or `mailto` schemes. Any other scheme, including `javascript:` with capitals or spaces inside, becomes plain text.
3. **Images** are represented as an `Image` span and their alternative text appears in the parent text.
4. **Code blocks** preserve source lines exactly; a trailing newline before the closing fence is removed, and no escaping or entity processing is done.
5. **Lists** do not support nested lists or multi-paragraph items; each item is a single `Paragraph`. Continuation lines indented by 4 spaces are joined with a space.
6. **Tables** use a simplified GFM form; the separator row is recognized but alignment syntax (`:---`) is ignored.
7. **Inline nesting** is limited to `maxNesting` (default 16); deeper markers are rendered literally.
8. **Soft line breaks** inside paragraphs are joined with a single space.

## What was tested

The library logic was tested on the JVM only. No test ran on an Android device, an emulator or iOS. The tests are in `src/test/kotlin/io/github/trysac/compose_markdown/`:

- `MarkdownParseTest.kt`: headings, paragraphs, all inline styles, raw HTML, unsafe links, `maxNesting`, fenced code, bullet and ordered lists, quotes, thematic breaks, tables, empty input, malformed input, deep quotes and long marker runs.
- `DocumentedDifferencesTest.kt`: `documentedDifferences` and focused tests for each documented difference.
- `HighlightTest.kt`: `highlight` for Kotlin tokens, block comments and multi-line strings, unknown language, and exact reconstruction.
- `AccessibilityTest.kt`: `accessibilityText` for headings, links, `mailto`, images and mixed documents.
- `PerformanceTest.kt`: 100,000-character marker runs (`*`, `~`, `[`, repeated `[a` and `[x](`) parse in under 2 s.
- `PropertyTest.kt`: a jqwik property comparing headings and paragraph text with the `org.commonmark` reference parser for the supported subset.

## How to verify

```sh
java scripts/Gradle.java test
java scripts/Check.java
```

For a coverage report:

```sh
java scripts/Gradle.java test koverHtmlReport
```

## License

MIT