package com.example.passwordmanager.utils
import kotlin.random.Random

object PasswordGenerator {
    private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#\$%^&*()-_=+[]{};:'\",.<>?/\\|`~"
    private val ALL = (UPPER + LOWER + DIGITS + SYMBOLS).toCharArray()
    fun generate(length: Int = 12): String {
        val rnd = Random(System.currentTimeMillis())
        val sb = StringBuilder()
        sb.append(UPPER.random(rnd))
        sb.append(LOWER.random(rnd))
        sb.append(DIGITS.random(rnd))
        sb.append(SYMBOLS.random(rnd))
        for (i in 4 until length) sb.append(ALL.random(rnd))
        return sb.toString().toList().shuffled(rnd).joinToString("")
    }
}
