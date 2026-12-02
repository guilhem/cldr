---
title: An opt-in French Republican calendar
---

# Add an opt-in French Republican calendar identifier and locale data

Draft for CLDR and ICU review, 2 December 2026. `frrev` is a candidate Unicode `ca` value. The example tag `fr-FR-u-ca-frrev` requests French formatting with this calendar. The proposed `since="50"` follows the version in the development checkout and would need to match the release that actually adopts the identifier. [Unicode calendar identifiers](https://unicode.org/reports/tr35/#UnicodeCalendarIdentifier)

## Who would use it

A genealogist transcribing a French record can already store `DATE FRENCH_R 18 BRUM 8` in GEDCOM 7. A localized date control could present the same day as `18 brumaire an 8` and accept it as input. The GEDCOM specification defines twelve month tags and a separate `COMP` tag. The genealogy programs Gramps and Heredis document Republican date entry, including complementary days. The French Senate publishes a concordance for reading the historical record. [GEDCOM calendar definition](https://gedcom.io/terms/v7/cal-FRENCH_R) · [Gramps date handling](https://gramps-project.org/wiki/index.php/Date_Handler) · [Heredis date entry](https://help.heredis.com/en/dates/) · [Senate concordance](https://www.senat.fr/connaitre-le-senat/lhistoire-du-senat/dossiers-dhistoire/le-senat-conservateur/tableau-de-concordance-entre-les-calendriers-republicain-et-gregorien.html)

There is also a present-day display use. An open-source Android widget offers the current Republican date and a choice of astronomical and arithmetic year boundaries. The IMCCE announced a public calculator with Republican calendar conversion. These examples establish software use. They do not measure the number of daily users or establish a preferred civil calendar for a territory. [Android widget](https://github.com/caarmen/FRCAndroidWidget) · [Paris Observatory’s conversion service](https://www.imcce.fr/news/service-calcul-concordance-calendriers)

## Calendar identity

ICU’s Locale Explorer demo already includes a C++ Republican calendar. Its astronomical branch uses a placeholder arithmetic leap rule. The ICU4J prototype below uses equinox dates for the historical and modern periods. On Android, a user has also requested the calendar for Birday. In 2023 AOSP disabled a regional calendar selector after some choices caused exceptions in Java. A platform integration would need to exercise date input across consumers before exposing the preference. [ICU demo](https://github.com/unicode-org/icu-demos/blob/main/locexp/util/repubcal.cpp#L235-L256) · [Birday request](https://github.com/m-i-n-a-r/birday/issues/314) · [AOSP change](https://android.googlesource.com/platform/packages/apps/Settings/+/22dff773fa57e11b52e334535a5d80a70f71108d)

The epoch is 22 September 1792 Gregorian, or 1 vendémiaire an I. The Convention adopted the calendar during 1793 and applied the era retrospectively. Its initial period of official use ended on 31 December 1805, or 10 nivôse an XIV. Each year has twelve 30-day months and five or six complementary days. The year beginning in autumn of Gregorian year *Y* has Republican year number *Y* − 1791. [Convention decree, 4 frimaire an II](https://www.persee.fr/doc/arcpa_0000-0000_1912_num_80_1_39077_t1_0006_0000_3) · [Angers municipal archives](https://archives.angers.fr/aide-memoire/angers-en-dates/comprendre-les-dates-calendriers-et-debut-d-annee/calendrier-republicain/index.html)

The proposed `frrev` identifies the September equinox convention. The first day is determined from the apparent solar date at the Paris Observatory meridian at the instant of the autumnal equinox. The observer’s time zone determines the local civil date being converted. It never relocates the reference meridian. A runtime can use a reviewed table of successive year starts and reject dates outside its documented range. Continued use beyond year XIV is an astronomical extension of the historical practice. Applications that intentionally choose a Romme-style arithmetic extension need to distinguish their results wherever the year boundaries differ. [IMCCE autumnal equinox ephemeris](https://www.imcce.fr/newsletter/docs/Equinoxe_automne_1583_2999.pdf) · [Widget calculation options](https://github.com/caarmen/FRCAndroidWidget)

| Gregorian civil date | Republican fields | Reason to test |
| --- | --- | --- |
| 1792-09-22 | Year I, Vendémiaire 1 | Epoch |
| 1795-09-22 | Year III, complementary day 6 | Last day of a long year |
| 1795-09-23 | Year IV, Vendémiaire 1 | Year rollover |
| 1799-11-09 | Year VIII, Brumaire 18 | Historical date and field order |
| 2026-09-23 | Year CCXXXV, Vendémiaire 1 | Modern equinox convention |

The first four examples are covered by the historical concordance. The modern example uses the IMCCE September 2026 equinox and the Paris day rule. Roman numerals in this table follow the historical convention. Decimal years keep the example formatting and parsing available to existing numeric fields. [Gard departmental archives](https://archives.gard.fr/fileadmin/mediatheque-satellite/archives/documents/02_RECHERCHER/01_Boite-a-outils/Calendrier-republicain/Archives-dep-Gard_Calendrier-republicain_Tableau-complet.pdf) · [IMCCE ephemeris](https://www.imcce.fr/newsletter/docs/Equinoxe_automne_1583_2999.pdf)

## Proposed data and implementation boundary

The CLDR prototype registers `ca=frrev`, records a solar calendar with one era starting on 1792-09-22, and supplies month and era names for root, English and French through normal locale inheritance. The thirteenth month slot holds the complementary period, which gives GEDCOM `COMP` a round-trip representation. Both month pickers and parsers must accept only five complementary days in a common year and six in a long year. The regular long date in English can display `Brumaire 18, Year 8`. The corresponding French pattern displays `18 brumaire an 8`.

The French stand-alone label for the intercalary period is `jours complémentaires`. Inside a date the numbered form is `1 sans-culottide an 1`. An archival concordance uses numbered singular forms for these days. The Académie records the hyphenation and the historical use of both names. English uses `Complementary Days` for the period and `Complementary Day 1, Year 1` for the date. [Tarbes municipal archives, concordance table](https://www.tarbes.fr/wp-content/uploads/2021/02/03-02-08-04-repertoire_periode_revolutionnaire.pdf#page=67) · [Dictionnaire de l’Académie française](https://www.dictionnaire-academie.fr/article/A9S0385)

The existing `E` field continues to denote a weekday in the ordinary seven-day cycle. The historical ten-day *décade* restarts with each regular month and has no weekday on the complementary days. Consumers needing a *décade* can derive its position from the Republican month and day. Decimal clock time is a separate request. Territory calendar preferences and the hour-cycle registry are outside this data change. [LDML dates](https://unicode.org/reports/tr35/tr35-dates.html)

Quarter patterns need a decision for complementary days. The shared ICU formatter groups consecutive month slots in threes, so during that period `Q` returns 5 and `QQQQ` returns an empty string. The prototype supports displaying these days with the ordinary date patterns above. Assigning them a quarter would require an explicit convention.

CLDR review is requested on the identifier and equinox convention, the names of the era and intercalary period, usage evidence, translation coverage, and the suitability of the generic era and month fields for these forms. ICU implementation must provide field conversion, strict input validation, and round-trip tests before applications can rely on formatted or parsed dates. The committee should also decide whether an approved implementation can expose a documented finite range given astronomical uncertainty near midnight. A genealogy interchange identifier expresses the recorded fields and carries no assertion that a particular modern leap rule was used.

## Try the ICU4J prototype

The [companion ICU branch](https://github.com/guilhem/icu/tree/french-republican-calendar) supports civil dates from 1792-09-22 through 2101-09-22 inclusive. To try it from the root of that checkout with Maven and a JDK:

```sh
cd icu4j
mvn -pl main/icu4j -am -DskipTests package
jshell --class-path main/icu4j/target/icu4j-80.0.1-SNAPSHOT.jar
```

In JShell, format a date and read it back:

```java
import com.ibm.icu.text.DateFormat;
import com.ibm.icu.util.ULocale;
var format = DateFormat.getDateInstance(DateFormat.LONG, ULocale.forLanguageTag("fr-u-ca-frrev"));
format.setTimeZone(com.ibm.icu.util.TimeZone.GMT_ZONE);
format.setLenient(false);
var instant = java.time.Instant.parse("2026-12-02T00:00:00Z");
format.format(java.util.Date.from(instant));  // "11 frimaire an 235"
format.parse("11 frimaire an 235").toInstant().equals(instant);  // true
```
