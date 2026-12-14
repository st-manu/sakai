# Niobe rebase log

## 2026-11-06 — master @ 5dc84ab5588662e202509cea3a6f5d3360a9da2d

- **Previous HEAD / backup branch:** `ae7be22bf8dc58b12023a6ea666881e3e5ba3f99` /
  `niobe-backup-20261106-0923` (older safety branch: `niobe-backup-9commits`)
- **Rebase result HEAD:** `ef5ff9374aea1e22a8e505fde88af8122b1e3185`
- **Branch tip after test hooks and this log:** `a130be8e4e3` + docs commit (same branch)
- **Target commits replayed:** 31 (`3e38edd6..5dc84ab5`)
- **Niobe commits:** 52 preserved, byte-identical except the portal and polls commits below,
  plus one follow-up commit for test hooks (`a130be8e4e3`).

### Conflicts resolved

1. `e2e-tests/src/test/java/org/sakaiproject/e2e/support/SakaiHelper.java` (`b20ff8ed399`,
   portal navigation rebuild).
   - Target (master) waited for `LoadState.LOAD` and expanded a saved collapsed sidebar
     (`#sidebar-collapse-button[data-portal-sidebar-collapsed='true']`, PUT
     `sidebarCollapsed=false`); it also expanded the legacy
     `li.site-list-item.is-current-site` group.
   - Niobe replaced the Morpheus sidebar with `#current-site-pages .sakai-sidebar-page__link`
     and dropped the legacy group expander.
   - Resolution: kept the target's load wait and saved-sidebar expansion (Niobe's
     `SidebarCollapseButton` implements the same `data-portal-sidebar-collapsed` + PUT
     contract), dropped the legacy `li.site-list-item` expander, kept Niobe's sidebar
     selectors and all-sites launcher fallback. Required by the target's new
     `LoginTest.toolNavigationExpandsASavedCollapsedSidebar`.
2. `e2e-tests/src/test/java/org/sakaiproject/e2e/tests/PollTest.java` (`b77a816f2c9`, polls
   migration).
   - Target added `assertThat(page.locator("#poll-text")).hasValue(POLL_TITLE)` and replaced
     forced clicks with `sakai.submitForm(...)`.
   - Resolution: kept Niobe's `sakai-tool-header__actions` / `sakai-banner--success` /
     `.sakai-table-wrap` selectors and ported the target's `#poll-text` assertions; the
     `submitForm` changes merged automatically. `polls/.../edit.html` still binds
     `th:field="*{text}"` on `#poll-text`, so the target's
     `PollEditorController.unEscapeHtml` fix reaches the edit form.

### Silent conflicts found and fixed

1. **Notifications reply test used removed markup.** The target's new
   `webcomponents/.../sakai-notifications/test/sakai-notifications.test.js` case asserted
   legacy `.toast-body`. Updated to Niobe's `.sakai-notifications__item-body`; the case now
   passes.
2. **New Messages e2e test used removed menu/accordion markup.**
   `MessagesReplyNotificationTest` referenced `#messagesComposeMenuLink`, `#messages-accordion`,
   `li.toast` and `#pvtMsgDetail .breadCrumb`, and clicked a notification group toggle that is
   expanded by default in Niobe. Updated to `.sakai-messages__compose-link`, `#messages-group`,
   `li.sakai-notifications__item`, `.sakai-notifications__message` and a `#pvtMsgDetail`
   visibility check. Added a stable `sakai-messages__compose-link` class to the shared
   `pvtToolHeader.jsp` compose action (the `pvtMenu.jsp` span id no longer exists).
3. **Pre-existing e2e compile break.** `PortalPreferencesTest` used `@Test` without importing
   `org.junit.jupiter.api.Test` on the branch before the rebase; added the import so the
   target's new tests and the existing portal tests compile.
4. **Target behaviour preserved in merged files.** Verified every target-added line in the 14
   files both sides touched survives verbatim except the two selectors changed above. Confirmed
   the target's Messages reply event (`rrepMsg`, `EVENT_MESSAGES_RESPONSE`), Gradebook keyboard
   navigation, Lessons recursive subnav + `decrementQRCount`, Calendar midnight (`>=`) fixes,
   `LinkMigrationHelper` bracket default, MariaDB TLS notes and webapi 404 handler are all
   present.

### Legacy ledger changes (target-side additions)

| Symbol / file | Type | Consumer | Removable now? | Follow-up |
|---|---|---|---|---|
| `e2e-tests/.../AssignmentKeepDropCategoryTest.java` (`navIntraTool`) | class | Assignments (unmigrated) | no | Update with the Assignments refactor |
| `e2e-tests/.../LessonsQuestionPrerequisitesTest.java` (`.sak-banner-warn`) | class | Lessons (unmigrated) | no | Update with the Lessons refactor |
| `samigo/.../beginTakingAssessment.jsp` (`style="display: none;"` on `.sak-banner-error`) | inline style | Samigo (unmigrated) | no | Replace with a hidden class when Samigo migrates |
| `.sak-banner-*` in `library/.../base/_extendables.scss` | shared CSS | several unmigrated tools | no | Remove when the last consumer moves to `.sakai-banner--*` |

