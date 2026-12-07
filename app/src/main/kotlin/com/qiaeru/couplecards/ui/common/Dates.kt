package com.qiaeru.couplecards.ui.common

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** The date and the time of an instant, formatted for [locale] in [zone]. */
fun formatDrawnAt(epochMillis: Long, locale: Locale, zone: ZoneId): Pair<String, String> {
  val instant = Instant.ofEpochMilli(epochMillis).atZone(zone)
  val date = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale).format(instant)
  val time = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(instant)
  return date to time
}
