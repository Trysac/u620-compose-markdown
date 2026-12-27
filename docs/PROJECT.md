# Project record

## Objective

Parse a safe subset of Markdown into a small tree of styled blocks and spans, with flat inline spans, safe link schemes and code highlighting, ready to draw in Compose.

## Scope

- In scope: the public API `Markdown.parse`, `Block` and its subtypes (`Heading`, `Paragraph`, `CodeBlock`, `BulletList`, `OrderedList`, `Quote`, `Rule`, `Table`), `Span`/`SpanStyle`, `highlight`/`CodeToken`, and `accessibilityText`, all documented in [README.md](../README.md) and tested on the JVM.
- In scope: JVM-only Kotlin library with no runtime dependencies; `org.commonmark` is a development-only test dependency.
- Out of scope: editing, loading images, HTML rendering, full CommonMark conformance, Android SDK, Compose and Kotlin Multiplatform plugins, network access, and file I/O.

## Timeline

| Date | Event                                                 |
| ---- | ----------------------------------------------------- |
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric                  | Value               |
| ----------------------- | ------------------- |
| Tokens (input / output) | 1694444 / 143780    |
| Hours (human)           | pending measurement |
| Cost (USD)              | 0.1539              |