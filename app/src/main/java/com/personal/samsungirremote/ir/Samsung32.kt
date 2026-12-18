package com.personal.samsungirremote.ir

/**
 * Samsung32: 32 data bits, sent MSB first, address in the top 16 bits, then a command
 * byte followed by its inverse. Timings in microseconds.
 *
 * 0xE0E040BF is address 0xE0E0, command 0x40, inverse 0xBF.
 */
object Samsung32 {

    const val HEADER_MARK = 4500
    const val HEADER_SPACE = 4500
    const val BIT_MARK = 560
    const val ONE_SPACE = 1690
    const val ZERO_SPACE = 560
    const val TRAILING_MARK = 560

    const val DATA_BITS = 32
    const val PATTERN_LENGTH = 2 + DATA_BITS * 2 + 1

    const val DEFAULT_FREQUENCY = 38000
    const val DEFAULT_ADDRESS = 0xE0E0

    /** Builds the full int[] burst from a 32-bit code. No pattern is ever hard-coded. */
    fun encode(code: Int): IntArray {
        val pattern = IntArray(PATTERN_LENGTH)
        var index = 0
        pattern[index++] = HEADER_MARK
        pattern[index++] = HEADER_SPACE
        for (bit in DATA_BITS - 1 downTo 0) {
            pattern[index++] = BIT_MARK
            val one = (code ushr bit) and 1 == 1
            pattern[index++] = if (one) ONE_SPACE else ZERO_SPACE
        }
        pattern[index] = TRAILING_MARK
        return pattern
    }

    /** Decodes a pattern produced by [encode] back to its 32-bit code, or null if it is not one. */
    fun decode(pattern: IntArray): Int? {
        if (pattern.size != PATTERN_LENGTH) return null
        if (pattern[0] != HEADER_MARK || pattern[1] != HEADER_SPACE) return null
        if (pattern[PATTERN_LENGTH - 1] != TRAILING_MARK) return null
        var code = 0
        for (bit in 0 until DATA_BITS) {
            val markIndex = 2 + bit * 2
            val spaceIndex = markIndex + 1
            if (pattern[markIndex] != BIT_MARK) return null
            code = code shl 1
            when (pattern[spaceIndex]) {
                ONE_SPACE -> code = code or 1
                ZERO_SPACE -> Unit
                else -> return null
            }
        }
        return code
    }

    fun address(code: Int): Int = (code ushr 16) and 0xFFFF

    fun command(code: Int): Int = (code ushr 8) and 0xFF

    fun inverse(code: Int): Int = code and 0xFF

    /** Samsung32 carries a command and its bitwise inverse; the two must XOR to 0xFF. */
    fun isChecksumValid(code: Int): Boolean = (command(code) xor inverse(code)) == 0xFF

    fun build(address: Int, command: Int): Int {
        val addressPart = (address and 0xFFFF) shl 16
        val commandPart = (command and 0xFF) shl 8
        val inversePart = (command and 0xFF) xor 0xFF
        return addressPart or commandPart or inversePart
    }

    fun format(code: Int): String = String.format("%08X", code)

    /** Accepts "E0E040BF", "0xE0E040BF", "e0e0 40bf" and similar. */
    fun parse(text: String): Int? {
        val cleaned = text.trim()
            .removePrefix("0x")
            .removePrefix("0X")
            .replace(" ", "")
            .replace("_", "")
            .replace(":", "")
        if (cleaned.isEmpty() || cleaned.length > 8) return null
        if (!cleaned.all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' }) return null
        return cleaned.toLongOrNull(16)?.toInt()
    }
}
