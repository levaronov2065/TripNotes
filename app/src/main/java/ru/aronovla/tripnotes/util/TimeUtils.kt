package ru.aronovla.tripnotes.util


fun formatMinutesToTime(minutes: Int): String {
    val normalized = ((minutes % (24 * 60)) + 24 * 60) % (24 * 60)

    val hours = normalized / 60
    val mins = normalized % 60

    return String.format(
        "%02d:%02d",
        hours,
        mins
    )
}

fun parseTimeToMinutes(time: String): Int {
    val parts = time.split(":")

    if (parts.size != 2) return -1

    val hours = parts[0].toIntOrNull() ?: return -1
    val minutes = parts[1].toIntOrNull() ?: return -1

    if (hours !in 0..23 || minutes !in 0..59) return -1

    return hours * 60 + minutes
}