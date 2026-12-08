package io.github.kotlinmania.unicodeident

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.char.methods.isAscii
import io.github.kotlinmania.rustlang.core.slice.getUnchecked
import io.github.kotlinmania.unicodeident.tables.ASCII_CONTINUE
import io.github.kotlinmania.unicodeident.tables.ASCII_START
import io.github.kotlinmania.unicodeident.tables.LEAF
import io.github.kotlinmania.unicodeident.tables.TRIE_CONTINUE
import io.github.kotlinmania.unicodeident.tables.TRIE_START

/**
 * Whether the character has the Unicode property XID\_Start.
 */
public fun isXidStart(ch: Char): Boolean {
    if (ch.isAscii()) {
        return ASCII_START and (U128(0x0uL, 0x1uL) shl (U128.fromInt(ch.code)).toInt()) != U128(0x0uL, 0x0uL)
    }
    val chunk = (TRIE_START.first.get(ch.code / 8 / Chunk) ?: ZERO)
    val offset = chunk * Chunk / 2 + ch.code / 8 % Chunk
    return LEAF.first.getUnchecked(offset).wrappingShr(ch.code.toUInt() % 8u) and 1 != 0
}

/**
 * Whether the character has the Unicode property XID\_Continue.
 */
public fun isXidContinue(ch: Char): Boolean {
    if (ch.isAscii()) {
        return ASCII_CONTINUE and (U128(0x0uL, 0x1uL) shl (U128.fromInt(ch.code)).toInt()) != U128(0x0uL, 0x0uL)
    }
    val chunk = (TRIE_CONTINUE.first.get(ch.code / 8 / Chunk) ?: ZERO)
    val offset = chunk * Chunk / 2 + ch.code / 8 % Chunk
    return LEAF.first.getUnchecked(offset).wrappingShr(ch.code.toUInt() % 8u) and 1 != 0
}
