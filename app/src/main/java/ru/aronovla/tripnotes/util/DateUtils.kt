package ru.aronovla.tripnotes.util

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val dateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}

fun formatRange(start: Long, end: Long): String =
    "${dateFormatter.format(Date(start))} - ${dateFormatter.format(Date(end))}"


fun formatIsoDate(iso: String): String =
    runCatching {
        val d = LocalDate.parse(iso)
        dateFormatter.format(
            Date(d.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        )
    }.getOrDefault(iso)


fun utcDayStart(millis: Long): Long =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

fun tomorrowUtcDayStart(): Long =
    LocalDate.now()
        .plusDays(1)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

fun utcMillisToIsoDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

fun isoDateToUtcMillis(iso: String): Long =
    LocalDate.parse(iso)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

fun utcMillisToLocalDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
