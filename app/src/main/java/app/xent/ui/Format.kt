package app.xent.ui

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs

fun money(cents: Long, symbol: String): String {
    val a = abs(cents)
    val body = String.format(Locale.getDefault(), "%,d.%02d", a / 100, a % 100)
    return (if (cents < 0) "-" else "") + symbol + body
}

/** Turns "12.50" or "12,5" into 1250 cents. Returns null if it isn\'t a valid amount. */
fun parseCents(text: String): Long? {
    val t = text.trim().replace(",", ".")
    if (t.isEmpty()) return null
    return try {
        BigDecimal(t).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
    } catch (e: Exception) {
        null
    }
}

enum class Status { OK, WARN, OVER }

fun statusOf(spent: Long, limit: Long): Status = when {
    spent <= 0 -> Status.OK
    limit <= 0 -> Status.OVER
    spent > limit -> Status.OVER
    spent * 10 >= limit * 8 -> Status.WARN
    else -> Status.OK
}
