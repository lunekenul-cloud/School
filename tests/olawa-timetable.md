# Oława urban bus timetable
Bundled snapshot of the nine [OPGP urban timetables](https://opgp.olawa.pl/rozklady-jazdy-i-cenniki/), checked December 2026. Scheduled times, not real-time positions, holiday overrides or regional coach schedules. Times use Europe/Warsaw.

Each record is a connection within one bus journey between Oława PKP and either the numbered Dworzec Autobusowy stop (18) or the separately labeled D.A. variant (shown as D.A.). D = weekdays except public holidays. C = weekends and public holidays. The b suffix excludes New Year's Day, Easter Sunday and Christmas Day. The n suffix excludes Holy Saturday, Christmas Eve and New Year's Eve.

- [Line 0 weekday](https://opgp.olawa.pl/wp-content/uploads/2025/12/165376-0-roboczy-.pdf)
- [Line 1 weekday](https://opgp.olawa.pl/wp-content/uploads/2025/12/165377-1-roboczy-.pdf)
- [Line 1 weekend/holiday](https://opgp.olawa.pl/wp-content/uploads/2025/12/165378-1-sobota-.pdf)
- [Line 3 weekday](https://opgp.olawa.pl/wp-content/uploads/2025/12/165379-3-roboczy-.pdf)
- [Line 3 weekend/holiday](https://opgp.olawa.pl/wp-content/uploads/2025/12/165380-3-sobota-.pdf)
- [Line 4 weekday](https://opgp.olawa.pl/wp-content/uploads/2026/10/165381-4-roboczy-zmiana-od-01.10.2026.pdf)
- [Line 13 weekday](https://opgp.olawa.pl/wp-content/uploads/2026/02/165383-13-roboczy-zmiana-od-19.01.2026-r.pdf)
- [Line 13 weekend/holiday](https://opgp.olawa.pl/wp-content/uploads/2025/12/165384-13-sobota-.pdf)
- [Line 10 weekday](https://opgp.olawa.pl/wp-content/uploads/2024/01/165382-10-roboczy.pdf)

Run the schedule assertions with `bash tests/check-bus-schedule.sh` (JDK 17+).
