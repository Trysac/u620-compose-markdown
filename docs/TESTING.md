# Testing

## Running

```sh
java scripts/Gradle.java test
java scripts/Check.java
```

For a coverage report:

```sh
java scripts/Gradle.java test koverHtmlReport
```

## Policy

The suite uses JUnit 5 and jqwik on the JVM. Tests are deterministic and use no network or remote service. They exercise the public API and assert parsed block trees, spans, token lists and accessibility text; malformed input is checked to produce plain text without an exception.

## Tiers

All tests run in the same local JVM tier. There is no separate CI conformance tier, external tool download, or fixture directory in this repository. The `PropertyTest` uses the development-only `org.commonmark` dependency as a reference parser for the supported subset.

## Layout

Tests live in `src/test/kotlin/io/github/trysac/compose_markdown/`:

- `MarkdownParseTest.kt`: headings, paragraphs, inline styles, raw HTML, unsafe links, `maxNesting`, fenced code blocks, lists, quotes, thematic breaks, tables, empty and malformed input, deeply nested quotes and long marker runs.
- `DocumentedDifferencesTest.kt`: `documentedDifferences` plus focused tests for raw HTML, unsafe links, images, code blocks, list items, table alignment, nesting limits and soft line breaks.
- `HighlightTest.kt`: Kotlin keyword, string, comment and number tokens; block comments and multi-line strings; unknown language; exact reconstruction of the input from token texts.
- `AccessibilityTest.kt`: `accessibilityText` for headings, links, `mailto`, images and mixed documents.
- `PerformanceTest.kt`: 100,000-character runs of `*`, `~`, `[`, repeated `[a` and `[x](` finish in under 2 s.
- `PropertyTest.kt`: jqwik property comparing headings and paragraph text with `org.commonmark` for documents made only of the supported syntax.