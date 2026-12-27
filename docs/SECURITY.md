# Security notes

## Threat model

`io.github.trysac:compose-markdown` is a pure Kotlin/JVM library without I/O, network access, HTML rendering or image loading. Its input is caller-supplied Markdown text.

**Defended / enforced limits in the code:**

- Link schemes are validated by `isSafeLink`: the URL is trimmed and lowercased, and only `https://`, `http://` and `mailto:` prefixes are accepted. Other targets, including mixed-case or spaced `javascript:` forms, are rendered as plain text.
- Raw HTML is never interpreted; it is kept as literal text, so no HTML injection path exists through the parser.
- Inline nesting is bounded by `maxNesting` (default 16). Deeper constructs are rendered literally instead of recursing further.
- `Markdown.parse` rejects a negative `maxNesting` with `IllegalArgumentException`; malformed Markdown never throws.
- Block parsing is a single pass over lines without backtracking regular expressions; inline marker scans are linear. The tests include 100,000-character marker runs and deep block quotes.
- `highlight` is deterministic, never throws, and every token is an exact slice of the input.
- `accessibilityText` only formats the parsed blocks as plain text.

**Not defended:**

- No HTML rendering, sanitization of rendered HTML, or browser sandboxing; the library does not render links or images.
- No network access, URL fetching, image loading or SSRF protection; link URLs are only classified and stored.
- No input-size limit, rate limiting or memory quota beyond the JVM's own string limits. A caller-supplied document is held in memory while parsed.
- No validation of link targets beyond the scheme check, and no authentication, authorization or secret handling.

## Publishing

Releases are git tags; publishing to Maven Central needs a namespace account and a signing key, which are never stored in the repository.

To report a vulnerability, open an issue in the repository.