No new `navIntraTool`/Morpheus/Trinity/Font Awesome/direct `bi bi-*` was added in a migrated
tool, the shared skin, the portal or `library/docs`.

### Tests run

- `mvn -o compile` — `msgcntr/messageforums-app`, `msgcntr/messageforums-component-impl`,
  `polls/tool`, `lessonbuilder/api|hbm|components|tool`, `gradebookng/api|impl|tool`, `webapi`,
  `samigo/samigo-services`: **OK**
- `mvn -o test`:
  - `MessageForumsForumManagerTests` — 2/2
  - `GradingServiceTests` — 45/45
  - `StatisticsServiceTest` + `StatisticsServiceMatchingTest` — 30/30
  - `GlobalExceptionHandlerTest` — 2/2
  - `LinkMigrationHelperImplTest` — 7/7
  - `AssignmentServiceTest` — 76/76
- `mvn -o test-compile` in `e2e-tests`: **OK**
- Web components (`npx wtr`): calendar, notifications and rubrics — **22 passed, 1 failed**.
  The failure is the pre-existing axe failure in `sakai-notifications.test.js` “renders
  correctly” (`sakai-user-photo` has no accessible name); the same failure was recorded before
  the rebase.
- `npm run lint` (webcomponents): **OK**
- `git diff --check`, conflict-marker scan, `node --check` on the merged Gradebook and
  Video training scripts: **OK**

### Blocked

- Playwright: no Sakai server on `http://localhost:8080` (HTTP 000). Flows to run when a server
  is available:
  - Login collapsed-sidebar navigation (`LoginTest`)
  - Messages reply notification + reply/reply-all (`MessagesReplyNotificationTest`, `MessagesTest`)
  - Polls create/bulk/limits (`PollTest`)
  - Gradebook keyboard editing (`GradebookFirstKeystrokeTest`, `GradebookTest`)
  - Lessons question prerequisites/responses (`LessonsQuestionPrerequisitesTest`,
    `LessonsQuestionResponseTest`)
  - Calendar recurrence widget (`CalendarRecurrenceWidgetTest`)
  - Video training publish AJAX (`VideoTrainingTest`)
  - Samigo evaluation search/cancellation (`SamigoEvaluationSearchTest`,
    `SamigoCancellationCategoryTest`)
  - PaSystem banner icons (`PaSystemTest`)

### Follow-ups

- Run the Playwright flows above before merging.
- Keep the backup branch until the rebase is confirmed on a running server.

## 2026-11-11 — master @ af576e8b4d3

- **Previous HEAD / backup branch:** `d4ac330e944` / `niobe-backup-20261111-1909`
  (aborted partial attempt kept as `niobe-rebase-wip-partial`; delete once the rebase is accepted)
- **Rebase result HEAD:** `0230d6769ae` (branch `niobe-rebase`, not pushed)
- **Target commits replayed:** 32 (`5dc84ab5..af576e8b4d3`)
- **Niobe commits:** 20 replayed; `git diff --check` reports the same 32 whitespace findings as the
  backup on Niobe-authored lines (pre-existing, not fixed here).
- **Push:** not done; pending approval and browser verification.

### Conflicts resolved

1. `help/.../TutorialMessages_es.properties` (`Niobe: sakai icons`): kept master's text, applied
   Niobe's `si si-chevron-right` icon.
2. `webcomponents/.../sakai-calendar/src/calendar-styles.js` (`Niobe: calendar widget`): kept
   master's SAK-53095 outline for selected days, which is target-owned behaviour and asserted by
   `sakai-calendar.test.js`. Niobe's `--sakai-calendar-selected-*` tokens are now unused.
3. `webcomponents/bundle/.../coursecard_es.properties` (`Niobe: dashboard`): union of keys.
4. `polls/api/.../polls_es.properties` (`Niobe: polls`): master's translations kept, Niobe's new keys
   added.
5. **Recipient pickers** in `compose.jsp`, `pvtMsgForward.jsp`, `pvtMsgReply.jsp`,
   `pvtMsgReplyAll.jsp`, `messages.js` (`Niobe: messages`). Decision: master's `sakai-user-picker`
   (SAK-53097) wins. Niobe's markup and bcc toggle are kept; the select2/`changeSelect`/
   `addTagSelector`/`handleSelectionChange`/`updateClearButtons` logic and the per-list clear links
   are removed; `bindRecipientPicker` binds each list; `clearSelection` dispatches `change`; the Bcc
   listbox title is `pvt_bcc`.
6. `msgcntr/.../css/messages.css` (`Niobe: messages`/`NEW! Forums`): master's select2 rule and
   Niobe's `.composeFormTable` rule are both dead; the file is deleted as in Niobe's final tree.
   The `messages.css` links were already removed in the Niobe forums commit.
7. `e2e-tests/.../MessagesTest.java`: Niobe's `.sakai-messages__compose-link` hook plus master's
   `waitForPortalFocus()`.
