package com.example.tripnotes.util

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

/** Начало UTC-дня для значения из DatePicker. */
fun utcDayStart(millis: Long): Long =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

/** Завтрашний день пользователя как UTC-полночь (формат DatePicker). */
fun tomorrowUtcDayStart(): Long =
    LocalDate.now()
        .plusDays(1)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

/** UTC-миллисекунды из DatePicker -> "yyyy-MM-dd" для колонки date в Supabase. */
fun utcMillisToIsoDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()