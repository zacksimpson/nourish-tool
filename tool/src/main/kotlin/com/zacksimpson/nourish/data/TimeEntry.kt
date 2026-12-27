package com.zacksimpson.nourish.data

/** "20:00" -> "8:00 PM" */
fun formatTime(time24: String): String {
    val (hStr, mStr) = time24.split(":")
    val h = hStr.toInt()
    val ampm = if (h >= 12) "PM" else "AM"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "$h12:$mStr $ampm"
}

/** digits typed on the time picker ("HMM" or "HHMM") plus AM or PM -> "HH:MM" */
fun digitsToTime(digits: String, ampm: String): String {
    var h = if (digits.length == 3) digits[0].digitToInt() else digits.substring(0, 2).toInt()
    val m = digits.takeLast(2)
    if (ampm == "PM" && h != 12) h += 12
    if (ampm == "AM" && h == 12) h = 0
    return "${h.toString().padStart(2, '0')}:$m"
}

/** "HH:MM" -> the picker's digits and AM or PM, to start the picker on a saved time */
fun timeToDigits(time24: String): Pair<String, String> {
    val (hStr, mStr) = time24.split(":")
    var h = hStr.toInt()
    val ampm = if (h >= 12) "PM" else "AM"
    if (h > 12) h -= 12
    if (h == 0) h = 12
    return Pair("${h.toString().padStart(2, '0')}$mStr", ampm)
}

/**
 * which digits the 12 hour time picker accepts. digits fill from the right:
 * "6" ->  "  : 6", "63" -> "  :63", "630" -> "6:30", "1230" -> "12:30"
 */
object TimePickerLogic {
    /** 4 digits, or 3 that don't start with 0 (a leading 0 is still on the way to 4) */
    fun isComplete(digits: String): Boolean =
        digits.length == 4 || (digits.length == 3 && digits[0] != '0')

    /** whether [next] still leads to a real time once added to [current] */
    fun isValidNextDigit(current: String, next: Char): Boolean {
        val p = current + next
        return when (p.length) {
            1 -> true
            // "0" starts an hour like 06, anything else is followed by the tens of the minutes
            2 -> if (p[0] == '0') p[1] != '0' else p[1].digitToInt() <= 5
            3 -> if (p[0] == '0') p[2].digitToInt() <= 5 else p.substring(1).toInt() <= 59
            4 -> p.substring(0, 2).toInt() in 1..12 && p.substring(2).toInt() <= 59
            else -> false
        }
    }

    /** the time as typed so far, padded so the colon stays put */
    fun display(digits: String): String = when (digits.length) {
        1 -> "  : ${digits[0]}"
        2 -> "  :$digits"
        3 -> "${digits[0]}:${digits.substring(1)}"
        4 -> "${digits.substring(0, 2)}:${digits.substring(2)}"
        else -> "  :  "
    }
}