8. `sitestats/.../Messages_es.properties` (`Niobe: statistics`): Niobe removed the trailing colons
   from these labels in English and Spanish, so Spanish follows Niobe. Master's translation
   `Todo` is kept for the item-type "All" option.

### Silent conflicts found and fixed

1. **Target E2E selectors for removed markup.** `MessagesTest`, `MessagesSearchTest`, `TagsTest`
   used `#messagesComposeMenuLink` (removed by Niobe). Changed to `.sakai-messages__compose-link`.
2. **Target Polls E2E used `.navIntraTool`** (`PollsSearchTest.createItem`). Changed to the Niobe
   header action container `.sakai-tool-header__actions`.
3. **Lessons `advanced-content-items` (SAK-46792).** Master's `rsf:id` on Niobe's panel was
   auto-merged. The `UIOutput.make` call in `ShowPageProducer` only renders for non-student
   pages, so the panel stays hidden for students. Verified present in the rebased template.
4. **Target-added lines from the overlap list.** A line-presence check of every target-added
   and Niobe-added line in the 32 overlap files found no unexplained loss. The only misses are the
   select2/clear-link/`addTagSelector` removals above, the calendar selected-day colours, and the
   sitestats/TutorialMessages wording changes listed above.

### Follow-ups (not blocking the rebase)

- **Playwright not run.** No Sakai server on `localhost:8080`. Flows to run before the push:
  - Messages: compose (To/Bcc add, remove, clear all), reply, reply-all and forward recipient
    pickers, draft save/restore (`MessagesTest`).
  - Polls: create from the header Add action (`PollsSearchTest`).
  - Calendar: selected and has-events day styles.
  - Lessons: student page advanced panel hidden; search results.
  - Statistics overview filter labels (Spanish).
- **Pre-existing failures** (same result on the backup): `sakai-notifications` renders
  correctly (axe `aria-command-name` on `.sakai-notifications__photo-img`, `role="button"` with no
  name) and `sakai-permissions` renders correctly (axe `button-name` on empty `aria-label`). Both
  are Niobe code. Frontend suite: 394 passed, 2 failed.
- **Dead tokens:** `--sakai-calendar-selected-bg-color` / `--sakai-calendar-selected-color` in
  `_legacy-light.scss` and `_dark.scss` have no consumers now.
- **Legacy kept in Lessons** (already in the backup, not introduced here): `d-flex`,
  `align-items-stretch`, `w-100` on the panels in `ShowPage.html` (around lines 268, 309, 377).
- **Unmigrated tools, target legacy:** Assignments `w-100` in the student submission view; Samigo
  `style=` on tag containers; Gradebook `mb-*`/`d-flex` in shortcut captions. Recorded, not fixed.
- **`messages.css`** deletion is staged as part of the rebase; the file is gone from the tree.

### Verification

- `mvn -o -Pe2e -pl e2e-tests test-compile`: passed (includes the Checkstyle `var` rule).
- `mvn -o -pl lessonbuilder/components compile`: passed.
- `mvn -o -pl msgcntr/messageforums-app compile`: passed.
- Frontend `npx wtr` (88 files): 394 passed, 2 failed (the pre-existing failures above).
  `sakai-calendar.test.js` 4/4, including the SAK-53095 outline assertion.
- Playwright: blocked (no server).

## 2026-11-15 — reorganization on master @ 4a70b52f267

Goal: make the icon work the base of the branch and stop Sakai's own code from depending on Bootstrap
Icons or Font Awesome classes, without removing the FA font from the library. `sakai-icons` is the
set of commits to contribute to master first; everything else is Niobe on top.

### Branch layout

- **Base:** `origin/master` @ `4a70b52f267` (SAK-53120, Assignments access-denial warnings).
- **`sakai-icons`** (local only, three commits):
  1. `cfdedc93ebf Niobe: sakai icons`: complete `si` map (`library/.../base/_icons.scss`),
     `.si-sm/md/lg/fw/2x/3x/spin` utilities and the fallback rule that gives any `si-*` class the
     Bootstrap Icons font. The size utilities fall back to literal `16px/20px/24px` because
     `--sakai-icon-sm/md/lg` only arrive with `Niobe: core`. The map also holds the eight names
     added for this migration (`arrow-return-right`, `chat-fill`, `envelope-open`, `file-excel`,
     `folder-symlink`, `house-fill`, `info-circle-fill`, `printer-fill`). This is the only commit
     that touches `_icons.scss` for additions.
  2. `da494c5bc80 Niobe: remove font awesome icons`: Sakai's own markup, JS, Java, SCSS and bundles
     stop using Font Awesome and consume the map instead.
  3. `fa7d302950d Niobe: replace bootstrap icon classes with si icons`: the remaining `bi-*` and
     `bi bi-*` classes in templates, JS, SCSS and bundles are replaced by the `si` name with the same
     meaning (39 files). Examples: `bi-pencil` → `si-edit`, `bi-paperclip` → `si-attachment`,
     `bi-x-circle` → `si-cancel`, `bi-plus-lg` → `si-add`, `bi-question-circle` → `si-help`,
     `bi-grid-3x3-gap-fill` → `si-all-sites`, `bi-eye-slash-fill` → `si-hidden`, `bi-eye-fill` →
     `si-visible-fill`. Dynamic chevron and caret names are converted in place.
