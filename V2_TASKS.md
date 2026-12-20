## V2 / Future Enhancements - Angler Catch Log & Weather Sync

- **Leverage `TackleItem` for catch lures:** Link `CatchLog` directly to a user's `TackleItem` records (with a `<select>` dropdown on `logCatches.jsp` and `editCatch.jsp` plus a custom fallback) instead of storing lure names as free-form text, reducing duplicate/inconsistent entries.
- **Species lookup table:** Introduce a normalized `species` reference table and dropdown selection to standardize species names across catch logs and keep dashboard filters and stats accurate.
- **Map-based location picker / geolocation:** Replace manual latitude/longitude entry with a map picker or browser current-location lookup.
- **Dashboard UX & analytics:** Add Edit/Delete buttons directly to the dashboard Actions column, consider jQuery DataTables for sorting/searching/pagination, and add charts or weather-based filters.
- **Portfolio demo polish:** Populate the app with a larger set of representative catch records and embed screenshots or a short animated GIF directly in the README.
