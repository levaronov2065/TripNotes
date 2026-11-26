package com.example.tripnotes.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val dateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

fun formatRange(start: Long, end: Long): String =
    "${dateFormatter.format(Date(start))} - ${dateFormatter.format(Date(end))}"

/** Начало UTC-дня для значения из DatePicker (там всё в UTC-полночь). */
fun utcDayStart(millis: Long): Long =
    Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

fun tomorrowUtcDayStart(): Long {
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val tomorrow = Calendar.getInstance().apply {
        timeInMillis = today
        add(Calendar.DAY_OF_MONTH, 1)
    }.timeInMillis
    return utcDayStart(tomorrow)
}