- **`niobe` / `niobe-new`**: `sakai-icons` + 17 Niobe commits, regrouped per tool, docs last. The
  former `Niobe: rubrics` commit is gone: its only change (`bi-chat` → `si-chat` in
  `SakaiRubricStudentComment.js`) is now part of commit 3, so it became empty and was dropped.
- `b4a4cdd163b Niobe: unify icon names` was tried and reverted: it merged icons with different
  meaning (pencil and pencil-square, outline and filled check, circle-plus and plus). Names are only
  unified when the glyph and the meaning are the same.
- Original `niobe` tip `b23a9b01f66` kept as `niobe-backup-20261115-1049`.

### Commit order on top of `fa7d302950d`

`91830bdd6ad` core → `d5963b133ce` portal chrome → `7a362752e51` login → `877921723a1` chat →
`c1e1c68dc55` notifications panel → `360328d57ca` calendar widget → `437e5988a25` search →
`bdbad1d2ba4` conversations → `ba915fa6d2e` dashboard → `d76ee7779b0` jump to top →
`87add96d873` polls → `20c31e12f7f` announcements → `3f1ad2c6377` messages →
`c13ce913c93` forums → `016a458014c` statistics → `6135a478144` lessons → docs (tip).

### Font Awesome and Bootstrap Icons left on purpose

- `imsti.fa_icon` / `fa-tool-menu-icon` in `PortalSiteHelperImpl`, `_portal.scss`: institution tool
  icons, stored as Font Awesome class names.
- LTI `fa_icon` (bean, tool config, `lti_editor_select.vm`): institution data. The template still uses
  the `fa` base class so the stored value keeps rendering. Tests and sample data keep `fa-*` values.
- `@sakai-ui/fa-icon` component (`webcomponents/.../packages/fa-icon/`).
- `$fa-font-path` and `@import "../font-awesome/scss/font-awesome.scss"` in `_icons.scss`; the
  `sass/font-awesome/` assets; the vendored `help/help-tool/src/webapp/css/help.css`.
- FullCalendar `themeSystem: 'bootstrap5'` in `sakai-calendar.js` and `lessons-calendar.js`: the
  library renders its own `bi bi-*` classes in the calendar toolbar. Changing this needs
  `buttonIcons` or a different theme system, which changes behaviour, so it is a separate decision.
- Custom lessonbuilder classes renamed away from `fa-` (`fa-edit-icon` → `lesson-icon-edit`,
  `fa-group-icon` → `lesson-icon-group`, `fa-file-icon` mixin → `sakai-file-icon`,
  `fa-item-text` → `lesson-icon-item`, `fa-button-text` → `lesson-icon-button`).
- Banner `.dismiss` in `Niobe: core` extends `.si-close` (map entry) instead of `.bi-x`.

### Conflicts during the `niobe` replay onto `fa7d302950d`

1. `Niobe: portal chrome`: the `morpheus/*` templates were deleted and moved to `portal/`; the
   deletions were kept. `more-sites` SCSS and `_toolmenu.scss` stayed deleted.
2. `Niobe: login`, `chat`, `conversations`, `polls`, `announcements`, `messages`, `forums`,
   `statistics`: Niobe's version was taken and then the bi→si conversion was applied to the same file.
3. `sakai-conversations`: `REACTION_ICONS` keeps Niobe's form (`like`, `heart`, `lightbulb`, `key`
   with the `-fill` suffix added in the template). Every resulting name exists in the map.

### Verification

- `npm run css-compile` (in `library/src/skins/default`): passed.
- `mvn -q -pl attendance/tool,content/content-types,gradebookng/tool,help/help-component,kernel/kernel-impl,lessonbuilder/tool,portal/portal-impl/impl,sitestats/sitestats-impl,webapi -am -DskipTests compile`: passed.
- `mvn -q -pl sitestats/sitestats-impl -am -DskipTests test-compile`: passed.
- `mvn -q -Pe2e -pl e2e-tests test-compile`: passed.
- ESLint on changed web components: passed.
- `npm run css-compile` also passes on `sakai-icons` alone, so the icon commit builds without the
  later token commit.
- `si-*` audit of each tree: every used name resolves to a map entry or utility. Only false positives
  remain: `si-a` and `si-lipiti` in Romanian bundles, and the dynamic prefixes `si-arrow-…`,
  `si-caret-…`, `si-chevron-…`, `si-sakai-…`.
- Bootstrap Icons audit (`bi-*`, `bi bi-*`, bare `bi` class) on `sakai-icons` and on `niobe`: no
  matches in markup, JS, Java or SCSS outside `_icons.scss`, except the FullCalendar theme above and
  translated text (`bi-directional`, `bi bila`).
- Font Awesome audit on `niobe`: only the compatibility paths listed above.
- ESLint (`--max-warnings=0`) on `sakai-conversations`, `sakai-course-card` and
  `sakai-rubrics` after the icon change: passed.
- The `Niobe: docs` commit touches documentation only — no `_icons.scss`, FA assets or fonts.

