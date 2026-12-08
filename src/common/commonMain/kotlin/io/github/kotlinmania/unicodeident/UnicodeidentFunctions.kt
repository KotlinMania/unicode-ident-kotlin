package io.github.kotlinmania.unicodeident

import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.char.RustChar
import io.github.kotlinmania.rustlang.core.char.methods.isAscii
import io.github.kotlinmania.rustlang.core.num.wrappingShr
import io.github.kotlinmania.unicodeident.tables.ASCII_CONTINUE
import io.github.kotlinmania.unicodeident.tables.ASCII_START
import io.github.kotlinmania.unicodeident.tables.CHUNK
import io.github.kotlinmania.unicodeident.tables.LEAF
import io.github.kotlinmania.unicodeident.tables.TRIE_CONTINUE
import io.github.kotlinmania.unicodeident.tables.TRIE_START

/**
 * Whether the character has the Unicode property XID\_Start.
 */
public fun isXidStart(ch: RustChar): Boolean {
    if (ch.isAscii()) {
        return ASCII_START and (U128(0x0uL, 0x1uL) shl (U128.fromUInt(ch.value)).toInt()) != U128(0x0uL, 0x0uL)
    }
    val chunk = (TRIE_START.value.getOrNull(ch.value.toInt() / 8 / CHUNK) ?: ZERO)
    val offset = chunk.toInt() * CHUNK.toInt() / 2 + ch.value.toInt() / 8 % CHUNK.toInt()
    return (LEAF.value[offset]).wrappingShr(ch.value % 8u) and 1u.toUByte() != 0u.toUByte()
}

/**
 * Whether the character has the Unicode property XID\_Continue.
 */
public fun isXidContinue(ch: RustChar): Boolean {
    if (ch.isAscii()) {
        return ASCII_CONTINUE and (U128(0x0uL, 0x1uL) shl (U128.fromUInt(ch.value)).toInt()) != U128(0x0uL, 0x0uL)
    }
    val chunk = (TRIE_CONTINUE.value.getOrNull(ch.value.toInt() / 8 / CHUNK) ?: ZERO)
    val offset = chunk.toInt() * CHUNK.toInt() / 2 + ch.value.toInt() / 8 % CHUNK.toInt()
    return (LEAF.value[offset]).wrappingShr(ch.value % 8u) and 1u.toUByte() != 0u.toUByte()
}
