# Architecture

`compose-markdown` is designed as a single-pass, linear-time parser that produces an immutable tree of blocks and spans. It avoids external dependencies (other than for development testing) and runs on the JVM.

## Core components

- **`Markdown`** – entry point object that orchestrates block parsing.
- **`Block`** – sealed interface with data classes for each block type: `Heading`, `Paragraph`, `CodeBlock`, `BulletList`, `OrderedList`, `Quote`, `Rule`, `Table`.
- **`Span`** and **`SpanStyle`** – represent inline formatting ranges. Styles are immutable and include `Bold`, `Italic`, `Strikethrough`, `InlineCode`, `Link` (with validated URL), and `Image` (with alt text and URL).
- **`CodeHighlight`** – pure function `highlight` that tokenizes source code into `CodeToken` objects with type categories. Tokens are exact slices of the original code.
- **`Accessibility`** – pure function `accessibilityText` that converts a block list into a plain text representation.

## Parsing strategy

- The input is split into lines and processed sequentially with a single pass.
- Block detection uses simple string checks (no backtracking regular expressions) to guarantee linear time.
- Inline parsing is a recursive descent with a maximum nesting depth (`maxNesting`, default 16). Only safe link schemes are recognized; all other constructs fall back to plain text.
- No exceptions are thrown for malformed input; the parser always returns a valid result.

## Security model

- Link URLs are strictly validated; only `https`, `http`, and `mailto` are allowed.
- Raw HTML is never interpreted, only shown as text.
- Input size is not artificially limited beyond the practical JVM string limit; performance is linear, so no denial-of-service via pathological nesting (depth-limited) or long marker runs.

## Extensibility

The parser is intentionally simple. Adding new block types or inline styles involves extending the sealed interfaces and the parsing logic, without breaking existing clients.