## 2026-11-16 — icon correction pass (supersedes the 2026-11-15 layout)

The icon commits above were reviewed against master and changed more than the class names. The
three-commit chain was squashed into a single commit and corrected; `niobe` was replayed on top.

### Branches and hashes

- **`sakai-icons`**: one commit, no parent change. `4a70b52f267` + `035566268fa` (`sakai icons`).
  Tree = corrected conversion. Backups: `sakai-icons-before-fix` (`c5c1a971683`).
- **`niobe`**: `035566268fa` + the same 17 Niobe commits, same messages and order, `Niobe: docs`
  last (this commit, so its hash changes if the documentation is amended). Backups:
  `niobe-before-icons-fix` (`e8ad0ac254f`).
- Nothing pushed; `origin/niobe` and `origin/sakai-icons` are untouched.

### What was wrong

1. **The map replaced master's map instead of extending it.** 19 master names were dropped
   (`arrow-up-circle-fill`, `caret-up`/`caret-down`, `check-lg`, `collapsed`, `down`, `expanded`,
   `eye-slash-fill`, `file-earmark-text`, `file-quicktime`, `grid-3x3-fill`, `image`, `info-circle`,
   `left`, `plus-lg`, `right`, `sakai-filled-right-arrow`, `square-x`, `subsite`, `up`) and five
   glyphs changed for names that kept their spelling: `add` (`bi-plus` → `bi-plus-lg`), `check`
   (`bi-check` → `bi-check-lg`), `close` (`bi-x` → `bi-x-lg`), `print` (`bi-printer-fill` →
   `bi-printer`), `warning` (`bi-exclamation-lg` → `bi-exclamation-triangle-fill`).
2. **Existing `si-*` names were renamed to different names** in 18 files even though master's names
   already resolved: `si-check-lg` → `si-check` (12 samigo files + `QuestionScoreListener`),
   `si-info-circle` → `si-info`, `si-down`/`si-up`/`si-left`/`si-right` → `si-arrow-*`,
   `si-square-x` → `si-close`, `si-flag` → `si-star-fill`, `si-expanded`/`si-collapsed` →
   `si-chevron-down`/`si-chevron-right`, `si-eye-slash-fill` → `si-hidden`,
   `si-file-earmark-text`/`si-file-quicktime` → `si-file-text`/`si-collection-play`,
   `si-grid-3x3-fill` → `si-all-sites`, `si-sakai-filled-right-arrow` →
   `si-arrow-right-circle-fill`, `si-arrow-up-circle-fill` → `si-arrow-up` (jump to top).
   Similar names are not unified when the glyph or the meaning differs.
3. **JS looked up the old base class.** `portal.login.password.js`, `portal.serverinfo.js` and
   `tool-order.js` (two lookups) still queried `.bi` after the markup moved to `si`; the password
   toggle and the visibility/access toggles silently stopped working.
4. **Bootstrap codepoints drifted from Font Awesome's meaning.** `attendance.css` used the filled
   check/x circles (`\f26a`, `\f622`) where the FA originals were outline; the site-navigation
   "go to site" chevron used `\f138` (arrow-right) instead of `\f134` (arrow-right-circle).
5. **`iconClasses: ["si-info", "si-info"]`** in Niobe's `portal/includeBodyScripts.vm` replaced
   the outline/filled pair with the same token, so the server-info toggle became a no-op.

### Fixes

- `_icons.scss` is now master's map plus 176 additions, sorted as one alphabetical block; the only
  changed glyph is `ban` (`fa-ban` → `bi-ban`), which is the Font Awesome removal itself.
- Markup and JS use master's names again; the pure renames above were reverted, the samigo
  `si-check-lg`, pasystem `si-square-x`/`si-down`, manageOverview `si-up`/`si-down`/`si-left`/
  `si-right` and the jump-to-top `si-arrow-up-circle-fill` are back.
- `si-question-circle` (undefined in master, used by `commons/posts.hbs`) stays as `si-help`
  (`bi-question-circle`); it is the only master-era name that is not reused.
- `.si` selectors replace `.bi` in the three scripts; `\f26b`/`\f623` and `\f134` restore the
  original outline/arrow-circle meaning (pan-right keeps `\f138`).
- `iconClasses` is `["si-info", "si-info-circle-fill"]` again.
- `Niobe: jump to top` keeps its own `si-arrow-up` inside the circular FAB; the plain
  `si-arrow-up-circle-fill` button is the master version and is only relevant to `sakai-icons`.

### Conflicts during the replay onto `035566268fa`

1. `Niobe: portal chrome`: `navigation/_base.scss`, `tool/portal/_portal.scss` and
   `morpheus/includeSiteNav.vm` are deleted or moved by the commit, so Niobe's side was taken and
   the deleted template stayed deleted. `portal/snippets/skipNav-snippet.vm` keeps Niobe's
   `sakai-skip-nav__*` structure with the restored `si si-grid-3x3-fill`.
2. `Niobe: notifications panel`: Niobe's rewritten item markup wins; the base only carried the
   `si-sakai-filled-right-arrow` revert in the block Niobe replaces.
