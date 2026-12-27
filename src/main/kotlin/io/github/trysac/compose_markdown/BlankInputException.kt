package io.github.trysac.compose_markdown

/** The input is empty or holds only whitespace; the message is `input is blank`. */
public class BlankInputException : IllegalArgumentException("input is blank")
