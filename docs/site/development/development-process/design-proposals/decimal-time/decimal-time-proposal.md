---
title: French decimal time as an optional regional preference
---

# French decimal time as an optional regional preference

Could CLDR and ICU support formatting and parsing French Revolutionary decimal time independently of the date calendar? A reader could keep Gregorian dates and read noon as `5:00`, or select Republican dates and continue reading noon as `12:00`. This is a user preference available in any region. We propose leaving each locale's existing defaults in place.

ICU-6003 asked for both formatting and parsing. A 2007 comment questioned the modern use of the Republican calendar, and ICU closed the ticket as “Won't Fix”. In June 2026 a By My Watch user specifically requested an optional decimal clock alongside the Republican date. A Perl DateTime module already accepts decimal clock input. We would welcome a separate assessment of the clock. [ICU-6003](https://unicode-org.atlassian.net/browse/ICU-6003) · [By My Watch request](https://github.com/leoherzog/bymywatch/issues/10) · [Perl DateTime documentation](https://metacpan.org/pod/DateTime::Calendar::FrenchRevolutionary#Constructors)

## Formatting and parsing

One nominal local day has ten hours of 100 minutes of 100 seconds. Apply the selected time zone first. Let `m` be the millisecond count from the resulting wall-clock fields on the ordinary 24-hour scale. For example, local noon gives `m = 43,200,000` even on a day when the UTC offset changes.

| Civil wall time | Decimal hours and minutes | Decimal hours, minutes and seconds |
| --- | --- | --- |
| 00:01:26.399 | 0:00 | 0:00:99 |
| 00:01:26.400 | 0:01 | 0:01:00 |
| 12:00:00.000 | 5:00 | 5:00:00 |
| 23:59:59.999 | 9:99 | 9:99:99 |

For second precision, divide `m` by 864, discard the remainder and split the result into decimal hours, minutes and seconds. For minute precision, divide by 86,400 and discard the remainder. The examples use Latin digits and a colon. Localized display should use the selected numbering system and locale time separator.

Strict parsing accepts hours 0–9 (optionally zero-padded) and minutes and seconds 00–99. The two-field pattern here means hours and minutes, so `00:01` is one decimal minute, or 86.4 ordinary seconds. In an explicitly minute-and-second pattern, the same digits would mean one decimal second, or 0.864 ordinary seconds. An omitted seconds field means zero. The result is a local wall time at the beginning of the displayed unit, computed as `((h × 100 + min) × 100 + sec) × 864` milliseconds. A caller requesting an instant supplies a date and time zone. Existing gap and overlap policies apply. In Paris, `0:93:75` means 02:15, which has no corresponding instant on March 29, 2026 and two on October 25, 2026. A valid explicit offset distinguishes the two.

## Decision requested

The existing `hc` values describe hour cycles. Decimal time changes the units of the minute and second as well. Is an independent time-system preference appropriate in LDML, and would ICU consider a prototype against the attached vectors? The choice of identifier and pattern representation is open for review. [UTS #35, dates](https://unicode.org/reports/tr35/tr35-dates.html)

In the accompanying TSV, each format row starts from a UTC instant. Each parse row supplies a decimal time and a local date and lists all matching UTC instants in chronological order. `gap` denotes a valid local reading with no matching instant, and `invalid` denotes an out-of-range field. [Reference vectors](decimal-time-vectors.tsv)

To run the examples with JDK 17 or later, download the [Java example](CheckDecimalTime.java) and the TSV to the same directory and run:

```sh
java CheckDecimalTime.java decimal-time-vectors.tsv
```