3. `Niobe: jump to top`: Niobe's FAB rewrite wins (see above).

### Verification

- `npm run css-compile` (`library/src/skins/default`): passed on `sakai-icons` and on `niobe`.
  Requires `npm install` first, because `Niobe: core` bumps Bootstrap to 5.3.8 and the lockfile
  already points at it.
- `npm run lint` (webcomponents, `--max-warnings=0`): passed on `niobe`.
- `si-*` audit on both trees: every used name resolves to a map entry or a utility; only
  `si-arrow-…`/`si-caret-…`/`si-chevron-…` dynamic prefixes and the Romanian `si-a` remain.
- Map diff against `4a70b52f267`: 0 removed names, 1 changed glyph (`ban`), 176 additions.
- `bi-*`/`fa-*` audit on both trees: nothing outside `_icons.scss`, the vendored Font Awesome
  assets, `@sakai-ui/fa-icon`, the LTI/institution `fa_icon` paths and the FullCalendar theme.
- `css-lint` fails before linting anything (`stylelint-config-twbs-bootstrap/scss` is not exported
  by 15.1.0). Unrelated to this work and unchanged from master.

## 2026-12-01 — 27.x @ 35351966424

First rebase onto the 27.x cut (the branch was created from master `4a70b52f267`).

- **Previous HEAD / backup branch:** `5c42c0ea956` / `niobe-backup-20261201-1729`
- **Rebase result HEAD:** `6c5ee69d860`; the follow-up commit that carries the fixes below and this
  log sits on top.
- **Target commits replayed:** 78 (`4a70b52f267..35351966424`).
- **Niobe commits:** 23 preserved (`sakai icons`, the 17 `Niobe: *` commits, `Niobe: docs`, and the
  four `1`–`4` tool commits). `git range-diff` shows only the intended semantic merges below.

### Conflicts resolved

1. `sakai icons`
   - Assignments VM titles: kept SAK-53114 `escapeHtml(unEscapeHtml(...))` and the `si-*` icons.
   - `TutorialMessages_ca`, `lessons_ca`, `sitenav_ca`: took the newer Catalan text (SAK-51990) and
     converted the `bi`/`fa` classes to `si` names.
   - Discussions JSPs: kept SAK-51517's `calendar-week` and `chat-right-text` glyphs, renamed to
     `si si-calendar-week` / `si si-chat-right-text(-fill)`; the three names were added to
     `_icons.scss`.
2. `Niobe: calendar widget`: kept the target's persistent dashboard filters (`userId`,
   `saveFilters`, `_applySavedFilters`, `_saveFilters`, `_resetFilters`, keyed site picker) and
   re-styled the save/reset buttons with `sakai-btn-icon`.
3. `Niobe: search`: merged the target's site/tool filters, abort controller, `pinned=true` fallback
   and unavailable-result rendering into Niobe's structure (`sakai-search__filters`,
   `sakai-search__result-unavailable`); updated the target tests to the Niobe selectors.
4. `Niobe: dashboard`: union of Catalan keys (`pin_tooltip`, `unpin_tooltip`) with the target's
   reordered bundle.
5. `Niobe: polls`: kept target's `action_import_polls`, dropped the unused `action_main`,
   `add_option` and `add_actions`, kept Niobe's new action keys.
6. `Niobe: messages`: kept the target's `sakai-user-picker` flow and `waitForPortalFocus()` with the
   Niobe compose link.
7. `Niobe: forums`: took the Niobe rewrite and re-applied the SAK-51517 glyphs inside it.
8. `Niobe: statistics`: kept the target's simplified `savedReportRetainsSelectedNestedResource` and
   re-applied Niobe's selectors plus the viewport chart test (`@Order(13)`).
9. `1` resources: took the Niobe list rewrite. SAK-53143 is inherent in the new header add menu,
   where Download Zip is gated only by `$canZipDownload`.
10. `3` gradebook: kept `data-reorderable-id` but dropped `setEscapeModelStrings(false)` (SAK-52438
    security fix); kept the target's single-click focus guard with `preventScroll`; merged the
    Enter capture handler with Niobe's keyboard-navigating timer; added
    `aria-expanded="false"` to `#captionToggle` (SAK-51174).
11. `4` assignments: took the Niobe templates and re-applied SAK-53114 title escaping to every
    display site (`escapeHtml(unEscapeHtml(...))`), including the page-title variables.

### Silent conflicts found and fixed

1. **Target E2E tests for the Niobe Resources rewrite.** `ResourcesUi` now uses the header add menu
   for the current folder and the row overflow menu for items; folder uploads open the folder first.
   `ResourcesZipTest` and `ResourcesNavigationTest` selectors were aligned with the final markup;
   `DropboxTest` opens the header add menu before picking the multi-folder upload action.
2. **Assignments inside `AssignmentTest`.** The Gradebook Settings flow uses `#gradebookMoreMenu` +
   `#settingsPageLink` and the `.sakai-actions` save button.
3. **`LessonsGroupsTest`** uses the Niobe Assignments header Add (`sakai-tool-header__actions`) and
   `input[name=post]`.
