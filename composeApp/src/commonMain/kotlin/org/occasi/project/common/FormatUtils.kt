package org.occasi.project.common

/**
 * Formats an integer as an Indian Rupee price string with Indian comma grouping.
 * Uses the Indian numbering system: first group of 3 digits from right, then groups of 2.
 * Examples: 2500 → "₹ 2,500", 100000 → "₹ 1,00,000"
 */
fun Int.formatAsPrice(): String {
    val str = this.toString()
    val sb = StringBuilder()
    var count = 0
    for (i in str.length - 1 downTo 0) {
        sb.append(str[i])
        count++
        if (count == 3 && i != 0) {
            sb.append(',')
        } else if (count > 3 && (count - 3) % 2 == 0 && i != 0) {
            sb.append(',')
        }
    }
    return "₹ ${sb.reverse()}"
}

/**
 * Formats an integer count into a compact display string.
 * Values >= 1000 are shown with a "k" suffix (e.g., 1200 → "1.2k").
 * Values < 1000 are shown as plain number strings (e.g., 500 → "500").
 */
fun Int.formatAsCount(): String = when {
    this >= 1000 -> "${(this / 100) / 10.0}k"
    else -> this.toString()
}
