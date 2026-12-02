# Quote404 (Android) — Changelog

> **Reconstructed from build logs and contemporaneous notes — not git history.**
> This project predates version control; the entries below were rebuilt from
> `apkbuild` build/package logs, APK file dates, and dated working notes
> (`~/memory/2026-09-*.md`). Only details confirmed by those sources are
> listed. Dozens of intermediate builds shipped between the milestones below;
> the surviving APKs are the ground truth for what each version contained.

## v1.92.1 — 2026-12-01 (versionCode 191)

- **New: save a quote card as a picture on the phone.** The Share dialog
  gains "Save image to phone": it writes the same PNG Share would send
  into **Pictures/Quote404** in the gallery — no share sheet, nothing
  leaves the device. With a site ("Quote theme") card selected it saves
  directly; otherwise it opens the style picker, whose preview now has a
  **Save** button next to Share that saves the exact previewed card and
  leaves the preview open.
- Implementation: `writeBitmapToGallery` (MediaStore on API 29+, no
  permission needed; media-scanner fallback below) plus
  `renderAndSaveQuoteCard` / `renderAndSaveSiteQuoteCard` mirroring the
  share paths, so a saved card is pixel-identical to a shared one.
- Tests: 85/85 passing (no new tests — the gallery write is Android-only;
  rendering is covered by the existing suite's paths).

## v1.92.0 — 2026-11-30 (versionCode 190)

- **New: Year in Quotes** (Export → Year in Quotes): your reading year in
  numbers — quotes read, different quotes, reading days, longest daily
  streak, favorites added, most-read database, a reads-by-month bar chart,
  and your most-read quote (tap it to open it). Year chips switch between
  years that have reading history; a year with no reading shows a friendly
  empty state, and a history that starts mid-year says so.
- **Shareable recap card:** "Share my recap card" renders a 1080×1350 image
  card with the year's headline stats and the standing Quote404 footer.
- Built entirely on the existing view log (`history_views`) and favorites
  timestamps — no schema change, no migration. Aggregation lives in the
  pure, unit-tested `YearStats` object; new MetaDao range queries feed it.
- **Tests: 77 → 85, all passing** (new `YearStatsTest`, 8 tests: streaks
  across gaps and month boundaries, same-day dedupe, month bucketing,
  busiest month, empty input).
- Build tooling: `apkbuild/build_finish.sh` added — a finish-only variant
  of build.sh that reuses kapt's generated sources, so a build killed
  mid-compile (a rough night of host restarts/OOM kills) can resume at the
  full-compile step instead of starting over.

## v1.90.1 — 2026-11-29 (versionCode 189)

- **Fix:** timestamps like `[9:05 PM]` (space before AM/PM) are now
  stripped like the other formats — the regex only allowed the marker
  glued to the digits. Found by a new failing unit test.
- **Fix:** a latent Clean mode crash — the substitute pick used
  `abs(hash) % size`; `abs(Int.MIN_VALUE)` stays negative, so one hash
  chain in ~2^32 would index negatively. Now `Math.floorMod`.
- **Polish:** Sticker packs row in Export uses a sticker icon (was the
  download icon); the dual-pane "Tap a quote to read it here"
  placeholder text is centered.
- **Tests:** suite grew 50 → **77 tests, all passing**, run against the
  exact classes packaged into this APK. New coverage: the
  cleanDisplayText pipeline itself (line endings, U+FFFD stripping,
  timestamp formats, IRC/slash breaks, paragraph separation), the
  AutoTagger, the .txt export format, TTS nick cleaning, and
  DisplayPrefs break mapping.

## v1.90.0 — 2026-11-28 (versionCode 188)

- **Sticker packs (new feature):** Export → Sticker packs builds a pack
  from the current database's favorites — each quote rendered as a
  512x512 PNG sticker (Canvas renderer, auto-fit text, www.Quote404.com
  footer) plus a 96x96 tray icon and a pack.json manifest, up to 30
  stickers (WhatsApp's per-pack cap). Packs live in
  filesDir/sticker_packs/; Share exports the pack as a ZIP for
  sticker-importer apps (WhatsApp/Telegram). Rendering applies the
  Clean mode / Kid-safe display transforms like the on-screen pipeline.
- **Automated test suite (new):** the project's first — 50 JUnit tests
  under quote-browser-app/tests/ covering Clean mode substitution,
  the Kid-safe mask, share-text formatting, username stripping, the
  quote-length filter, word counting, and the line-break normalizers.
  Runner: apkbuild/run_tests.sh (JUnit 4 jars in apkbuild/test-libs/,
  never on the app classpath). Result at release time: 50/50 passed,
  run against the exact classes packaged into this APK.

## v1.89.11 — 2026-11-25 (versionCode 187)

- **Fold7 dual-pane (new feature, completes the v1.89 lane):** Browse at
  720dp and wider (the unfolded Fold7, tablets, wide split-screen) splits
  into two panes — the quote list keeps the left ~46% and a tapped quote
  opens in the right pane instead of navigating to the full-screen detail.
  The pane hosts the full DetailScreen (same DetailViewModel wiring as the
  detail route: favorite, share, categories, lists, read-along), keyed per
  quote so tapping another row swaps it in. Implemented in AppNav by
  wrapping the Browse destination and intercepting its quote/QOTD click
  callbacks only when wide; BrowseScreen is untouched, and narrow windows
  keep the classic navigate-to-detail flow. An empty state explains the
  pane until the first tap. This closes the last open v1.89-lane feature
  (after Clean mode + automation intents in v1.89.10).

## v1.89.10 — 2026-11-25 (versionCode 186)

- **Clean mode (new feature):** a Settings → Your data → Features toggle
  (next to Kid-safe) that swaps profanity for milder substitute words at
  render time — fuck → fudge/frick/flip, shit → shoot/shucks/crud, ~85
  words with variants, case preserved, the pick deterministic per quote.
  Display-only; stored text never changes. Applies on cards, detail,
  ambient mode, and exports (what you see is what the shared card shows);
  composes with Kid-safe (substitution first, mask catches the rest).
- **Automation intents (new feature):** an exported broadcast receiver for
  Tasker / MacroDroid / adb — `com.quotebrowser.app.action.RANDOM_QUOTE`
  and `.QUOTE_OF_THE_DAY`, with `db`, `reply_package`/`reply_action`,
  `clipboard`, and `notify` extras; answers with a `QUOTE_RESULT`
  broadcast (kind, db_id, db_name, number, rating, text). Picks honor the
  ping content filters, the maturity ceiling, and Clean mode / Kid-safe.
  Documented in Help → Automation.
- Build recovery note: `apkbuild/build/` had been wiped; `build/aar` was
  reconstructed from `deps.json` + `libs/` by the new
  `apkbuild/extract_aars.py` (119 AARs), and the lifecycle-livedata-core
  2.4.0 classes.jar swap was redone from the Google Maven AAR.

## v1.89.9 — 2026-10-20 (versionCode 185)

- **Settings reorganized into a drill-in index (Clint: "an endless scrolling
  nightmare"):** Settings now opens to three categories — Appearance,
  Reading, Your data — and each opens as its own page with a
  "‹ All settings" back row (system back works too). Search still flattens
  everything into one results list; pinned and recently-changed rows jump
  straight to the right page.
- **Database management** (download / uninstall / redownload) lives at
  Settings → Your data → Databases.
- **Newly installed databases now appear in the switcher immediately** —
  the browse list no longer goes stale until an app restart (the TFLN
  install needed a restart to show up).

## v1.89.4 — 2026-10-14 (versionCode 180)

- **Community catalogs (Clint):** plugins now install from GitHub too.
  A `plugins` release on this repo carries plugin zips + a plugins.json
  catalog (author, type, version, description, SHA-256 per plugin).
  - On startup the app checks both catalogs: updates to installed
    databases still auto-apply; NEW databases, NEW plugins, and plugin
    updates are **offered** in a checkbox screen — nothing installs
    without a tap. "Not now" silences that version; a newer one
    re-offers.
  - Settings / Databases / Plugins all have a manual "Check for new
    databases & plugins" that ignores dismissals.
  - The Plugins screen gains an "Available on GitHub" section with
    author names and one-tap installs, plus update badges.
  - Anyone can make a plugin and submit it by pull request — see
    PLUGINS.md (new) and community-plugins/. Plugins are data packs
    only (themes, quotes, export styles, voices, layouts), never code.

## v1.89.3 — 2026-10-13 (versionCode 179)

- **Fixed the two broken sample plugins (Clint's screenshot):** the
  Sample Export Styles and Sample Voice Pack manifests were missing the
  `apiVersion` field the plugin loader requires, so they showed as red
  "Unknown type" error cards. Both now carry `"apiVersion": 1`.
- **Five new bundled sample plugins** (one per type): Arcade After Dark
  theme pack (CRT Terminal + Synthwave Sunset), Poster & Print export
  styles (Movie Poster + Clean Print), Dramatic Voices (Trailer
  Narrator, Chipmunk, Midnight Radio — on-device TTS presets), Stoic
  Mornings quote pack (25 public-domain quotes: Marcus Aurelius,
  Seneca, Epictetus), Big Print layout pack (large-type high-contrast).

## v1.89.2 — 2026-10-13 (versionCode 178)

- **Export search results (Clint):** Search gains an "Export results"
  button that captures the FULL matching set (every match in on-screen
  order, not just the scrolled window) and opens Export on a new
  "Search results" scope — every format and option works (TXT/JSON/XML/
  CSV/PNG/PDF/EPUB/ANKI/MP4/M4A/HTML, one file or per-quote, strip
  usernames, etc.). Exports are titled from the query ("Search - …").
  Picking the scope manually with nothing captured shows an explanatory
  empty state instead of exporting the wrong thing.
- **Friends theme shuffle (Clint):** the "Sunset Hangout" palette
  (formerly the Friends DB theme, id db_friends) is now a general
  preset in the Themes screen (Dark group). The Friends database gets a
  new default theme, "Friends — Wall" (db_friends_wall): a light,
  nostalgic early-Facebook wall-post look (page #ECEFF5, white cards,
  classic FB blue #3B5998), keeping the chat-bubble cards — Clint's
  lines now ride a blue gradient. List, detail, share and exports all
  render the active palette identically; a per-DB override back to
  Sunset Hangout restores the plum/sunset card everywhere.

## v1.89.1 — 2026-10-13 (versionCode 177)

- **Load .db files directly (Clint):** Settings → Databases and the
  first-run picker now have "Load a .db file". A file whose name matches
  an online database (e.g. a bash_im.db copied from a PC) installs AS
  that database — works fully offline; if it's already installed the
  file merges in (user category tables preserved). A file matching the
  official copy exactly is stamped current; a different build installs
  too and the startup check can refresh it later. Any other valid quote
  database is added as your own, like an import.
- **Fixes the v1.89.0 launch crash:** that build's dex contained no R
  classes at all (NoClassDefFoundError androidx/work/R$bool at startup).
  Root cause: package.sh ran javac over the generated R sources with no
  -encoding flag — under a non-UTF-8 locale javac failed on UTF-8
  characters and the failure was swallowed by a pipe, so packaging
  continued without the R classes. package.sh now passes
  `-encoding UTF-8` and aborts if javac fails; releases are additionally
  verified by a dex inventory (R-class definition count matches the
  v1.88.40 baseline exactly: 1,776).

## v1.89.0 — 2026-10-13 (versionCode 176) — SHIPPED BROKEN, superseded same day by v1.89.1

> The v1.89.0 APK crashed at launch on device (missing R classes — see
> v1.89.1 above). The feature work below is real and carried into
> v1.89.1; don't install the v1.89.0 APK.


- **Databases are now downloads, not bundled (Clint):** the 13 quote
  databases no longer ship inside the APK. They are hosted as assets on
  this repo's `databases` release with a manifest.json (revision, sha256,
  content hash, size, quote count, label, date per database).
  - First run shows a picker: choose which databases to install, with
    sizes and quote counts; "Skip for now" is allowed.
  - Every startup checks installed databases against the manifest and
    silently downloads + merges updates (user category tables live inside
    the .db files, so updates always merge, never replace).
  - Settings → Databases: install, update, re-download, or uninstall any
    database; uninstalling the current one switches away first.
  - New databases need only a file + manifest entry on the release — no
    app update (the catalog is fully manifest-driven).
  - Upgrades keep everything: on-device database files stay in place and
    are adopted via a content-hash check (SHA-256 over number/rating/
    text/url), so nothing re-downloads unless its content changed.
  - Your own databases live in the same screen: create your own, import
    your own chat/text files into them, or import a .db file.
  - The .db sources moved in-repo from app assets to `databases/` (still
    the upload source for the release). APK is ~53MB smaller (50.8MB).
  - The repo is now public so the app can download anonymously.

## v1.88.40 — 2026-10-12 (versionCode 175)

- **Friends conversations separated (Clint's Fold7 screenshots of #10/#112):**
  the transcripts were stored as single lines with inline `<Nick>` markers,
  so the Friends chat card rendered whole conversations as one bubble.
  friends.db is now normalized — every turn on its own line (116 quotes),
  Clint's turns labeled `<Clint>` instead of `<Me>` (resolved per post
  author: in Jordyn/Tiffany-authored posts "Me" was the author), nick
  variants unified (Jordyn Sommer → Jordyn, Tiff/TIFFany → Tiffany),
  `*...*` stage directions as their own lines. The FriendsCard also splits
  inline turns itself as a safety net for un-normalized copies.
  BUNDLED_DATA_REVISION 15 → 16.

## v1.88.39 — 2026-10-08 (versionCode 174)

- **Friends database ships built-in:** `friends.db` (176 quotes — 145
  Jordyn, 31 Tiffany, Jordyn/Tiffany categories, PG-13 maturity on the
  racier ones) is now a bundled asset, so it appears in the database
  picker on install with the Friends theme auto-applied — no import step.
  Users who already imported Friends.db will see two entries and can
  remove the imported copy.

## v1.88.38 — 2026-10-08 (versionCode 173)

- **New "Friends" theme:** bespoke chat-bubble card presentation for
  Clint's personal Friends database (Jordyn & Tiffany banter). Sunset-
  hangout palette — deep plum night, hot pink → orange → amber gradient
  bubbles for his lines, warm purple bubbles with amber nick labels for
  theirs, narration as centered status lines. Auto-applies to the imported
  `Friends` database via DB_SITE_THEMES; also pickable in the theme list.

## v1.88.37 — 2026-10-06 (versionCode 172)

- **Runaway-fling fix:** every scrolling list now caps fling velocity at
  12,000 px/s before the platform fling animation runs. Touch-sensor noise
  on finger lift-off could make the velocity tracker report 20,000+ px/s
  from a near-stationary finger, teleporting the list up or down;
  deliberate flicks live well under the ceiling, so fast scrolling still
  feels fast. Applied to all 54 LazyColumn/LazyVerticalGrid call sites.

## v1.88.36 — 2026-10-01 (versionCode 171)

- **New nick format:** `nick1 | nick2:` compound speaker lines (bash.org
  #448982 style, e.g. `CwD | Asbestos: calculus is ...`) are now recognized
  everywhere nicks are: both names get their own nick colors and stay
  tappable on cards, in the widget, and in exports; the message is attributed
  to the colon-side speaker; quiz redaction and "strip usernames" (copy /
  export) handle the new label too.
- **My Databases:** new section (Settings → "My databases", next to
  My Quotes) where any number of named personal databases can be created.
  Each database gets full quote management — add, edit, delete, duplicate
  checking, auto-tagging — plus rename/delete for the database itself. User
  databases appear in the database picker, so Random, search, Quote of the
  Day, and exports cover them like any bundled database.

## v1.88.35 — 2026-10-01 (versionCode 170)

- **Carriage-return / tofu-box fix:** 47 quotes in the bundled `qdb_us.db`
  contain carriage returns (stored `\n\r\n` sequences). The widget/Compose
  text pipeline passed raw `\r` through to Android's `TextView`, which
  rendered each as a missing-glyph diamond. `cleanDisplayText()` now
  normalizes `\r\n` → `\n` and lone `\r` → `\n` before display (display-only;
  stored database text untouched).
- Note: v1.88.35 shipped and was superseded by v1.88.36 within the hour; no
  separate source snapshot was retained for it. Its signed APK is attached to
  the v1.88.36 release below.

## v1.88.34 — 2026-09-29 (versionCode 169)

Latest shipped version at archive time. (Per build notes, v1.88.33 was built
and verified same-day; v1.88.34 supersedes it.)

## v1.88.25 — 2026-09-22 (versionCode 160)

**Rename:** deliverables renamed from `QuoteBrowser-vX.Y.Z.apk` to
`Quote404-vX.Y.Z.apk` (standing convention from this version onward).
v1.88.26 (code 161) followed with an ASCII-frame right-border alignment
correction; v1.88.28 (code 163) added AIM/ICQ/MSN Messenger novelty
quote-card themes; v1.88.31 (code 166) added an on-by-default "Quote404
header" toggle in the Share-as-image dialog.

## v1.88 — 2026-09-20 (versionCode 135)

**Bash.im integration drop:** bundled `bash_im.db` (81,497 quotes, FTS
indexed, canonical `https://bash.im/quote/<id>` links), curated English
translations by default with original Russian available, reconstructed
minimalist bash.im site styling. Shipped after the v1.88–v1.88.8 launch-crash
saga (pre-packaged Room schema validation vs. stale on-device copies —
resolved by the background schema-heal + per-database lock documented in the
README).

## v1.75 — 2026-09-19 (versionCode 119)

- **Cached Gemini explanations:** successful "Explain this quote" results are
  saved on-device (`filesDir/quote_explanations.json`, keyed
  `"$dbId|$number"`); reopening reads locally instead of calling Gemini again.
  Purple AutoAwesome icon on cards with a saved explanation; Search gained a
  "Has explanation" filter.
- **PNG Export/Share parity:** single-quote PNG export reuses the same
  `QuoteCardStyleDialog` renderers as Share (Quote theme, Quote404, Midnight,
  DevXen, …) with true preview before saving.

## v1.72 — 2026-09-18 (versionCode 102)

- Global search across databases.
- v1.72.3: **removed** the "More like this" similar-quote popup on quote tap —
  Clint reversed his earlier approval; tapping a quote now just shows the quote.

## v1.68 — 2026-09-18 (versionCode 98)

- Random screen header rework: wide blue **Shuffle quotes** button + labeled
  **Options** pull-down (replacing the bare ⋮ icon).
- Browse/Random/Search top-bar categories control became a labeled pull-down
  ("All categories" / selected name / "N categories").

## v1.59 — 2026-09-17 (versionCode 63)

- Reorganized Settings (grouped/collapsible sections, pinned + recently
  changed).
- Quote-database verification/repair tool; Browse jump-to-quote-number with
  nonfatal missing-quote feedback; favorites as a daily-notification source;
  previous/next quote-detail swipes; Bash.org canonical priority for
  cross-database duplicates; site-themed quote widget; live theme preview;
  per-database theme picker in the database switcher; Help → What's new.

## v1.40 — 2026-09-15 (versionCode 41)

- Spaced-bracket `< nick>` mention rendering.
- (v1.39: launch-crash fix; v1.38 era: ML Kit init-provider crash fix —
  `MlKitInitProvider` now skipped by `merge.py`, lazy init instead.)

## v1.27 — 2026-09-14 (versionCode 28)

- Content filter one-tap suggested word sets (Profanity, Sexual content,
  Religious exclamations, Racial slurs, Other slurs) with bulk add.
- Multi-select bulk delete on the blocked-words list.
- Redesigned endless deck (vertical flick gestures, large centered type,
  page-number pill, haptics).

## v1.1 — 2026-09-14

Earliest surviving build artifact. (Feature detail for the earliest builds was
not preserved in the notes used for this reconstruction.)