4. **`StudentPreviewCapacityTest`** uses the Niobe role-switch modal (`#roleSwitchOpen`,
   `.sakai-role-switch__role-link`, `.sakai-role-switch__exit`).
5. **Undefined icon names in Niobe markup.** Added `columns` to the map; `si-users` → `si-people`;
   `si-folder-tree` → `si-folder-open`.
6. Every target-added line in the 79 overlapping files was checked against the final tree. The only
   misses are the intended replacements above.

### Target changes needing a follow-up

- **Playwright not run:** no Sakai server on `http://localhost:8080`. Flows to run before the push:
  - Resources list, create items, folder access, trash, versions, ZIP import/expand/download,
    WebDAV (`Resources*Test`, `DropboxTest`).
  - Assignments title encoding, group lock, Gradebook associations (`Assignment*Test`).
  - Gradebook navigation, single-click edit, notification, first keystroke.
  - Search panel filters and unavailable results; dashboard persistent filters.
  - Lessons pages, checklists, questions, release/prerequisites, tool links, embeds, imports.
  - Polls create/bulk/limits; Messages compose/reply; Forums; Statistics; Video Training.
  - Login/portal tutorial, student-preview role switch.
- **Dashboard widgets not migrated:** target-added Bootstrap utilities remain in
  `sakai-announcements`, `sakai-forums`, `sakai-grades` and `sakai-tasks` (`mb-2`, `w-100`,
  `d-flex`, `ms-*`). The dashboard is not a migrated surface yet; record and fix with the dashboard
  refactor.
- **Target legacy kept:** `site-manage.js` parent label utilities (Site Info, unmigrated);
  `ShowPage.html` `style="display:none"` on `release_date2_string`; `gradebookng_ca.properties`
  keyboard-shortcut strings carrying the target's Bootstrap markup.
- **Pre-existing target duplicates:** `simplepage.calendar-more-info` in `lessons_ca.properties`
  and three `overview_title_*` keys in `sitestats` `Messages_ca.properties` are duplicated in
  27.x untouched.

### Tests run

- `mvn -o -q -Pe2e -pl e2e-tests test-compile`: passed.
- `mvn -o -q -DskipTests compile` for `assignment/tool`, `polls/api`, `polls/tool`,
  `gradebookng/tool`, `msgcntr/messageforums-app`, `sitestats/*`, `lessonbuilder/tool`,
  `content/content-tool/tool`, `video-training/tool`, `portal/portal-impl/impl`, `webcomponents`,
  `announcement/announcement-tool/tool`, `attendance/tool`, `common/import-parsers/blackboard_6`,
  `content/content-types`, `help/help-component`, `jsf2/jsf2-widgets`, `kernel/kernel-impl`,
  `lessonbuilder/components`, `login/login-tool/tool`, `portal/portal-api`, `portal/portal-service-impl`,
  `portal/portal-render-engine-impl` and `webapi`: passed. Updated `search/search-api` and
  `kernel/api` snapshots had to be installed first for the reactor to see the target's new methods.
- `AssignmentTitleRenderingTest`: 8/8. `LinkMigrationHelperImplTest`: 7/7.
  `MessageForumsForumManagerTests`: 2/2. `GradingServiceTests`: 59/59. Polls tool: 16/16.
- Web components `npx wtr` (88 files): 407 passed, 2 failed. The failures are the pre-existing axe
  failures in `sakai-notifications` (`aria-command-name`) and `sakai-permissions`
  (`button-name`), unchanged from the backup branch. `sakai-search` 9/9.
- `npm run lint` (webcomponents, `--max-warnings=0`): passed.
- `npm run css-compile` (`library/src/skins/default`): passed.
- `git diff --check` and conflict-marker scan: clean.
- `si-*` audit: every used name resolves to the map or a utility; only the Romanian text
  `si-lipiti`/`si-txostena` false positives remain.

### Legacy ledger changes

| Symbol / file | Type | Consumer | Removable now? | Follow-up |
|---|---|---|---|---|
| `sakai-announcements` / `sakai-forums` / `sakai-grades` / `sakai-tasks` Bootstrap utilities | classes | Dashboard widgets | no | Dashboard refactor |
| `site-manage.js` `ms-2` / `d-flex` parent label | classes | Site Info | no | Site Info migration |
| `ShowPage.html` `style="display:none"` on `release_date2_string` | inline style | Lessons | no | Replace with `hidden` when the template is next touched |
| `gradebookng_ca.properties` shortcut strings | inline markup | Gradebook | no | Translate target's markup as-is |
| `.Mrphs-hierarchy--separator` in `ShowPage.html` | class | Lessons | no | Remove when the last consumer migrates |

No new `navIntraTool`, Morpheus/Trinity, Font Awesome or direct `bi bi-*` was introduced in a
migrated tool.

## 2026-12-14 — 27.x @ 095f0fadad1

- **Previous HEAD / backup branch:** `403bbced1ca` / `niobe-backup-20261214-0953`
- **New HEAD:** `86c7e0a00bd` (55 Niobe commits replayed; `git range-diff` shows only the
  `Niobe: statistics` and `Niobe: gradebook` commits changed)
