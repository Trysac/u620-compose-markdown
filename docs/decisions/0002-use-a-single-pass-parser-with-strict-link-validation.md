# Use a single-pass parser with strict link validation

Status: accepted (generated, pending human review)

## Context

The library must parse Markdown safely for use in Compose applications, avoiding web views and large dependencies. It must handle untrusted input without exceptions and in linear time.

## Decision

Implement a custom parser that supports only a curated subset of CommonMark, with a recursive inline parser limited by maxNesting. Link schemes are validated against a whitelist (https, http, mailto). Raw HTML is displayed as text.

## Consequences

The parser is small, fast, and secure. It does not aim for full CommonMark conformance; differences are documented and tested. External dependencies are only used in development for property-based comparison.