- **Target commits replayed:** 38 (`35351966424..095f0fadad1`)
- **Push:** not done; pending approval and browser verification.

### Conflicts resolved

1. `gradebookng/.../panels/SettingsCategoryPanel.java`
   - Target SAK-53199 replaced the old blur handlers and the `DropKeepUsage` enum with
     `configureDropKeepField(...)` and direct mutual exclusion on `change`. Target behaviour wins.
   - Niobe's column `aria-label` modifiers were re-applied to the target's `<>` fields
     (`drophighestcolhead`, `droplowestcolhead`, `keephighestcolhead`).
2. `gradebookng/.../panels/StudentGradeSummaryPanel.html`
   - Target SAK-53213 moved Print from the footer actions to the top of the summary, above the tabs.
     Target behaviour wins: Print is now a `.sakai-btn-ghost` (`si si-print` + text) in a new
     right-aligned `.gb-summary-print-actions sakai-no-print` row above the tabs.
   - Niobe's `.sakai-actions` footer is kept for Done / Done placeholder, and the
     `studentNavigation` block removed by Niobe stays removed (pagination lives in
     `InstructorGradeSummaryGradesPanel.html`). Added `.gb-summary-print-actions` to
     `_gradebook.scss`.

### Silent conflicts found and fixed

1. **New target test used removed Gradebook navigation.** `GradebookTest.canSwitchBetweenDropAndKeepRulesInOneEdit`
   clicked `.navIntraTool a` for Settings and `.act button.active` to save. Changed to the Niobe flow
   (`#gradebookMoreMenu summary` → `#settingsPageLink`) and `.sakai-actions button.sakai-btn-primary`.
2. **Grade summary print assertions.** Kept the target assertions (`Print` above the tabs, right
   aligned) and made the new Niobe row satisfy them.
3. **Handlebars 4.7.10 (SAK-53206).** The target edited the Morpheus templates that Niobe renamed to
   `portal/`. Rename detection carried both changes: `includeBodyScripts.vm` calls
   `includeWebjarLibrary("handlebars")` and `includeStandardHead.vm` exposes `pageWebjarsPath`.
4. **Overlap-file line audit.** Every target-added line in the 18 files both sides touched is present
   in the final tree except the two intended Gradebook replacements above; every Niobe-added line is
   present. `git diff --check` introduces no new whitespace findings.
5. **Target-only files.** Search unused-code removal (SAK-53179) deletes only dead JSPs/keys
   (`search/search-tool` VM usage checked); no removed key is consumed by `vm/`. Commons JS rewrite
   (SAK-53188) has no other `deleteComment`/`deletePost` callers.

### Target changes needing a follow-up

- The new Samigo Playwright suite (~20 files added by target) exercises the still-unmigrated Samigo
  markup; review its selectors when Samigo is migrated.
- LTI site edit/insert gained an "Add Site Link" `form-check` block (SAK-52096); the LTI tool is not
  fully migrated, so the Bootstrap component markup is kept and recorded below.
- The target's dropped-grade stripe contrast (SAK-53198) uses `--sakai-background-color-4`; the
  summary block still uses `--sakai-background-color-2`. Align both on a role token in a follow-up.
- `_gradebook.scss` still carries upstream `!important` rules (SAK-46392) in the migrated Gradebook;
  not introduced here.

### Tests run / blocked

- `mvn -Pe2e -pl e2e-tests test-compile`: passed.
- `mvn -pl gradebookng/tool -am -DskipTests compile`: passed.
- `AssignmentServiceTest`: 100/100 passed (target site-import and visible-date changes survive).
- `npm run css-compile` (`library/src/skins/default`): passed.
- `node --check library/src/webapp/js/headscripts.js`: passed.
- `git diff --check` / conflict-marker scan: clean; no new whitespace findings vs the backup.
- Playwright: **blocked**, no Sakai server on `http://localhost:8080` (HTTP 000). Flows to run:
  Gradebook settings drop/keep switch, Grade Summary print position, category n/a totals; Messages
  unread subject indication; Lessons grading panes; Statistics saved-report edit; Samigo regression
  suites.

### Legacy ledger changes

| Symbol / file | Type | Consumer | Removable now? | Follow-up |
|---|---|---|---|---|
| `lti_tool_system.vm` `.navIntraTool.actionToolBar` (pre-existing, target touched the file) | classes | LTI (unmigrated) | no | LTI migration |
| `lti_tool_site_edit.vm` / `lti_tool_site_insert.vm` `form-check` block | Bootstrap component | LTI (unmigrated) | no | Use `.sakai-form-choice` with the LTI form pass |
| Samigo Playwright suites | tests | Samigo (unmigrated) | no | Update selectors with the Samigo migration |
| `_gradebook.scss` `!important` (SAK-46392) | CSS | Gradebook (migrated) | yes | Replace with specificity in the Gradebook parity pass |

No new `navIntraTool`, Morpheus/Trinity, Font Awesome, direct `bi bi-*`, `style=` or Bootstrap
layout utility was added in a migrated tool by this rebase.
